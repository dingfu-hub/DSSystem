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

import com.globalfashion.entity.LogisticsOrder;
import com.globalfashion.entity.LogisticsOrder.DeliveryStatus;

/**
 * 物流订单仓储接口
 *
 * @author GlobalFashion
 */
@Repository
public interface LogisticsOrderRepository extends JpaRepository<LogisticsOrder, Long> {

    /**
     * 根据物流订单号查找
     */
    Optional<LogisticsOrder> findByLogisticsOrderNumber(String logisticsOrderNumber);

    /**
     * 根据原订单ID查找物流订单
     */
    Optional<LogisticsOrder> findByOrderId(Long orderId);

    /**
     * 根据物流单号查找
     */
    Optional<LogisticsOrder> findByTrackingNumber(String trackingNumber);

    /**
     * 按物流公司分页查询
     */
    Page<LogisticsOrder> findByProviderId(Long providerId, Pageable pageable);

    /**
     * 按配送状态查询
     */
    Page<LogisticsOrder> findByDeliveryStatus(DeliveryStatus deliveryStatus, Pageable pageable);

    /**
     * 查询指定时间范围内的订单
     */
    @Query("SELECT lo FROM LogisticsOrder lo WHERE lo.createdAt BETWEEN :startDate AND :endDate ORDER BY lo.createdAt DESC")
    Page<LogisticsOrder> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate, Pageable pageable);

    /**
     * 按收货人电话查询
     */
    List<LogisticsOrder> findByReceiverPhoneContaining(String phone);

    /**
     * 统计各状态订单数量
     */
    @Query("SELECT lo.deliveryStatus, COUNT(lo) FROM LogisticsOrder lo GROUP BY lo.deliveryStatus")
    List<Object[]> countByDeliveryStatus();

    /**
     * 查找超时未配送的订单
     */
    @Query("SELECT lo FROM LogisticsOrder lo WHERE lo.deliveryStatus IN :statuses AND lo.estimatedDeliveryTime < :currentTime")
    List<LogisticsOrder> findOverdueOrders(@Param("statuses") List<DeliveryStatus> statuses, @Param("currentTime") LocalDateTime currentTime);
}
