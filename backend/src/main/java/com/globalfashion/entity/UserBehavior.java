package com.globalfashion.entity;

import com.globalfashion.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 用户行为实体
 * 记录用户在系统中的各种行为，用于推荐算法分析
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Entity
@Table(name = "user_behaviors", indexes = {
    @Index(name = "idx_user_behavior_user_id", columnList = "user_id"),
    @Index(name = "idx_user_behavior_product_id", columnList = "product_id"),
    @Index(name = "idx_user_behavior_type", columnList = "behavior_type"),
    @Index(name = "idx_user_behavior_created_at", columnList = "created_at"),
    @Index(name = "idx_user_behavior_user_product", columnList = "user_id, product_id"),
    @Index(name = "idx_user_behavior_user_type", columnList = "user_id, behavior_type")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class UserBehavior extends BaseEntity {

    /**
     * 用户行为类型枚举
     */
    public enum BehaviorType {
        /**
         * 浏览商品
         */
        VIEW("view", "浏览商品", 1.0),
        
        /**
         * 搜索商品
         */
        SEARCH("search", "搜索商品", 1.5),
        
        /**
         * 加入购物车
         */
        ADD_TO_CART("add_to_cart", "加入购物车", 3.0),
        
        /**
         * 收藏商品
         */
        FAVORITE("favorite", "收藏商品", 2.5),
        
        /**
         * 分享商品
         */
        SHARE("share", "分享商品", 2.0),
        
        /**
         * 购买商品
         */
        PURCHASE("purchase", "购买商品", 5.0),
        
        /**
         * 评价商品
         */
        REVIEW("review", "评价商品", 4.0),
        
        /**
         * 点击推荐商品
         */
        CLICK_RECOMMENDATION("click_recommendation", "点击推荐商品", 2.0);

        private final String code;
        private final String description;
        private final Double weight; // 行为权重

        BehaviorType(String code, String description, Double weight) {
            this.code = code;
            this.description = description;
            this.weight = weight;
        }

        public String getCode() {
            return code;
        }

        public String getDescription() {
            return description;
        }

        public Double getWeight() {
            return weight;
        }
    }

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 商品ID
     */
    @Column(name = "product_id")
    private Long productId;

    /**
     * 分类ID
     */
    @Column(name = "category_id")
    private Long categoryId;

    /**
     * 品牌ID
     */
    @Column(name = "brand_id")
    private Long brandId;

    /**
     * 行为类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "behavior_type", nullable = false, length = 50)
    private BehaviorType behaviorType;

    /**
     * 行为值 (如搜索关键词、评分等)
     */
    @Column(name = "behavior_value", length = 1000)
    private String behaviorValue;

    /**
     * 行为持续时间（秒）
     */
    @Column(name = "duration_seconds")
    private Integer durationSeconds;

    /**
     * 来源页面
     */
    @Column(name = "source_page", length = 100)
    private String sourcePage;

    /**
     * 用户代理信息
     */
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    /**
     * IP地址
     */
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    /**
     * 地理位置信息
     */
    @Column(name = "location", length = 100)
    private String location;

    /**
     * 设备类型 (mobile, desktop, tablet)
     */
    @Column(name = "device_type", length = 20)
    private String deviceType;

    /**
     * 会话ID
     */
    @Column(name = "session_id", length = 100)
    private String sessionId;

    /**
     * 推荐ID (如果行为是点击推荐产生的)
     */
    @Column(name = "recommendation_id")
    private Long recommendationId;

    /**
     * 额外的上下文数据 (JSON格式)
     */
    @Column(name = "context_data", columnDefinition = "TEXT")
    private String contextData;

    /**
     * 获取行为权重
     */
    public Double getBehaviorWeight() {
        return behaviorType != null ? behaviorType.getWeight() : 1.0;
    }

    /**
     * 是否为高价值行为
     */
    public boolean isHighValueBehavior() {
        return behaviorType != null && behaviorType.getWeight() >= 3.0;
    }

    /**
     * 是否为购买相关行为
     */
    public boolean isPurchaseRelated() {
        return behaviorType == BehaviorType.PURCHASE || 
               behaviorType == BehaviorType.ADD_TO_CART;
    }
}