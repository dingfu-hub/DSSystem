package com.globalfashion.dto.request;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 退款请求DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "退款请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class RefundRequest {

    @NotNull(message = "支付ID不能为空")
    @Schema(description = "支付ID", example = "1")
    private Long paymentId;

    @NotNull(message = "退款金额不能为空")
    @DecimalMin(value = "0.01", message = "退款金额必须大于0")
    @Digits(integer = 10, fraction = 2, message = "退款金额格式不正确")
    @Schema(description = "退款金额", example = "199.99")
    private BigDecimal refundAmount;

    @Size(max = 500, message = "退款原因长度不能超过500个字符")
    @Schema(description = "退款原因", example = "用户申请退款")
    private String reason;

    @Schema(description = "退款回调地址")
    private String notifyUrl;
}
