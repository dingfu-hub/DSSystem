package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.entity.Coupon;
import com.globalfashion.entity.CouponUsage;
import com.globalfashion.repository.CouponRepository;
import com.globalfashion.repository.CouponUsageRepository;
import com.globalfashion.repository.UserRepository;
import com.globalfashion.service.CouponService;

/**
 * 优惠券服务实现类
 *
 * @author GlobalFashion
 */
@Service
@Transactional
public class CouponServiceImpl implements CouponService {
    
    @Autowired
    private CouponRepository couponRepository;
    
    @Autowired
    private CouponUsageRepository couponUsageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Override
    public Coupon createCoupon(Coupon coupon) {
        // 检查优惠券代码是否已存在
        if (couponRepository.existsByCode(coupon.getCode())) {
            throw new BusinessException("优惠券代码已存在: " + coupon.getCode());
        }
        
        // 验证日期
        if (coupon.getValidFrom().isAfter(coupon.getValidTo())) {
            throw new BusinessException("开始日期不能晚于结束日期");
        }
        
        // 计算剩余数量
        coupon.recalculateRemainingQuantity();
        
        return couponRepository.save(coupon);
    }
    
    @Override
    public Coupon updateCoupon(Long id, Coupon coupon) {
        Coupon existingCoupon = getCouponById(id);
        
        // 保留原有的使用数量等统计信息
        coupon.setId(existingCoupon.getId());
        coupon.setUsedQuantity(existingCoupon.getUsedQuantity());
        coupon.setViewCount(existingCoupon.getViewCount());
        coupon.setClaimCount(existingCoupon.getClaimCount());
        coupon.setSuccessUsageCount(existingCoupon.getSuccessUsageCount());
        
        // 重新计算剩余数量
        coupon.recalculateRemainingQuantity();
        
        return couponRepository.save(coupon);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Coupon getCouponById(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new BusinessException("优惠券不存在: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Coupon getCouponByCode(String code) {
        return couponRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("优惠券不存在: " + code));
    }
    
    @Override
    public void deleteCoupon(Long id) {
        Coupon coupon = getCouponById(id);
        
        // 检查是否已被使用
        if (coupon.getUsedQuantity() != null && coupon.getUsedQuantity() > 0) {
            throw new BusinessException("已被使用的优惠券不能删除");
        }
        
        couponRepository.delete(coupon);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Coupon> getCoupons(Pageable pageable) {
        return couponRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Coupon> getCouponsByCondition(Coupon.CouponType couponType, Boolean isActive, 
                                            String name, Pageable pageable) {
        return couponRepository.findByConditions(couponType, isActive, name, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Coupon> getValidCoupons(Pageable pageable) {
        LocalDateTime now = LocalDateTime.now();
        return couponRepository.findValidCoupons(now, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getNewUserCoupons() {
        LocalDateTime now = LocalDateTime.now();
        return couponRepository.findNewUserCoupons(now);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getBirthdayCoupons() {
        LocalDateTime now = LocalDateTime.now();
        return couponRepository.findBirthdayCoupons(now);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getAutoApplyCoupons() {
        LocalDateTime now = LocalDateTime.now();
        return couponRepository.findAutoApplyCoupons(now);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean validateCoupon(String code, Long userId, BigDecimal orderAmount) {
        try {
            Optional<Coupon> couponOpt = couponRepository.findByCodeAndIsActive(code, true);
            if (couponOpt.isEmpty()) {
                return false;
            }
            
            Coupon coupon = couponOpt.get();
            
            // 检查有效性
            if (!coupon.isValid()) {
                return false;
            }
            
            // 检查最低订单金额
            if (coupon.getMinOrderAmount() != null && 
                orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
                return false;
            }
            
            // 检查用户使用次数
            if (coupon.getUsageLimitPerUser() != null) {
                long userUsageCount = countUserCouponUsage(userId, coupon.getId());
                if (userUsageCount >= coupon.getUsageLimitPerUser()) {
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    @Override
    public CouponUsage validateAndUseCoupon(String code, Long userId, String orderNumber, 
                                          BigDecimal originalAmount, String clientIp, String userAgent) {
        // 验证优惠券
        if (!validateCoupon(code, userId, originalAmount)) {
            throw new BusinessException("优惠券不可用");
        }
        
        Coupon coupon = getCouponByCode(code);
        return useCoupon(coupon.getId(), userId, orderNumber, originalAmount, clientIp, userAgent);
    }
    
    @Override
    public CouponUsage useCoupon(Long couponId, Long userId, String orderNumber, 
                               BigDecimal originalAmount, String clientIp, String userAgent) {
        Coupon coupon = getCouponById(couponId);
        
        // 再次验证
        if (!coupon.isValid()) {
            throw new BusinessException("优惠券已失效");
        }
        
        // 计算折扣金额
        BigDecimal discountAmount = coupon.calculateDiscount(originalAmount);
        BigDecimal finalAmount = originalAmount.subtract(discountAmount);
        
        // 创建使用记录
        CouponUsage usage = new CouponUsage();
        usage.setCouponId(couponId);
        usage.setUserId(userId);
        usage.setOrderNumber(orderNumber);
        usage.setOriginalAmount(originalAmount);
        usage.setDiscountAmount(discountAmount);
        usage.setFinalAmount(finalAmount);
        usage.setUsedAt(LocalDateTime.now());
        usage.setClientIp(clientIp);
        usage.setUserAgent(userAgent);
        
        // 保存使用记录
        usage = couponUsageRepository.save(usage);
        
        // 更新优惠券使用统计
        coupon.use();
        couponRepository.save(coupon);
        
        return usage;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateDiscount(String code, BigDecimal orderAmount) {
        try {
            Coupon coupon = getCouponByCode(code);
            return coupon.calculateDiscount(orderAmount);
        } catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }
    
    @Override
    public void activateCoupon(Long id) {
        Coupon coupon = getCouponById(id);
        coupon.setIsActive(true);
        couponRepository.save(coupon);
    }
    
    @Override
    public void deactivateCoupon(Long id) {
        Coupon coupon = getCouponById(id);
        coupon.setIsActive(false);
        couponRepository.save(coupon);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<CouponUsage> getUserCouponUsages(Long userId, Pageable pageable) {
        return couponUsageRepository.findByUserIdOrderByUsedAtDesc(userId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<CouponUsage> getCouponUsages(Long couponId, Pageable pageable) {
        return couponUsageRepository.findByCouponIdOrderByUsedAtDesc(couponId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countUserCouponUsage(Long userId, Long couponId) {
        return couponUsageRepository.countByUserIdAndCouponId(userId, couponId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getUserTotalSavings(Long userId) {
        BigDecimal total = couponUsageRepository.sumDiscountAmountByUserId(userId);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCouponTotalUsage(Long couponId) {
        BigDecimal total = couponUsageRepository.sumDiscountAmountByCouponId(couponId);
        return total != null ? total : BigDecimal.ZERO;
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasUserUsedCoupon(Long userId, Long couponId) {
        return couponUsageRepository.existsByUserIdAndCouponId(userId, couponId);
    }
    
    @Override
    public void increaseCouponViewCount(Long id) {
        Coupon coupon = getCouponById(id);
        coupon.increaseViewCount();
        couponRepository.save(coupon);
    }
    
    @Override
    public void increaseCouponClaimCount(Long id) {
        Coupon coupon = getCouponById(id);
        coupon.increaseClaimCount();
        couponRepository.save(coupon);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getExpiringCoupons(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endTime = now.plusDays(days);
        return couponRepository.findExpiringCoupons(now, endTime);
    }
    
    @Override
    public void updateExpiredCoupons() {
        LocalDateTime now = LocalDateTime.now();
        List<Coupon> expiredCoupons = couponRepository.findExpiredCoupons(now);
        
        for (Coupon coupon : expiredCoupons) {
            coupon.setIsActive(false);
            couponRepository.save(coupon);
        }
    }
    
    @Override
    public List<Coupon> batchCreateCoupons(List<Coupon> coupons) {
        // 批量验证优惠券代码唯一性
        for (Coupon coupon : coupons) {
            if (couponRepository.existsByCode(coupon.getCode())) {
                throw new BusinessException("优惠券代码已存在: " + coupon.getCode());
            }
            // 计算剩余数量
            coupon.recalculateRemainingQuantity();
        }
        
        return couponRepository.saveAll(coupons);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getCouponsForUserLevel(Integer userLevel) {
        LocalDateTime now = LocalDateTime.now();
        return couponRepository.findCouponsForUserLevel(userLevel, now);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getCouponUsageStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        return couponUsageRepository.getCouponUsageStatistics(startTime, endTime);
    }
}