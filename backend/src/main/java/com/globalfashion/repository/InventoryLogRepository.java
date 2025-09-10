package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.InventoryLog;

/**
 * 库存日志Repository接口
 *
 * @author GlobalFashion
 */
@Repository
public interface InventoryLogRepository extends JpaRepository<InventoryLog, Long> {

    /**
     * 根据商品ID查找库存日志（分页）
     */
    @Query("SELECT il FROM InventoryLog il WHERE il.productId = :productId ORDER BY il.createdAt DESC")
    Page<InventoryLog> findByProductIdOrderByCreatedAtDesc(@Param("productId") Long productId, Pageable pageable);

    /**
     * 根据商品ID和操作类型查找库存日志
     */
    @Query("SELECT il FROM InventoryLog il WHERE il.productId = :productId AND il.operationType = :operationType ORDER BY il.createdAt DESC")
    List<InventoryLog> findByProductIdAndOperationType(@Param("productId") Long productId,
            @Param("operationType") InventoryLog.OperationType operationType);

    /**
     * 根据业务单号查找库存日志
     */
    @Query("SELECT il FROM InventoryLog il WHERE il.businessNo = :businessNo ORDER BY il.createdAt DESC")
    List<InventoryLog> findByBusinessNo(@Param("businessNo") String businessNo);

    /**
     * 根据业务类型查找库存日志（分页）
     */
    @Query("SELECT il FROM InventoryLog il WHERE il.businessType = :businessType ORDER BY il.createdAt DESC")
    Page<InventoryLog> findByBusinessTypeOrderByCreatedAtDesc(@Param("businessType") InventoryLog.BusinessType businessType,
            Pageable pageable);

    /**
     * 根据操作人查找库存日志
     */
    @Query("SELECT il FROM InventoryLog il WHERE il.operatorId = :operatorId ORDER BY il.createdAt DESC")
    Page<InventoryLog> findByOperatorIdOrderByCreatedAtDesc(@Param("operatorId") Long operatorId,
            Pageable pageable);

    /**
     * 根据时间范围查找库存日志
     */
    @Query("SELECT il FROM InventoryLog il WHERE il.createdAt BETWEEN :startTime AND :endTime ORDER BY il.createdAt DESC")
    Page<InventoryLog> findByCreatedAtBetweenOrderByCreatedAtDesc(@Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 统计商品的总入库数量
     */
    @Query("SELECT COALESCE(SUM(il.quantityChange), 0) FROM InventoryLog il "
            + "WHERE il.productId = :productId AND il.operationType IN ('IN', 'RETURN', 'RELEASE') "
            + "AND il.isSuccessful = true")
    Integer sumInboundQuantityByProductId(@Param("productId") Long productId);

    /**
     * 统计商品的总出库数量
     */
    @Query("SELECT COALESCE(SUM(ABS(il.quantityChange)), 0) FROM InventoryLog il "
            + "WHERE il.productId = :productId AND il.operationType IN ('OUT', 'RESERVE', 'DAMAGE') "
            + "AND il.isSuccessful = true")
    Integer sumOutboundQuantityByProductId(@Param("productId") Long productId);

    /**
     * 查找失败的操作记录
     */
    @Query("SELECT il FROM InventoryLog il WHERE il.isSuccessful = false ORDER BY il.createdAt DESC")
    Page<InventoryLog> findFailedOperationsOrderByCreatedAtDesc(Pageable pageable);

    /**
     * 统计时间范围内的操作次数
     */
    @Query("SELECT COUNT(il) FROM InventoryLog il "
            + "WHERE il.createdAt BETWEEN :startTime AND :endTime "
            + "AND il.operationType = :operationType AND il.isSuccessful = true")
    Long countByOperationTypeAndTimeRange(@Param("operationType") InventoryLog.OperationType operationType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 查找最近的库存操作
     */
    @Query("SELECT il FROM InventoryLog il WHERE il.productId = :productId ORDER BY il.createdAt DESC LIMIT 1")
    InventoryLog findLatestByProductId(@Param("productId") Long productId);

    /**
     * 根据多个条件查询库存日志
     */
    @Query("SELECT il FROM InventoryLog il WHERE "
            + "(:productId IS NULL OR il.productId = :productId) AND "
            + "(:operationType IS NULL OR il.operationType = :operationType) AND "
            + "(:businessType IS NULL OR il.businessType = :businessType) AND "
            + "(:businessNo IS NULL OR il.businessNo = :businessNo) AND "
            + "(:operatorId IS NULL OR il.operatorId = :operatorId) AND "
            + "(:isSuccessful IS NULL OR il.isSuccessful = :isSuccessful) AND "
            + "(:startTime IS NULL OR il.createdAt >= :startTime) AND "
            + "(:endTime IS NULL OR il.createdAt <= :endTime) "
            + "ORDER BY il.createdAt DESC")
    Page<InventoryLog> findByConditions(@Param("productId") Long productId,
            @Param("operationType") InventoryLog.OperationType operationType,
            @Param("businessType") InventoryLog.BusinessType businessType,
            @Param("businessNo") String businessNo,
            @Param("operatorId") Long operatorId,
            @Param("isSuccessful") Boolean isSuccessful,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);
}
