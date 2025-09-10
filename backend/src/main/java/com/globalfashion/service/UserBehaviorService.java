package com.globalfashion.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.globalfashion.entity.UserBehavior;

/**
 * 用户行为跟踪服务接口
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
public interface UserBehaviorService {

    // ===========================================
    // 行为记录
    // ===========================================

    /**
     * 记录用户行为
     * 
     * @param userId 用户ID
     * @param productId 商品ID（可选）
     * @param behaviorType 行为类型
     * @param behaviorValue 行为值（如搜索关键词）
     * @param contextData 上下文数据
     */
    void recordBehavior(Long userId, Long productId, UserBehavior.BehaviorType behaviorType, 
                       String behaviorValue, Map<String, Object> contextData);

    /**
     * 记录商品浏览行为
     */
    void recordProductView(Long userId, Long productId, String sourcePage, Integer durationSeconds);

    /**
     * 记录搜索行为
     */
    void recordSearch(Long userId, String keyword, String sourcePage);

    /**
     * 记录加入购物车行为
     */
    void recordAddToCart(Long userId, Long productId);

    /**
     * 记录收藏行为
     */
    void recordFavorite(Long userId, Long productId);

    /**
     * 记录购买行为
     */
    void recordPurchase(Long userId, Long productId);

    /**
     * 记录评价行为
     */
    void recordReview(Long userId, Long productId, Double rating);

    // ===========================================
    // 行为查询
    // ===========================================

    /**
     * 获取用户行为历史
     */
    List<UserBehavior> getUserBehaviorHistory(Long userId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取用户对特定商品的行为
     */
    List<UserBehavior> getUserProductBehaviors(Long userId, Long productId);

    /**
     * 获取用户最近的行为
     */
    List<UserBehavior> getUserRecentBehaviors(Long userId, int limit);

    // ===========================================
    // 行为分析
    // ===========================================

    /**
     * 分析用户兴趣偏好
     */
    Map<String, Object> analyzeUserPreferences(Long userId);

    /**
     * 获取用户活跃度统计
     */
    Map<String, Object> getUserActivityStats(Long userId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取商品热门度统计
     */
    Map<String, Object> getProductPopularityStats(Long productId);

    /**
     * 获取系统整体行为统计
     */
    Map<String, Object> getSystemBehaviorStats(LocalDateTime startTime, LocalDateTime endTime);

    // ===========================================
    // 推荐相关
    // ===========================================

    /**
     * 查找相似用户
     */
    List<Long> findSimilarUsers(Long userId, int limit);

    /**
     * 获取用户偏好分类
     */
    List<Long> getUserPreferredCategories(Long userId);

    /**
     * 获取用户偏好品牌
     */
    List<Long> getUserPreferredBrands(Long userId);

    /**
     * 获取用户购买历史
     */
    List<Long> getUserPurchaseHistory(Long userId);

    // ===========================================
    // 数据维护
    // ===========================================

    /**
     * 清理旧的行为数据
     */
    void cleanupOldBehaviors(int daysOld);

    /**
     * 获取行为数据统计摘要
     */
    Map<String, Object> getBehaviorDataSummary();
}