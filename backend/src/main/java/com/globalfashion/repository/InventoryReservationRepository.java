package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.InventoryReservation;

/**
 * 库存预占Repository接口
 *
 * @author GlobalFashion
 */
@Repository
public interface InventoryReservationRepository extends JpaRepository<InventoryReservation, Long> {

    /**
     * 根据商品ID查找活跃的预占记录
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.productId = :productId AND ir.status = 'ACTIVE' ORDER BY ir.createdAt ASC")
    List<InventoryReservation> findActiveByProductId(@Param("productId") Long productId);

    /**
     * 根据业务单号查找预占记录
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.businessNo = :businessNo")
    Optional<InventoryReservation> findByBusinessNo(@Param("businessNo") String businessNo);

    /**
     * 根据用户ID查找预占记录
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.userId = :userId AND ir.status = 'ACTIVE' ORDER BY ir.createdAt DESC")
    List<InventoryReservation> findActiveByUserId(@Param("userId") Long userId);

    /**
     * 统计商品的预占总数量
     */
    @Query("SELECT COALESCE(SUM(ir.reservedQuantity), 0) FROM InventoryReservation ir " +
           "WHERE ir.productId = :productId AND ir.status = 'ACTIVE'")
    Integer sumReservedQuantityByProductId(@Param("productId") Long productId);

    /**
     * 查找已过期但状态仍为ACTIVE的预占记录
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.status = 'ACTIVE' AND ir.expiredAt < :currentTime")
    List<InventoryReservation> findExpiredReservations(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 批量更新过期的预占记录状态
     */
    @Modifying
    @Query("UPDATE InventoryReservation ir SET ir.status = 'EXPIRED', ir.releasedAt = :currentTime " +
           "WHERE ir.status = 'ACTIVE' AND ir.expiredAt < :currentTime")
    int markExpiredReservations(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 根据商品ID和业务单号查找预占记录
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.productId = :productId AND ir.businessNo = :businessNo")
    Optional<InventoryReservation> findByProductIdAndBusinessNo(@Param("productId") Long productId, 
                                                               @Param("businessNo") String businessNo);

    /**
     * 根据用户和商品查找活跃的预占记录
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.userId = :userId AND ir.productId = :productId AND ir.status = 'ACTIVE'")
    List<InventoryReservation> findActiveByUserIdAndProductId(@Param("userId") Long userId, 
                                                             @Param("productId") Long productId);

    /**
     * 查找即将过期的预占记录（指定时间内）
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.status = 'ACTIVE' " +
           "AND ir.expiredAt BETWEEN :currentTime AND :thresholdTime ORDER BY ir.expiredAt ASC")
    List<InventoryReservation> findExpiringReservations(@Param("currentTime") LocalDateTime currentTime,
                                                       @Param("thresholdTime") LocalDateTime thresholdTime);

    /**
     * 根据业务类型查找预占记录（分页）
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.businessType = :businessType ORDER BY ir.createdAt DESC")
    Page<InventoryReservation> findByBusinessTypeOrderByCreatedAtDesc(@Param("businessType") InventoryReservation.BusinessType businessType, 
                                                                     Pageable pageable);

    /**
     * 根据状态查找预占记录（分页）
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.status = :status ORDER BY ir.createdAt DESC")
    Page<InventoryReservation> findByStatusOrderByCreatedAtDesc(@Param("status") InventoryReservation.ReservationStatus status, 
                                                               Pageable pageable);

    /**
     * 统计用户的活跃预占数量
     */
    @Query("SELECT COUNT(ir) FROM InventoryReservation ir WHERE ir.userId = :userId AND ir.status = 'ACTIVE'")
    Long countActiveByUserId(@Param("userId") Long userId);

    /**
     * 查找用户指定业务类型的预占记录
     */
    @Query("SELECT ir FROM InventoryReservation ir WHERE ir.userId = :userId AND ir.businessType = :businessType " +
           "AND ir.status IN ('ACTIVE', 'CONFIRMED') ORDER BY ir.createdAt DESC")
    List<InventoryReservation> findByUserIdAndBusinessType(@Param("userId") Long userId,
                                                          @Param("businessType") InventoryReservation.BusinessType businessType);

    /**
     * 删除过期的预占记录（物理删除，用于清理历史数据）
     */
    @Modifying
    @Query("DELETE FROM InventoryReservation ir WHERE ir.status IN ('EXPIRED', 'RELEASED', 'CANCELLED') " +
           "AND ir.releasedAt < :thresholdTime")
    int deleteExpiredReservations(@Param("thresholdTime") LocalDateTime thresholdTime);
}