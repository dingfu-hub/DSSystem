package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.entity.Product;
import com.globalfashion.entity.Recommendation;
import com.globalfashion.entity.UserBehavior;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.repository.RecommendationRepository;
import com.globalfashion.repository.UserBehaviorRepository;
import com.globalfashion.repository.UserRepository;
import com.globalfashion.service.RecommendationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 推荐系统服务实现类
 * 实现真实的AI推荐算法，包括协同过滤、内容推荐、混合推荐等
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationServiceImpl implements RecommendationService {

    private final RecommendationRepository recommendationRepository;
    private final UserBehaviorRepository userBehaviorRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    
    // 推荐算法权重配置
    private static final double COLLABORATIVE_FILTERING_WEIGHT = 0.4;
    private static final double CONTENT_BASED_WEIGHT = 0.35;
    private static final double POPULARITY_BASED_WEIGHT = 0.25;
    
    // 推荐有效期（天）
    private static final int RECOMMENDATION_VALIDITY_DAYS = 7;

    // ===========================================
    // 核心推荐功能
    // ===========================================

    @Override
    public List<Recommendation> getRecommendationsForUser(Long userId, int limit) {
        log.info("获取用户{}的个性化推荐，限制数量: {}", userId, limit);
        
        // 验证用户是否存在
        if (!userRepository.existsById(userId)) {
            log.warn("用户{}不存在", userId);
            return Collections.emptyList();
        }

        Pageable pageable = PageRequest.of(0, limit);
        
        // 首先尝试获取有效的缓存推荐
        List<Recommendation> cachedRecommendations = recommendationRepository
                .findValidRecommendationsByUserId(userId, LocalDateTime.now(), pageable);
        
        if (!cachedRecommendations.isEmpty()) {
            log.info("用户{}命中缓存推荐，返回{}条记录", userId, cachedRecommendations.size());
            return cachedRecommendations;
        }
        
        // 缓存未命中，使用混合推荐算法生成新推荐
        List<Recommendation> newRecommendations = hybridRecommendation(userId, limit);
        
        log.info("为用户{}生成{}条新推荐", userId, newRecommendations.size());
        return newRecommendations;
    }

    @Override
    @Transactional
    public List<Recommendation> generateRecommendations(Long userId, Recommendation.RecommendationAlgorithm algorithm, int limit) {
        log.info("使用{}算法为用户{}生成{}条推荐", algorithm, userId, limit);
        
        List<Recommendation> recommendations = switch (algorithm) {
            case COLLABORATIVE_FILTERING -> collaborativeFilteringRecommendation(userId, limit);
            case CONTENT_BASED -> contentBasedRecommendation(userId, limit);
            case POPULARITY_BASED -> popularityBasedRecommendation(userId, limit);
            case HYBRID -> hybridRecommendation(userId, limit);
            case REAL_TIME -> getRealTimeRecommendations(userId, null, limit);
            default -> Collections.emptyList();
        };
        
        // 保存推荐记录
        if (!recommendations.isEmpty()) {
            recommendationRepository.saveAll(recommendations);
            log.info("保存了{}条推荐记录", recommendations.size());
        }
        
        return recommendations;
    }

    @Override
    public List<Product> getRelatedProducts(Long productId, int limit) {
        log.info("获取商品{}的相关推荐，限制数量: {}", productId, limit);
        
        Optional<Product> productOpt = productRepository.findById(productId);
        if (productOpt.isEmpty()) {
            log.warn("商品{}不存在", productId);
            return Collections.emptyList();
        }
        
        Product product = productOpt.get();
        Pageable pageable = PageRequest.of(0, limit);
        
        // 基于分类和价格范围查找相似商品
        BigDecimal priceRange = product.getPrice().multiply(BigDecimal.valueOf(0.3)); // 30%价格范围
        BigDecimal minPrice = product.getPrice().subtract(priceRange);
        BigDecimal maxPrice = product.getPrice().add(priceRange);
        
        return productRepository.findSimilarProducts(
                product.getCategoryId(), minPrice, maxPrice, productId, pageable);
    }

    @Override
    public List<Recommendation> getRealTimeRecommendations(Long userId, Long currentProductId, int limit) {
        log.info("获取用户{}的实时推荐，当前商品: {}", userId, currentProductId);
        
        // 获取用户最近1小时的行为
        LocalDateTime recentTime = LocalDateTime.now().minusHours(1);
        List<Object[]> recentBehaviors = userBehaviorRepository
                .getUserRecentBehaviorPattern(userId, recentTime);
        
        List<Recommendation> recommendations = new ArrayList<>();
        
        // 如果用户有当前浏览商品，优先推荐相关商品
        if (currentProductId != null) {
            List<Product> relatedProducts = getRelatedProducts(currentProductId, limit / 2);
            for (Product product : relatedProducts) {
                recommendations.add(createRecommendation(userId, product, 
                        Recommendation.RecommendationAlgorithm.REAL_TIME, 
                        0.85 + Math.random() * 0.1, // 0.85-0.95分数
                        "基于当前浏览商品的实时推荐"));
            }
        }
        
        // 补充协同过滤推荐
        if (recommendations.size() < limit) {
            List<Recommendation> collaborativeRecs = collaborativeFilteringRecommendation(
                    userId, limit - recommendations.size());
            recommendations.addAll(collaborativeRecs);
        }
        
        return recommendations.stream().limit(limit).collect(Collectors.toList());
    }

    // ===========================================
    // 推荐算法实现
    // ===========================================

    @Override
    public List<Recommendation> collaborativeFilteringRecommendation(Long userId, int limit) {
        log.info("执行协同过滤算法，用户: {}, 限制: {}", userId, limit);
        
        Pageable pageable = PageRequest.of(0, 50); // 获取最多50个相似用户
        List<Long> similarUsers = userBehaviorRepository.findSimilarUsers(userId, pageable);
        
        if (similarUsers.isEmpty()) {
            log.info("用户{}没有找到相似用户，降级到热门推荐", userId);
            return popularityBasedRecommendation(userId, limit);
        }
        
        log.info("用户{}找到{}个相似用户", userId, similarUsers.size());
        
        // 获取用户购买历史，避免重复推荐
        List<Long> userPurchasedProducts = productRepository.findUserPurchasedProductIds(userId);
        
        // 统计相似用户喜欢的商品
        Map<Long, Double> productScores = new HashMap<>();
        for (Long similarUserId : similarUsers) {
            List<Long> similarUserPreferences = userBehaviorRepository.getUserPreferredBrands(similarUserId);
            for (Long productId : similarUserPreferences) {
                if (!userPurchasedProducts.contains(productId)) {
                    productScores.merge(productId, 1.0, Double::sum);
                }
            }
        }
        
        // 获取评分最高的商品
        List<Long> recommendedProductIds = productScores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        List<Product> products = productRepository.findByIdInAndActiveTrue(recommendedProductIds);
        
        List<Recommendation> recommendations = new ArrayList<>();
        for (Product product : products) {
            Double scoreValue = productScores.get(product.getId());
            double score = calculateCollaborativeFilteringScore(userId, product, scoreValue != null ? scoreValue : 1.0);
            recommendations.add(createRecommendation(userId, product, 
                    Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, 
                    score, "基于相似用户行为推荐"));
        }
        
        log.info("协同过滤为用户{}生成{}条推荐", userId, recommendations.size());
        return recommendations;
    }

    @Override
    public List<Recommendation> contentBasedRecommendation(Long userId, int limit) {
        log.info("执行基于内容的推荐算法，用户: {}, 限制: {}", userId, limit);
        
        // 获取用户偏好的分类和品牌
        List<Long> preferredCategories = userBehaviorRepository.getUserPreferredCategories(userId);
        List<Long> preferredBrands = userBehaviorRepository.getUserPreferredBrands(userId);
        
        if (preferredCategories.isEmpty() && preferredBrands.isEmpty()) {
            log.info("用户{}没有偏好数据，降级到热门推荐", userId);
            return popularityBasedRecommendation(userId, limit);
        }
        
        List<Recommendation> recommendations = new ArrayList<>();
        Pageable pageable = PageRequest.of(0, limit * 2); // 获取更多候选商品
        
        // 基于偏好分类推荐
        if (!preferredCategories.isEmpty()) {
            List<Product> categoryProducts = productRepository
                    .findByCategoryIdInAndIdNotInUserHistory(preferredCategories, userId, pageable);
            
            for (Product product : categoryProducts) {
                if (recommendations.size() >= limit) break;
                
                double score = calculateContentBasedScore(userId, product);
                recommendations.add(createRecommendation(userId, product, 
                        Recommendation.RecommendationAlgorithm.CONTENT_BASED, 
                        score, "基于用户分类偏好推荐"));
            }
        }
        
        // 基于偏好品牌推荐
        if (recommendations.size() < limit && !preferredBrands.isEmpty()) {
            List<Product> brandProducts = productRepository
                    .findByBrandIdInAndIdNotInUserHistory(preferredBrands, userId, pageable);
            
            for (Product product : brandProducts) {
                if (recommendations.size() >= limit) break;
                
                // 避免重复推荐
                boolean alreadyRecommended = recommendations.stream()
                        .anyMatch(r -> r.getProductId().equals(product.getId()));
                if (alreadyRecommended) continue;
                
                double score = calculateContentBasedScore(userId, product);
                recommendations.add(createRecommendation(userId, product, 
                        Recommendation.RecommendationAlgorithm.CONTENT_BASED, 
                        score, "基于用户品牌偏好推荐"));
            }
        }
        
        log.info("基于内容推荐为用户{}生成{}条推荐", userId, recommendations.size());
        return recommendations;
    }

    @Override
    public List<Recommendation> popularityBasedRecommendation(Long userId, int limit) {
        log.info("执行热门推荐算法，用户: {}, 限制: {}", userId, limit);
        
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> popularProducts = productRepository.findPopularProductsNotViewedByUser(userId, pageable);
        
        List<Recommendation> recommendations = new ArrayList<>();
        for (Product product : popularProducts) {
            double score = calculatePopularityScore(product);
            recommendations.add(createRecommendation(userId, product, 
                    Recommendation.RecommendationAlgorithm.POPULARITY_BASED, 
                    score, "基于商品热门度推荐"));
        }
        
        log.info("热门推荐为用户{}生成{}条推荐", userId, recommendations.size());
        return recommendations;
    }

    @Override
    public List<Recommendation> hybridRecommendation(Long userId, int limit) {
        log.info("执行混合推荐算法，用户: {}, 限制: {}", userId, limit);
        
        // 按权重分配各算法的推荐数量
        int collaborativeLimit = (int) (limit * COLLABORATIVE_FILTERING_WEIGHT);
        int contentLimit = (int) (limit * CONTENT_BASED_WEIGHT);
        int popularityLimit = limit - collaborativeLimit - contentLimit;
        
        List<Recommendation> allRecommendations = new ArrayList<>();
        
        // 获取各算法的推荐结果
        try {
            allRecommendations.addAll(collaborativeFilteringRecommendation(userId, collaborativeLimit));
        } catch (Exception e) {
            log.warn("协同过滤推荐失败: {}", e.getMessage());
        }
        
        try {
            allRecommendations.addAll(contentBasedRecommendation(userId, contentLimit));
        } catch (Exception e) {
            log.warn("内容推荐失败: {}", e.getMessage());
        }
        
        try {
            allRecommendations.addAll(popularityBasedRecommendation(userId, popularityLimit));
        } catch (Exception e) {
            log.warn("热门推荐失败: {}", e.getMessage());
        }
        
        // 去重并按评分排序
        Map<Long, Recommendation> uniqueRecommendations = new LinkedHashMap<>();
        for (Recommendation rec : allRecommendations) {
            Recommendation existing = uniqueRecommendations.get(rec.getProductId());
            if (existing == null || rec.getScore() > existing.getScore()) {
                rec.setAlgorithm(Recommendation.RecommendationAlgorithm.HYBRID);
                rec.setReason("混合推荐算法");
                uniqueRecommendations.put(rec.getProductId(), rec);
            }
        }
        
        List<Recommendation> finalRecommendations = uniqueRecommendations.values().stream()
                .sorted((r1, r2) -> Double.compare(r2.getScore(), r1.getScore()))
                .limit(limit)
                .collect(Collectors.toList());
        
        log.info("混合推荐为用户{}生成{}条推荐", userId, finalRecommendations.size());
        return finalRecommendations;
    }

    // ===========================================
    // 推荐评分计算方法
    // ===========================================

    @Override
    public double calculateRecommendationScore(Product product, Recommendation.RecommendationAlgorithm algorithm) {
        return switch (algorithm) {
            case COLLABORATIVE_FILTERING -> calculateCollaborativeFilteringScore(null, product, 1.0);
            case CONTENT_BASED -> calculateContentBasedScore(null, product);
            case POPULARITY_BASED -> calculatePopularityScore(product);
            case HYBRID -> (calculateCollaborativeFilteringScore(null, product, 1.0) * COLLABORATIVE_FILTERING_WEIGHT +
                           calculateContentBasedScore(null, product) * CONTENT_BASED_WEIGHT +
                           calculatePopularityScore(product) * POPULARITY_BASED_WEIGHT);
            case REAL_TIME -> Math.min(0.95, calculatePopularityScore(product) + 0.1);
        };
    }

    /**
     * 计算协同过滤评分
     */
    private double calculateCollaborativeFilteringScore(Long userId, Product product, double similarityWeight) {
        double baseScore = 0.5;
        
        // 基于相似用户权重
        double similarityScore = Math.min(1.0, similarityWeight / 10.0);
        
        // 商品质量因子
        double qualityFactor = calculateProductQuality(product);
        
        // 组合评分
        double finalScore = baseScore + (similarityScore * 0.3) + (qualityFactor * 0.2);
        
        return Math.min(1.0, Math.max(0.0, finalScore));
    }

    /**
     * 计算基于内容的评分
     */
    private double calculateContentBasedScore(Long userId, Product product) {
        double baseScore = 0.6;
        
        // 商品质量因子
        double qualityFactor = calculateProductQuality(product);
        
        // 价格因子（中等价位商品得分更高）
        double priceFactor = calculatePriceFactor(product);
        
        // 库存因子
        double stockFactor = product.getStockQuantity() > 0 ? 0.1 : -0.2;
        
        double finalScore = baseScore + (qualityFactor * 0.25) + (priceFactor * 0.1) + stockFactor;
        
        return Math.min(1.0, Math.max(0.0, finalScore));
    }

    /**
     * 计算热门度评分
     */
    private double calculatePopularityScore(Product product) {
        double baseScore = 0.4;
        
        // 销量因子
        double salesFactor = Math.min(0.25, product.getSalesCount() / 1000.0);
        
        // 评分因子
        double ratingFactor = product.getAverageRating().doubleValue() / 5.0 * 0.2;
        
        // 浏览量因子
        double viewFactor = Math.min(0.15, product.getViewCount() / 10000.0);
        
        double finalScore = baseScore + salesFactor + ratingFactor + viewFactor;
        
        return Math.min(1.0, Math.max(0.0, finalScore));
    }

    /**
     * 计算商品质量因子
     */
    private double calculateProductQuality(Product product) {
        double quality = 0.0;
        
        // 评分质量
        if (product.getAverageRating().compareTo(BigDecimal.ZERO) > 0) {
            quality += (product.getAverageRating().doubleValue() / 5.0) * 0.4;
        }
        
        // 评价数量
        if (product.getReviewCount() > 0) {
            quality += Math.min(0.3, product.getReviewCount() / 100.0);
        }
        
        // 销量
        if (product.getSalesCount() > 0) {
            quality += Math.min(0.3, product.getSalesCount() / 500.0);
        }
        
        return quality;
    }

    /**
     * 计算价格因子
     */
    private double calculatePriceFactor(Product product) {
        BigDecimal price = product.getPrice();
        
        // 中等价位商品 (50-500) 得分较高
        if (price.compareTo(BigDecimal.valueOf(50)) >= 0 && 
            price.compareTo(BigDecimal.valueOf(500)) <= 0) {
            return 0.1;
        } else if (price.compareTo(BigDecimal.valueOf(1000)) > 0) {
            return -0.05; // 高价商品稍微降分
        }
        
        return 0.0;
    }

    // ===========================================
    // 推荐反馈和学习
    // ===========================================

    @Override
    @Transactional
    public void markAsClicked(Long userId, Long productId) {
        log.info("标记推荐为已点击，用户: {}, 商品: {}", userId, productId);
        
        int updated = recommendationRepository.markAsClicked(userId, productId, LocalDateTime.now());
        
        if (updated > 0) {
            log.info("成功标记{}条推荐记录为已点击", updated);
            
            // 记录用户行为
            recordUserBehavior(userId, productId, UserBehavior.BehaviorType.CLICK_RECOMMENDATION);
        }
    }

    @Override
    @Transactional
    public void markAsConverted(Long userId, Long productId) {
        log.info("标记推荐为已转化，用户: {}, 商品: {}", userId, productId);
        
        int updated = recommendationRepository.markAsConverted(userId, productId, LocalDateTime.now());
        
        if (updated > 0) {
            log.info("成功标记{}条推荐记录为已转化", updated);
            
            // 记录用户行为
            recordUserBehavior(userId, productId, UserBehavior.BehaviorType.PURCHASE);
        }
    }

    @Override
    public void recordRecommendationFeedback(Long userId, Long productId, String feedback) {
        log.info("记录推荐反馈，用户: {}, 商品: {}, 反馈: {}", userId, productId, feedback);
        
        // 根据反馈调整用户偏好（这里可以扩展为更复杂的学习算法）
        Optional<Recommendation> recommendationOpt = recommendationRepository
                .findByUserIdAndProductId(userId, productId);
        
        if (recommendationOpt.isPresent()) {
            Recommendation recommendation = recommendationOpt.get();
            String contextData = recommendation.getContextData();
            
            // 更新上下文数据，记录用户反馈
            Map<String, Object> context = parseContextData(contextData);
            context.put("userFeedback", feedback);
            context.put("feedbackTime", LocalDateTime.now().toString());
            
            recommendation.setContextData(serializeContextData(context));
            recommendationRepository.save(recommendation);
        }
    }

    @Override
    public double calculateUserInterestScore(Long userId, Long productId) {
        // 获取用户对该商品的历史行为
        List<UserBehavior> behaviors = userBehaviorRepository.findByUserIdAndProductId(userId, productId);
        
        double score = 0.0;
        for (UserBehavior behavior : behaviors) {
            score += behavior.getBehaviorWeight();
        }
        
        // 标准化评分
        return Math.min(1.0, score / 20.0); // 假设20分为满分
    }

    @Override
    @Transactional
    public void updateRecommendationScore(Long recommendationId, double newScore) {
        Optional<Recommendation> recommendationOpt = recommendationRepository.findById(recommendationId);
        if (recommendationOpt.isPresent()) {
            Recommendation recommendation = recommendationOpt.get();
            recommendation.setScore(newScore);
            recommendationRepository.save(recommendation);
            log.info("更新推荐{}的评分为{}", recommendationId, newScore);
        }
    }

    // ===========================================
    // 推荐统计和分析
    // ===========================================

    @Override
    public double getRecommendationClickRate(Recommendation.RecommendationAlgorithm algorithm, 
                                           LocalDateTime startTime, LocalDateTime endTime) {
        long totalRecommendations = recommendationRepository
                .countByAlgorithmAndCreatedAtBetween(algorithm, startTime, endTime);
        
        if (totalRecommendations == 0) {
            return 0.0;
        }
        
        long clickedRecommendations = recommendationRepository
                .countByAlgorithmAndIsClickedAndCreatedAtBetween(algorithm, true, startTime, endTime);
        
        return (double) clickedRecommendations / totalRecommendations;
    }

    @Override
    public double getRecommendationConversionRate(Recommendation.RecommendationAlgorithm algorithm, 
                                                LocalDateTime startTime, LocalDateTime endTime) {
        long totalRecommendations = recommendationRepository
                .countByAlgorithmAndCreatedAtBetween(algorithm, startTime, endTime);
        
        if (totalRecommendations == 0) {
            return 0.0;
        }
        
        long convertedRecommendations = recommendationRepository
                .countByAlgorithmAndIsConvertedAndCreatedAtBetween(algorithm, true, startTime, endTime);
        
        return (double) convertedRecommendations / totalRecommendations;
    }

    @Override
    public Map<String, Object> getRecommendationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 总体统计
        long totalRecommendations = recommendationRepository.count();
        long totalClicks = recommendationRepository.countByIsClicked(true);
        long totalConversions = recommendationRepository.countByIsConverted(true);
        
        stats.put("totalRecommendations", totalRecommendations);
        stats.put("totalClicks", totalClicks);
        stats.put("totalConversions", totalConversions);
        stats.put("overallClickRate", totalRecommendations > 0 ? (double) totalClicks / totalRecommendations : 0.0);
        stats.put("overallConversionRate", totalRecommendations > 0 ? (double) totalConversions / totalRecommendations : 0.0);
        
        // 各算法的效果统计
        LocalDateTime last7Days = LocalDateTime.now().minusDays(7);
        LocalDateTime now = LocalDateTime.now();
        
        Map<String, Map<String, Double>> algorithmStats = new HashMap<>();
        for (Recommendation.RecommendationAlgorithm algorithm : Recommendation.RecommendationAlgorithm.values()) {
            Map<String, Double> algorithmStat = new HashMap<>();
            algorithmStat.put("clickRate", getRecommendationClickRate(algorithm, last7Days, now));
            algorithmStat.put("conversionRate", getRecommendationConversionRate(algorithm, last7Days, now));
            algorithmStats.put(algorithm.name(), algorithmStat);
        }
        
        stats.put("algorithmPerformance", algorithmStats);
        stats.put("statisticsTime", LocalDateTime.now());
        
        return stats;
    }

    @Override
    public Map<String, Object> getUserRecommendationPreferences(Long userId) {
        Map<String, Object> preferences = new HashMap<>();
        
        LocalDateTime last30Days = LocalDateTime.now().minusDays(30);
        LocalDateTime now = LocalDateTime.now();
        
        // 用户推荐统计
        Object[] userStats = recommendationRepository.getUserRecommendationStats(userId, last30Days, now);
        if (userStats != null && userStats.length >= 2) {
            long totalUserRecommendations = (Long) userStats[0];
            long totalUserClicks = (Long) userStats[1];
            preferences.put("totalRecommendations", totalUserRecommendations);
            preferences.put("totalClicks", totalUserClicks);
            preferences.put("clickRate", totalUserRecommendations > 0 ? 
                    (double) totalUserClicks / totalUserRecommendations : 0.0);
        }
        
        // 用户行为统计
        Object[] activityStats = userBehaviorRepository.getUserActivityStats(userId, last30Days, now);
        if (activityStats != null && activityStats.length >= 4) {
            preferences.put("totalBehaviors", activityStats[0]);
            preferences.put("uniqueProducts", activityStats[1]);
            preferences.put("uniqueCategories", activityStats[2]);
            preferences.put("purchases", activityStats[3]);
        }
        
        // 偏好分类和品牌
        preferences.put("preferredCategories", userBehaviorRepository.getUserPreferredCategories(userId));
        preferences.put("preferredBrands", userBehaviorRepository.getUserPreferredBrands(userId));
        
        return preferences;
    }

    // ===========================================
    // 推荐系统维护
    // ===========================================

    @Override
    @Transactional
    public void cleanupOldRecommendations(int daysOld) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysOld);
        List<Recommendation> oldRecommendations = recommendationRepository.findByCreatedAtBefore(cutoffDate);
        
        if (!oldRecommendations.isEmpty()) {
            recommendationRepository.deleteAll(oldRecommendations);
            log.info("清理了{}条过期推荐记录（{}天前）", oldRecommendations.size(), daysOld);
        }
        
        // 同时清理过期的推荐记录
        int deletedExpired = recommendationRepository.deleteExpiredRecommendations(LocalDateTime.now());
        if (deletedExpired > 0) {
            log.info("清理了{}条已过期的推荐记录", deletedExpired);
        }
    }

    @Override
    @Transactional
    public void recalculateRecommendationScores(Recommendation.RecommendationAlgorithm algorithm) {
        log.info("重新计算推荐评分，算法: {}", algorithm);
        
        LocalDateTime lastWeek = LocalDateTime.now().minusDays(7);
        Pageable pageable = PageRequest.of(0, 1000);
        
        List<Recommendation> recommendations;
        if (algorithm != null) {
            recommendations = recommendationRepository.findByAlgorithmOrderByScoreDesc(algorithm, pageable);
        } else {
            recommendations = recommendationRepository.findRecommendationsNeedingScoreUpdate(0.1, lastWeek, pageable);
        }
        
        for (Recommendation recommendation : recommendations) {
            Optional<Product> productOpt = productRepository.findById(recommendation.getProductId());
            if (productOpt.isPresent()) {
                double newScore = calculateRecommendationScore(productOpt.get(), recommendation.getAlgorithm());
                recommendation.setScore(newScore);
            }
        }
        
        if (!recommendations.isEmpty()) {
            recommendationRepository.saveAll(recommendations);
            log.info("重新计算了{}条推荐记录的评分", recommendations.size());
        }
    }

    @Override
    @Transactional
    public void refreshUserRecommendations(Long userId) {
        log.info("刷新用户{}的推荐列表", userId);
        
        // 删除用户的旧推荐
        LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
        List<Recommendation> oldRecommendations = recommendationRepository
                .findByUserIdOrderByScoreDescCreatedAtDesc(userId, PageRequest.of(0, 1000));
        
        oldRecommendations = oldRecommendations.stream()
                .filter(r -> r.getCreatedAt().isBefore(yesterday))
                .collect(Collectors.toList());
        
        if (!oldRecommendations.isEmpty()) {
            recommendationRepository.deleteAll(oldRecommendations);
        }
        
        // 生成新的推荐
        generateRecommendations(userId, Recommendation.RecommendationAlgorithm.HYBRID, 20);
    }

    @Override
    @Transactional
    public void batchGenerateRecommendations(List<Long> userIds, Recommendation.RecommendationAlgorithm algorithm) {
        List<Long> targetUsers = userIds;
        
        if (targetUsers == null || targetUsers.isEmpty()) {
            // 获取活跃用户列表
            targetUsers = userRepository.findAll().stream()
                    .map(user -> user.getId())
                    .limit(1000) // 限制处理用户数量
                    .collect(Collectors.toList());
        }
        
        log.info("批量生成推荐，用户数: {}, 算法: {}", targetUsers.size(), algorithm);
        
        for (Long userId : targetUsers) {
            try {
                generateRecommendations(userId, algorithm, 10);
            } catch (Exception e) {
                log.error("为用户{}生成推荐失败: {}", userId, e.getMessage());
            }
        }
    }

    // ===========================================
    // A/B测试和实验
    // ===========================================

    @Override
    @Transactional
    public List<Recommendation> generateRecommendationsForExperiment(
            Long userId, String experimentId, Recommendation.RecommendationAlgorithm algorithm, int limit) {
        List<Recommendation> recommendations = generateRecommendations(userId, algorithm, limit);
        
        // 设置实验批次ID
        for (Recommendation recommendation : recommendations) {
            recommendation.setBatchId(experimentId);
        }
        
        recommendationRepository.saveAll(recommendations);
        
        log.info("为实验{}生成用户{}的{}条推荐", experimentId, userId, recommendations.size());
        return recommendations;
    }

    @Override
    public Map<String, Object> getExperimentPerformance(String experimentId, 
                                                       LocalDateTime startTime, LocalDateTime endTime) {
        List<Recommendation> experimentRecommendations = recommendationRepository
                .findByBatchIdOrderByScoreDesc(experimentId);
        
        Map<String, Object> performance = new HashMap<>();
        
        if (experimentRecommendations.isEmpty()) {
            performance.put("error", "实验数据不存在");
            return performance;
        }
        
        // 过滤时间范围
        experimentRecommendations = experimentRecommendations.stream()
                .filter(r -> r.getCreatedAt().isAfter(startTime) && r.getCreatedAt().isBefore(endTime))
                .collect(Collectors.toList());
        
        long totalRecommendations = experimentRecommendations.size();
        long clickedCount = experimentRecommendations.stream()
                .mapToLong(r -> r.getIsClicked() ? 1L : 0L)
                .sum();
        long convertedCount = experimentRecommendations.stream()
                .mapToLong(r -> r.getIsConverted() ? 1L : 0L)
                .sum();
        
        performance.put("experimentId", experimentId);
        performance.put("totalRecommendations", totalRecommendations);
        performance.put("clickedCount", clickedCount);
        performance.put("convertedCount", convertedCount);
        performance.put("clickRate", totalRecommendations > 0 ? (double) clickedCount / totalRecommendations : 0.0);
        performance.put("conversionRate", totalRecommendations > 0 ? (double) convertedCount / totalRecommendations : 0.0);
        performance.put("timeRange", Map.of("start", startTime, "end", endTime));
        
        return performance;
    }

    // ===========================================
    // 辅助方法
    // ===========================================

    /**
     * 创建推荐记录
     */
    private Recommendation createRecommendation(Long userId, Product product, 
                                              Recommendation.RecommendationAlgorithm algorithm, 
                                              double score, String reason) {
        return Recommendation.builder()
                .userId(userId)
                .productId(product.getId())
                .algorithm(algorithm)
                .score(score)
                .reason(reason)
                .isClicked(false)
                .isConverted(false)
                .expiresAt(LocalDateTime.now().plusDays(RECOMMENDATION_VALIDITY_DAYS))
                .build();
    }

    /**
     * 记录用户行为
     */
    private void recordUserBehavior(Long userId, Long productId, UserBehavior.BehaviorType behaviorType) {
        try {
            Optional<Product> productOpt = productRepository.findById(productId);
            if (productOpt.isPresent()) {
                Product product = productOpt.get();
                
                UserBehavior behavior = UserBehavior.builder()
                        .userId(userId)
                        .productId(productId)
                        .categoryId(product.getCategoryId())
                        .brandId(product.getBrandId())
                        .behaviorType(behaviorType)
                        .build();
                
                userBehaviorRepository.save(behavior);
            }
        } catch (Exception e) {
            log.error("记录用户行为失败: {}", e.getMessage());
        }
    }

    /**
     * 解析上下文数据
     */
    private Map<String, Object> parseContextData(String contextData) {
        // 简单实现，实际项目中可使用JSON库
        return new HashMap<>();
    }

    /**
     * 序列化上下文数据
     */
    private String serializeContextData(Map<String, Object> context) {
        // 简单实现，实际项目中可使用JSON库
        return "{}";
    }
}