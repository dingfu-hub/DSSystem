package com.globalfashion.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Payment;
import com.globalfashion.entity.Payment.PaymentStatus;

/**
 * 支付Repository接口
 *
 * @author GlobalFashion
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * 根据订单ID查找支付记录
     */
    Optional<Payment> findByOrderId(Long orderId);

    /**
     * 根据外部交易ID查找支付记录
     */
    Optional<Payment> findByExternalTransactionId(String externalTransactionId);

    /**
     * 根据网关交易ID查找支付记录
     */
    Optional<Payment> findByGatewayTransactionId(String gatewayTransactionId);

    /**
     * 根据订单号查找支付记录
     */
    @Query("SELECT p FROM Payment p JOIN p.order o WHERE o.orderNumber = :orderNumber")
    Optional<Payment> findByOrder_OrderNumber(@Param("orderNumber") String orderNumber);

    /**
     * 根据用户ID查找支付记录列表
     */
    @Query("SELECT p FROM Payment p JOIN p.order o WHERE o.userId = :userId ORDER BY p.createdAt DESC")
    Page<Payment> findByOrder_UserIdOrderByCreatedAtDesc(@Param("userId") Long userId, Pageable pageable);

    /**
     * 根据支付状态查找支付记录列表
     */
    Page<Payment> findByStatusOrderByCreatedAtDesc(PaymentStatus status, Pageable pageable);

    /**
     * 根据支付方式查找支付记录列表
     */
    Page<Payment> findByPaymentMethodOrderByCreatedAtDesc(String paymentMethod, Pageable pageable);

    /**
     * 根据时间范围查找支付记录列表
     */
    Page<Payment> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);

    /**
     * 统计指定时间范围内的支付记录数量
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate")
    Long countByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * 统计指定时间范围和状态的支付记录数量
     */
    @Query("SELECT COUNT(p) FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate AND p.status = :status")
    Long countByCreatedAtBetweenAndStatus(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") PaymentStatus status);

    /**
     * 统计指定时间范围和状态的支付金额总计
     */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.createdAt BETWEEN :startDate AND :endDate AND p.status = :status")
    BigDecimal sumAmountByCreatedAtBetweenAndStatus(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") PaymentStatus status);

    /**
     * 查找指定时间范围内过期的待支付记录
     */
    @Query("SELECT p FROM Payment p WHERE p.status = :status AND p.expiredAt < :currentTime")
    Page<Payment> findExpiredPayments(@Param("status") PaymentStatus status,
            @Param("currentTime") LocalDateTime currentTime,
            Pageable pageable);

    /**
     * 根据支付方式和时间范围统计支付金额
     */
    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM Payment p WHERE p.paymentMethod = :paymentMethod AND p.createdAt BETWEEN :startDate AND :endDate AND p.status = :status")
    BigDecimal sumAmountByPaymentMethodAndDateRangeAndStatus(@Param("paymentMethod") String paymentMethod,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") PaymentStatus status);

    /**
     * 查找指定用户的最近支付记录
     */
    @Query("SELECT p FROM Payment p JOIN p.order o WHERE o.userId = :userId ORDER BY p.createdAt DESC")
    Page<Payment> findRecentPaymentsByUserId(@Param("userId") Long userId, Pageable pageable);

    /**
     * 检查订单是否已存在支付记录
     */
    boolean existsByOrderId(Long orderId);

    /**
     * 检查外部交易ID是否已存在
     */
    boolean existsByExternalTransactionId(String externalTransactionId);
}
