package com.globalfashion.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.request.OrderCreateRequest;
import com.globalfashion.dto.request.OrderUpdateRequest;
import com.globalfashion.dto.response.OrderResponse;
import com.globalfashion.entity.Order;
import com.globalfashion.entity.Order.OrderStatus;
import com.globalfashion.entity.Order.PaymentStatus;

/**
 * 订单服务接口
 *
 * @author GlobalFashion
 */
public interface OrderService {

    /**
     * 创建订单
     */
    OrderResponse createOrder(Long userId, OrderCreateRequest request);

    /**
     * 根据ID获取订单
     */
    OrderResponse getOrderById(Long id);

    /**
     * 根据订单号获取订单
     */
    OrderResponse getOrderByNumber(String orderNumber);

    /**
     * 更新订单
     */
    OrderResponse updateOrder(Long id, OrderUpdateRequest request);

    /**
     * 取消订单
     */
    OrderResponse cancelOrder(Long id, String reason);

    /**
     * 支付订单
     */
    OrderResponse payOrder(Long id, String paymentMethod, String transactionId);

    /**
     * 发货
     */
    OrderResponse shipOrder(Long id, String shippingCompany, String trackingNumber);

    /**
     * 确认收货
     */
    OrderResponse confirmDelivery(Long id);

    /**
     * 获取用户订单列表
     */
    Page<OrderResponse> getUserOrders(Long userId, OrderStatus orderStatus, Pageable pageable);

    /**
     * 获取所有订单列表（管理员用）
     */
    Page<OrderResponse> getAllOrders(Pageable pageable);

    /**
     * 根据状态获取订单列表
     */
    Page<OrderResponse> getOrdersByStatus(OrderStatus orderStatus, Pageable pageable);

    /**
     * 搜索订单
     */
    Page<OrderResponse> searchOrders(Long userId, OrderStatus orderStatus,
            PaymentStatus paymentStatus, LocalDateTime startTime,
            LocalDateTime endTime, String keyword, Pageable pageable);

    /**
     * 删除订单
     */
    void deleteOrder(Long id);

    /**
     * 批量删除订单
     */
    void deleteOrders(List<Long> ids);

    /**
     * 统计用户订单数量
     */
    long countUserOrders(Long userId);

    /**
     * 获取用户总消费金额
     */
    java.math.BigDecimal getUserTotalSpent(Long userId);

    /**
     * 自动取消超时未支付订单
     */
    void autoCancelTimeoutOrders();

    /**
     * 自动确认收货
     */
    void autoConfirmDelivery();

    /**
     * 生成订单号
     */
    String generateOrderNumber();

    /**
     * 检查订单是否属于用户
     */
    boolean isOrderBelongsToUser(Long orderId, Long userId);

    /**
     * 获取订单实体（内部使用）
     */
    Order getOrderEntityById(Long id);
}
