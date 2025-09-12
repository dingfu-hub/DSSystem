package com.globalfashion.entity;

import java.time.LocalDateTime;

import com.globalfashion.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 推荐记录实体
 * 记录AI推荐系统为用户生成的商品推荐
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Entity
@Table(name = "recommendations", indexes = {
    @Index(name = "idx_recommendation_user_id", columnList = "user_id"),
    @Index(name = "idx_recommendation_product_id", columnList = "product_id"),
    @Index(name = "idx_recommendation_algorithm", columnList = "algorithm"),
    @Index(name = "idx_recommendation_score", columnList = "score"),
    @Index(name = "idx_recommendation_created_at", columnList = "created_at"),
    @Index(name = "idx_recommendation_user_product", columnList = "user_id, product_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Recommendation extends BaseEntity {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * 推荐算法类型枚举
     */
    public enum RecommendationAlgorithm {
        /**
         * 协同过滤算法
         */
        COLLABORATIVE_FILTERING("collaborative_filtering", "协同过滤"),
        
        /**
         * 内容基础推荐算法
         */
        CONTENT_BASED("content_based", "内容基础推荐"),
        
        /**
         * 热门推荐算法
         */
        POPULARITY_BASED("popularity_based", "热门推荐"),
        
        /**
         * 混合推荐算法
         */
        HYBRID("hybrid", "混合推荐"),
        
        /**
         * 实时推荐算法
         */
        REAL_TIME("real_time", "实时推荐");

        private final String code;
        private final String description;

        RecommendationAlgorithm(String code, String description) {
            this.code = code;
            this.description = description;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 推荐商品ID
     */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /**
     * 推荐算法类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "algorithm", nullable = false, length = 50)
    private RecommendationAlgorithm algorithm;

    /**
     * 推荐得分 (0.0 - 1.0)
     */
    @Column(name = "score", nullable = false)
    private Double score;

    /**
     * 推荐原因说明
     */
    @Column(name = "reason", length = 500)
    private String reason;

    /**
     * 是否已被点击
     */
    @Builder.Default
    @Column(name = "is_clicked", nullable = false)
    private Boolean isClicked = false;

    /**
     * 点击时间
     */
    @Column(name = "clicked_at")
    private LocalDateTime clickedAt;

    /**
     * 是否已转化（购买）
     */
    @Builder.Default
    @Column(name = "is_converted", nullable = false)
    private Boolean isConverted = false;

    /**
     * 转化时间
     */
    @Column(name = "converted_at")
    private LocalDateTime convertedAt;

    /**
     * 推荐位置 (首页、详情页等)
     */
    @Column(name = "position", length = 50)
    private String position;

    /**
     * 推荐批次ID (用于A/B测试)
     */
    @Column(name = "batch_id", length = 50)
    private String batchId;

    /**
     * 推荐上下文数据 (JSON格式)
     */
    @Column(name = "context_data", columnDefinition = "TEXT")
    private String contextData;

    /**
     * 推荐有效期
     */
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    /**
     * 是否已过期
     */
    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * 计算推荐有效天数
     */
    public long getDaysUntilExpiry() {
        if (expiresAt == null) {
            return Long.MAX_VALUE;
        }
        return java.time.Duration.between(LocalDateTime.now(), expiresAt).toDays();
    }
}