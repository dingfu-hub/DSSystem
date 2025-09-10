package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.SearchRecord;

/**
 * 搜索记录Repository接口 提供搜索记录的数据访问功能
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Repository
public interface SearchRecordRepository extends JpaRepository<SearchRecord, Long> {

    /**
     * 根据用户ID查找搜索记录
     *
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 搜索记录分页结果
     */
    Page<SearchRecord> findByUserId(Long userId, Pageable pageable);

    /**
     * 根据用户ID和关键词查找搜索记录
     *
     * @param userId 用户ID
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 搜索记录分页结果
     */
    Page<SearchRecord> findByUserIdAndKeywordContainingIgnoreCase(
            Long userId, String keyword, Pageable pageable);

    /**
     * 根据关键词查找搜索记录
     *
     * @param keyword 关键词
     * @param pageable 分页参数
     * @return 搜索记录分页结果
     */
    Page<SearchRecord> findByKeywordContainingIgnoreCase(String keyword, Pageable pageable);

    /**
     * 根据IP地址查找搜索记录
     *
     * @param ipAddress IP地址
     * @param pageable 分页参数
     * @return 搜索记录分页结果
     */
    Page<SearchRecord> findByIpAddress(String ipAddress, Pageable pageable);

    /**
     * 根据时间范围查找搜索记录
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 搜索记录分页结果
     */
    Page<SearchRecord> findByCreatedAtBetween(
            LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 查找有结果的搜索记录
     *
     * @param pageable 分页参数
     * @return 搜索记录分页结果
     */
    Page<SearchRecord> findByHasResultsTrue(Pageable pageable);

    /**
     * 查找用户点击了结果的搜索记录
     *
     * @param pageable 分页参数
     * @return 搜索记录分页结果
     */
    Page<SearchRecord> findByClickedResultTrue(Pageable pageable);

    /**
     * 统计指定时间范围内的搜索次数
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 搜索次数
     */
    @Query("SELECT COUNT(s) FROM SearchRecord s WHERE s.createdAt BETWEEN :startTime AND :endTime")
    Long countByCreatedAtBetween(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 统计指定时间范围内的用户数
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 用户数
     */
    @Query("SELECT COUNT(DISTINCT s.userId) FROM SearchRecord s "
            + "WHERE s.userId IS NOT NULL AND s.createdAt BETWEEN :startTime AND :endTime")
    Long countDistinctUsersByCreatedAtBetween(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 获取热门搜索关键词统计
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 关键词统计结果
     */
    @Query("SELECT s.keyword, COUNT(s) as searchCount FROM SearchRecord s "
            + "WHERE s.createdAt BETWEEN :startTime AND :endTime "
            + "GROUP BY s.keyword ORDER BY searchCount DESC")
    List<Object[]> findHotKeywords(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 获取无结果的搜索关键词统计
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 关键词统计结果
     */
    @Query("SELECT s.keyword, COUNT(s) as searchCount FROM SearchRecord s "
            + "WHERE s.hasResults = false AND s.createdAt BETWEEN :startTime AND :endTime "
            + "GROUP BY s.keyword ORDER BY searchCount DESC")
    List<Object[]> findNoResultKeywords(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 获取搜索平台统计
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 平台统计结果
     */
    @Query("SELECT s.platform, COUNT(s) as searchCount FROM SearchRecord s "
            + "WHERE s.createdAt BETWEEN :startTime AND :endTime "
            + "GROUP BY s.platform ORDER BY searchCount DESC")
    List<Object[]> findPlatformStatistics(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 计算搜索成功率
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 成功率统计结果 [总搜索次数, 成功次数, 点击次数]
     */
    @Query("SELECT COUNT(s), "
            + "SUM(CASE WHEN s.hasResults = true THEN 1 ELSE 0 END), "
            + "SUM(CASE WHEN s.clickedResult = true THEN 1 ELSE 0 END) "
            + "FROM SearchRecord s WHERE s.createdAt BETWEEN :startTime AND :endTime")
    Object[] calculateSearchSuccessRate(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 根据用户ID和时间范围查找搜索记录
     *
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param pageable 分页参数
     * @return 搜索记录分页结果
     */
    Page<SearchRecord> findByUserIdAndCreatedAtBetween(
            Long userId, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 删除指定时间之前的搜索记录（用于数据清理）
     *
     * @param cutoffTime 截止时间
     * @return 删除的记录数
     */
    @Query("DELETE FROM SearchRecord s WHERE s.createdAt < :cutoffTime")
    int deleteByCreatedAtBefore(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * 获取最近的搜索记录
     *
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 搜索记录列表
     */
    @Query("SELECT s FROM SearchRecord s WHERE s.userId = :userId "
            + "ORDER BY s.createdAt DESC")
    List<SearchRecord> findRecentSearches(@Param("userId") Long userId, Pageable pageable);

    /**
     * 检查用户最近是否搜索过相同关键词
     *
     * @param userId 用户ID
     * @param keyword 关键词
     * @param minutes 时间范围（分钟）
     * @return 是否存在相同搜索
     */
    @Query("SELECT COUNT(s) > 0 FROM SearchRecord s "
            + "WHERE s.userId = :userId AND s.keyword = :keyword "
            + "AND s.createdAt > :since")
    boolean existsByUserIdAndKeywordAndCreatedAtAfter(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            @Param("since") LocalDateTime since);

    /**
     * 获取用户搜索行为统计
     *
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计结果 [搜索次数, 有结果次数, 点击次数, 唯一关键词数]
     */
    @Query("SELECT COUNT(s), "
            + "SUM(CASE WHEN s.hasResults = true THEN 1 ELSE 0 END), "
            + "SUM(CASE WHEN s.clickedResult = true THEN 1 ELSE 0 END), "
            + "COUNT(DISTINCT s.keyword) "
            + "FROM SearchRecord s WHERE s.userId = :userId "
            + "AND s.createdAt BETWEEN :startTime AND :endTime")
    Object[] getUserSearchStatistics(@Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
}
