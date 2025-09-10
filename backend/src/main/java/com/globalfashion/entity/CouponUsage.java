package com.globalfashion.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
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
 * 优惠券使用记录实体类
 * 记录优惠券的使用情况
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "coupon_usages", indexes = {
    @Index(name = "idx_coupon_usage_coupon", columnList = "coupon_id"),
    @Index(name = "idx_coupon_usage_user", columnList = "user_id"),
    @Index(name = "idx_coupon_usage_order", columnList = "order_number"),
    @Index(name = "idx_coupon_usage_used_at", columnList = "used_at"),
    @Index(name = "idx_coupon_usage_user_coupon", columnList = "user_id,coupon_id")
})
@Schema(description = "优惠券使用记录")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CouponUsage extends BaseEntity {
    
    @NotNull(message = "优惠券ID不能为空")
    @Column(name = "coupon_id", nullable = false)
    @Schema(description = "优惠券ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long couponId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id", insertable = false, updatable = false)
    @Schema(description = "优惠券信息")
    private Coupon coupon;
    
    @NotNull(message = "用户ID不能为空")
    @Column(name = "user_id", nullable = false)
    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    @Schema(description = "用户信息")
    private User user;
    
    @NotBlank(message = "订单号不能为空")
    @Size(max = 50, message = "订单号长度不能超过50个字符")
    @Column(name = "order_number", nullable = false, length = 50)
    @Schema(description = "订单号", example = "ORD-20240907-001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderNumber;
    
    @NotNull(message = "原始订单金额不能为空")
    @DecimalMin(value = "0.00", message = "原始订单金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "原始订单金额格式不正确")
    @Column(name = "original_amount", nullable = false, precision = 12, scale = 2)
    @Schema(description = "原始订单金额", example = "299.99", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal originalAmount;
    
    @NotNull(message = "折扣金额不能为空")
    @DecimalMin(value = "0.00", message = "折扣金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "折扣金额格式不正确")
    @Column(name = "discount_amount", nullable = false, precision = 12, scale = 2)
    @Schema(description = "折扣金额", example = "29.99", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal discountAmount;
    
    @NotNull(message = "最终订单金额不能为空")
    @DecimalMin(value = "0.00", message = "最终订单金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "最终订单金额格式不正确")
    @Column(name = "final_amount", nullable = false, precision = 12, scale = 2)
    @Schema(description = "最终订单金额", example = "270.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal finalAmount;
    
    @NotNull(message = "使用时间不能为空")
    @Column(name = "used_at", nullable = false)
    @Schema(description = "使用时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime usedAt;
    
    @Size(max = 200, message = "使用备注长度不能超过200个字符")
    @Column(name = "usage_notes", length = 200)
    @Schema(description = "使用备注")
    private String usageNotes;
    
    @Size(max = 100, message = "客户端IP长度不能超过100个字符")
    @Column(name = "client_ip", length = 100)
    @Schema(description = "客户端IP地址")
    private String clientIp;
    
    @Size(max = 500, message = "用户代理长度不能超过500个字符")
    @Column(name = "user_agent", length = 500)
    @Schema(description = "用户代理信息")
    private String userAgent;
    
    /**
     * 计算节省比例
     */
    public BigDecimal getSavingsPercentage() {
        if (originalAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return discountAmount.divide(originalAmount, 4, BigDecimal.ROUND_HALF_UP)
                .multiply(new BigDecimal("100"));
    }
    
    /**
     * 检查是否有效使用
     */
    public boolean isValidUsage() {
        return discountAmount.compareTo(BigDecimal.ZERO) > 0 && 
               finalAmount.compareTo(BigDecimal.ZERO) >= 0 &&
               originalAmount.subtract(discountAmount).compareTo(finalAmount) == 0;
    }
}