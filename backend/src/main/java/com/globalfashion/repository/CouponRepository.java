package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Coupon;

/**
 * 优惠券数据访问接口
 *
 * @author GlobalFashion
 */
@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long>, JpaSpecificationExecutor<Coupon> {
    
    /**
     * 根据优惠券代码查找
     */
    Optional<Coupon> findByCode(String code);
    
    /**
     * 检查优惠券代码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 根据优惠券代码和状态查找
     */
    @Query("SELECT c FROM Coupon c WHERE c.code = :code AND c.isActive = :isActive")
    Optional<Coupon> findByCodeAndIsActive(@Param("code") String code, @Param("isActive") Boolean isActive);
    
    /**
     * 查找有效的优惠券（活跃且在有效期内且有剩余数量）
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true " +
           "AND c.validFrom <= :now AND c.validTo >= :now " +
           "AND (c.remainingQuantity IS NULL OR c.remainingQuantity > 0)")
    Page<Coupon> findValidCoupons(@Param("now") LocalDateTime now, Pageable pageable);
    
    /**
     * 根据优惠券类型查找
     */
    Page<Coupon> findByCouponType(Coupon.CouponType couponType, Pageable pageable);
    
    /**
     * 根据优惠券类型和状态查找
     */
    @Query("SELECT c FROM Coupon c WHERE c.couponType = :couponType AND c.isActive = :isActive")
    Page<Coupon> findByCouponTypeAndIsActive(@Param("couponType") Coupon.CouponType couponType, 
                                           @Param("isActive") Boolean isActive, Pageable pageable);
    
    /**
     * 查找即将过期的优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true " +
           "AND c.validTo BETWEEN :startTime AND :endTime")
    List<Coupon> findExpiringCoupons(@Param("startTime") LocalDateTime startTime, 
                                   @Param("endTime") LocalDateTime endTime);
    
    /**
     * 查找新用户专用优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.newUserOnly = true AND c.isActive = true " +
           "AND c.validFrom <= :now AND c.validTo >= :now " +
           "AND (c.remainingQuantity IS NULL OR c.remainingQuantity > 0)")
    List<Coupon> findNewUserCoupons(@Param("now") LocalDateTime now);
    
    /**
     * 查找生日特惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.birthdaySpecial = true AND c.isActive = true " +
           "AND c.validFrom <= :now AND c.validTo >= :now " +
           "AND (c.remainingQuantity IS NULL OR c.remainingQuantity > 0)")
    List<Coupon> findBirthdayCoupons(@Param("now") LocalDateTime now);
    
    /**
     * 查找可自动应用的优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.autoApply = true AND c.isActive = true " +
           "AND c.validFrom <= :now AND c.validTo >= :now " +
           "AND (c.remainingQuantity IS NULL OR c.remainingQuantity > 0)")
    List<Coupon> findAutoApplyCoupons(@Param("now") LocalDateTime now);
    
    /**
     * 根据适用范围查找优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.applicableScope = :scope AND c.isActive = true " +
           "AND c.validFrom <= :now AND c.validTo >= :now " +
           "AND (c.remainingQuantity IS NULL OR c.remainingQuantity > 0)")
    List<Coupon> findByApplicableScope(@Param("scope") Coupon.ApplicableScope scope, 
                                     @Param("now") LocalDateTime now);
    
    /**
     * 根据名称模糊查询
     */
    @Query("SELECT c FROM Coupon c WHERE c.name LIKE %:name%")
    Page<Coupon> findByNameContaining(@Param("name") String name, Pageable pageable);
    
    /**
     * 统计有效优惠券数量
     */
    @Query("SELECT COUNT(c) FROM Coupon c WHERE c.isActive = true " +
           "AND c.validFrom <= :now AND c.validTo >= :now " +
           "AND (c.remainingQuantity IS NULL OR c.remainingQuantity > 0)")
    long countValidCoupons(@Param("now") LocalDateTime now);
    
    /**
     * 根据用户限制查找优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.userRestriction = :restriction AND c.isActive = true " +
           "AND c.validFrom <= :now AND c.validTo >= :now " +
           "AND (c.remainingQuantity IS NULL OR c.remainingQuantity > 0)")
    List<Coupon> findByUserRestriction(@Param("restriction") Coupon.UserRestriction restriction, 
                                     @Param("now") LocalDateTime now);
    
    /**
     * 根据多个条件查找优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE " +
           "(:couponType IS NULL OR c.couponType = :couponType) AND " +
           "(:isActive IS NULL OR c.isActive = :isActive) AND " +
           "(:name IS NULL OR c.name LIKE %:name%) " +
           "ORDER BY c.createdAt DESC")
    Page<Coupon> findByConditions(@Param("couponType") Coupon.CouponType couponType,
                                 @Param("isActive") Boolean isActive,
                                 @Param("name") String name,
                                 Pageable pageable);
    
    /**
     * 查找过期优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true AND c.validTo < :now")
    List<Coupon> findExpiredCoupons(@Param("now") LocalDateTime now);
    
    /**
     * 根据用户等级查找优惠券
     */
    @Query("SELECT c FROM Coupon c WHERE c.isActive = true " +
           "AND c.validFrom <= :now AND c.validTo >= :now " +
           "AND (c.minUserLevel IS NULL OR c.minUserLevel <= :userLevel) " +
           "AND (c.remainingQuantity IS NULL OR c.remainingQuantity > 0)")
    List<Coupon> findCouponsForUserLevel(@Param("userLevel") Integer userLevel, @Param("now") LocalDateTime now);
}