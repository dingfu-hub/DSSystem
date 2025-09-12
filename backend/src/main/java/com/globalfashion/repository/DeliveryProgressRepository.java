package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.DeliveryProgress;
import com.globalfashion.entity.DeliveryProgress.ProgressStatus;

/**
 * 配送进度仓储接口
 *
 * @author GlobalFashion
 */
@Repository
public interface DeliveryProgressRepository extends JpaRepository<DeliveryProgress, Long> {

    /**
     * 按物流订单ID查询配送进度（按时间正序）
     */
    List<DeliveryProgress> findByLogisticsOrderIdOrderByProgressTimeAsc(Long logisticsOrderId);

    /**
     * 按物流订单ID查询配送进度（按时间倒序）
     */
    List<DeliveryProgress> findByLogisticsOrderIdOrderByProgressTimeDesc(Long logisticsOrderId);

    /**
     * 查询物流订单的关键节点进度
     */
    List<DeliveryProgress> findByLogisticsOrderIdAndIsKeyNodeTrueOrderByProgressTimeDesc(Long logisticsOrderId);

    /**
     * 按进度状态查询
     */
    Page<DeliveryProgress> findByProgressStatus(ProgressStatus progressStatus, Pageable pageable);

    /**
     * 查询指定时间范围内的进度记录
     */
    @Query("SELECT dp FROM DeliveryProgress dp WHERE dp.progressTime BETWEEN :startTime AND :endTime ORDER BY dp.progressTime DESC")
    List<DeliveryProgress> findByProgressTimeBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 获取物流订单的最新进度
     */
    @Query("SELECT dp FROM DeliveryProgress dp WHERE dp.logisticsOrderId = :logisticsOrderId ORDER BY dp.progressTime DESC LIMIT 1")
    DeliveryProgress findLatestByLogisticsOrderId(@Param("logisticsOrderId") Long logisticsOrderId);

    /**
     * 统计物流订单的进度记录数量
     */
    long countByLogisticsOrderId(Long logisticsOrderId);
}
