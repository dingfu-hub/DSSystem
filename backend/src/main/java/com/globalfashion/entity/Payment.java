package com.globalfashion.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
 * 支付记录实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "payments")
@Schema(description = "支付记录信息")
@Data
@Builder(toBuilder = true)
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Payment extends BaseEntity {

    @NotNull(message = "订单ID不能为空")
    @Column(name = "order_id", nullable = false)
    @Schema(description = "订单ID", example = "1")
    private Long orderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @Schema(description = "订单信息")
    private Order order;

    @NotBlank(message = "支付方式不能为空")
    @Size(max = 50, message = "支付方式长度不能超过50个字符")
    @Column(name = "payment_method", nullable = false, length = 50)
    @Schema(description = "支付方式", example = "ALIPAY")
    private String paymentMethod;

    @NotNull(message = "支付金额不能为空")
    @DecimalMin(value = "0.01", message = "支付金额必须大于0")
    @Digits(integer = 10, fraction = 2, message = "支付金额格式不正确")
    @Column(name = "amount", nullable = false, precision = 12, scale = 2)
    @Schema(description = "支付金额", example = "199.99")
    private BigDecimal amount;

    @NotBlank(message = "货币类型不能为空")
    @Size(max = 10, message = "货币类型长度不能超过10个字符")
    @Column(name = "currency", nullable = false, length = 10)
    @Schema(description = "货币类型", example = "CNY")
    private String currency;

    @NotNull(message = "支付状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Schema(description = "支付状态")
    private PaymentStatus status;

    @Size(max = 100, message = "外部交易ID长度不能超过100个字符")
    @Column(name = "external_transaction_id", length = 100)
    @Schema(description = "外部交易ID", example = "alipay_2024_001")
    private String externalTransactionId;

    @Size(max = 100, message = "网关交易ID长度不能超过100个字符")
    @Column(name = "gateway_transaction_id", length = 100)
    @Schema(description = "网关交易ID", example = "gateway_tx_001")
    private String gatewayTransactionId;

    @Column(name = "gateway_response", columnDefinition = "TEXT")
    @Schema(description = "网关响应信息")
    private String gatewayResponse;

    @Column(name = "paid_at")
    @Schema(description = "支付完成时间")
    private LocalDateTime paidAt;

    @Column(name = "expired_at")
    @Schema(description = "支付过期时间")
    private LocalDateTime expiredAt;

    @Size(max = 500, message = "支付备注长度不能超过500个字符")
    @Column(name = "payment_note", length = 500)
    @Schema(description = "支付备注")
    private String paymentNote;

    @DecimalMin(value = "0.00", message = "手续费不能为负数")
    @Digits(integer = 10, fraction = 2, message = "手续费格式不正确")
    @Column(name = "fee", precision = 12, scale = 2)
    @Schema(description = "支付手续费", example = "1.99")
    @Builder.Default
    private BigDecimal fee = BigDecimal.ZERO;

    @Column(name = "is_refundable")
    @Schema(description = "是否可退款", example = "true")
    @Builder.Default
    private Boolean isRefundable = true;

    /**
     * 支付状态枚举
     */
    public enum PaymentStatus {
        PENDING("待支付"),
        PROCESSING("处理中"),
        COMPLETED("支付成功"),
        FAILED("支付失败"),
        CANCELLED("已取消"),
        REFUNDING("退款中"),
        REFUNDED("已退款"),
        PARTIAL_REFUNDED("部分退款");

        private final String description;

        PaymentStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 检查支付是否成功
     */
    public boolean isSuccessful() {
        return PaymentStatus.COMPLETED.equals(this.status);
    }

    /**
     * 检查支付是否可以退款
     */
    public boolean canRefund() {
        return Boolean.TRUE.equals(isRefundable)
                && (PaymentStatus.COMPLETED.equals(this.status)
                || PaymentStatus.PARTIAL_REFUNDED.equals(this.status));
    }

    /**
     * 设置支付成功
     */
    public void markAsCompleted(String gatewayTransactionId, String gatewayResponse) {
        this.status = PaymentStatus.COMPLETED;
        this.gatewayTransactionId = gatewayTransactionId;
        this.gatewayResponse = gatewayResponse;
        this.paidAt = LocalDateTime.now();
    }

    /**
     * 设置支付失败
     */
    public void markAsFailed(String gatewayResponse) {
        this.status = PaymentStatus.FAILED;
        this.gatewayResponse = gatewayResponse;
    }
}
