package com.globalfashion.dto.request;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 使用优惠券请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "使用优惠券请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UseCouponRequest {
    
    @NotBlank(message = "优惠券代码不能为空")
    @Size(max = 50, message = "优惠券代码长度不能超过50个字符")
    @Schema(description = "优惠券代码", example = "SAVE10", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @NotBlank(message = "订单号不能为空")
    @Size(max = 50, message = "订单号长度不能超过50个字符")
    @Schema(description = "订单号", example = "ORD-20240907-001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String orderNumber;
    
    @NotNull(message = "订单金额不能为空")
    @DecimalMin(value = "0.01", message = "订单金额必须大于0")
    @Digits(integer = 10, fraction = 2, message = "订单金额格式不正确")
    @Schema(description = "订单金额", example = "299.99", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal orderAmount;
    
    @Size(max = 200, message = "使用备注长度不能超过200个字符")
    @Schema(description = "使用备注")
    private String usageNotes;
}