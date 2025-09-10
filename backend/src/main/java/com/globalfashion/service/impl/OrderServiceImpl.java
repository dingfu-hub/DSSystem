package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.common.converter.EntityDtoConverter;
import com.globalfashion.dto.request.OrderCreateRequest;
import com.globalfashion.dto.request.OrderUpdateRequest;
import com.globalfashion.dto.response.OrderResponse;
import com.globalfashion.entity.Order;
import com.globalfashion.entity.Order.OrderStatus;
import com.globalfashion.entity.Order.PaymentStatus;
import com.globalfashion.entity.OrderItem;
import com.globalfashion.entity.Product;
import com.globalfashion.exception.BusinessException;
import com.globalfashion.repository.OrderItemRepository;
import com.globalfashion.repository.OrderRepository;
import com.globalfashion.service.OrderService;
import com.globalfashion.service.ProductService;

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

    @Autowired
    private ProductService productService;

    @Autowired
    private EntityDtoConverter entityDtoConverter;

    @Override
    public OrderResponse createOrder(Long userId, OrderCreateRequest request) {
        // 生成订单号
        String orderNumber = generateOrderNumber();

        // 创建订单主体
        Order order = new Order()
                .setOrderNumber(orderNumber)
                .setUserId(userId)
                .setOrderStatus(OrderStatus.PENDING)
                .setPaymentStatus(PaymentStatus.PENDING)
                .setTotalAmount(BigDecimal.ZERO)
                .setDiscountAmount(BigDecimal.ZERO)
                .setShippingFee(BigDecimal.ZERO)
                .setCouponCode(request.getCouponCode())
                .setNotes(request.getNotes())
                .setShippingName(request.getShippingName())
                .setShippingPhone(request.getShippingPhone())
                .setShippingAddress(request.getShippingAddress())
                .setShippingPostalCode(request.getShippingPostalCode())
                .setShippingCountry(request.getShippingCountry())
                .setShippingState(request.getShippingState())
                .setShippingCity(request.getShippingCity());

        // 保存订单主体
        order = orderRepository.save(order);

        // 计算订单总金额并创建订单项
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderCreateRequest.OrderItemRequest itemRequest : request.getOrderItems()) {
            // 获取产品信息
            Product product = productService.getProductEntityById(itemRequest.getProductId());
            if (product == null) {
                throw new BusinessException("产品不存在: " + itemRequest.getProductId());
            }

            // 检查库存
            if (product.getStockQuantity() == null || product.getStockQuantity() < itemRequest.getQuantity()) {
                throw new BusinessException("产品库存不足: " + product.getName());
            }

            // 检查产品是否激活
            if (!product.getIsActive()) {
                throw new BusinessException("产品已下架: " + product.getName());
            }

            // 创建订单项
            OrderItem orderItem = new OrderItem()
                    .setOrderId(order.getId())
                    .setProductId(product.getId())
                    .setProductName(product.getName())
                    .setProductSku(product.getSku())
                    .setProductImage(product.getMainImage())
                    .setUnitPrice(product.getPrice())
                    .setQuantity(itemRequest.getQuantity())
                    .setSpecifications(itemRequest.getSpecifications())
                    .setNotes(itemRequest.getNotes());

            // 计算小计
            orderItem.calculateSubtotal();
            totalAmount = totalAmount.add(orderItem.getSubtotal());

            // 保存订单项
            orderItemRepository.save(orderItem);

            // 减少库存
            product.decreaseStock(itemRequest.getQuantity());
            productService.updateProductEntity(product);
        }

        // 计算运费（这里简化处理，实际应该根据地址和重量计算）
        BigDecimal shippingFee = calculateShippingFee(totalAmount, request.getShippingCountry());

        // 应用优惠券折扣（这里简化处理）
        BigDecimal discountAmount = calculateDiscount(totalAmount, request.getCouponCode());

        // 更新订单总金额
        order.setTotalAmount(totalAmount)
                .setShippingFee(shippingFee)
                .setDiscountAmount(discountAmount);
        order.calculatePaidAmount();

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
    public OrderResponse getOrderByNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new BusinessException("订单不存在: " + orderNumber));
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
    public OrderResponse cancelOrder(Long id, String reason) {
        Order order = getOrderEntityById(id);

        if (!order.canCancel()) {
            throw new BusinessException("订单当前状态不允许取消");
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setCancelledTime(LocalDateTime.now());
        order.setCancelReason(reason);

        // 恢复库存
        List<OrderItem> orderItems = orderItemRepository.findByOrderIdOrderByCreatedAt(order.getId());
        for (OrderItem item : orderItems) {
            Product product = productService.getProductEntityById(item.getProductId());
            if (product != null) {
                product.increaseStock(item.getQuantity());
                productService.updateProductEntity(product);
            }
        }

        order = orderRepository.save(order);
        return convertToOrderResponse(order);
    }

    @Override
    public OrderResponse payOrder(Long id, String paymentMethod, String transactionId) {
        Order order = getOrderEntityById(id);

        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new BusinessException("订单状态不正确，无法支付");
        }

        order.setOrderStatus(OrderStatus.PAID);
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setPaymentMethod(paymentMethod);
        order.setPaymentTransactionId(transactionId);
        order.setPaymentTime(LocalDateTime.now());

        order = orderRepository.save(order);
        return convertToOrderResponse(order);
    }

    @Override
    public OrderResponse shipOrder(Long id, String shippingCompany, String trackingNumber) {
        Order order = getOrderEntityById(id);

        if (!order.canShip()) {
            throw new BusinessException("订单当前状态不允许发货");
        }

        order.setOrderStatus(OrderStatus.SHIPPED);
        order.setShippingCompany(shippingCompany);
        order.setTrackingNumber(trackingNumber);
        order.setShippedTime(LocalDateTime.now());

        order = orderRepository.save(order);
        return convertToOrderResponse(order);
    }

    @Override
    public OrderResponse confirmDelivery(Long id) {
        Order order = getOrderEntityById(id);

        if (order.getOrderStatus() != OrderStatus.SHIPPED) {
            throw new BusinessException("订单状态不正确，无法确认收货");
        }

        order.setOrderStatus(OrderStatus.DELIVERED);
        order.setDeliveredTime(LocalDateTime.now());

        // 增加产品销量
        List<OrderItem> orderItems = orderItemRepository.findByOrderIdOrderByCreatedAt(order.getId());
        for (OrderItem item : orderItems) {
            Product product = productService.getProductEntityById(item.getProductId());
            if (product != null) {
                product.increaseSalesCount(item.getQuantity());
                productService.updateProductEntity(product);
            }
        }

        order = orderRepository.save(order);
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
    public Page<OrderResponse> getAllOrders(Pageable pageable) {
        Page<Order> orders = orderRepository.findAll(pageable);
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
    public Page<OrderResponse> searchOrders(Long userId, OrderStatus orderStatus,
            PaymentStatus paymentStatus, LocalDateTime startTime,
            LocalDateTime endTime, String keyword, Pageable pageable) {
        Page<Order> orders = orderRepository.searchOrders(userId, orderStatus, paymentStatus,
                startTime, endTime, keyword, pageable);
        return orders.map(this::convertToOrderResponse);
    }

    @Override
    public void deleteOrder(Long id) {
        Order order = getOrderEntityById(id);

        // 删除订单项
        orderItemRepository.deleteByOrderId(id);

        // 删除订单
        orderRepository.delete(order);
    }

    @Override
    public void deleteOrders(List<Long> ids) {
        for (Long id : ids) {
            deleteOrder(id);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long countUserOrders(Long userId) {
        return orderRepository.countByUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getUserTotalSpent(Long userId) {
        return orderRepository.getTotalSpentByUserId(userId);
    }

    @Override
    public void autoCancelTimeoutOrders() {
        // 取消30分钟前创建的待支付订单
        LocalDateTime timeoutTime = LocalDateTime.now().minusMinutes(30);
        List<Order> timeoutOrders = orderRepository.findByOrderStatusAndCreatedAtBefore(
                OrderStatus.PENDING, timeoutTime);

        for (Order order : timeoutOrders) {
            cancelOrder(order.getId(), "系统自动取消：超时未支付");
        }
    }

    @Override
    public void autoConfirmDelivery() {
        // 发货后7天自动确认收货
        LocalDateTime autoConfirmTime = LocalDateTime.now().minusDays(7);
        List<Order> orders = orderRepository.findOrdersNeedAutoConfirm(autoConfirmTime);

        for (Order order : orders) {
            confirmDelivery(order.getId());
        }
    }

    @Override
    public String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String randomSuffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        String orderNumber = "ORD" + timestamp + randomSuffix;

        // 确保订单号唯一
        while (orderRepository.existsByOrderNumber(orderNumber)) {
            randomSuffix = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
            orderNumber = "ORD" + timestamp + randomSuffix;
        }

        return orderNumber;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isOrderBelongsToUser(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId).orElse(null);
        return order != null && order.getUserId().equals(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrderEntityById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("订单不存在: " + id));
    }

    /**
     * 计算运费
     */
    private BigDecimal calculateShippingFee(BigDecimal totalAmount, String country) {
        // 简化的运费计算逻辑
        if (totalAmount.compareTo(new BigDecimal("200")) >= 0) {
            return BigDecimal.ZERO; // 满200免运费
        }

        if ("中国".equals(country)) {
            return new BigDecimal("15.00");
        } else {
            return new BigDecimal("50.00"); // 国际运费
        }
    }

    /**
     * 计算折扣金额
     */
    private BigDecimal calculateDiscount(BigDecimal totalAmount, String couponCode) {
        // 简化的优惠券逻辑
        if ("SAVE10".equals(couponCode)) {
            return totalAmount.multiply(new BigDecimal("0.1")); // 9折
        }
        return BigDecimal.ZERO;
    }

    /**
     * 转换为订单响应DTO
     */
    private OrderResponse convertToOrderResponse(Order order) {
        if (order == null) {
            return null;
        }

        // 使用显式类型声明解决编译器类型推断问题
        OrderResponse response = new OrderResponse();

        // 基础字段
        response = (OrderResponse) response.setId(order.getId());
        response = (OrderResponse) response.setCreatedAt(order.getCreatedAt());
        response = (OrderResponse) response.setUpdatedAt(order.getUpdatedAt());

        // 订单字段
        response = (OrderResponse) response.setOrderNumber(order.getOrderNumber());
        response = (OrderResponse) response.setUserId(order.getUserId());
        response = (OrderResponse) response.setOrderStatus(order.getOrderStatus());
        response.setOrderStatusDescription(order.getOrderStatus().getDescription());
        response = (OrderResponse) response.setPaymentStatus(order.getPaymentStatus());
        response.setPaymentStatusDescription(order.getPaymentStatus().getDescription());
        response = (OrderResponse) response.setTotalAmount(order.getTotalAmount());
        response = (OrderResponse) response.setDiscountAmount(order.getDiscountAmount());
        response = (OrderResponse) response.setShippingFee(order.getShippingFee());
        response = (OrderResponse) response.setPaidAmount(order.getPaidAmount());
        response = (OrderResponse) response.setCouponCode(order.getCouponCode());
        response = (OrderResponse) response.setPaymentMethod(order.getPaymentMethod());
        response = (OrderResponse) response.setPaymentTransactionId(order.getPaymentTransactionId());
        response = (OrderResponse) response.setPaymentTime(order.getPaymentTime());
        response = (OrderResponse) response.setNotes(order.getNotes());
        response = (OrderResponse) response.setShippingName(order.getShippingName());
        response = (OrderResponse) response.setShippingPhone(order.getShippingPhone());
        response = (OrderResponse) response.setShippingAddress(order.getShippingAddress());
        response = (OrderResponse) response.setShippingPostalCode(order.getShippingPostalCode());
        response = (OrderResponse) response.setShippingCountry(order.getShippingCountry());
        response = (OrderResponse) response.setShippingState(order.getShippingState());
        response = (OrderResponse) response.setShippingCity(order.getShippingCity());
        response = (OrderResponse) response.setShippingCompany(order.getShippingCompany());
        response = (OrderResponse) response.setTrackingNumber(order.getTrackingNumber());
        response = (OrderResponse) response.setShippedTime(order.getShippedTime());
        response = (OrderResponse) response.setDeliveredTime(order.getDeliveredTime());
        response = (OrderResponse) response.setCancelledTime(order.getCancelledTime());
        response = (OrderResponse) response.setCancelReason(order.getCancelReason());
        response = (OrderResponse) response.setCanCancel(order.canCancel());
        response = (OrderResponse) response.setCanShip(order.canShip());
        response = (OrderResponse) response.setIsCompleted(order.isCompleted());
        response = (OrderResponse) response.setIsCancelled(order.isCancelled());

        return response;
    }
}
