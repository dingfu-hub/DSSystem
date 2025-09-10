package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.globalfashion.entity.Order;
import com.globalfashion.entity.Payment;
import com.globalfashion.entity.PaymentTransaction;
import com.globalfashion.repository.OrderRepository;
import com.globalfashion.repository.PaymentRepository;
import com.globalfashion.repository.PaymentTransactionRepository;

/**
 * PaymentServiceImpl单元测试
 * 测试支付服务的所有核心功能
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
                .orderNumber("ORD20240907001")
                .userId(100L)
                .totalAmount(new BigDecimal("299.99"))
                .orderStatus(Order.OrderStatus.PENDING)
                .build();
        testOrder.setId(1L);
        testOrder.setCreatedAt(LocalDateTime.now());

        testPayment = Payment.builder()
                .orderId(1L)
                .amount(new BigDecimal("299.99"))
                .currency("USD")
                .paymentMethod("STRIPE")
                .status(Payment.PaymentStatus.PENDING)
                .externalTransactionId("stripe_tx_123456")
                .build();
        testPayment.setId(1L);
        testPayment.setCreatedAt(LocalDateTime.now());

        testTransaction = PaymentTransaction.builder()
                .paymentId(1L)
                .transactionType(PaymentTransaction.TransactionType.PAYMENT)
                .amount(new BigDecimal("299.99"))
                .currency("USD")
                .status(PaymentTransaction.TransactionStatus.SUCCESS)
                .gatewayTransactionId("stripe_tx_123456")
                .gatewayResponse("{\"status\":\"success\"}")
                .build();
        testTransaction.setId(1L);
        testTransaction.setCreatedAt(LocalDateTime.now());
    }

    @Test
    void testCreatePayment_Success() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        // When
        Payment result = paymentService.createPayment(1L, "STRIPE", new BigDecimal("299.99"), "USD");

        // Then
        assertNotNull(result);
        assertEquals(new BigDecimal("299.99"), result.getAmount());
        assertEquals("STRIPE", result.getPaymentMethod());
        assertEquals("USD", result.getCurrency());
        assertEquals(Payment.PaymentStatus.PENDING, result.getStatus());
        
        verify(orderRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void testCreatePayment_OrderNotFound_ThrowsException() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, 
            () -> paymentService.createPayment(1L, "STRIPE", new BigDecimal("299.99"), "USD"));
        
        verify(orderRepository).findById(1L);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testProcessPayment_Success() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);
        when(paymentTransactionRepository.save(any(PaymentTransaction.class))).thenReturn(testTransaction);

        Map<String, Object> gatewayResponse = new HashMap<>();
        gatewayResponse.put("status", "success");
        gatewayResponse.put("transaction_id", "stripe_tx_123456");

        // When
        PaymentTransaction result = paymentService.processPayment(1L, gatewayResponse);

        // Then
        assertNotNull(result);
        assertEquals(PaymentTransaction.TransactionStatus.SUCCESS, result.getStatus());
        assertEquals("stripe_tx_123456", result.getGatewayTransactionId());
        
        verify(paymentRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
        verify(paymentTransactionRepository).save(any(PaymentTransaction.class));
    }

    @Test
    void testProcessPayment_PaymentNotFound_ThrowsException() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.empty());

        Map<String, Object> gatewayResponse = new HashMap<>();
        gatewayResponse.put("status", "success");

        // When & Then
        assertThrows(RuntimeException.class, 
            () -> paymentService.processPayment(1L, gatewayResponse));
        
        verify(paymentRepository).findById(1L);
        verify(paymentTransactionRepository, never()).save(any(PaymentTransaction.class));
    }

    @Test
    void testRefundPayment_Success() {
        // Given
        Payment paidPayment = Payment.builder()
                .orderId(1L)
                .amount(new BigDecimal("299.99"))
                .currency("USD")
                .paymentMethod("STRIPE")
                .status(Payment.PaymentStatus.COMPLETED)
                .externalTransactionId("stripe_tx_123456")
                .build();
        paidPayment.setId(1L);
        paidPayment.setCreatedAt(LocalDateTime.now());
        
        // 创建退款交易记录
        PaymentTransaction refundTransaction = PaymentTransaction.builder()
                .paymentId(1L)
                .transactionType(PaymentTransaction.TransactionType.REFUND)
                .amount(new BigDecimal("100.00"))
                .currency("USD")
                .status(PaymentTransaction.TransactionStatus.SUCCESS)
                .transactionNote("Customer request")
                .build();
        refundTransaction.setId(2L);
        
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(paidPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(paidPayment);
        when(paymentTransactionRepository.save(any(PaymentTransaction.class))).thenReturn(refundTransaction);

        // When
        PaymentTransaction result = paymentService.refundPayment(1L, new BigDecimal("100.00"), "Customer request");

        // Then
        assertNotNull(result);
        assertEquals(PaymentTransaction.TransactionType.REFUND, result.getTransactionType());
        assertEquals(new BigDecimal("100.00"), result.getAmount());
        
        verify(paymentRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
        verify(paymentTransactionRepository).save(any(PaymentTransaction.class));
    }

    @Test
    void testRefundPayment_PaymentNotCompleted_ThrowsException() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        // When & Then
        assertThrows(RuntimeException.class, 
            () -> paymentService.refundPayment(1L, new BigDecimal("100.00"), "Customer request"));
        
        verify(paymentRepository).findById(1L);
        verify(paymentTransactionRepository, never()).save(any(PaymentTransaction.class));
    }

    @Test
    void testGetPaymentsByUserId_Success() {
        // Given
        List<Payment> payments = Arrays.asList(testPayment);
        Page<Payment> paymentPage = new PageImpl<>(payments);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(paymentRepository.findByOrder_UserIdOrderByCreatedAtDesc(100L, pageable))
            .thenReturn(paymentPage);

        // When
        Page<Payment> result = paymentService.getPaymentsByUserId(100L, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testPayment.getId(), result.getContent().get(0).getId());
        
        verify(paymentRepository).findByOrder_UserIdOrderByCreatedAtDesc(100L, pageable);
    }

    @Test
    void testGetPaymentsByStatus_Success() {
        // Given
        List<Payment> payments = Arrays.asList(testPayment);
        Page<Payment> paymentPage = new PageImpl<>(payments);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(paymentRepository.findByStatusOrderByCreatedAtDesc(Payment.PaymentStatus.PENDING, pageable))
            .thenReturn(paymentPage);

        // When
        Page<Payment> result = paymentService.getPaymentsByStatus(Payment.PaymentStatus.PENDING, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(Payment.PaymentStatus.PENDING, result.getContent().get(0).getStatus());
        
        verify(paymentRepository).findByStatusOrderByCreatedAtDesc(Payment.PaymentStatus.PENDING, pageable);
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
        verify(paymentRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void testUpdatePaymentStatus_PaymentNotFound_ThrowsException() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, 
            () -> paymentService.updatePaymentStatus(1L, Payment.PaymentStatus.COMPLETED));
        
        verify(paymentRepository).findById(1L);
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testVerifyPaymentSignature_ValidSignature_ReturnsTrue() {
        // Given
        Map<String, String> params = new HashMap<>();
        params.put("amount", "299.99");
        params.put("currency", "USD");
        params.put("signature", "valid_signature");

        // When - 使用支持的支付方式
        boolean result = paymentService.verifyPaymentSignature(params, "ALIPAY");

        // Then
        assertTrue(result);
    }

    @Test
    void testCalculatePaymentFee_Success() {
        // Given
        BigDecimal amount = new BigDecimal("100.00");
        String paymentMethod = "STRIPE";

        // When
        BigDecimal fee = paymentService.calculatePaymentFee(amount, paymentMethod);

        // Then
        assertNotNull(fee);
        assertTrue(fee.compareTo(BigDecimal.ZERO) >= 0);
    }

    @Test
    void testGetPaymentStatistics_Success() {
        // Given
        LocalDateTime startDate = LocalDateTime.now().minusDays(30);
        LocalDateTime endDate = LocalDateTime.now();
        
        when(paymentRepository.countByCreatedAtBetween(startDate, endDate)).thenReturn(100L);
        when(paymentRepository.sumAmountByCreatedAtBetweenAndStatus(
            startDate, endDate, Payment.PaymentStatus.COMPLETED)).thenReturn(new BigDecimal("10000.00"));

        // When
        Map<String, Object> result = paymentService.getPaymentStatistics(startDate, endDate);

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("totalPayments"));
        assertTrue(result.containsKey("totalAmount"));
        
        verify(paymentRepository).countByCreatedAtBetween(startDate, endDate);
    }

    @Test
    void testHandlePaymentWebhook_Success() {
        // Given
        Map<String, Object> webhookData = new HashMap<>();
        webhookData.put("out_trade_no", "ORDER_123456"); // 使用正确的字段名
        webhookData.put("trade_no", "stripe_tx_123456");
        webhookData.put("trade_status", "TRADE_SUCCESS"); // 使用正确的状态值

        when(paymentRepository.findByOrder_OrderNumber("ORDER_123456"))
            .thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        // When
        boolean result = paymentService.handlePaymentWebhook(webhookData, "ALIPAY");

        // Then
        assertTrue(result);
        verify(paymentRepository).findByOrder_OrderNumber("ORDER_123456");
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void testGetPaymentById_Success() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));

        // When
        Payment result = paymentService.getPaymentById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        
        verify(paymentRepository).findById(1L);
    }

    @Test
    void testGetPaymentById_NotFound_ThrowsException() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(RuntimeException.class, () -> paymentService.getPaymentById(1L));
        
        verify(paymentRepository).findById(1L);
    }

    @Test
    void testGetPaymentByOrderId_Success() {
        // Given
        when(paymentRepository.findByOrderId(1L)).thenReturn(Optional.of(testPayment));

        // When
        Payment result = paymentService.getPaymentByOrderId(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getOrderId());
        
        verify(paymentRepository).findByOrderId(1L);
    }

    @Test
    void testCancelPayment_Success() {
        // Given
        when(paymentRepository.findById(1L)).thenReturn(Optional.of(testPayment));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        // When
        Payment result = paymentService.cancelPayment(1L, "User cancelled");

        // Then
        assertNotNull(result);
        verify(paymentRepository).findById(1L);
        verify(paymentRepository).save(any(Payment.class));
    }

    @Test
    void testGetPaymentMethodConfig_Success() {
        // Given
        String paymentMethod = "ALIPAY"; // 使用支持的支付方式

        // When
        Map<String, Object> result = paymentService.getPaymentMethodConfig(paymentMethod);

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("enabled"));
        assertTrue((Boolean) result.get("enabled")); // 检查enabled是true
        assertEquals("支付宝", result.get("name"));
    }

    @Test
    void testProcessExpiredPayments_Success() {
        // Given
        List<Payment> expiredPayments = Arrays.asList(testPayment);
        when(paymentRepository.findExpiredPayments(any(Payment.PaymentStatus.class), any(LocalDateTime.class), any(Pageable.class)))
            .thenReturn(new PageImpl<>(expiredPayments));
        when(paymentRepository.save(any(Payment.class))).thenReturn(testPayment);

        // When
        paymentService.processExpiredPayments();

        // Then
        verify(paymentRepository).findExpiredPayments(any(Payment.PaymentStatus.class), any(LocalDateTime.class), any(Pageable.class));
        verify(paymentRepository, times(1)).save(any(Payment.class));
    }

    @Test
    void testGetTransactionHistory_Success() {
        // Given
        List<PaymentTransaction> transactions = Arrays.asList(testTransaction);
        Page<PaymentTransaction> transactionPage = new PageImpl<>(transactions);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(paymentTransactionRepository.findByPaymentIdOrderByCreatedAtDesc(1L, pageable))
            .thenReturn(transactionPage);

        // When
        Page<PaymentTransaction> result = paymentService.getTransactionHistory(1L, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals(testTransaction.getId(), result.getContent().get(0).getId());
        
        verify(paymentTransactionRepository).findByPaymentIdOrderByCreatedAtDesc(1L, pageable);
    }
}