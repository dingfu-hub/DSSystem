package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.entity.Coupon;
import com.globalfashion.entity.CouponUsage;
import com.globalfashion.entity.User;
import com.globalfashion.exception.BusinessException;
import com.globalfashion.repository.CouponRepository;
import com.globalfashion.repository.CouponUsageRepository;
import com.globalfashion.repository.UserRepository;
import com.globalfashion.service.CouponService;

import jakarta.persistence.criteria.Predicate;
import lombok.extern.slf4j.Slf4j;

/**
 * 优惠券服务实现类
 *
 * @author GlobalFashion
 */
@Slf4j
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
        log.info("创建优惠券: {}", coupon.getCode());
        
        // 检查优惠券代码是否已存在
        if (couponRepository.existsByCode(coupon.getCode())) {
            throw new BusinessException("优惠券代码已存在: " + coupon.getCode());
        }
        
        // 计算剩余数量
        if (coupon.getRemainingQuantity() == null) {
            coupon.setRemainingQuantity(coupon.getTotalQuantity());
        }
        
        // 设置默认值
        if (coupon.getIsActive() == null) {
            coupon.setIsActive(true);
        }
        if (coupon.getUsedQuantity() == null) {
            coupon.setUsedQuantity(0);
        }
        if (coupon.getViewCount() == null) {
            coupon.setViewCount(0);
        }
        if (coupon.getClaimCount() == null) {
            coupon.setClaimCount(0);
        }
        if (coupon.getSuccessUsageCount() == null) {
            coupon.setSuccessUsageCount(0);
        }
        
        return couponRepository.save(coupon);
    }
    
    @Override
    public Coupon updateCoupon(Long id, Coupon coupon) {
        log.info("更新优惠券: {}", id);
        
        Coupon existingCoupon = getCouponById(id);
        
        // 检查代码是否与其他优惠券冲突
        if (!existingCoupon.getCode().equals(coupon.getCode()) && 
            couponRepository.existsByCode(coupon.getCode())) {
            throw new BusinessException("优惠券代码已存在: " + coupon.getCode());
        }
        
        // 更新字段
        existingCoupon.setName(coupon.getName());
        existingCoupon.setCode(coupon.getCode());
        existingCoupon.setDescription(coupon.getDescription());
        existingCoupon.setCouponType(coupon.getCouponType());
        existingCoupon.setDiscountType(coupon.getDiscountType());
        existingCoupon.setDiscountValue(coupon.getDiscountValue());
        existingCoupon.setMinOrderAmount(coupon.getMinOrderAmount());
        existingCoupon.setMaxDiscountAmount(coupon.getMaxDiscountAmount());
        existingCoupon.setValidFrom(coupon.getValidFrom());
        existingCoupon.setValidTo(coupon.getValidTo());
        existingCoupon.setTotalQuantity(coupon.getTotalQuantity());
        existingCoupon.setUsageLimitPerUser(coupon.getUsageLimitPerUser());
        existingCoupon.setIsActive(coupon.getIsActive());
        existingCoupon.setIsStackable(coupon.getIsStackable());
        existingCoupon.setAutoApply(coupon.getAutoApply());
        existingCoupon.setApplicableScope(coupon.getApplicableScope());
        existingCoupon.setApplicableProductIds(coupon.getApplicableProductIds());
        existingCoupon.setApplicableCategoryIds(coupon.getApplicableCategoryIds());
        existingCoupon.setApplicableBrandIds(coupon.getApplicableBrandIds());
        existingCoupon.setExcludedProductIds(coupon.getExcludedProductIds());
        existingCoupon.setUserRestriction(coupon.getUserRestriction());
        existingCoupon.setRestrictedUserIds(coupon.getRestrictedUserIds());
        existingCoupon.setMinUserLevel(coupon.getMinUserLevel());
        existingCoupon.setFirstOrderOnly(coupon.getFirstOrderOnly());
        existingCoupon.setNewUserOnly(coupon.getNewUserOnly());
        existingCoupon.setBirthdaySpecial(coupon.getBirthdaySpecial());
        existingCoupon.setMarketingText(coupon.getMarketingText());
        existingCoupon.setImageUrl(coupon.getImageUrl());
        existingCoupon.setColorCode(coupon.getColorCode());
        
        // 重新计算剩余数量
        existingCoupon.recalculateRemainingQuantity();
        
        return couponRepository.save(existingCoupon);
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
        log.info("删除优惠券: {}", id);
        
        Coupon coupon = getCouponById(id);
        
        // 检查是否有使用记录
        long usageCount = couponUsageRepository.countByCouponIdAndUsedAtBetween(
            id, LocalDateTime.now().minusYears(1), LocalDateTime.now());
        
        if (usageCount > 0) {
            // 如果有使用记录，只是停用而不删除
            coupon.setIsActive(false);
            couponRepository.save(coupon);
            log.info("优惠券已停用而非删除，因为存在使用记录: {}", id);
        } else {
            couponRepository.delete(coupon);
            log.info("优惠券已删除: {}", id);
        }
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
        Specification<Coupon> spec = (root, query, criteriaBuilder) -> {
            Predicate predicate = criteriaBuilder.conjunction();
            
            if (couponType != null) {
                predicate = criteriaBuilder.and(predicate, 
                    criteriaBuilder.equal(root.get("couponType"), couponType));
            }
            
            if (isActive != null) {
                predicate = criteriaBuilder.and(predicate, 
                    criteriaBuilder.equal(root.get("isActive"), isActive));
            }
            
            if (name != null && !name.trim().isEmpty()) {
                predicate = criteriaBuilder.and(predicate, 
                    criteriaBuilder.like(root.get("name"), "%" + name.trim() + "%"));
            }
            
            return predicate;
        };
        
        return couponRepository.findAll(spec, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Coupon> getValidCoupons(Pageable pageable) {
        return couponRepository.findValidCoupons(LocalDateTime.now(), pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getNewUserCoupons() {
        return couponRepository.findNewUserCoupons(LocalDateTime.now());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getBirthdayCoupons() {
        return couponRepository.findBirthdayCoupons(LocalDateTime.now());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getAutoApplyCoupons() {
        return couponRepository.findAutoApplyCoupons(LocalDateTime.now());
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
            
            // 检查有效期
            LocalDateTime now = LocalDateTime.now();
            if (coupon.getValidFrom().isAfter(now) || coupon.getValidTo().isBefore(now)) {
                return false;
            }
            
            // 检查剩余数量
            if (coupon.getRemainingQuantity() != null && coupon.getRemainingQuantity() <= 0) {
                return false;
            }
            
            // 检查最低订单金额
            if (coupon.getMinOrderAmount() != null && 
                orderAmount.compareTo(coupon.getMinOrderAmount()) < 0) {
                return false;
            }
            
            // 检查用户使用限制
            if (coupon.getUsageLimitPerUser() != null) {
                long userUsageCount = countUserCouponUsage(userId, coupon.getId());
                if (userUsageCount >= coupon.getUsageLimitPerUser()) {
                    return false;
                }
            }
            
            // 检查新用户限制
            if (coupon.getNewUserOnly() && userId != null) {
                User user = userRepository.findById(userId).orElse(null);
                if (user == null || !user.isNewUser()) {
                    return false;
                }
            }
            
            return true;
        } catch (Exception e) {
            log.error("验证优惠券失败: code={}, userId={}, orderAmount={}", code, userId, orderAmount, e);
            return false;
        }
    }
    
    @Override
    public CouponUsage validateAndUseCoupon(String code, Long userId, String orderNumber, 
                                          BigDecimal originalAmount, String clientIp, String userAgent) {
        log.info("验证并使用优惠券: code={}, userId={}, orderNumber={}", code, userId, orderNumber);
        
        // 验证优惠券
        if (!validateCoupon(code, userId, originalAmount)) {
            throw new BusinessException("优惠券不可用: " + code);
        }
        
        Coupon coupon = getCouponByCode(code);
        return useCoupon(coupon.getId(), userId, orderNumber, originalAmount, clientIp, userAgent);
    }
    
    @Override
    public CouponUsage useCoupon(Long couponId, Long userId, String orderNumber, 
                               BigDecimal originalAmount, String clientIp, String userAgent) {
        log.info("使用优惠券: couponId={}, userId={}, orderNumber={}", couponId, userId, orderNumber);
        
        Coupon coupon = getCouponById(couponId);
        
        // 计算折扣金额
        BigDecimal discountAmount = coupon.calculateDiscount(originalAmount);
        BigDecimal finalAmount = originalAmount.subtract(discountAmount);
        
        // 创建使用记录
        CouponUsage usage = CouponUsage.builder()
                .couponId(couponId)
                .userId(userId)
                .orderNumber(orderNumber)
                .originalAmount(originalAmount)
                .discountAmount(discountAmount)
                .finalAmount(finalAmount)
                .usedAt(LocalDateTime.now())
                .clientIp(clientIp)
                .userAgent(userAgent)
                .build();
        
        // 更新优惠券使用情况
        coupon.use();
        couponRepository.save(coupon);
        
        // 保存使用记录
        return couponUsageRepository.save(usage);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateDiscount(String code, BigDecimal orderAmount) {
        Coupon coupon = getCouponByCode(code);
        return coupon.calculateDiscount(orderAmount);
    }
    
    @Override
    public void activateCoupon(Long id) {
        log.info("激活优惠券: {}", id);
        Coupon coupon = getCouponById(id);
        coupon.setIsActive(true);
        couponRepository.save(coupon);
    }
    
    @Override
    public void deactivateCoupon(Long id) {
        log.info("停用优惠券: {}", id);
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
        return couponUsageRepository.sumDiscountAmountByUserId(userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCouponTotalUsage(Long couponId) {
        return couponUsageRepository.sumDiscountAmountByCouponId(couponId);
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
        log.info("更新过期优惠券状态");
        List<Coupon> expiringCoupons = getExpiringCoupons(0);
        for (Coupon coupon : expiringCoupons) {
            if (coupon.isExpired()) {
                coupon.setIsActive(false);
                couponRepository.save(coupon);
            }
        }
    }
    
    @Override
    public List<Coupon> batchCreateCoupons(List<Coupon> coupons) {
        log.info("批量创建优惠券: {}", coupons.size());
        for (Coupon coupon : coupons) {
            if (couponRepository.existsByCode(coupon.getCode())) {
                throw new BusinessException("优惠券代码已存在: " + coupon.getCode());
            }
        }
        return couponRepository.saveAll(coupons);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Coupon> getCouponsForUserLevel(Integer userLevel) {
        return couponRepository.findValidCoupons(LocalDateTime.now(), PageRequest.of(0, 100))
                .getContent()
                .stream()
                .filter(coupon -> coupon.getMinUserLevel() == null || 
                                coupon.getMinUserLevel() <= userLevel)
                .toList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getCouponUsageStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        // 这里可以实现复杂的统计查询
        // 暂时返回空列表
        return List.of();
    }
}
