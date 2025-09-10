package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.dto.base.BaseDTO;
import com.globalfashion.entity.Payment.PaymentStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 支付响应DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "支付响应信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PaymentResponse extends BaseDTO {

    @Schema(description = "订单ID", example = "1")
    private Long orderId;

    @Schema(description = "订单号", example = "ORDER-2024-001")
    private String orderNumber;

    @Schema(description = "支付方式", example = "ALIPAY")
    private String paymentMethod;

    @Schema(description = "支付金额", example = "199.99")
    private BigDecimal amount;

    @Schema(description = "货币类型", example = "CNY")
    private String currency;

    @Schema(description = "支付状态")
    private PaymentStatus status;

    @Schema(description = "外部交易ID", example = "alipay_2024_001")
    private String externalTransactionId;

    @Schema(description = "网关交易ID", example = "gateway_tx_001")
    private String gatewayTransactionId;

    @Schema(description = "支付完成时间")
    private LocalDateTime paidAt;

    @Schema(description = "支付过期时间")
    private LocalDateTime expiredAt;

    @Schema(description = "支付备注")
    private String paymentNote;

    @Schema(description = "支付手续费", example = "1.99")
    private BigDecimal fee;

    @Schema(description = "是否可退款", example = "true")
    private Boolean isRefundable;

    @Schema(description = "支付二维码")
    private String qrCodeUrl;

    @Schema(description = "支付链接")
    private String paymentUrl;
}
