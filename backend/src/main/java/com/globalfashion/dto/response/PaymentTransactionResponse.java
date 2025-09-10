package com.globalfashion.dto.response;

import java.math.BigDecimal;

import com.globalfashion.dto.base.BaseDTO;
import com.globalfashion.entity.PaymentTransaction.TransactionStatus;
import com.globalfashion.entity.PaymentTransaction.TransactionType;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 支付交易响应DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "支付交易响应信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PaymentTransactionResponse extends BaseDTO {

    @Schema(description = "支付ID", example = "1")
    private Long paymentId;

    @Schema(description = "交易类型")
    private TransactionType transactionType;

    @Schema(description = "交易金额", example = "199.99")
    private BigDecimal amount;

    @Schema(description = "货币类型", example = "CNY")
    private String currency;

    @Schema(description = "交易状态")
    private TransactionStatus status;

    @Schema(description = "网关交易ID", example = "gateway_tx_001")
    private String gatewayTransactionId;

    @Schema(description = "网关响应信息")
    private String gatewayResponse;

    @Schema(description = "交易备注")
    private String transactionNote;

    @Schema(description = "失败原因")
    private String failureReason;
}
