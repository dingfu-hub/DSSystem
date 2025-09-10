package com.globalfashion.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.entity.Coupon;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建优惠券请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "创建优惠券请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCouponRequest {
    
    @NotBlank(message = "优惠券名称不能为空")
    @Size(max = 100, message = "优惠券名称长度不能超过100个字符")
    @Schema(description = "优惠券名称", example = "新用户专享券", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @NotBlank(message = "优惠券代码不能为空")
    @Size(max = 50, message = "优惠券代码长度不能超过50个字符")
    @Schema(description = "优惠券代码", example = "SAVE10", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @Size(max = 500, message = "优惠券描述长度不能超过500个字符")
    @Schema(description = "优惠券描述")
    private String description;
    
    @NotNull(message = "优惠券类型不能为空")
    @Schema(description = "优惠券类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private Coupon.CouponType couponType;
    
    @NotNull(message = "折扣类型不能为空")
    @Schema(description = "折扣类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private Coupon.DiscountType discountType;
    
    @NotNull(message = "折扣值不能为空")
    @DecimalMin(value = "0.01", message = "折扣值必须大于0")
    @Digits(integer = 8, fraction = 2, message = "折扣值格式不正确")
    @Schema(description = "折扣值", example = "10.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal discountValue;
    
    @DecimalMin(value = "0.00", message = "最低订单金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "最低订单金额格式不正确")
    @Schema(description = "最低订单金额", example = "100.00")
    private BigDecimal minOrderAmount;
    
    @DecimalMin(value = "0.00", message = "最高折扣金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "最高折扣金额格式不正确")
    @Schema(description = "最高折扣金额", example = "50.00")
    private BigDecimal maxDiscountAmount;
    
    @NotNull(message = "有效期开始时间不能为空")
    @Schema(description = "有效期开始时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime validFrom;
    
    @NotNull(message = "有效期结束时间不能为空")
    @Future(message = "有效期结束时间必须是未来时间")
    @Schema(description = "有效期结束时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime validTo;
    
    @NotNull(message = "发行数量不能为空")
    @Min(value = 1, message = "发行数量必须大于0")
    @Schema(description = "发行数量", example = "1000", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer totalQuantity;
    
    @Min(value = 1, message = "每人限用次数必须大于0")
    @Builder.Default
    @Schema(description = "每人限用次数", example = "1")
    private Integer usageLimitPerUser = 1;
    
    @Builder.Default
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;
    
    @Builder.Default
    @Schema(description = "是否可叠加使用", example = "false")
    private Boolean isStackable = false;
    
    @Builder.Default
    @Schema(description = "是否自动应用", example = "false")
    private Boolean autoApply = false;
    
    @Builder.Default
    @Schema(description = "适用范围")
    private Coupon.ApplicableScope applicableScope = Coupon.ApplicableScope.ALL;
    
    @Schema(description = "适用产品IDs，多个用逗号分隔")
    private String applicableProductIds;
    
    @Schema(description = "适用分类IDs，多个用逗号分隔")
    private String applicableCategoryIds;
    
    @Schema(description = "适用品牌IDs，多个用逗号分隔")
    private String applicableBrandIds;
    
    @Schema(description = "排除产品IDs，多个用逗号分隔")
    private String excludedProductIds;
    
    @Builder.Default
    @Schema(description = "用户限制")
    private Coupon.UserRestriction userRestriction = Coupon.UserRestriction.ALL;
    
    @Schema(description = "限制用户IDs，多个用逗号分隔")
    private String restrictedUserIds;
    
    @Schema(description = "最低用户等级")
    private Integer minUserLevel;
    
    @Builder.Default
    @Schema(description = "是否仅限首单", example = "false")
    private Boolean firstOrderOnly = false;
    
    @Builder.Default
    @Schema(description = "是否仅限新用户", example = "false")
    private Boolean newUserOnly = false;
    
    @Builder.Default
    @Schema(description = "是否为生日特惠", example = "false")
    private Boolean birthdaySpecial = false;
    
    @Size(max = 200, message = "营销标语长度不能超过200个字符")
    @Schema(description = "营销标语", example = "限时优惠，先到先得！")
    private String marketingText;
    
    @Size(max = 1000, message = "优惠券图片URL长度不能超过1000个字符")
    @Schema(description = "优惠券图片URL")
    private String imageUrl;
    
    @Size(max = 50, message = "颜色代码长度不能超过50个字符")
    @Schema(description = "优惠券颜色代码", example = "#FF6B6B")
    private String colorCode;
}