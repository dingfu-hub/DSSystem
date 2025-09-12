package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.dto.request.OrderCreateRequest;
import com.globalfashion.dto.request.OrderUpdateRequest;
import com.globalfashion.dto.response.OrderResponse;
import com.globalfashion.entity.Order;
import com.globalfashion.entity.Order.OrderStatus;
import com.globalfashion.entity.Order.PaymentStatus;
import com.globalfashion.entity.OrderItem;
import com.globalfashion.repository.OrderItemRepository;
import com.globalfashion.repository.OrderRepository;
import com.globalfashion.service.OrderService;

/**
 * 订单服务实现类
 *
 * @author GlobalFashion
 */
@Service
@Transactional
public class OrderServiceImpl implements OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private OrderItemRepository orderItemRepository;
    
    private static final AtomicLong orderNumberCounter = new AtomicLong(1);
    
    @Override
    public OrderResponse createOrder(Long userId, OrderCreateRequest request) {
        // 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNumber(generateOrderNumber());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);
        
        // 设置收货地址信息
        order.setShippingName(request.getShippingName());
        order.setShippingPhone(request.getShippingPhone());
        order.setShippingAddress(request.getShippingAddress());
        order.setShippingCity(request.getShippingCity());
        order.setShippingState(request.getShippingState());
        order.setShippingPostalCode(request.getShippingPostalCode());
        order.setShippingCountry(request.getShippingCountry());
        
        if (request.getNotes() != null) {
            order.setNotes(request.getNotes());
        }
        
        // 计算订单金额（简化版本）
        BigDecimal totalAmount = BigDecimal.ZERO;
        if (request.getOrderItems() != null) {
            for (var item : request.getOrderItems()) {
                // 这里应该根据商品ID查询价格，简化处理
                BigDecimal itemTotal = new BigDecimal("100.00").multiply(new BigDecimal(item.getQuantity()));
                totalAmount = totalAmount.add(itemTotal);
            }
        }
        order.setTotalAmount(totalAmount);
        
        order = orderRepository.save(order);
        
        // 保存订单项（简化版本）
        if (request.getOrderItems() != null) {
            for (var itemRequest : request.getOrderItems()) {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrderId(order.getId());
                orderItem.setProductId(itemRequest.getProductId());
                orderItem.setQuantity(itemRequest.getQuantity());
                orderItem.setUnitPrice(new BigDecimal("100.00"));
                orderItem.setSubtotal(new BigDecimal("100.00").multiply(new BigDecimal(itemRequest.getQuantity())));
                orderItemRepository.save(orderItem);
            }
        }
        
        return convertToOrderResponse(order);
    }
    
    @Override
    public OrderResponse updateOrder(Long id, OrderUpdateRequest request) {
        Order order = getOrderEntityById(id);
        
        if (request.getOrderStatus() != null) {
            order.setOrderStatus(request.getOrderStatus());
        }
        if (request.getNotes() != null) {
            order.setNotes(request.getNotes());
        }
        if (request.getShippingCompany() != null) {
            order.setShippingCompany(request.getShippingCompany());
        }
        if (request.getTrackingNumber() != null) {
            order.setTrackingNumber(request.getTrackingNumber());
        }
        if (request.getCancelReason() != null) {
            order.setCancelReason(request.getCancelReason());
        }
        
        order = orderRepository.save(order);
        return convertToOrderResponse(order);
    }
    
    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long id) {
        Order order = getOrderEntityById(id);
        return convertToOrderResponse(order);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Order getOrderEntityById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("订单不存在: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new BusinessException("订单不存在: " + orderNumber));
        return convertToOrderResponse(order);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getUserOrders(Long userId, OrderStatus orderStatus, Pageable pageable) {
        Page<Order> orders;
        if (orderStatus != null) {
            orders = orderRepository.findByUserIdAndOrderStatusOrderByCreatedAtDesc(userId, orderStatus, pageable);
        } else {
            orders = orderRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        }
        return orders.map(this::convertToOrderResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getOrdersByStatus(OrderStatus orderStatus, Pageable pageable) {
        Page<Order> orders = orderRepository.findByOrderStatusOrderByCreatedAtDesc(orderStatus, pageable);
        return orders.map(this::convertToOrderResponse);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        Page<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc(pageable);
        return orders.map(this::convertToOrderResponse);
    }
    
    @Override
    public OrderResponse cancelOrder(Long id, String reason) {
        Order order = getOrderEntityById(id);
        
        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new BusinessException("订单已经被取消");
        }
        if (order.getOrderStatus() == OrderStatus.COMPLETED) {
            throw new BusinessException("已完成的订单无法取消");
        }
        
        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setCancelReason(reason);
        order.setCancelledAt(LocalDateTime.now());
        
        order = orderRepository.save(order);
        return convertToOrderResponse(order);
    }
    
    @Override
    public OrderResponse payOrder(Long id, String paymentMethod, String transactionId) {
        Order order = getOrderEntityById(id);
        
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new BusinessException("订单已经支付");
        }
        
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentTransactionId(transactionId);
        order.setPaymentTime(LocalDateTime.now());
        order.setOrderStatus(OrderStatus.CONFIRMED);
        
        order = orderRepository.save(order);
        return convertToOrderResponse(order);
    }
    
    @Override
    public OrderResponse shipOrder(Long id, String shippingCompany, String trackingNumber) {
        Order order = getOrderEntityById(id);
        
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new BusinessException("未支付的订单无法发货");
        }
        
        order.setOrderStatus(OrderStatus.SHIPPED);
        order.setShippingCompany(shippingCompany);
        order.setTrackingNumber(trackingNumber);
        order.setShippedAt(LocalDateTime.now());
        
        order = orderRepository.save(order);
        return convertToOrderResponse(order);
    }
    
    @Override
    public OrderResponse confirmDelivery(Long id) {
        Order order = getOrderEntityById(id);
        
        if (order.getOrderStatus() != OrderStatus.SHIPPED) {
            throw new BusinessException("只有已发货的订单才能确认收货");
        }
        
        order.setOrderStatus(OrderStatus.COMPLETED);
        order.setCompletedAt(LocalDateTime.now());
        
        order = orderRepository.save(order);
        return convertToOrderResponse(order);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<OrderResponse> searchOrders(Long userId, OrderStatus orderStatus,
            PaymentStatus paymentStatus, LocalDateTime startTime,
            LocalDateTime endTime, String keyword, Pageable pageable) {
        // 简化实现，使用基本查询
        Page<Order> orders = orderRepository.findAllByOrderByCreatedAtDesc(pageable);
        return orders.map(this::convertToOrderResponse);
    }
    
    @Override
    public void deleteOrder(Long id) {
        Order order = getOrderEntityById(id);
        orderRepository.delete(order);
    }
    
    @Override
    public void deleteOrders(List<Long> ids) {
        orderRepository.deleteAllById(ids);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countUserOrders(Long userId) {
        return orderRepository.countByUserId(userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getUserTotalSpent(Long userId) {
        BigDecimal total = orderRepository.sumTotalAmountByUserIdAndPaymentStatus(userId, PaymentStatus.PAID);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    @Override
    public void autoCancelTimeoutOrders() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
        List<Order> expiredOrders = orderRepository.findExpiredUnpaidOrders(cutoffTime);
        
        for (Order order : expiredOrders) {
            order.setOrderStatus(OrderStatus.CANCELLED);
            order.setCancelReason("超时未支付自动取消");
            order.setCancelledAt(LocalDateTime.now());
            orderRepository.save(order);
        }
    }
    
    @Override
    public void autoConfirmDelivery() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(7);
        List<Order> shippedOrders = orderRepository.findOrdersShippedBefore(cutoffTime);
        
        for (Order order : shippedOrders) {
            order.setOrderStatus(OrderStatus.COMPLETED);
            order.setCompletedAt(LocalDateTime.now());
            orderRepository.save(order);
        }
    }
    
    @Override
    public String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        long counter = orderNumberCounter.getAndIncrement();
        return String.format("ORD%s%03d", timestamp, counter % 1000);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isOrderBelongsToUser(Long orderId, Long userId) {
        Optional<Order> order = orderRepository.findById(orderId);
        return order.isPresent() && order.get().getUserId().equals(userId);
    }
    
    // 辅助方法：转换为响应对象
    private OrderResponse convertToOrderResponse(Order order) {
        OrderResponse response = new OrderResponse();
        BeanUtils.copyProperties(order, response);
        
        // 设置枚举描述
        if (order.getOrderStatus() != null) {
            response.setOrderStatusDescription(order.getOrderStatus().name());
        }
        if (order.getPaymentStatus() != null) {
            response.setPaymentStatusDescription(order.getPaymentStatus().name());
        }
        
        // 获取订单项
        List<OrderItem> orderItems = orderItemRepository.findByOrderIdOrderByCreatedAt(order.getId());
        // 这里应该转换为OrderItemResponse，简化处理
        
        return response;
    }
}