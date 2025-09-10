package com.globalfashion.service.impl;

import com.globalfashion.entity.*;
import com.globalfashion.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * OrderServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;
    
    @Mock
    private OrderItemRepository orderItemRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private InventoryService inventoryService;
    
    @Mock
    private CouponService couponService;

    @InjectMocks
    private OrderServiceImpl orderService;

    private Order testOrder;
    private OrderItem testOrderItem;
    private User testUser;
    private Product testProduct;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .retailPrice(new BigDecimal("99.99"))
                .stockQuantity(10)
                .build();

        testOrderItem = OrderItem.builder()
                .id(1L)
                .productId(1L)
                .productName("Test Product")
                .quantity(2)
                .unitPrice(new BigDecimal("99.99"))
                .totalPrice(new BigDecimal("199.98"))
                .build();

        testOrder = Order.builder()
                .id(1L)
                .orderNumber("ORD-20240907-001")
                .userId(1L)
                .status(Order.OrderStatus.PENDING)
                .totalAmount(new BigDecimal("199.98"))
                .shippingAddress("Test Address")
                .orderItems(Arrays.asList(testOrderItem))
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateOrder_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(inventoryService.checkStock(1L, 2)).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(inventoryService.reserveStock(1L, 2)).thenReturn(true);

        // When
        Order result = orderService.createOrder(testOrder);

        // Then
        assertNotNull(result);
        assertEquals("ORD-20240907-001", result.getOrderNumber());
        assertEquals(Order.OrderStatus.PENDING, result.getStatus());
        verify(orderRepository).save(any(Order.class));
        verify(inventoryService).reserveStock(1L, 2);
    }

    @Test
    void testCreateOrder_InsufficientStock_ThrowsException() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(inventoryService.checkStock(1L, 2)).thenReturn(false);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> orderService.createOrder(testOrder));
        assertTrue(exception.getMessage().contains("库存不足"));
        
        verify(inventoryService, never()).reserveStock(any(), any());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void testGetOrderById_Success() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));

        // When
        Optional<Order> result = orderService.getOrderById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("ORD-20240907-001", result.get().getOrderNumber());
        verify(orderRepository).findById(1L);
    }

    @Test
    void testUpdateOrderStatus_Success() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);

        // When
        Order result = orderService.updateOrderStatus(1L, Order.OrderStatus.CONFIRMED);

        // Then
        assertNotNull(result);
        verify(orderRepository).findById(1L);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void testCancelOrder_Success() {
        // Given
        when(orderRepository.findById(1L)).thenReturn(Optional.of(testOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(testOrder);
        when(inventoryService.releaseStock(1L, 2)).thenReturn(true);

        // When
        orderService.cancelOrder(1L);

        // Then
        verify(orderRepository).findById(1L);
        verify(inventoryService).releaseStock(1L, 2);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void testGetOrdersByUser_Success() {
        // Given
        Page<Order> orderPage = new PageImpl<>(Arrays.asList(testOrder));
        when(orderRepository.findByUserIdOrderByCreatedAtDesc(eq(1L), any()))
                .thenReturn(orderPage);

        // When
        Page<Order> result = orderService.getOrdersByUser(1L, PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(orderRepository).findByUserIdOrderByCreatedAtDesc(eq(1L), any());
    }

    @Test
    void testCalculateOrderTotal_Success() {
        // When
        BigDecimal total = orderService.calculateOrderTotal(testOrder.getOrderItems());

        // Then
        assertEquals(new BigDecimal("199.98"), total);
    }

    @Test
    void testApplyCoupon_Success() {
        // Given
        Coupon coupon = Coupon.builder()
                .code("TEST10")
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("10"))
                .build();
        
        when(couponService.validateAndUseCoupon("TEST10", 1L, new BigDecimal("199.98")))
                .thenReturn(coupon);

        // When
        BigDecimal discountedTotal = orderService.applyCoupon(testOrder, "TEST10");

        // Then
        assertEquals(new BigDecimal("179.98"), discountedTotal);
        verify(couponService).validateAndUseCoupon("TEST10", 1L, new BigDecimal("199.98"));
    }
}