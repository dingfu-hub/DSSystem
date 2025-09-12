package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.common.exception.DataNotFoundException;
import com.globalfashion.entity.Payment;
import com.globalfashion.entity.Payment.PaymentStatus;
import com.globalfashion.entity.PaymentTransaction;
import com.globalfashion.entity.PaymentTransaction.TransactionStatus;
import com.globalfashion.entity.PaymentTransaction.TransactionType;
import com.globalfashion.repository.OrderRepository;
import com.globalfashion.repository.PaymentRepository;
import com.globalfashion.repository.PaymentTransactionRepository;
import com.globalfashion.service.PaymentService;

/**
 * 支付服务实现类
 *
 * @author GlobalFashion
 */
@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PaymentTransactionRepository paymentTransactionRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public Payment createPayment(Long orderId, String paymentMethod, BigDecimal amount, String currency) {
        // 验证订单是否存在且状态正确
        var order = orderRepository.findById(orderId)
                .orElseThrow(() -> new DataNotFoundException("订单不存在"));

        if (order.getOrderStatus() != com.globalfashion.entity.Order.OrderStatus.PENDING) {
            throw new BusinessException("订单状态不正确，无法创建支付");
        }

        // 验证支付金额是否与订单金额一致
        if (amount.compareTo(order.getTotalAmount()) != 0) {
            throw new BusinessException("支付金额与订单金额不一致");
        }

        // 检查是否已存在支付记录
        if (paymentRepository.existsByOrderId(orderId)) {
            throw new BusinessException("订单已存在支付记录");
        }

        // 计算手续费
        BigDecimal fee = calculatePaymentFee(amount, paymentMethod);
        System.out.println("DEBUG: 计算的手续费: " + fee);

        // 使用Builder模式创建支付记录
        Payment payment;
        try {
            payment = Payment.builder()
                    .orderId(orderId)
                    .paymentMethod(paymentMethod)
                    .amount(amount)
                    .currency(currency)
                    .status(PaymentStatus.PENDING)
                    .fee(fee)
                    .expiredAt(LocalDateTime.now().plusMinutes(30)) // 30分钟过期
                    .build();
            System.out.println("DEBUG: Payment对象创建成功");
        } catch (Exception e) {
            System.out.println("DEBUG: Payment对象创建失败: " + e.getMessage());
            throw e;
        }

        return paymentRepository.save(payment);
    }

    @Override
    public PaymentTransaction processPayment(Long paymentId, Map<String, Object> gatewayResponse) {
        // 获取支付记录
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new DataNotFoundException("支付记录不存在"));

        // 验证支付状态
        if (!PaymentStatus.PENDING.equals(payment.getStatus())) {
            throw new BusinessException("支付状态不正确，无法处理");
        }

        // 从网关响应中提取信息
        String gatewayTransactionId = (String) gatewayResponse.get("transactionId");
        String status = (String) gatewayResponse.get("status");
        String responseStr = gatewayResponse.toString();

        // 创建交易记录 - 使用分步调用
        PaymentTransaction transaction = new PaymentTransaction();
        transaction.setPaymentId(paymentId);
        transaction.setTransactionType(TransactionType.PAYMENT);
        transaction.setAmount(payment.getAmount());
        transaction.setCurrency(payment.getCurrency());
        transaction.setGatewayTransactionId(gatewayTransactionId);
        transaction.setGatewayResponse(responseStr);

        // 根据网关响应更新状态
        if ("SUCCESS".equals(status)) {
            transaction.setStatus(TransactionStatus.SUCCESS);
            payment.markAsCompleted(gatewayTransactionId, responseStr);
        } else {
            transaction.setStatus(TransactionStatus.FAILED);
            payment.markAsFailed(responseStr);
        }

        // 保存记录
        paymentRepository.save(payment);
        return paymentTransactionRepository.save(transaction);
    }

    @Override
    public PaymentTransaction refundPayment(Long paymentId, BigDecimal refundAmount, String reason) {
        // 获取支付记录
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new DataNotFoundException("支付记录不存在"));

        // 验证是否可以退款
        if (!payment.canRefund()) {
            throw new IllegalStateException("该支付记录不支持退款");
        }

        // 验证退款金额
        if (refundAmount.compareTo(payment.getAmount()) > 0) {
            throw new BusinessException("退款金额不能超过原支付金额");
        }

        // 创建退款交易记录 - 使用分步调用
        PaymentTransaction refundTransaction = new PaymentTransaction();
        refundTransaction.setPaymentId(paymentId);
        refundTransaction.setTransactionType(TransactionType.REFUND);
        refundTransaction.setAmount(refundAmount);
        refundTransaction.setCurrency(payment.getCurrency());
        refundTransaction.setStatus(TransactionStatus.SUCCESS);
        refundTransaction.setTransactionNote(reason);

        // 更新支付状态
        if (refundAmount.compareTo(payment.getAmount()) == 0) {
            payment.setStatus(PaymentStatus.REFUNDED);
        } else {
            payment.setStatus(PaymentStatus.PARTIAL_REFUNDED);
        }

        paymentRepository.save(payment);
        return paymentTransactionRepository.save(refundTransaction);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Payment> getPaymentsByUserId(Long userId, Pageable pageable) {
        return paymentRepository.findByOrder_UserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Payment> getPaymentsByStatus(PaymentStatus status, Pageable pageable) {
        return paymentRepository.findByStatusOrderByCreatedAtDesc(status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PaymentTransaction> getTransactionHistory(Long paymentId, Pageable pageable) {
        return paymentTransactionRepository.findByPaymentIdOrderByCreatedAtDesc(paymentId, pageable);
    }

    @Override
    public Payment updatePaymentStatus(Long paymentId, PaymentStatus status) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new DataNotFoundException("支付记录不存在"));

        payment.setStatus(status);
        payment.setUpdatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verifyPaymentSignature(Map<String, String> params, String paymentMethod) {
        // 根据不同支付方式实现签名验证逻辑
        // 这里是简化实现，实际应该调用对应支付网关的签名验证API
        switch (paymentMethod) {
            case "ALIPAY":
                return verifyAlipaySignature(params);
            case "WECHAT_PAY":
                return verifyWechatSignature(params);
            case "CREDIT_CARD":
                return verifyCreditCardSignature(params);
            default:
                return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculatePaymentFee(BigDecimal amount, String paymentMethod) {
        // 根据支付方式计算手续费
        BigDecimal feeRate;
        switch (paymentMethod) {
            case "ALIPAY":
                feeRate = new BigDecimal("0.006"); // 0.6%
                break;
            case "WECHAT_PAY":
                feeRate = new BigDecimal("0.006"); // 0.6%
                break;
            case "CREDIT_CARD":
                feeRate = new BigDecimal("0.025"); // 2.5%
                break;
            case "BANK_TRANSFER":
                feeRate = new BigDecimal("0.001"); // 0.1%
                break;
            default:
                feeRate = new BigDecimal("0.01"); // 默认1%
        }

        return amount.multiply(feeRate).setScale(2, java.math.RoundingMode.HALF_UP);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPaymentStatistics(LocalDateTime startDate, LocalDateTime endDate) {
        Map<String, Object> statistics = new HashMap<>();

        // 总支付数量
        Long totalPayments = paymentRepository.countByCreatedAtBetween(startDate, endDate);
        statistics.put("totalPayments", totalPayments);

        // 成功支付金额
        BigDecimal totalAmount = paymentRepository.sumAmountByCreatedAtBetweenAndStatus(
                startDate, endDate, PaymentStatus.COMPLETED);
        statistics.put("totalAmount", totalAmount != null ? totalAmount : BigDecimal.ZERO);

        // 成功支付数量
        Long successfulPayments = paymentRepository.countByCreatedAtBetweenAndStatus(
                startDate, endDate, PaymentStatus.COMPLETED);
        statistics.put("successfulPayments", successfulPayments);

        // 失败支付数量
        Long failedPayments = paymentRepository.countByCreatedAtBetweenAndStatus(
                startDate, endDate, PaymentStatus.FAILED);
        statistics.put("failedPayments", failedPayments);

        // 成功率
        double successRate = totalPayments > 0 ? (double) successfulPayments / totalPayments : 0.0;
        statistics.put("successRate", successRate);

        return statistics;
    }

    @Override
    public boolean handlePaymentWebhook(Map<String, Object> webhookData, String paymentMethod) {
        try {
            // 根据支付方式解析回调数据
            String orderNumber = (String) webhookData.get("out_trade_no");
            String tradeNo = (String) webhookData.get("trade_no");
            String tradeStatus = (String) webhookData.get("trade_status");

            // 查找对应的支付记录
            Optional<Payment> paymentOpt = paymentRepository.findByOrder_OrderNumber(orderNumber);
            if (paymentOpt.isEmpty()) {
                return false;
            }

            Payment payment = paymentOpt.get();

            // 根据交易状态更新支付状态
            if ("TRADE_SUCCESS".equals(tradeStatus)) {
                payment.markAsCompleted(tradeNo, webhookData.toString());
            } else if ("TRADE_CLOSED".equals(tradeStatus)) {
                payment.markAsFailed(webhookData.toString());
            }

            paymentRepository.save(payment);
            return true;
        } catch (Exception e) {
            // 记录日志
            return false;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentById(Long paymentId) {
        return paymentRepository.findById(paymentId)
                .orElseThrow(() -> new DataNotFoundException("支付记录不存在"));
    }

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new DataNotFoundException("订单支付记录不存在"));
    }

    @Override
    public void processExpiredPayments() {
        LocalDateTime currentTime = LocalDateTime.now();
        Page<Payment> expiredPayments = paymentRepository.findExpiredPayments(
                PaymentStatus.PENDING, currentTime, Pageable.unpaged());

        for (Payment payment : expiredPayments.getContent()) {
            payment.setStatus(PaymentStatus.CANCELLED);
            payment.setPaymentNote("支付超时自动取消");
            paymentRepository.save(payment);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPaymentMethodConfig(String paymentMethod) {
        Map<String, Object> config = new HashMap<>();

        switch (paymentMethod) {
            case "ALIPAY":
                config.put("name", "支付宝");
                config.put("icon", "alipay.png");
                config.put("feeRate", "0.6%");
                config.put("enabled", true);
                break;
            case "WECHAT_PAY":
                config.put("name", "微信支付");
                config.put("icon", "wechat.png");
                config.put("feeRate", "0.6%");
                config.put("enabled", true);
                break;
            case "CREDIT_CARD":
                config.put("name", "信用卡");
                config.put("icon", "creditcard.png");
                config.put("feeRate", "2.5%");
                config.put("enabled", true);
                break;
            default:
                config.put("enabled", false);
        }

        return config;
    }

    @Override
    public Payment cancelPayment(Long paymentId, String reason) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new DataNotFoundException("支付记录不存在"));

        if (!PaymentStatus.PENDING.equals(payment.getStatus())) {
            throw new BusinessException("只能取消待支付状态的支付记录");
        }

        payment.setStatus(PaymentStatus.CANCELLED);
        payment.setPaymentNote(reason);
        payment.setUpdatedAt(LocalDateTime.now());

        return paymentRepository.save(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentDetails(Long paymentId) {
        return getPaymentById(paymentId);
    }

    @Override
    @Transactional(readOnly = true)
    public Payment getPaymentByExternalTransactionId(String externalTransactionId) {
        return paymentRepository.findByExternalTransactionId(externalTransactionId)
                .orElseThrow(() -> new DataNotFoundException("支付记录不存在"));
    }

    // 私有辅助方法
    private boolean verifyAlipaySignature(Map<String, String> params) {
        // 支付宝签名验证逻辑
        // 实际实现需要调用支付宝SDK
        return true; // 简化实现
    }

    private boolean verifyWechatSignature(Map<String, String> params) {
        // 微信支付签名验证逻辑
        // 实际实现需要调用微信支付SDK
        return true; // 简化实现
    }

    private boolean verifyCreditCardSignature(Map<String, String> params) {
        // 信用卡支付签名验证逻辑
        // 实际实现需要调用信用卡支付网关SDK
        return true; // 简化实现
    }
}
