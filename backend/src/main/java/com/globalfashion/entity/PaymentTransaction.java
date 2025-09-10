package com.globalfashion.entity;

import java.math.BigDecimal;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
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
 * 支付交易记录实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "payment_transactions")
@Schema(description = "支付交易记录信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class PaymentTransaction extends BaseEntity {

    @NotNull(message = "支付ID不能为空")
    @Column(name = "payment_id", nullable = false)
    @Schema(description = "支付ID", example = "1")
    private Long paymentId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", insertable = false, updatable = false)
    @Schema(description = "支付信息")
    private Payment payment;

    @NotNull(message = "交易类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    @Schema(description = "交易类型")
    private TransactionType transactionType;

    @NotNull(message = "交易金额不能为空")
    @DecimalMin(value = "0.01", message = "交易金额必须大于0")
    @Digits(integer = 10, fraction = 2, message = "交易金额格式不正确")
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    @Schema(description = "交易金额", example = "199.99")
    private BigDecimal amount;

    @NotBlank(message = "货币类型不能为空")
    @Size(max = 10, message = "货币类型长度不能超过10个字符")
    @Column(name = "currency", nullable = false, length = 10)
    @Schema(description = "货币类型", example = "CNY")
    private String currency;

    @NotNull(message = "交易状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Schema(description = "交易状态")
    private TransactionStatus status;

    @Size(max = 100, message = "网关交易ID长度不能超过100个字符")
    @Column(name = "gateway_transaction_id", length = 100)
    @Schema(description = "网关交易ID", example = "gateway_tx_001")
    private String gatewayTransactionId;

    @Column(name = "gateway_response", columnDefinition = "TEXT")
    @Schema(description = "网关响应信息")
    private String gatewayResponse;

    @Size(max = 500, message = "交易备注长度不能超过500个字符")
    @Column(name = "transaction_note", length = 500)
    @Schema(description = "交易备注")
    private String transactionNote;

    @Size(max = 500, message = "失败原因长度不能超过500个字符")
    @Column(name = "failure_reason", length = 500)
    @Schema(description = "失败原因")
    private String failureReason;

    /**
     * 交易类型枚举
     */
    public enum TransactionType {
        PAYMENT("支付"),
        REFUND("退款"),
        CHARGEBACK("拒付"),
        ADJUSTMENT("调整");

        private final String description;

        TransactionType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 交易状态枚举
     */
    public enum TransactionStatus {
        PENDING("待处理"),
        PROCESSING("处理中"),
        SUCCESS("成功"),
        FAILED("失败"),
        CANCELLED("已取消");

        private final String description;

        TransactionStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 设置交易成功
     */
    public void markAsSuccess(String gatewayTransactionId, String gatewayResponse) {
        this.status = TransactionStatus.SUCCESS;
        this.gatewayTransactionId = gatewayTransactionId;
        this.gatewayResponse = gatewayResponse;
    }

    /**
     * 设置交易失败
     */
    public void markAsFailed(String failureReason, String gatewayResponse) {
        this.status = TransactionStatus.FAILED;
        this.failureReason = failureReason;
        this.gatewayResponse = gatewayResponse;
    }

    /**
     * 检查交易是否成功
     */
    public boolean isSuccessful() {
        return TransactionStatus.SUCCESS.equals(this.status);
    }
}
