package com.globalfashion.dto.request;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 创建支付请求DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "创建支付请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CreatePaymentRequest {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID", example = "1")
    private Long orderId;

    @NotBlank(message = "支付方式不能为空")
    @Size(max = 50, message = "支付方式长度不能超过50个字符")
    @Schema(description = "支付方式", example = "ALIPAY")
    private String paymentMethod;

    @NotNull(message = "支付金额不能为空")
    @DecimalMin(value = "0.01", message = "支付金额必须大于0")
    @Digits(integer = 10, fraction = 2, message = "支付金额格式不正确")
    @Schema(description = "支付金额", example = "199.99")
    private BigDecimal amount;

    @NotBlank(message = "货币类型不能为空")
    @Size(max = 10, message = "货币类型长度不能超过10个字符")
    @Schema(description = "货币类型", example = "CNY")
    private String currency;

    @Size(max = 500, message = "支付备注长度不能超过500个字符")
    @Schema(description = "支付备注")
    private String paymentNote;

    @Schema(description = "回调地址")
    private String notifyUrl;

    @Schema(description = "返回地址")
    private String returnUrl;
}
