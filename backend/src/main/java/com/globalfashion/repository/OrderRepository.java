package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Order;
import com.globalfashion.entity.Order.OrderStatus;
import com.globalfashion.entity.Order.PaymentStatus;

/**
 * 订单Repository接口
 * 
 * @author GlobalFashion
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * 根据订单号查找订单
     */
    Optional<Order> findByOrderNumber(String orderNumber);

    /**
     * 检查订单号是否存在
     */
    boolean existsByOrderNumber(String orderNumber);

    /**
     * 根据用户ID查找订单列表
     */
    Page<Order> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 根据订单状态查找订单列表
     */
    Page<Order> findByOrderStatusOrderByCreatedAtDesc(OrderStatus orderStatus, Pageable pageable);

    /**
     * 根据支付状态查找订单列表
     */
    Page<Order> findByPaymentStatusOrderByCreatedAtDesc(PaymentStatus paymentStatus, Pageable pageable);

    /**
     * 根据用户ID和订单状态查找订单列表
     */
    Page<Order> findByUserIdAndOrderStatusOrderByCreatedAtDesc(
            Long userId, OrderStatus orderStatus, Pageable pageable);

    /**
     * 根据创建时间范围查找订单列表
     */
    Page<Order> findByCreatedAtBetweenOrderByCreatedAtDesc(
            LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 根据用户ID和创建时间范围查找订单列表
     */
    Page<Order> findByUserIdAndCreatedAtBetweenOrderByCreatedAtDesc(
            Long userId, LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 查找指定时间内的待支付订单（用于自动取消）
     */
    List<Order> findByOrderStatusAndCreatedAtBefore(OrderStatus orderStatus, LocalDateTime beforeTime);

    /**
     * 根据物流单号查找订单
     */
    Optional<Order> findByTrackingNumber(String trackingNumber);

    /**
     * 根据支付交易号查找订单
     */
    Optional<Order> findByPaymentTransactionId(String paymentTransactionId);

    /**
     * 统计用户订单数量
     */
    long countByUserId(Long userId);

    /**
     * 统计指定状态的订单数量
     */
    long countByOrderStatus(OrderStatus orderStatus);

    /**
     * 查询指定时间范围内的订单数量
     */
    long countByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查找所有订单按创建时间倒序
     */
    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * 根据用户ID和支付状态查询总消费金额
     */
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.userId = :userId AND o.paymentStatus = :paymentStatus")
    java.math.BigDecimal sumTotalAmountByUserIdAndPaymentStatus(@Param("userId") Long userId, @Param("paymentStatus") PaymentStatus paymentStatus);
    
    /**
     * 查找过期未支付订单
     */
    @Query("SELECT o FROM Order o WHERE o.orderStatus = 'PENDING' AND o.paymentStatus = 'PENDING' AND o.createdAt < :cutoffTime")
    List<Order> findExpiredUnpaidOrders(@Param("cutoffTime") LocalDateTime cutoffTime);
    
    /**
     * 查找指定时间前发货的订单
     */
    @Query("SELECT o FROM Order o WHERE o.orderStatus = 'SHIPPED' AND o.shippedAt < :cutoffTime")
    List<Order> findOrdersShippedBefore(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * 查询用户的总消费金额
     */
    @Query("SELECT COALESCE(SUM(o.paidAmount), 0) FROM Order o WHERE o.userId = :userId AND o.orderStatus = 'DELIVERED'")
    java.math.BigDecimal getTotalSpentByUserId(@Param("userId") Long userId);

    /**
     * 查询指定时间范围内的总销售额
     */
    @Query("SELECT COALESCE(SUM(o.paidAmount), 0) FROM Order o WHERE o.orderStatus = 'DELIVERED' AND o.createdAt BETWEEN :startTime AND :endTime")
    java.math.BigDecimal getTotalSalesInPeriod(@Param("startTime") LocalDateTime startTime, 
                                             @Param("endTime") LocalDateTime endTime);

    /**
     * 查找需要自动确认收货的订单（发货后指定天数未确认收货）
     */
    @Query("SELECT o FROM Order o WHERE o.orderStatus = 'SHIPPED' AND o.shippedAt < :autoConfirmTime")
    List<Order> findOrdersNeedAutoConfirm(@Param("autoConfirmTime") LocalDateTime autoConfirmTime);

    /**
     * 根据多个条件搜索订单
     */
    @Query("SELECT o FROM Order o WHERE " +
           "(:userId IS NULL OR o.userId = :userId) AND " +
           "(:orderStatus IS NULL OR o.orderStatus = :orderStatus) AND " +
           "(:paymentStatus IS NULL OR o.paymentStatus = :paymentStatus) AND " +
           "(:startTime IS NULL OR o.createdAt >= :startTime) AND " +
           "(:endTime IS NULL OR o.createdAt <= :endTime) AND " +
           "(:keyword IS NULL OR o.orderNumber LIKE %:keyword% OR o.shippingName LIKE %:keyword% OR o.shippingPhone LIKE %:keyword%) " +
           "ORDER BY o.createdAt DESC")
    Page<Order> searchOrders(@Param("userId") Long userId,
                           @Param("orderStatus") OrderStatus orderStatus,
                           @Param("paymentStatus") PaymentStatus paymentStatus,
                           @Param("startTime") LocalDateTime startTime,
                           @Param("endTime") LocalDateTime endTime,
                           @Param("keyword") String keyword,
                           Pageable pageable);
}