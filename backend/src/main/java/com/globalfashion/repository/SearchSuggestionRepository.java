package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.SearchSuggestion;

/**
 * 搜索建议Repository接口 提供搜索建议的数据访问功能
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Repository
public interface SearchSuggestionRepository extends JpaRepository<SearchSuggestion, Long> {

    /**
     * 根据关键词查找搜索建议（不区分大小写）
     *
     * @param keyword 关键词
     * @return 搜索建议
     */
    Optional<SearchSuggestion> findByKeywordIgnoreCase(String keyword);

    /**
     * 根据关键词前缀查找启用的搜索建议（用于自动完成）
     *
     * @param prefix 关键词前缀
     * @param pageable 分页参数
     * @return 搜索建议列表
     */
    List<SearchSuggestion> findByKeywordStartingWithIgnoreCaseAndEnabledTrue(
            String prefix, Pageable pageable);

    /**
     * 根据建议类型查找启用的搜索建议
     *
     * @param suggestionType 建议类型
     * @param pageable 分页参数
     * @return 搜索建议分页结果
     */
    Page<SearchSuggestion> findBySuggestionTypeAndEnabledTrue(
            SearchSuggestion.SuggestionType suggestionType, Pageable pageable);

    /**
     * 查找启用的搜索建议（按权重和搜索次数排序）
     *
     * @param pageable 分页参数
     * @return 搜索建议分页结果
     */
    @Query("SELECT s FROM SearchSuggestion s WHERE s.enabled = true "
            + "ORDER BY s.weight DESC, s.searchCount DESC")
    Page<SearchSuggestion> findEnabledSuggestionsByWeightAndSearchCount(Pageable pageable);

    /**
     * 查找热门搜索建议（按搜索次数排序）
     *
     * @param minSearchCount 最小搜索次数
     * @param pageable 分页参数
     * @return 搜索建议列表
     */
    @Query("SELECT s FROM SearchSuggestion s WHERE s.enabled = true "
            + "AND s.searchCount >= :minSearchCount ORDER BY s.searchCount DESC")
    List<SearchSuggestion> findHotSuggestions(@Param("minSearchCount") Long minSearchCount,
            Pageable pageable);

    /**
     * 查找趋势搜索建议（最近活跃的关键词）
     *
     * @param since 时间范围
     * @param pageable 分页参数
     * @return 搜索建议列表
     */
    @Query("SELECT s FROM SearchSuggestion s WHERE s.enabled = true "
            + "AND s.lastSearchedAt >= :since ORDER BY s.lastSearchedAt DESC, s.searchCount DESC")
    List<SearchSuggestion> findTrendingSearches(@Param("since") LocalDateTime since,
            Pageable pageable);

    /**
     * 根据商品ID查找搜索建议
     *
     * @param productId 商品ID
     * @return 搜索建议列表
     */
    List<SearchSuggestion> findByProductIdAndEnabledTrue(Long productId);

    /**
     * 根据分类ID查找搜索建议
     *
     * @param categoryId 分类ID
     * @return 搜索建议列表
     */
    List<SearchSuggestion> findByCategoryIdAndEnabledTrue(Long categoryId);

    /**
     * 根据品牌ID查找搜索建议
     *
     * @param brandId 品牌ID
     * @return 搜索建议列表
     */
    List<SearchSuggestion> findByBrandIdAndEnabledTrue(Long brandId);

    /**
     * 增加搜索次数
     *
     * @param keyword 关键词
     */
    @Modifying
    @Query("UPDATE SearchSuggestion s SET s.searchCount = s.searchCount + 1, "
            + "s.lastSearchedAt = CURRENT_TIMESTAMP WHERE s.keyword = :keyword")
    void incrementSearchCount(@Param("keyword") String keyword);

    /**
     * 增加点击次数
     *
     * @param keyword 关键词
     */
    @Modifying
    @Query("UPDATE SearchSuggestion s SET s.clickCount = s.clickCount + 1 "
            + "WHERE s.keyword = :keyword")
    void incrementClickCount(@Param("keyword") String keyword);

    /**
     * 批量更新权重
     *
     * @param ids ID列表
     * @param weight 新权重
     */
    @Modifying
    @Query("UPDATE SearchSuggestion s SET s.weight = :weight WHERE s.id IN :ids")
    void updateWeightBatch(@Param("ids") List<Long> ids, @Param("weight") Integer weight);

    /**
     * 批量启用/禁用建议
     *
     * @param ids ID列表
     * @param enabled 启用状态
     */
    @Modifying
    @Query("UPDATE SearchSuggestion s SET s.enabled = :enabled WHERE s.id IN :ids")
    void updateEnabledBatch(@Param("ids") List<Long> ids, @Param("enabled") Boolean enabled);

    /**
     * 获取搜索次数统计
     *
     * @return 统计结果 [总建议数, 启用数, 总搜索次数, 总点击次数]
     */
    @Query("SELECT COUNT(s), "
            + "SUM(CASE WHEN s.enabled = true THEN 1 ELSE 0 END), "
            + "SUM(s.searchCount), "
            + "SUM(s.clickCount) "
            + "FROM SearchSuggestion s")
    Object[] getSearchSuggestionStatistics();

    /**
     * 获取各建议类型的统计
     *
     * @return 类型统计结果
     */
    @Query("SELECT s.suggestionType, COUNT(s), SUM(s.searchCount) "
            + "FROM SearchSuggestion s WHERE s.enabled = true "
            + "GROUP BY s.suggestionType ORDER BY SUM(s.searchCount) DESC")
    List<Object[]> getSuggestionTypeStatistics();

    /**
     * 查找相似的搜索建议（基于关键词相似度）
     *
     * @param keyword 关键词
     * @param limit 限制数量
     * @return 相似建议列表
     */
    @Query("SELECT s FROM SearchSuggestion s WHERE s.enabled = true "
            + "AND (s.keyword LIKE %:keyword% OR :keyword LIKE CONCAT('%', s.keyword, '%')) "
            + "AND s.keyword != :keyword ORDER BY s.searchCount DESC")
    List<SearchSuggestion> findSimilarSuggestions(@Param("keyword") String keyword,
            Pageable pageable);

    /**
     * 清理过期的搜索建议（长时间未搜索且搜索次数较少）
     *
     * @param cutoffDate 截止日期
     * @param minSearchCount 最小搜索次数
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM SearchSuggestion s WHERE s.enabled = false "
            + "OR (s.lastSearchedAt < :cutoffDate AND s.searchCount < :minSearchCount)")
    int cleanupExpiredSuggestions(@Param("cutoffDate") LocalDateTime cutoffDate,
            @Param("minSearchCount") Long minSearchCount);

    /**
     * 根据热度得分查找建议
     *
     * @param pageable 分页参数
     * @return 搜索建议列表
     */
    @Query("SELECT s FROM SearchSuggestion s WHERE s.enabled = true "
            + "ORDER BY (s.searchCount * 0.6 + s.clickCount * 0.4) * (s.weight / 100.0) DESC")
    List<SearchSuggestion> findByHotScore(Pageable pageable);

    /**
     * 获取点击率最高的建议
     *
     * @param minSearchCount 最小搜索次数（确保数据可靠性）
     * @param pageable 分页参数
     * @return 搜索建议列表
     */
    @Query("SELECT s FROM SearchSuggestion s WHERE s.enabled = true "
            + "AND s.searchCount >= :minSearchCount "
            + "ORDER BY (CAST(s.clickCount AS DOUBLE) / s.searchCount) DESC")
    List<SearchSuggestion> findByHighestClickRate(@Param("minSearchCount") Long minSearchCount,
            Pageable pageable);

    /**
     * 搜索建议（模糊匹配关键词或显示文本）
     *
     * @param query 查询字符串
     * @param pageable 分页参数
     * @return 搜索建议分页结果
     */
    @Query("SELECT s FROM SearchSuggestion s WHERE "
            + "(s.keyword LIKE %:query% OR s.displayText LIKE %:query% OR s.description LIKE %:query%) "
            + "ORDER BY s.enabled DESC, s.searchCount DESC")
    Page<SearchSuggestion> searchSuggestions(@Param("query") String query, Pageable pageable);

    /**
     * 检查关键词是否已存在
     *
     * @param keyword 关键词
     * @return 是否存在
     */
    boolean existsByKeywordIgnoreCase(String keyword);

    /**
     * 统计指定类型的建议数量
     *
     * @param suggestionType 建议类型
     * @return 数量
     */
    long countBySuggestionTypeAndEnabledTrue(SearchSuggestion.SuggestionType suggestionType);

    /**
     * 获取最近更新的建议
     *
     * @param pageable 分页参数
     * @return 搜索建议列表
     */
    List<SearchSuggestion> findByEnabledTrueOrderByUpdatedAtDesc(Pageable pageable);
}
