package com.globalfashion.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.request.SearchRequest;
import com.globalfashion.dto.response.SearchResponse;
import com.globalfashion.entity.SearchRecord;
import com.globalfashion.entity.SearchSuggestion;

/**
 * 搜索服务接口 提供商品搜索、建议和统计功能
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
public interface SearchService {

    /**
     * 综合搜索
     *
     * @param searchRequest 搜索请求
     * @param userAgent 用户代理信息
     * @param ipAddress IP地址
     * @return 搜索响应
     */
    SearchResponse search(SearchRequest searchRequest, String userAgent, String ipAddress);

    /**
     * 基础搜索（兼容旧接口）
     *
     * @param keyword 搜索关键词
     * @param filters 筛选条件
     * @param sortBy 排序方式
     * @param page 页码
     * @param size 每页大小
     * @param userId 用户ID
     * @param ipAddress IP地址
     * @return 搜索结果
     */
    Map<String, Object> search(String keyword, Map<String, Object> filters, String sortBy,
            Integer page, Integer size, Long userId, String ipAddress);

    /**
     * 数据库搜索（Elasticsearch回退方案）
     *
     * @param keyword 搜索关键词
     * @param filters 筛选条件
     * @param sortBy 排序方式
     * @param page 页码
     * @param size 每页大小
     * @param userId 用户ID
     * @param ipAddress IP地址
     * @return 搜索结果
     */
    Map<String, Object> performDatabaseSearch(String keyword, Map<String, Object> filters,
            String sortBy, Integer page, Integer size,
            Long userId, String ipAddress);

    /**
     * 获取搜索建议（自动完成）
     *
     * @param prefix 关键词前缀
     * @param limit 限制数量
     * @return 建议列表
     */
    List<SearchSuggestion> getSuggestions(String prefix, Integer limit);

    /**
     * 获取热门搜索
     *
     * @param limit 限制数量
     * @return 热门搜索列表
     */
    List<SearchSuggestion> getTrendingSearches(Integer limit);

    /**
     * 记录搜索行为
     *
     * @param searchRecord 搜索记录
     * @return 保存的记录
     */
    SearchRecord recordSearch(SearchRecord searchRecord);

    /**
     * 更新搜索统计
     *
     * @param searchRecord 搜索记录
     */
    void updateSearchStatistics(SearchRecord searchRecord);

    /**
     * 创建或更新搜索建议
     *
     * @param suggestion 搜索建议
     * @return 保存的建议
     */
    SearchSuggestion createSuggestion(SearchSuggestion suggestion);

    /**
     * 获取搜索历史
     *
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 搜索历史
     */
    Page<SearchRecord> getSearchHistory(Long userId, Pageable pageable);

    /**
     * 删除搜索历史
     *
     * @param userId 用户ID
     * @param recordId 记录ID
     * @return 是否成功
     */
    boolean deleteSearchHistory(Long userId, Long recordId);

    /**
     * 清空搜索历史
     *
     * @param userId 用户ID
     * @return 删除的记录数
     */
    int clearSearchHistory(Long userId);

    /**
     * 获取搜索统计信息
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 统计信息
     */
    Map<String, Object> getSearchStatistics(String startDate, String endDate);

    /**
     * 获取热门关键词统计
     *
     * @param days 天数
     * @param limit 限制数量
     * @return 热门关键词列表
     */
    List<Map<String, Object>> getHotKeywords(Integer days, Integer limit);

    /**
     * 获取无结果搜索统计
     *
     * @param days 天数
     * @param limit 限制数量
     * @return 无结果搜索列表
     */
    List<Map<String, Object>> getNoResultSearches(Integer days, Integer limit);

    /**
     * 批量更新搜索建议权重
     *
     * @param suggestionIds 建议ID列表
     * @param weight 新权重
     * @return 更新数量
     */
    int updateSuggestionWeights(List<Long> suggestionIds, Integer weight);

    /**
     * 批量启用/禁用搜索建议
     *
     * @param suggestionIds 建议ID列表
     * @param enabled 启用状态
     * @return 更新数量
     */
    int updateSuggestionStatus(List<Long> suggestionIds, Boolean enabled);

    /**
     * 清理过期搜索记录
     *
     * @param days 保留天数
     * @return 删除的记录数
     */
    int cleanupExpiredRecords(Integer days);

    /**
     * 清理低质量搜索建议
     *
     * @param minSearchCount 最小搜索次数
     * @param days 天数范围
     * @return 删除的记录数
     */
    int cleanupLowQualitySuggestions(Long minSearchCount, Integer days);

    /**
     * 生成搜索报告
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 搜索报告
     */
    Map<String, Object> generateSearchReport(String startDate, String endDate);

    /**
     * 导出搜索数据
     *
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param format 导出格式 (CSV, EXCEL)
     * @return 导出文件路径
     */
    String exportSearchData(String startDate, String endDate, String format);

    /**
     * 检查搜索建议是否重复
     *
     * @param keyword 关键词
     * @return 是否重复
     */
    boolean isDuplicateSuggestion(String keyword);

    /**
     * 获取用户搜索偏好
     *
     * @param userId 用户ID
     * @return 搜索偏好
     */
    Map<String, Object> getUserSearchPreferences(Long userId);

    /**
     * 智能搜索建议（基于用户行为）
     *
     * @param userId 用户ID
     * @param limit 限制数量
     * @return 智能建议列表
     */
    List<SearchSuggestion> getSmartSuggestions(Long userId, Integer limit);

    /**
     * 搜索拼写检查
     *
     * @param keyword 关键词
     * @return 拼写建议列表
     */
    List<String> getSpellingSuggestions(String keyword);

    /**
     * 相关搜索推荐
     *
     * @param keyword 关键词
     * @param limit 限制数量
     * @return 相关搜索列表
     */
    List<String> getRelatedSearches(String keyword, Integer limit);
}
