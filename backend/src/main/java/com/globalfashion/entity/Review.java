package com.globalfashion.entity;

import java.time.LocalDateTime;
import java.util.List;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 评价实体类
 * 支持商品评价、图片上传、商家回复等功能
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "reviews", indexes = {
    @Index(name = "idx_review_user", columnList = "user_id"),
    @Index(name = "idx_review_product", columnList = "product_id"),
    @Index(name = "idx_review_order", columnList = "order_id"),
    @Index(name = "idx_review_rating", columnList = "rating"),
    @Index(name = "idx_review_status", columnList = "review_status"),
    @Index(name = "idx_review_created", columnList = "created_at"),
    @Index(name = "idx_review_parent", columnList = "parent_id")
})
@Schema(description = "评价信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Review extends BaseEntity {
    
    @NotNull(message = "用户ID不能为空")
    @Column(name = "user_id", nullable = false)
    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    @Schema(description = "用户信息")
    private User user;
    
    @NotNull(message = "产品ID不能为空")
    @Column(name = "product_id", nullable = false)
    @Schema(description = "产品ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long productId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    @Schema(description = "产品信息")
    private Product product;
    
    @Column(name = "order_id")
    @Schema(description = "订单ID", example = "1")
    private Long orderId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @Schema(description = "订单信息")
    private Order order;
    
    @Column(name = "order_item_id")
    @Schema(description = "订单项ID", example = "1")
    private Long orderItemId;
    
    @NotNull(message = "评分不能为空")
    @DecimalMin(value = "1.0", message = "评分最低为1分")
    @DecimalMax(value = "5.0", message = "评分最高为5分")
    @Digits(integer = 1, fraction = 1, message = "评分格式不正确")
    @Column(name = "rating", nullable = false, precision = 2, scale = 1)
    @Schema(description = "评分", example = "4.5", requiredMode = Schema.RequiredMode.REQUIRED)
    private java.math.BigDecimal rating;
    
    @Size(max = 200, message = "评价标题长度不能超过200个字符")
    @Column(name = "title", length = 200)
    @Schema(description = "评价标题")
    private String title;
    
    @Size(max = 2000, message = "评价内容长度不能超过2000个字符")
    @Column(name = "content", length = 2000)
    @Schema(description = "评价内容")
    private String content;
    
    @Column(name = "images", columnDefinition = "TEXT")
    @Schema(description = "评价图片URLs，多个用逗号分隔")
    private String images;
    
    @Column(name = "videos", columnDefinition = "TEXT")
    @Schema(description = "评价视频URLs，多个用逗号分隔")
    private String videos;
    
    @NotNull(message = "评价状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "review_status", nullable = false, length = 20)
    @Schema(description = "评价状态")
    @Builder.Default
    private ReviewStatus reviewStatus = ReviewStatus.PENDING;
    
    // 详细评分
    @DecimalMin(value = "1.0", message = "产品质量评分最低为1分")
    @DecimalMax(value = "5.0", message = "产品质量评分最高为5分")
    @Digits(integer = 1, fraction = 1, message = "产品质量评分格式不正确")
    @Column(name = "quality_rating", precision = 2, scale = 1)
    @Schema(description = "产品质量评分", example = "4.5")
    private java.math.BigDecimal qualityRating;
    
    @DecimalMin(value = "1.0", message = "物流服务评分最低为1分")
    @DecimalMax(value = "5.0", message = "物流服务评分最高为5分")
    @Digits(integer = 1, fraction = 1, message = "物流服务评分格式不正确")
    @Column(name = "shipping_rating", precision = 2, scale = 1)
    @Schema(description = "物流服务评分", example = "4.0")
    private java.math.BigDecimal shippingRating;
    
    @DecimalMin(value = "1.0", message = "客服服务评分最低为1分")
    @DecimalMax(value = "5.0", message = "客服服务评分最高为5分")
    @Digits(integer = 1, fraction = 1, message = "客服服务评分格式不正确")
    @Column(name = "service_rating", precision = 2, scale = 1)
    @Schema(description = "客服服务评分", example = "4.5")
    private java.math.BigDecimal serviceRating;
    
    // 购买信息
    @Size(max = 200, message = "购买规格长度不能超过200个字符")
    @Column(name = "purchased_specs", length = 200)
    @Schema(description = "购买规格", example = "颜色:黑色,尺码:42")
    private String purchasedSpecs;
    
    @Column(name = "purchased_price", precision = 10, scale = 2)
    @Schema(description = "购买价格", example = "199.99")
    private java.math.BigDecimal purchasedPrice;
    
    // 有用性统计
    @Column(name = "helpful_count")
    @Schema(description = "有用数", example = "0")
    @Builder.Default
    private Integer helpfulCount = 0;
    
    @Column(name = "unhelpful_count")
    @Schema(description = "无用数", example = "0")
    @Builder.Default
    private Integer unhelpfulCount = 0;
    
    @Column(name = "reply_count")
    @Schema(description = "回复数", example = "0")
    @Builder.Default
    private Integer replyCount = 0;
    
    // 回复相关字段
    @Column(name = "parent_id")
    @Schema(description = "父评价ID（用于回复）")
    private Long parentId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", insertable = false, updatable = false)
    @Schema(description = "父评价信息")
    private Review parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Schema(description = "回复列表")
    private List<Review> replies;
    
    @Column(name = "is_merchant_reply", nullable = false)
    @Schema(description = "是否为商家回复", example = "false")
    @Builder.Default
    private Boolean isMerchantReply = false;
    
    @Column(name = "merchant_reply_time")
    @Schema(description = "商家回复时间")
    private LocalDateTime merchantReplyTime;
    
    // 审核相关
    @Column(name = "audit_time")
    @Schema(description = "审核时间")
    private LocalDateTime auditTime;
    
    @Column(name = "audit_user_id")
    @Schema(description = "审核人ID")
    private Long auditUserId;
    
    @Size(max = 500, message = "审核备注长度不能超过500个字符")
    @Column(name = "audit_notes", length = 500)
    @Schema(description = "审核备注")
    private String auditNotes;
    
    // 其他属性
    @Column(name = "is_anonymous", nullable = false)
    @Schema(description = "是否匿名评价", example = "false")
    @Builder.Default
    private Boolean isAnonymous = false;
    
    @Column(name = "is_featured", nullable = false)
    @Schema(description = "是否为精选评价", example = "false")
    @Builder.Default
    private Boolean isFeatured = false;
    
    @Size(max = 50, message = "评价来源长度不能超过50个字符")
    @Column(name = "source", length = 50)
    @Schema(description = "评价来源", example = "web")
    @Builder.Default
    private String source = "web";
    
    @Size(max = 200, message = "用户昵称长度不能超过200个字符")
    @Column(name = "user_nickname", length = 200)
    @Schema(description = "用户昵称快照")
    private String userNickname;
    
    @Size(max = 200, message = "产品名称长度不能超过200个字符")
    @Column(name = "product_name", length = 200)
    @Schema(description = "产品名称快照")
    private String productName;
    
    /**
     * 评价状态枚举
     */
    public enum ReviewStatus {
        PENDING("待审核"),
        APPROVED("已通过"),
        REJECTED("已拒绝"),
        HIDDEN("已隐藏");
        
        private final String description;
        
        ReviewStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 增加有用数
     */
    public void increaseHelpfulCount() {
        this.helpfulCount = (this.helpfulCount == null ? 0 : this.helpfulCount) + 1;
    }
    
    /**
     * 增加无用数
     */
    public void increaseUnhelpfulCount() {
        this.unhelpfulCount = (this.unhelpfulCount == null ? 0 : this.unhelpfulCount) + 1;
    }
    
    /**
     * 增加回复数
     */
    public void increaseReplyCount() {
        this.replyCount = (this.replyCount == null ? 0 : this.replyCount) + 1;
    }
    
    /**
     * 检查是否为顶级评价
     */
    public boolean isTopLevel() {
        return parentId == null;
    }
    
    /**
     * 检查是否有图片
     */
    public boolean hasImages() {
        return images != null && !images.trim().isEmpty();
    }
    
    /**
     * 检查是否有视频
     */
    public boolean hasVideos() {
        return videos != null && !videos.trim().isEmpty();
    }
    
    /**
     * 检查是否为好评
     */
    public boolean isPositive() {
        return rating != null && rating.compareTo(new java.math.BigDecimal("4.0")) >= 0;
    }
    
    /**
     * 检查是否为差评
     */
    public boolean isNegative() {
        return rating != null && rating.compareTo(new java.math.BigDecimal("2.0")) <= 0;
    }
    
    /**
     * 获取图片列表
     */
    public String[] getImageList() {
        if (images == null || images.trim().isEmpty()) {
            return new String[0];
        }
        return images.split(",");
    }
    
    /**
     * 获取视频列表
     */
    public String[] getVideoList() {
        if (videos == null || videos.trim().isEmpty()) {
            return new String[0];
        }
        return videos.split(",");
    }
    
    /**
     * 设置商家回复信息
     */
    public void markAsMerchantReply() {
        this.isMerchantReply = true;
        this.merchantReplyTime = LocalDateTime.now();
    }
    
    /**
     * 审核通过
     */
    public void approve(Long auditUserId, String notes) {
        this.reviewStatus = ReviewStatus.APPROVED;
        this.auditTime = LocalDateTime.now();
        this.auditUserId = auditUserId;
        this.auditNotes = notes;
    }
    
    /**
     * 审核拒绝
     */
    public void reject(Long auditUserId, String notes) {
        this.reviewStatus = ReviewStatus.REJECTED;
        this.auditTime = LocalDateTime.now();
        this.auditUserId = auditUserId;
        this.auditNotes = notes;
    }
}