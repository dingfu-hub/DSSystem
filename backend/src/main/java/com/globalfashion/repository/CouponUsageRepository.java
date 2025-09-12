package com.globalfashion.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.CouponUsage;

/**
 * 优惠券使用记录数据访问接口
 *
 * @author GlobalFashion
 */
@Repository
public interface CouponUsageRepository extends JpaRepository<CouponUsage, Long> {
    
    /**
     * 根据用户ID查找使用记录
     */
    Page<CouponUsage> findByUserIdOrderByUsedAtDesc(Long userId, Pageable pageable);
    
    /**
     * 根据优惠券ID查找使用记录
     */
    Page<CouponUsage> findByCouponIdOrderByUsedAtDesc(Long couponId, Pageable pageable);
    
    /**
     * 根据订单号查找使用记录
     */
    List<CouponUsage> findByOrderNumber(String orderNumber);
    
    /**
     * 检查用户是否已使用过指定优惠券
     */
    boolean existsByUserIdAndCouponId(Long userId, Long couponId);
    
    /**
     * 统计用户使用指定优惠券的次数
     */
    @Query("SELECT COUNT(cu) FROM CouponUsage cu WHERE cu.userId = :userId AND cu.couponId = :couponId")
    long countByUserIdAndCouponId(@Param("userId") Long userId, @Param("couponId") Long couponId);
    
    /**
     * 根据时间范围查找使用记录
     */
    @Query("SELECT cu FROM CouponUsage cu WHERE cu.usedAt BETWEEN :startTime AND :endTime ORDER BY cu.usedAt DESC")
    Page<CouponUsage> findByUsedAtBetween(@Param("startTime") LocalDateTime startTime, 
                                        @Param("endTime") LocalDateTime endTime, Pageable pageable);
    
    /**
     * 统计指定时间范围内的总使用次数
     */
    @Query("SELECT COUNT(cu) FROM CouponUsage cu WHERE cu.usedAt BETWEEN :startTime AND :endTime")
    long countByUsedAtBetween(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
    
    /**
     * 统计指定时间范围内的总折扣金额
     */
    @Query("SELECT COALESCE(SUM(cu.discountAmount), 0) FROM CouponUsage cu WHERE cu.usedAt BETWEEN :startTime AND :endTime")
    BigDecimal sumDiscountAmountByUsedAtBetween(@Param("startTime") LocalDateTime startTime, 
                                              @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据优惠券和时间范围统计使用次数
     */
    @Query("SELECT COUNT(cu) FROM CouponUsage cu WHERE cu.couponId = :couponId AND cu.usedAt BETWEEN :startTime AND :endTime")
    long countByCouponIdAndUsedAtBetween(@Param("couponId") Long couponId, 
                                       @Param("startTime") LocalDateTime startTime, 
                                       @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找用户最近的使用记录
     */
    @Query("SELECT cu FROM CouponUsage cu WHERE cu.userId = :userId ORDER BY cu.usedAt DESC")
    List<CouponUsage> findTopByUserIdOrderByUsedAtDesc(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 查找优惠券的最新使用记录
     */
    @Query("SELECT cu FROM CouponUsage cu WHERE cu.couponId = :couponId ORDER BY cu.usedAt DESC")
    List<CouponUsage> findTopByCouponIdOrderByUsedAtDesc(@Param("couponId") Long couponId, Pageable pageable);
    
    /**
     * 统计用户的总节省金额
     */
    @Query("SELECT COALESCE(SUM(cu.discountAmount), 0) FROM CouponUsage cu WHERE cu.userId = :userId")
    BigDecimal sumDiscountAmountByUserId(@Param("userId") Long userId);
    
    /**
     * 统计优惠券的总使用金额
     */
    @Query("SELECT COALESCE(SUM(cu.discountAmount), 0) FROM CouponUsage cu WHERE cu.couponId = :couponId")
    BigDecimal sumDiscountAmountByCouponId(@Param("couponId") Long couponId);
    
    /**
     * 查找高价值使用记录（折扣金额超过指定值）
     */
    @Query("SELECT cu FROM CouponUsage cu WHERE cu.discountAmount >= :minAmount ORDER BY cu.discountAmount DESC")
    Page<CouponUsage> findHighValueUsages(@Param("minAmount") BigDecimal minAmount, Pageable pageable);
    
    /**
     * 优惠券使用统计
     */
    @Query("SELECT " +
           "c.name as couponName, " +
           "COUNT(cu) as usageCount, " +
           "SUM(cu.discountAmount) as totalDiscount, " +
           "AVG(cu.discountAmount) as avgDiscount " +
           "FROM CouponUsage cu JOIN cu.coupon c " +
           "WHERE cu.usedAt BETWEEN :startTime AND :endTime " +
           "GROUP BY c.id, c.name " +
           "ORDER BY usageCount DESC")
    List<Object[]> getCouponUsageStatistics(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}