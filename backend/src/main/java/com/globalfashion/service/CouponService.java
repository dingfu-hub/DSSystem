package com.globalfashion.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.entity.Coupon;
import com.globalfashion.entity.CouponUsage;

/**
 * 优惠券服务接口
 *
 * @author GlobalFashion
 */
public interface CouponService {
    
    /**
     * 创建优惠券
     */
    Coupon createCoupon(Coupon coupon);
    
    /**
     * 更新优惠券
     */
    Coupon updateCoupon(Long id, Coupon coupon);
    
    /**
     * 根据ID获取优惠券
     */
    Coupon getCouponById(Long id);
    
    /**
     * 根据代码获取优惠券
     */
    Coupon getCouponByCode(String code);
    
    /**
     * 删除优惠券
     */
    void deleteCoupon(Long id);
    
    /**
     * 分页查询优惠券
     */
    Page<Coupon> getCoupons(Pageable pageable);
    
    /**
     * 根据条件查询优惠券
     */
    Page<Coupon> getCouponsByCondition(Coupon.CouponType couponType, Boolean isActive, 
                                     String name, Pageable pageable);
    
    /**
     * 获取有效的优惠券
     */
    Page<Coupon> getValidCoupons(Pageable pageable);
    
    /**
     * 获取新用户专用优惠券
     */
    List<Coupon> getNewUserCoupons();
    
    /**
     * 获取生日特惠券
     */
    List<Coupon> getBirthdayCoupons();
    
    /**
     * 获取可自动应用的优惠券
     */
    List<Coupon> getAutoApplyCoupons();
    
    /**
     * 验证优惠券是否可用
     */
    boolean validateCoupon(String code, Long userId, BigDecimal orderAmount);
    
    /**
     * 验证并使用优惠券
     */
    CouponUsage validateAndUseCoupon(String code, Long userId, String orderNumber, 
                                   BigDecimal originalAmount, String clientIp, String userAgent);
    
    /**
     * 使用优惠券
     */
    CouponUsage useCoupon(Long couponId, Long userId, String orderNumber, 
                        BigDecimal originalAmount, String clientIp, String userAgent);
    
    /**
     * 计算优惠券折扣
     */
    BigDecimal calculateDiscount(String code, BigDecimal orderAmount);
    
    /**
     * 激活优惠券
     */
    void activateCoupon(Long id);
    
    /**
     * 停用优惠券
     */
    void deactivateCoupon(Long id);
    
    /**
     * 获取用户的优惠券使用记录
     */
    Page<CouponUsage> getUserCouponUsages(Long userId, Pageable pageable);
    
    /**
     * 获取优惠券的使用记录
     */
    Page<CouponUsage> getCouponUsages(Long couponId, Pageable pageable);
    
    /**
     * 统计用户使用优惠券次数
     */
    long countUserCouponUsage(Long userId, Long couponId);
    
    /**
     * 统计用户总节省金额
     */
    BigDecimal getUserTotalSavings(Long userId);
    
    /**
     * 统计优惠券总使用金额
     */
    BigDecimal getCouponTotalUsage(Long couponId);
    
    /**
     * 检查用户是否已使用过指定优惠券
     */
    boolean hasUserUsedCoupon(Long userId, Long couponId);
    
    /**
     * 增加优惠券查看次数
     */
    void increaseCouponViewCount(Long id);
    
    /**
     * 增加优惠券领取次数
     */
    void increaseCouponClaimCount(Long id);
    
    /**
     * 获取即将过期的优惠券
     */
    List<Coupon> getExpiringCoupons(int days);
    
    /**
     * 更新过期优惠券状态
     */
    void updateExpiredCoupons();
    
    /**
     * 批量创建优惠券
     */
    List<Coupon> batchCreateCoupons(List<Coupon> coupons);
    
    /**
     * 根据用户等级获取可用优惠券
     */
    List<Coupon> getCouponsForUserLevel(Integer userLevel);
    
    /**
     * 统计优惠券使用情况
     */
    List<Object[]> getCouponUsageStatistics(LocalDateTime startTime, LocalDateTime endTime);
}