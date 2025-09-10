package com.globalfashion.repository;

import java.time.LocalDateTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.PaymentTransaction;
import com.globalfashion.entity.PaymentTransaction.TransactionStatus;
import com.globalfashion.entity.PaymentTransaction.TransactionType;

/**
 * 支付交易Repository接口
 *
 * @author GlobalFashion
 */
@Repository
public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {

    /**
     * 根据支付ID查找交易记录列表
     */
    Page<PaymentTransaction> findByPaymentIdOrderByCreatedAtDesc(Long paymentId, Pageable pageable);

    /**
     * 根据网关交易ID查找交易记录
     */
    PaymentTransaction findByGatewayTransactionId(String gatewayTransactionId);

    /**
     * 根据交易类型查找交易记录列表
     */
    Page<PaymentTransaction> findByTransactionTypeOrderByCreatedAtDesc(TransactionType transactionType, Pageable pageable);

    /**
     * 根据交易状态查找交易记录列表
     */
    Page<PaymentTransaction> findByStatusOrderByCreatedAtDesc(TransactionStatus status, Pageable pageable);

    /**
     * 根据支付ID和交易类型查找交易记录列表
     */
    Page<PaymentTransaction> findByPaymentIdAndTransactionTypeOrderByCreatedAtDesc(Long paymentId,
            TransactionType transactionType,
            Pageable pageable);

    /**
     * 根据支付ID和交易状态查找交易记录列表
     */
    Page<PaymentTransaction> findByPaymentIdAndStatusOrderByCreatedAtDesc(Long paymentId,
            TransactionStatus status,
            Pageable pageable);

    /**
     * 根据时间范围查找交易记录列表
     */
    Page<PaymentTransaction> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime startTime,
            LocalDateTime endTime,
            Pageable pageable);

    /**
     * 统计指定支付的交易记录数量
     */
    @Query("SELECT COUNT(pt) FROM PaymentTransaction pt WHERE pt.paymentId = :paymentId")
    Long countByPaymentId(@Param("paymentId") Long paymentId);

    /**
     * 统计指定支付和交易类型的交易记录数量
     */
    @Query("SELECT COUNT(pt) FROM PaymentTransaction pt WHERE pt.paymentId = :paymentId AND pt.transactionType = :transactionType")
    Long countByPaymentIdAndTransactionType(@Param("paymentId") Long paymentId,
            @Param("transactionType") TransactionType transactionType);

    /**
     * 统计指定时间范围内的交易记录数量
     */
    @Query("SELECT COUNT(pt) FROM PaymentTransaction pt WHERE pt.createdAt BETWEEN :startDate AND :endDate")
    Long countByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

    /**
     * 统计指定时间范围和交易类型的交易记录数量
     */
    @Query("SELECT COUNT(pt) FROM PaymentTransaction pt WHERE pt.createdAt BETWEEN :startDate AND :endDate AND pt.transactionType = :transactionType")
    Long countByCreatedAtBetweenAndTransactionType(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("transactionType") TransactionType transactionType);

    /**
     * 统计指定时间范围和交易状态的交易记录数量
     */
    @Query("SELECT COUNT(pt) FROM PaymentTransaction pt WHERE pt.createdAt BETWEEN :startDate AND :endDate AND pt.status = :status")
    Long countByCreatedAtBetweenAndStatus(@Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("status") TransactionStatus status);

    /**
     * 查找最近的失败交易记录
     */
    @Query("SELECT pt FROM PaymentTransaction pt WHERE pt.status = :status ORDER BY pt.createdAt DESC")
    Page<PaymentTransaction> findRecentFailedTransactions(@Param("status") TransactionStatus status, Pageable pageable);

    /**
     * 检查网关交易ID是否已存在
     */
    boolean existsByGatewayTransactionId(String gatewayTransactionId);
}
