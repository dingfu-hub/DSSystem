package com.globalfashion.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.entity.Payment;
import com.globalfashion.entity.Payment.PaymentStatus;
import com.globalfashion.entity.PaymentTransaction;

/**
 * 支付服务接口
 *
 * @author GlobalFashion
 */
public interface PaymentService {

    /**
     * 创建支付记录
     */
    Payment createPayment(Long orderId, String paymentMethod, BigDecimal amount, String currency);

    /**
     * 处理支付
     */
    PaymentTransaction processPayment(Long paymentId, Map<String, Object> gatewayResponse);

    /**
     * 退款处理
     */
    PaymentTransaction refundPayment(Long paymentId, BigDecimal refundAmount, String reason);

    /**
     * 根据用户ID获取支付记录列表
     */
    Page<Payment> getPaymentsByUserId(Long userId, Pageable pageable);

    /**
     * 根据支付状态获取支付记录列表
     */
    Page<Payment> getPaymentsByStatus(PaymentStatus status, Pageable pageable);

    /**
     * 获取支付交易历史记录
     */
    Page<PaymentTransaction> getTransactionHistory(Long paymentId, Pageable pageable);

    /**
     * 更新支付状态
     */
    Payment updatePaymentStatus(Long paymentId, PaymentStatus status);

    /**
     * 验证支付签名
     */
    boolean verifyPaymentSignature(Map<String, String> params, String paymentMethod);

    /**
     * 计算支付手续费
     */
    BigDecimal calculatePaymentFee(BigDecimal amount, String paymentMethod);

    /**
     * 获取支付统计信息
     */
    Map<String, Object> getPaymentStatistics(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 处理支付回调
     */
    boolean handlePaymentWebhook(Map<String, Object> webhookData, String paymentMethod);

    /**
     * 根据ID获取支付记录
     */
    Payment getPaymentById(Long paymentId);

    /**
     * 根据订单ID获取支付记录
     */
    Payment getPaymentByOrderId(Long orderId);

    /**
     * 检查支付是否超时并处理
     */
    void processExpiredPayments();

    /**
     * 获取支付方式配置
     */
    Map<String, Object> getPaymentMethodConfig(String paymentMethod);

    /**
     * 取消支付
     */
    Payment cancelPayment(Long paymentId, String reason);

    /**
     * 获取支付详情
     */
    Payment getPaymentDetails(Long paymentId);

    /**
     * 根据外部交易ID获取支付记录
     */
    Payment getPaymentByExternalTransactionId(String externalTransactionId);
}
