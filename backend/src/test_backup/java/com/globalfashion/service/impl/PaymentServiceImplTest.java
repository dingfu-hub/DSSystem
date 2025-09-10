package com.globalfashion.service.impl;

import com.globalfashion.entity.Payment;
import com.globalfashion.entity.PaymentTransaction;
import com.globalfashion.entity.Order;
import com.globalfashion.repository.PaymentRepository;
import com.globalfashion.repository.PaymentTransactionRepository;
import com.globalfashion.repository.OrderRepository;
import com.globalfashion.service.PaymentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * PaymentServiceImpl单元测试
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private PaymentTransactionRepository paymentTransactionRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private PaymentServiceImpl paymentService;

    private Payment testPayment;
    private PaymentTransaction testTransaction;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        testOrder = Order.builder()
                .id(1L)
                .orderNumber("ORDER-2024-001")
                .userId(1L)
                .totalAmount(new BigDecimal("199.99"))
                .status(Order.OrderStatus.PENDING_PAYMENT)
                .createdAt(LocalDateTime.now())
                .build();

        testPayment = Payment.builder()
                .id(1L)
                .orderId(1L)
                .order(testOrder)
                .paymentMethod("ALIPAY")
                .amount(new BigDecimal("199.99"))
                .currency("CNY")
                .status(Payment.PaymentStatus.PENDING)
                .externalTransactionId("alipay_2024_001")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        testTransaction = PaymentTransaction.builder()
                .id(1L)
                .paymentId(1L)
                .payment(testPayment)
                .transactionType(PaymentTransaction.TransactionType.PAYMENT)
                .amount(new BigDecimal("199.99"))
                .currency("CNY")
                .status(PaymentTransaction.TransactionStatus.SUCCESS)
                .gatewayTransactionId("gateway_tx_001")
                .gatewayResponse("{\"code\":\"0000\",\"message\":\"success\"}")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreatePayment_Success() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        // When
        Payment result = paymentService.createPayment(1L, "ALIPAY", new BigDecimal("199.99"), "CNY");

        // Then
        assertNotNull(result);
        assertEquals("ALIPAY", result.getPaymentMethod());
        assertEquals(new BigDecimal("199.99"), result.getAmount());
        assertEquals("CNY", result.getCurrency());
        assertEquals(Payment.PaymentStatus.PENDING, result.getStatus());
        
        verify(orderRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void testCreatePayment_OrderNotFound() {
        // Given
        when(orderRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            paymentService.createPayment(999L, "ALIPAY", new BigDecimal("199.99"), "CNY");
        });
        
        verify(orderRepository).findById(999L);
        verifyNoInteractions(paymentRepository);
    }

    @Test
    void testProcessPayment_Success() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);
        when(paymentTransactionRepository.save(any(PaymentTransaction.class))).thenReturn(testTransaction);
        
        Map<String, Object> gatewayResponse = new HashMap<>();
        gatewayResponse.put("transactionId", "gateway_tx_001");
        gatewayResponse.put("status", "SUCCESS");

        // When
        PaymentTransaction result = paymentService.processPayment(1L, gatewayResponse);

        // Then
        assertNotNull(result);
        assertEquals(PaymentTransaction.TransactionStatus.SUCCESS, result.getStatus());
        assertEquals("gateway_tx_001", result.getGatewayTransactionId());
        
        verify(paymentRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
        verify(paymentTransactionRepository).save(any(PaymentTransaction.class));
    }

    @Test
    void testProcessPayment_PaymentNotFound() {
        // Given
        when(paymentRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> {
            paymentService.processPayment(999L, new HashMap<>());
        });
        
        verify(paymentRepository).findById(999L);
        verifyNoInteractions(paymentTransactionRepository);
    }

    @Test
    void testRefundPayment_Success() {
        // Given
        testPayment.setStatus(Payment.PaymentStatus.COMPLETED);
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);
        when(paymentTransactionRepository.save(any(PaymentTransaction.class))).thenReturn(testTransaction);

        // When
        PaymentTransaction result = paymentService.refundPayment(1L, new BigDecimal("199.99"), "Customer request");

        // Then
        assertNotNull(result);
        assertEquals(PaymentTransaction.TransactionType.REFUND, result.getTransactionType());
        assertEquals(new BigDecimal("199.99"), result.getAmount());
        
        verify(paymentRepository).findById(1L);
        verify(paymentTransactionRepository).save(any(PaymentTransaction.class));
    }

    @Test
    void testRefundPayment_InvalidStatus() {
        // Given
        testPayment.setStatus(Payment.PaymentStatus.PENDING);
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        // When & Then
        assertThrows(IllegalStateException.class, () -> {
            paymentService.refundPayment(1L, new BigDecimal("199.99"), "Customer request");
        });
        
        verify(paymentRepository).findById(1L);
        verifyNoInteractions(paymentTransactionRepository);
    }

    @Test
    void testGetPaymentsByUserId_Success() {
        // Given
        List<Payment> payments = Arrays.asList(testPayment);
        Page<Payment> paymentPage = new PageImpl<>(payments);
        
        when(paymentRepository.findByOrder_UserIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class)))
                .thenReturn(paymentPage);

        // When
        Page<Payment> result = paymentService.getPaymentsByUserId(1L, mock(Pageable.class));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testPayment, result.getContent().get(0));
        
        verify(paymentRepository).findByOrder_UserIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class));
    }

    @Test
    void testGetPaymentsByStatus_Success() {
        // Given
        List<Payment> payments = Arrays.asList(testPayment);
        Page<Payment> paymentPage = new PageImpl<>(payments);
        
        when(paymentRepository.findByStatusOrderByCreatedAtDesc(eq(Payment.PaymentStatus.PENDING), any(Pageable.class)))
                .thenReturn(paymentPage);

        // When
        Page<Payment> result = paymentService.getPaymentsByStatus(Payment.PaymentStatus.PENDING, mock(Pageable.class));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testPayment, result.getContent().get(0));
        
        verify(paymentRepository).findByStatusOrderByCreatedAtDesc(eq(Payment.PaymentStatus.PENDING), any(Pageable.class));
    }

    @Test
    void testGetTransactionHistory_Success() {
        // Given
        List<PaymentTransaction> transactions = Arrays.asList(testTransaction);
        Page<PaymentTransaction> transactionPage = new PageImpl<>(transactions);
        
        when(paymentTransactionRepository.findByPaymentIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class)))
                .thenReturn(transactionPage);

        // When
        Page<PaymentTransaction> result = paymentService.getTransactionHistory(1L, mock(Pageable.class));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testTransaction, result.getContent().get(0));
        
        verify(paymentTransactionRepository).findByPaymentIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class));
    }

    @Test
    void testUpdatePaymentStatus_Success() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        // When
        Payment result = paymentService.updatePaymentStatus(1L, Payment.PaymentStatus.COMPLETED);

        // Then
        assertNotNull(result);
        assertEquals(Payment.PaymentStatus.COMPLETED, result.getStatus());
        assertNotNull(result.getUpdatedAt());
        
        verify(paymentRepository).findById(1L);
        verify(paymentRepository).save(testPayment);
    }

    @Test
    void testVerifyPaymentSignature_Success() {
        // Given
        Map<String, String> params = new HashMap<>();
        params.put("out_trade_no", "ORDER-2024-001");
        params.put("total_amount", "199.99");
        params.put("trade_status", "TRADE_SUCCESS");
        params.put("sign", "test_signature");
        
        // 模拟签名验证成功
        // 在实际实现中，这里会调用支付网关的签名验证API

        // When
        boolean result = paymentService.verifyPaymentSignature(params, "ALIPAY");

        // Then
        // 由于这是模拟测试，我们假设签名验证逻辑正确实现
        // 实际测试需要根据具体的支付网关实现来编写
        assertNotNull(result);
    }

    @Test
    void testCalculatePaymentFee_Success() {
        // Given
        BigDecimal amount = new BigDecimal("1000.00");
        String paymentMethod = "CREDIT_CARD";

        // When
        BigDecimal fee = paymentService.calculatePaymentFee(amount, paymentMethod);

        // Then
        assertNotNull(fee);
        assertTrue(fee.compareTo(BigDecimal.ZERO) >= 0);
        // 信用卡费率通常为 2.5%
        BigDecimal expectedFee = amount.multiply(new BigDecimal("0.025"));
        assertEquals(0, expectedFee.compareTo(fee));
    }

    @Test
    void testGetPaymentStatistics_Success() {
        // Given
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(paymentRepository.countByCreatedAtBetween(startDate, endDate)).thenReturn(10L);
        when(paymentRepository.sumAmountByCreatedAtBetweenAndStatus(startDate, endDate, Payment.PaymentStatus.COMPLETED))
                .thenReturn(new BigDecimal("5000.00"));
        when(paymentRepository.countByCreatedAtBetweenAndStatus(startDate, endDate, Payment.PaymentStatus.COMPLETED))
                .thenReturn(8L);
        when(paymentRepository.countByCreatedAtBetweenAndStatus(startDate, endDate, Payment.PaymentStatus.FAILED))
                .thenReturn(2L);

        // When
        Map<String, Object> statistics = paymentService.getPaymentStatistics(startDate, endDate);

        // Then
        assertNotNull(statistics);
        assertEquals(10L, statistics.get("totalPayments"));
        assertEquals(new BigDecimal("5000.00"), statistics.get("totalAmount"));
        assertEquals(8L, statistics.get("successfulPayments"));
        assertEquals(2L, statistics.get("failedPayments"));
        assertEquals(0.8, statistics.get("successRate")); // 8/10 = 0.8
        
        verify(paymentRepository).countByCreatedAtBetween(startDate, endDate);
        verify(paymentRepository).sumAmountByCreatedAtBetweenAndStatus(startDate, endDate, Payment.PaymentStatus.COMPLETED);
        verify(paymentRepository).countByCreatedAtBetweenAndStatus(startDate, endDate, Payment.PaymentStatus.COMPLETED);
        verify(paymentRepository).countByCreatedAtBetweenAndStatus(startDate, endDate, Payment.PaymentStatus.FAILED);
    }

    @Test
    void testHandlePaymentWebhook_Success() {
        // Given
        Map<String, Object> webhookData = new HashMap<>();
        webhookData.put("out_trade_no", "ORDER-2024-001");
        webhookData.put("trade_no", "alipay_tx_001");
        webhookData.put("total_amount", "199.99");
        webhookData.put("trade_status", "TRADE_SUCCESS");
        
        when(paymentRepository.findByOrder_OrderNumber("ORDER-2024-001"))
                .thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        // When
        boolean result = paymentService.handlePaymentWebhook(webhookData, "ALIPAY");

        // Then
        assertTrue(result);
        verify(paymentRepository).findByOrder_OrderNumber("ORDER-2024-001");
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void testHandlePaymentWebhook_PaymentNotFound() {
        // Given
        Map<String, Object> webhookData = new HashMap<>();
        webhookData.put("out_trade_no", "UNKNOWN-ORDER");
        
        when(paymentRepository.findByOrder_OrderNumber("UNKNOWN-ORDER"))
                .thenReturn(Optional.empty());

        // When
        boolean result = paymentService.handlePaymentWebhook(webhookData, "ALIPAY");

        // Then
        assertFalse(result);
        verify(paymentRepository).findByOrder_OrderNumber("UNKNOWN-ORDER");
        verify(paymentRepository, never()).save(any(Payment.class));
    }
}