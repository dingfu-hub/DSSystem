package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.dto.base.BaseDTO;
import com.globalfashion.entity.Coupon;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 优惠券响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "优惠券响应信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CouponResponse extends BaseDTO {
    
    @Schema(description = "优惠券名称", example = "新用户专享券")
    private String name;
    
    @Schema(description = "优惠券代码", example = "SAVE10")
    private String code;
    
    @Schema(description = "优惠券描述")
    private String description;
    
    @Schema(description = "优惠券类型")
    private Coupon.CouponType couponType;
    
    @Schema(description = "优惠券类型描述")
    private String couponTypeDescription;
    
    @Schema(description = "折扣类型")
    private Coupon.DiscountType discountType;
    
    @Schema(description = "折扣类型描述")
    private String discountTypeDescription;
    
    @Schema(description = "折扣值", example = "10.00")
    private BigDecimal discountValue;
    
    @Schema(description = "最低订单金额", example = "100.00")
    private BigDecimal minOrderAmount;
    
    @Schema(description = "最高折扣金额", example = "50.00")
    private BigDecimal maxDiscountAmount;
    
    @Schema(description = "有效期开始时间")
    private LocalDateTime validFrom;
    
    @Schema(description = "有效期结束时间")
    private LocalDateTime validTo;
    
    @Schema(description = "发行数量", example = "1000")
    private Integer totalQuantity;
    
    @Schema(description = "已使用数量", example = "10")
    private Integer usedQuantity;
    
    @Schema(description = "剩余数量", example = "990")
    private Integer remainingQuantity;
    
    @Schema(description = "每人限用次数", example = "1")
    private Integer usageLimitPerUser;
    
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;
    
    @Schema(description = "是否可叠加使用", example = "false")
    private Boolean isStackable;
    
    @Schema(description = "是否自动应用", example = "false")
    private Boolean autoApply;
    
    @Schema(description = "适用范围")
    private Coupon.ApplicableScope applicableScope;
    
    @Schema(description = "适用范围描述")
    private String applicableScopeDescription;
    
    @Schema(description = "适用产品IDs")
    private String applicableProductIds;
    
    @Schema(description = "适用分类IDs")
    private String applicableCategoryIds;
    
    @Schema(description = "适用品牌IDs")
    private String applicableBrandIds;
    
    @Schema(description = "排除产品IDs")
    private String excludedProductIds;
    
    @Schema(description = "用户限制")
    private Coupon.UserRestriction userRestriction;
    
    @Schema(description = "用户限制描述")
    private String userRestrictionDescription;
    
    @Schema(description = "限制用户IDs")
    private String restrictedUserIds;
    
    @Schema(description = "最低用户等级")
    private Integer minUserLevel;
    
    @Schema(description = "是否仅限首单", example = "false")
    private Boolean firstOrderOnly;
    
    @Schema(description = "是否仅限新用户", example = "false")
    private Boolean newUserOnly;
    
    @Schema(description = "是否为生日特惠", example = "false")
    private Boolean birthdaySpecial;
    
    @Schema(description = "查看次数", example = "100")
    private Integer viewCount;
    
    @Schema(description = "领取次数", example = "50")
    private Integer claimCount;
    
    @Schema(description = "成功使用次数", example = "45")
    private Integer successUsageCount;
    
    @Schema(description = "营销标语", example = "限时优惠，先到先得！")
    private String marketingText;
    
    @Schema(description = "优惠券图片URL")
    private String imageUrl;
    
    @Schema(description = "优惠券颜色代码", example = "#FF6B6B")
    private String colorCode;
    
    @Schema(description = "是否有效（可用）")
    private Boolean isValid;
    
    @Schema(description = "是否过期")
    private Boolean isExpired;
    
    @Schema(description = "是否已用完")
    private Boolean isUsedUp;
    
    @Schema(description = "剩余天数")
    private Long remainingDays;
    
    @Schema(description = "使用率（百分比）")
    private BigDecimal usageRate;
}