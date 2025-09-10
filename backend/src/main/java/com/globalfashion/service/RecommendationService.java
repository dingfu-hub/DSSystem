package com.globalfashion.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.globalfashion.entity.Product;
import com.globalfashion.entity.Recommendation;

/**
 * 推荐系统服务接口
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
public interface RecommendationService {

    // ===========================================
    // 核心推荐功能
    // ===========================================

    /**
     * 为用户生成个性化推荐
     * 
     * @param userId 用户ID
     * @param limit 推荐商品数量限制
     * @return 推荐商品列表
     */
    List<Recommendation> getRecommendationsForUser(Long userId, int limit);

    /**
     * 根据指定算法为用户生成推荐
     * 
     * @param userId 用户ID
     * @param algorithm 推荐算法类型
     * @param limit 推荐商品数量限制
     * @return 推荐记录列表
     */
    List<Recommendation> generateRecommendations(Long userId, Recommendation.RecommendationAlgorithm algorithm, int limit);

    /**
     * 获取商品的相关推荐
     * 
     * @param productId 商品ID
     * @param limit 推荐数量限制
     * @return 相关商品列表
     */
    List<Product> getRelatedProducts(Long productId, int limit);

    /**
     * 获取实时推荐（基于用户当前浏览行为）
     * 
     * @param userId 用户ID
     * @param currentProductId 当前浏览的商品ID
     * @param limit 推荐数量限制
     * @return 实时推荐列表
     */
    List<Recommendation> getRealTimeRecommendations(Long userId, Long currentProductId, int limit);

    // ===========================================
    // 推荐算法实现
    // ===========================================

    /**
     * 协同过滤算法推荐
     * 
     * @param userId 用户ID
     * @param limit 推荐数量限制
     * @return 推荐记录列表
     */
    List<Recommendation> collaborativeFilteringRecommendation(Long userId, int limit);

    /**
     * 基于内容的推荐算法
     * 
     * @param userId 用户ID
     * @param limit 推荐数量限制
     * @return 推荐记录列表
     */
    List<Recommendation> contentBasedRecommendation(Long userId, int limit);

    /**
     * 热门推荐算法
     * 
     * @param userId 用户ID
     * @param limit 推荐数量限制
     * @return 推荐记录列表
     */
    List<Recommendation> popularityBasedRecommendation(Long userId, int limit);

    /**
     * 混合推荐算法
     * 
     * @param userId 用户ID
     * @param limit 推荐数量限制
     * @return 推荐记录列表
     */
    List<Recommendation> hybridRecommendation(Long userId, int limit);

    // ===========================================
    // 推荐评分和排序
    // ===========================================

    /**
     * 计算推荐评分
     * 
     * @param product 商品对象
     * @param algorithm 推荐算法类型
     * @return 推荐评分 (0.0 - 1.0)
     */
    double calculateRecommendationScore(Product product, Recommendation.RecommendationAlgorithm algorithm);

    /**
     * 计算用户对商品的兴趣度评分
     * 
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 兴趣度评分 (0.0 - 1.0)
     */
    double calculateUserInterestScore(Long userId, Long productId);

    /**
     * 更新推荐记录的评分
     * 
     * @param recommendationId 推荐记录ID
     * @param newScore 新的评分
     */
    void updateRecommendationScore(Long recommendationId, double newScore);

    // ===========================================
    // 推荐反馈和学习
    // ===========================================

    /**
     * 标记推荐为已点击
     * 
     * @param userId 用户ID
     * @param productId 商品ID
     */
    void markAsClicked(Long userId, Long productId);

    /**
     * 标记推荐为已转化（购买）
     * 
     * @param userId 用户ID
     * @param productId 商品ID
     */
    void markAsConverted(Long userId, Long productId);

    /**
     * 记录推荐反馈（用户对推荐的评价）
     * 
     * @param userId 用户ID
     * @param productId 商品ID
     * @param feedback 反馈类型 (like, dislike, not_interested)
     */
    void recordRecommendationFeedback(Long userId, Long productId, String feedback);

    // ===========================================
    // 推荐统计和分析
    // ===========================================

    /**
     * 获取推荐点击率
     * 
     * @param algorithm 推荐算法类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 点击率
     */
    double getRecommendationClickRate(Recommendation.RecommendationAlgorithm algorithm, 
                                     LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取推荐转化率
     * 
     * @param algorithm 推荐算法类型
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 转化率
     */
    double getRecommendationConversionRate(Recommendation.RecommendationAlgorithm algorithm, 
                                          LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取推荐统计信息
     * 
     * @return 推荐统计数据
     */
    Map<String, Object> getRecommendationStatistics();

    /**
     * 获取用户推荐偏好分析
     * 
     * @param userId 用户ID
     * @return 用户偏好数据
     */
    Map<String, Object> getUserRecommendationPreferences(Long userId);

    // ===========================================
    // 推荐系统维护
    // ===========================================

    /**
     * 清理过期的推荐记录
     * 
     * @param daysOld 多少天前的记录
     */
    void cleanupOldRecommendations(int daysOld);

    /**
     * 重新计算推荐评分
     * 
     * @param algorithm 推荐算法类型（null表示所有算法）
     */
    void recalculateRecommendationScores(Recommendation.RecommendationAlgorithm algorithm);

    /**
     * 刷新用户的推荐列表
     * 
     * @param userId 用户ID
     */
    void refreshUserRecommendations(Long userId);

    /**
     * 批量生成推荐（用于定时任务）
     * 
     * @param userIds 用户ID列表（null表示所有用户）
     * @param algorithm 推荐算法类型
     */
    void batchGenerateRecommendations(List<Long> userIds, Recommendation.RecommendationAlgorithm algorithm);

    // ===========================================
    // A/B测试和实验
    // ===========================================

    /**
     * 为A/B测试生成推荐
     * 
     * @param userId 用户ID
     * @param experimentId 实验ID
     * @param algorithm 推荐算法类型
     * @param limit 推荐数量限制
     * @return 推荐记录列表
     */
    List<Recommendation> generateRecommendationsForExperiment(
            Long userId, String experimentId, Recommendation.RecommendationAlgorithm algorithm, int limit);

    /**
     * 获取A/B测试的效果对比
     * 
     * @param experimentId 实验ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 效果对比数据
     */
    Map<String, Object> getExperimentPerformance(String experimentId, LocalDateTime startTime, LocalDateTime endTime);
}