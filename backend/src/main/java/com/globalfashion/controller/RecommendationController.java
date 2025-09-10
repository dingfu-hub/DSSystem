package com.globalfashion.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.entity.Product;
import com.globalfashion.entity.Recommendation;
import com.globalfashion.service.RecommendationService;
import com.globalfashion.service.UserBehaviorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 推荐系统控制器
 * 提供AI推荐相关的API接口
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@Tag(name = "推荐系统", description = "AI推荐系统相关接口")
public class RecommendationController {

    private final RecommendationService recommendationService;
    private final UserBehaviorService userBehaviorService;

    // ===========================================
    // 用户推荐接口
    // ===========================================

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户个性化推荐", description = "为指定用户获取个性化商品推荐")
    public ResponseEntity<List<Recommendation>> getUserRecommendations(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "推荐数量限制") @RequestParam(defaultValue = "10") int limit) {
        
        log.info("获取用户{}的推荐，限制数量: {}", userId, limit);
        List<Recommendation> recommendations = recommendationService.getRecommendationsForUser(userId, limit);
        return ResponseEntity.ok(recommendations);
    }

    @GetMapping("/product/{productId}/related")
    @Operation(summary = "获取相关商品推荐", description = "获取与指定商品相关的推荐商品")
    public ResponseEntity<List<Product>> getRelatedProducts(
            @Parameter(description = "商品ID") @PathVariable Long productId,
            @Parameter(description = "推荐数量限制") @RequestParam(defaultValue = "8") int limit) {
        
        log.info("获取商品{}的相关推荐，限制数量: {}", productId, limit);
        List<Product> relatedProducts = recommendationService.getRelatedProducts(productId, limit);
        return ResponseEntity.ok(relatedProducts);
    }

    @PostMapping("/click")
    @Operation(summary = "标记推荐点击", description = "用户点击推荐商品时调用")
    public ResponseEntity<Map<String, Object>> markRecommendationClicked(
            @Parameter(description = "用户ID") @RequestParam Long userId,
            @Parameter(description = "商品ID") @RequestParam Long productId) {
        
        log.info("用户{}点击推荐商品{}", userId, productId);
        recommendationService.markAsClicked(userId, productId);
        
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "推荐点击已记录"
        ));
    }

    @PostMapping("/convert")
    @Operation(summary = "标记推荐转化", description = "用户购买推荐商品时调用")
    public ResponseEntity<Map<String, Object>> markRecommendationConverted(
            @Parameter(description = "用户ID") @RequestParam Long userId,
            @Parameter(description = "商品ID") @RequestParam Long productId) {
        
        log.info("用户{}购买推荐商品{}", userId, productId);
        recommendationService.markAsConverted(userId, productId);
        
        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "推荐转化已记录"
        ));
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取推荐统计", description = "获取推荐系统的整体统计信息")
    public ResponseEntity<Map<String, Object>> getRecommendationStatistics() {
        log.info("获取推荐统计信息");
        Map<String, Object> statistics = recommendationService.getRecommendationStatistics();
        return ResponseEntity.ok(statistics);
    }

    @PostMapping("/generate")
    @Operation(summary = "生成推荐", description = "使用指定算法为用户生成推荐")
    public ResponseEntity<List<Recommendation>> generateRecommendations(
            @Parameter(description = "用户ID") @RequestParam Long userId,
            @Parameter(description = "推荐算法") @RequestParam Recommendation.RecommendationAlgorithm algorithm,
            @Parameter(description = "推荐数量限制") @RequestParam(defaultValue = "10") int limit) {
        
        log.info("使用{}算法为用户{}生成推荐", algorithm, userId);
        List<Recommendation> recommendations = recommendationService
                .generateRecommendations(userId, algorithm, limit);
        return ResponseEntity.ok(recommendations);
    }
}