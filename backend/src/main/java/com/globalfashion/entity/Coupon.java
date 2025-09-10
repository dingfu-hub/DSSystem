package com.globalfashion.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 优惠券实体类
 * 支持多种优惠券类型和使用规则
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "coupons", indexes = {
    @Index(name = "idx_coupon_code", columnList = "code", unique = true),
    @Index(name = "idx_coupon_type", columnList = "coupon_type"),
    @Index(name = "idx_coupon_status", columnList = "is_active"),
    @Index(name = "idx_coupon_valid", columnList = "valid_from,valid_to"),
    @Index(name = "idx_coupon_created", columnList = "created_at")
})
@Schema(description = "优惠券信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Coupon extends BaseEntity {
    
    @NotBlank(message = "优惠券名称不能为空")
    @Size(max = 100, message = "优惠券名称长度不能超过100个字符")
    @Column(name = "name", nullable = false, length = 100)
    @Schema(description = "优惠券名称", example = "新用户专享券", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @NotBlank(message = "优惠券代码不能为空")
    @Size(max = 50, message = "优惠券代码长度不能超过50个字符")
    @Column(name = "code", unique = true, nullable = false, length = 50)
    @Schema(description = "优惠券代码", example = "SAVE10", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @Size(max = 500, message = "优惠券描述长度不能超过500个字符")
    @Column(name = "description", length = 500)
    @Schema(description = "优惠券描述")
    private String description;
    
    @NotNull(message = "优惠券类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "coupon_type", nullable = false, length = 20)
    @Schema(description = "优惠券类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private CouponType couponType;
    
    @NotNull(message = "折扣类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "discount_type", nullable = false, length = 20)
    @Schema(description = "折扣类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private DiscountType discountType;
    
    @NotNull(message = "折扣值不能为空")
    @DecimalMin(value = "0.01", message = "折扣值必须大于0")
    @Digits(integer = 8, fraction = 2, message = "折扣值格式不正确")
    @Column(name = "discount_value", nullable = false, precision = 10, scale = 2)
    @Schema(description = "折扣值", example = "10.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal discountValue;
    
    @DecimalMin(value = "0.00", message = "最低订单金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "最低订单金额格式不正确")
    @Column(name = "min_order_amount", precision = 12, scale = 2)
    @Schema(description = "最低订单金额", example = "100.00")
    private BigDecimal minOrderAmount;
    
    @DecimalMin(value = "0.00", message = "最高折扣金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "最高折扣金额格式不正确")
    @Column(name = "max_discount_amount", precision = 12, scale = 2)
    @Schema(description = "最高折扣金额", example = "50.00")
    private BigDecimal maxDiscountAmount;
    
    @NotNull(message = "有效期开始时间不能为空")
    @Column(name = "valid_from", nullable = false)
    @Schema(description = "有效期开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime validFrom;
    
    @NotNull(message = "有效期结束时间不能为空")
    @Column(name = "valid_to", nullable = false)
    @Schema(description = "有效期结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime validTo;
    
    @NotNull(message = "发行数量不能为空")
    @Min(value = 1, message = "发行数量必须大于0")
    @Column(name = "total_quantity", nullable = false)
    @Schema(description = "发行数量", example = "1000", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer totalQuantity;
    
    @Builder.Default
    @Column(name = "used_quantity")
    @Schema(description = "已使用数量", example = "0")
    private Integer usedQuantity = 0;
    
    @Column(name = "remaining_quantity")
    @Schema(description = "剩余数量", example = "1000")
    private Integer remainingQuantity;
    
    @Builder.Default
    @Min(value = 1, message = "每人限用次数必须大于0")
    @Column(name = "usage_limit_per_user")
    @Schema(description = "每人限用次数", example = "1")
    private Integer usageLimitPerUser = 1;
    
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;
    
    @Builder.Default
    @Column(name = "is_stackable", nullable = false)
    @Schema(description = "是否可叠加使用", example = "false")
    private Boolean isStackable = false;
    
    @Builder.Default
    @Column(name = "auto_apply", nullable = false)
    @Schema(description = "是否自动应用", example = "false")
    private Boolean autoApply = false;
    
    // 适用范围
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "applicable_scope", length = 20)
    @Schema(description = "适用范围")
    private ApplicableScope applicableScope = ApplicableScope.ALL;
    
    @Column(name = "applicable_product_ids", columnDefinition = "TEXT")
    @Schema(description = "适用产品IDs，多个用逗号分隔")
    private String applicableProductIds;
    
    @Column(name = "applicable_category_ids", columnDefinition = "TEXT")
    @Schema(description = "适用分类IDs，多个用逗号分隔")
    private String applicableCategoryIds;
    
    @Column(name = "applicable_brand_ids", columnDefinition = "TEXT")
    @Schema(description = "适用品牌IDs，多个用逗号分隔")
    private String applicableBrandIds;
    
    @Column(name = "excluded_product_ids", columnDefinition = "TEXT")
    @Schema(description = "排除产品IDs，多个用逗号分隔")
    private String excludedProductIds;
    
    // 用户限制
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "user_restriction", length = 20)
    @Schema(description = "用户限制")
    private UserRestriction userRestriction = UserRestriction.ALL;
    
    @Column(name = "restricted_user_ids", columnDefinition = "TEXT")
    @Schema(description = "限制用户IDs，多个用逗号分隔")
    private String restrictedUserIds;
    
    @Column(name = "min_user_level")
    @Schema(description = "最低用户等级")
    private Integer minUserLevel;
    
    // 使用条件
    @Builder.Default
    @Column(name = "first_order_only", nullable = false)
    @Schema(description = "是否仅限首单", example = "false")
    private Boolean firstOrderOnly = false;
    
    @Builder.Default
    @Column(name = "new_user_only", nullable = false)
    @Schema(description = "是否仅限新用户", example = "false")
    private Boolean newUserOnly = false;
    
    @Builder.Default
    @Column(name = "birthday_special", nullable = false)
    @Schema(description = "是否为生日特惠", example = "false")
    private Boolean birthdaySpecial = false;
    
    // 统计信息
    @Builder.Default
    @Column(name = "view_count")
    @Schema(description = "查看次数", example = "0")
    private Integer viewCount = 0;
    
    @Builder.Default
    @Column(name = "claim_count")
    @Schema(description = "领取次数", example = "0")
    private Integer claimCount = 0;
    
    @Builder.Default
    @Column(name = "success_usage_count")
    @Schema(description = "成功使用次数", example = "0")
    private Integer successUsageCount = 0;
    
    // 营销信息
    @Size(max = 200, message = "营销标语长度不能超过200个字符")
    @Column(name = "marketing_text", length = 200)
    @Schema(description = "营销标语", example = "限时优惠，先到先得！")
    private String marketingText;
    
    @Size(max = 1000, message = "优惠券图片URL长度不能超过1000个字符")
    @Column(name = "image_url", length = 1000)
    @Schema(description = "优惠券图片URL")
    private String imageUrl;
    
    @Size(max = 50, message = "颜色代码长度不能超过50个字符")
    @Column(name = "color_code", length = 50)
    @Schema(description = "优惠券颜色代码", example = "#FF6B6B")
    private String colorCode;
    
    /**
     * 优惠券类型枚举
     */
    public enum CouponType {
        GENERAL("通用券"),
        CATEGORY("分类券"),
        PRODUCT("商品券"),
        BRAND("品牌券"),
        SHIPPING("运费券"),
        BIRTHDAY("生日券"),
        NEWUSER("新用户券");
        
        private final String description;
        
        CouponType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 折扣类型枚举
     */
    public enum DiscountType {
        FIXED_AMOUNT("固定金额"),
        PERCENTAGE("百分比"),
        FREE_SHIPPING("免运费");
        
        private final String description;
        
        DiscountType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 适用范围枚举
     */
    public enum ApplicableScope {
        ALL("全部商品"),
        CATEGORY("指定分类"),
        PRODUCT("指定商品"),
        BRAND("指定品牌");
        
        private final String description;
        
        ApplicableScope(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 用户限制枚举
     */
    public enum UserRestriction {
        ALL("所有用户"),
        VIP("VIP用户"),
        NEW_USER("新用户"),
        SPECIFIC("指定用户");
        
        private final String description;
        
        UserRestriction(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查是否有效
     */
    public boolean isValid() {
        LocalDateTime now = LocalDateTime.now();
        return isActive && 
               validFrom.isBefore(now) && 
               validTo.isAfter(now) && 
               remainingQuantity > 0;
    }
    
    /**
     * 检查是否过期
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(validTo);
    }
    
    /**
     * 检查是否已用完
     */
    public boolean isUsedUp() {
        return remainingQuantity != null && remainingQuantity <= 0;
    }
    
    /**
     * 计算折扣金额
     */
    public BigDecimal calculateDiscount(BigDecimal orderAmount) {
        if (discountType == DiscountType.FIXED_AMOUNT) {
            return discountValue;
        } else if (discountType == DiscountType.PERCENTAGE) {
            BigDecimal discount = orderAmount.multiply(discountValue).divide(new BigDecimal("100"));
            if (maxDiscountAmount != null && discount.compareTo(maxDiscountAmount) > 0) {
                return maxDiscountAmount;
            }
            return discount;
        }
        return BigDecimal.ZERO;
    }
    
    /**
     * 使用优惠券
     */
    public void use() {
        this.usedQuantity = (this.usedQuantity == null ? 0 : this.usedQuantity) + 1;
        this.remainingQuantity = totalQuantity - this.usedQuantity;
        this.successUsageCount = (this.successUsageCount == null ? 0 : this.successUsageCount) + 1;
    }
    
    /**
     * 增加查看次数
     */
    public void increaseViewCount() {
        this.viewCount = (this.viewCount == null ? 0 : this.viewCount) + 1;
    }
    
    /**
     * 增加领取次数
     */
    public void increaseClaimCount() {
        this.claimCount = (this.claimCount == null ? 0 : this.claimCount) + 1;
    }
    
    /**
     * 重新计算剩余数量
     */
    public void recalculateRemainingQuantity() {
        this.remainingQuantity = this.totalQuantity - (this.usedQuantity == null ? 0 : this.usedQuantity);
    }
}