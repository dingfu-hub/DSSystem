package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.dto.base.BaseDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 优惠券使用记录响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "优惠券使用记录响应信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CouponUsageResponse extends BaseDTO {
    
    @Schema(description = "优惠券ID", example = "1")
    private Long couponId;
    
    @Schema(description = "优惠券代码", example = "SAVE10")
    private String couponCode;
    
    @Schema(description = "优惠券名称", example = "新用户专享券")
    private String couponName;
    
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    @Schema(description = "用户名", example = "test@example.com")
    private String username;
    
    @Schema(description = "订单号", example = "ORD-20240907-001")
    private String orderNumber;
    
    @Schema(description = "原始订单金额", example = "299.99")
    private BigDecimal originalAmount;
    
    @Schema(description = "折扣金额", example = "29.99")
    private BigDecimal discountAmount;
    
    @Schema(description = "最终订单金额", example = "270.00")
    private BigDecimal finalAmount;
    
    @Schema(description = "使用时间")
    private LocalDateTime usedAt;
    
    @Schema(description = "使用备注")
    private String usageNotes;
    
    @Schema(description = "客户端IP地址")
    private String clientIp;
    
    @Schema(description = "节省比例（百分比）")
    private BigDecimal savingsPercentage;
    
    @Schema(description = "是否有效使用")
    private Boolean isValidUsage;
}