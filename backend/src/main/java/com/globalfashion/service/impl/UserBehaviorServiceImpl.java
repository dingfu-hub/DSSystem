package com.globalfashion.service.impl;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.entity.Product;
import com.globalfashion.entity.UserBehavior;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.repository.UserBehaviorRepository;
import com.globalfashion.service.UserBehaviorService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 用户行为跟踪服务实现类
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserBehaviorServiceImpl implements UserBehaviorService {

    private final UserBehaviorRepository userBehaviorRepository;
    private final ProductRepository productRepository;

    // ===========================================
    // 行为记录
    // ===========================================

    @Override
    @Transactional
    public void recordBehavior(Long userId, Long productId, UserBehavior.BehaviorType behaviorType, 
                              String behaviorValue, Map<String, Object> contextData) {
        log.info("记录用户行为: 用户{}, 商品{}, 类型{}", userId, productId, behaviorType);
        
        UserBehavior.UserBehaviorBuilder behaviorBuilder = UserBehavior.builder()
                .userId(userId)
                .productId(productId)
                .behaviorType(behaviorType)
                .behaviorValue(behaviorValue);
        
        // 如果有商品信息，自动填充分类和品牌
        if (productId != null) {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                behaviorBuilder.categoryId(product.getCategoryId())
                              .brandId(product.getBrandId());
            }
        }
        
        // 添加上下文信息
        if (contextData != null) {
            behaviorBuilder.sourcePage((String) contextData.get("sourcePage"))
                          .userAgent((String) contextData.get("userAgent"))
                          .ipAddress((String) contextData.get("ipAddress"))
                          .deviceType((String) contextData.get("deviceType"))
                          .sessionId((String) contextData.get("sessionId"));
            
            if (contextData.get("durationSeconds") != null) {
                behaviorBuilder.durationSeconds((Integer) contextData.get("durationSeconds"));
            }
        }
        
        UserBehavior behavior = behaviorBuilder.build();
        userBehaviorRepository.save(behavior);
        
        log.info("成功记录用户行为: ID{}", behavior.getId());
    }

    @Override
    public void recordProductView(Long userId, Long productId, String sourcePage, Integer durationSeconds) {
        Map<String, Object> contextData = new HashMap<>();
        contextData.put("sourcePage", sourcePage);
        contextData.put("durationSeconds", durationSeconds);
        
        recordBehavior(userId, productId, UserBehavior.BehaviorType.VIEW, null, contextData);
        
        // 更新商品浏览量
        updateProductViewCount(productId);
    }

    @Override
    public void recordSearch(Long userId, String keyword, String sourcePage) {
        Map<String, Object> contextData = new HashMap<>();
        contextData.put("sourcePage", sourcePage);
        
        recordBehavior(userId, null, UserBehavior.BehaviorType.SEARCH, keyword, contextData);
    }

    @Override
    public void recordAddToCart(Long userId, Long productId) {
        recordBehavior(userId, productId, UserBehavior.BehaviorType.ADD_TO_CART, null, null);
    }

    @Override
    public void recordFavorite(Long userId, Long productId) {
        recordBehavior(userId, productId, UserBehavior.BehaviorType.FAVORITE, null, null);
    }

    @Override
    public void recordPurchase(Long userId, Long productId) {
        recordBehavior(userId, productId, UserBehavior.BehaviorType.PURCHASE, null, null);
        
        // 更新商品销量
        updateProductSalesCount(productId);
    }

    @Override
    public void recordReview(Long userId, Long productId, Double rating) {
        recordBehavior(userId, productId, UserBehavior.BehaviorType.REVIEW, 
                      rating != null ? rating.toString() : null, null);
        
        // 更新商品评价数量
        updateProductReviewCount(productId);
    }

    // ===========================================
    // 行为查询
    // ===========================================

    @Override
    public List<UserBehavior> getUserBehaviorHistory(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        return userBehaviorRepository.findByUserIdAndCreatedAtBetween(userId, startTime, endTime);
    }

    @Override
    public List<UserBehavior> getUserProductBehaviors(Long userId, Long productId) {
        return userBehaviorRepository.findByUserIdAndProductId(userId, productId);
    }

    @Override
    public List<UserBehavior> getUserRecentBehaviors(Long userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return userBehaviorRepository.getUserRecentlyViewedProducts(userId, pageable)
                .stream()
                .map(productId -> {
                    List<UserBehavior> behaviors = userBehaviorRepository.findByUserIdAndProductId(userId, productId);
                    return behaviors.isEmpty() ? null : behaviors.get(0);
                })
                .filter(behavior -> behavior != null)
                .toList();
    }

    // ===========================================
    // 行为分析
    // ===========================================

    @Override
    public Map<String, Object> analyzeUserPreferences(Long userId) {
        Map<String, Object> preferences = new HashMap<>();
        
        LocalDateTime last30Days = LocalDateTime.now().minusDays(30);
        LocalDateTime now = LocalDateTime.now();
        
        // 获取用户活跃度统计
        Object[] activityStats = userBehaviorRepository.getUserActivityStats(userId, last30Days, now);
        if (activityStats != null && activityStats.length >= 4) {
            preferences.put("totalBehaviors", activityStats[0]);
            preferences.put("uniqueProducts", activityStats[1]);
            preferences.put("uniqueCategories", activityStats[2]);
            preferences.put("purchases", activityStats[3]);
        }
        
        // 偏好分类和品牌
        List<Long> preferredCategories = userBehaviorRepository.getUserPreferredCategories(userId);
        List<Long> preferredBrands = userBehaviorRepository.getUserPreferredBrands(userId);
        
        preferences.put("preferredCategories", preferredCategories);
        preferences.put("preferredBrands", preferredBrands);
        preferences.put("analysisTime", LocalDateTime.now());
        
        return preferences;
    }

    @Override
    public Map<String, Object> getUserActivityStats(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> stats = new HashMap<>();
        
        Object[] activityData = userBehaviorRepository.getUserActivityStats(userId, startTime, endTime);
        if (activityData != null && activityData.length >= 4) {
            stats.put("totalBehaviors", activityData[0]);
            stats.put("uniqueProducts", activityData[1]);
            stats.put("uniqueCategories", activityData[2]);
            stats.put("purchases", activityData[3]);
        }
        
        // 行为分布统计
        List<Object[]> behaviorDistribution = userBehaviorRepository.getBehaviorDistribution(startTime, endTime);
        Map<String, Long> distribution = new HashMap<>();
        for (Object[] row : behaviorDistribution) {
            distribution.put(row[0].toString(), (Long) row[1]);
        }
        stats.put("behaviorDistribution", distribution);
        
        stats.put("timeRange", Map.of("start", startTime, "end", endTime));
        return stats;
    }

    @Override
    public Map<String, Object> getProductPopularityStats(Long productId) {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime last30Days = LocalDateTime.now().minusDays(30);
        Pageable pageable = PageRequest.of(0, 1000);
        
        List<Object[]> popularityData = userBehaviorRepository.getProductPopularityStats(last30Days, 1L, pageable);
        
        // 查找指定商品的热门度数据
        for (Object[] row : popularityData) {
            if (productId.equals(row[0])) {
                stats.put("productId", row[0]);
                stats.put("totalBehaviors", row[1]);
                stats.put("uniqueUsers", row[2]);
                stats.put("popularityScore", row[3]);
                break;
            }
        }
        
        if (stats.isEmpty()) {
            stats.put("productId", productId);
            stats.put("totalBehaviors", 0L);
            stats.put("uniqueUsers", 0L);
            stats.put("popularityScore", 0.0);
        }
        
        return stats;
    }

    @Override
    public Map<String, Object> getSystemBehaviorStats(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> stats = new HashMap<>();
        
        // 行为分布统计
        List<Object[]> behaviorDistribution = userBehaviorRepository.getBehaviorDistribution(startTime, endTime);
        Map<String, Long> distribution = new HashMap<>();
        long totalBehaviors = 0L;
        
        for (Object[] row : behaviorDistribution) {
            String behaviorType = row[0].toString();
            Long count = (Long) row[1];
            distribution.put(behaviorType, count);
            totalBehaviors += count;
        }
        
        stats.put("totalBehaviors", totalBehaviors);
        stats.put("behaviorDistribution", distribution);
        
        // 商品热门度统计（前10）
        Pageable top10 = PageRequest.of(0, 10);
        List<Object[]> topProducts = userBehaviorRepository.getProductPopularityStats(startTime, 1L, top10);
        stats.put("topProducts", topProducts);
        
        stats.put("timeRange", Map.of("start", startTime, "end", endTime));
        return stats;
    }

    // ===========================================
    // 推荐相关
    // ===========================================

    @Override
    public List<Long> findSimilarUsers(Long userId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        return userBehaviorRepository.findSimilarUsers(userId, pageable);
    }

    @Override
    public List<Long> getUserPreferredCategories(Long userId) {
        return userBehaviorRepository.getUserPreferredCategories(userId);
    }

    @Override
    public List<Long> getUserPreferredBrands(Long userId) {
        return userBehaviorRepository.getUserPreferredBrands(userId);
    }

    @Override
    public List<Long> getUserPurchaseHistory(Long userId) {
        return userBehaviorRepository.getUserPurchaseHistory(userId);
    }

    // ===========================================
    // 数据维护
    // ===========================================

    @Override
    @Transactional
    public void cleanupOldBehaviors(int daysOld) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        List<UserBehavior> oldBehaviors = userBehaviorRepository.findByUserIdAndCreatedAtBetween(
                null, LocalDateTime.MIN, cutoffDate);
        
        if (!oldBehaviors.isEmpty()) {
            userBehaviorRepository.deleteAll(oldBehaviors);
            log.info("清理了{}条过期用户行为记录（{}天前）", oldBehaviors.size(), daysOld);
        }
    }

    @Override
    public Map<String, Object> getBehaviorDataSummary() {
        Map<String, Object> summary = new HashMap<>();
        
        // 总体统计
        long totalBehaviors = userBehaviorRepository.count();
        summary.put("totalBehaviors", totalBehaviors);
        
        // 最近7天的统计
        LocalDateTime last7Days = LocalDateTime.now().minusDays(7);
        LocalDateTime now = LocalDateTime.now();
        
        List<Object[]> recentDistribution = userBehaviorRepository.getBehaviorDistribution(last7Days, now);
        Map<String, Long> distribution = new HashMap<>();
        for (Object[] row : recentDistribution) {
            distribution.put(row[0].toString(), (Long) row[1]);
        }
        
        summary.put("last7DaysDistribution", distribution);
        summary.put("summaryTime", LocalDateTime.now());
        
        return summary;
    }

    // ===========================================
    // 私有辅助方法
    // ===========================================

    /**
     * 更新商品浏览量
     */
    @Transactional
    private void updateProductViewCount(Long productId) {
        try {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                product.increaseViewCount();
                productRepository.save(product);
            }
        } catch (Exception e) {
            log.error("更新商品浏览量失败: {}", e.getMessage());
        }
    }

    /**
     * 更新商品销量
     */
    @Transactional
    private void updateProductSalesCount(Long productId) {
        try {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                product.increaseSalesCount(1);
                productRepository.save(product);
            }
        } catch (Exception e) {
            log.error("更新商品销量失败: {}", e.getMessage());
        }
    }

    /**
     * 更新商品评价数量
     */
    @Transactional
    private void updateProductReviewCount(Long productId) {
        try {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                product.increaseReviewCount();
                productRepository.save(product);
            }
        } catch (Exception e) {
            log.error("更新商品评价数量失败: {}", e.getMessage());
        }
    }
}