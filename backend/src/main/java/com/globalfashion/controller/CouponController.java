package com.globalfashion.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.CreateCouponRequest;
import com.globalfashion.dto.request.UpdateCouponRequest;
import com.globalfashion.dto.request.UseCouponRequest;
import com.globalfashion.dto.response.CouponResponse;
import com.globalfashion.dto.response.CouponUsageResponse;
import com.globalfashion.entity.Coupon;
import com.globalfashion.entity.CouponUsage;
import com.globalfashion.security.SecurityUtils;
import com.globalfashion.service.CouponService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/**
 * 优惠券控制器
 *
 * @author GlobalFashion
 */
@Slf4j
@Tag(name = "优惠券管理", description = "优惠券相关接口")
@RestController
@RequestMapping("/api/coupons")
@Validated
public class CouponController {
    
    @Autowired
    private CouponService couponService;
    
    /**
     * 创建优惠券
     */
    @Operation(summary = "创建优惠券", description = "创建新的优惠券")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResult<CouponResponse>> createCoupon(
            @Validated @RequestBody CreateCouponRequest request) {
        log.info("创建优惠券请求: {}", request.getCode());
        
        Coupon coupon = convertToEntity(request);
        Coupon createdCoupon = couponService.createCoupon(coupon);
        CouponResponse response = convertToResponse(createdCoupon);
        
        return ResponseEntity.ok(ApiResult.success("优惠券创建成功", response));
    }
    
    /**
     * 更新优惠券
     */
    @Operation(summary = "更新优惠券", description = "更新现有优惠券信息")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResult<CouponResponse>> updateCoupon(
            @Parameter(description = "优惠券ID") @PathVariable Long id,
            @Validated @RequestBody UpdateCouponRequest request) {
        log.info("更新优惠券请求: {}", id);
        
        Coupon coupon = convertToEntity(request);
        Coupon updatedCoupon = couponService.updateCoupon(id, coupon);
        CouponResponse response = convertToResponse(updatedCoupon);
        
        return ResponseEntity.ok(ApiResult.success("优惠券更新成功", response));
    }
    
    /**
     * 获取优惠券详情
     */
    @Operation(summary = "获取优惠券详情", description = "根据ID获取优惠券详细信息")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResult<CouponResponse>> getCoupon(
            @Parameter(description = "优惠券ID") @PathVariable Long id) {
        log.info("获取优惠券详情: {}", id);
        
        Coupon coupon = couponService.getCouponById(id);
        
        // 增加查看次数
        couponService.increaseCouponViewCount(id);
        
        CouponResponse response = convertToResponse(coupon);
        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }
    
    /**
     * 根据代码获取优惠券
     */
    @Operation(summary = "根据代码获取优惠券", description = "根据优惠券代码获取优惠券信息")
    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResult<CouponResponse>> getCouponByCode(
            @Parameter(description = "优惠券代码") @PathVariable String code) {
        log.info("根据代码获取优惠券: {}", code);
        
        Coupon coupon = couponService.getCouponByCode(code);
        CouponResponse response = convertToResponse(coupon);
        
        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }
    
    /**
     * 分页查询优惠券
     */
    @Operation(summary = "分页查询优惠券", description = "分页获取优惠券列表")
    @GetMapping
    public ResponseEntity<ApiResult<Page<CouponResponse>>> getCoupons(
            @Parameter(description = "优惠券类型") @RequestParam(required = false) Coupon.CouponType couponType,
            @Parameter(description = "是否激活") @RequestParam(required = false) Boolean isActive,
            @Parameter(description = "优惠券名称") @RequestParam(required = false) String name,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("分页查询优惠券: type={}, active={}, name={}", couponType, isActive, name);
        
        Page<Coupon> coupons = couponService.getCouponsByCondition(couponType, isActive, name, pageable);
        Page<CouponResponse> response = coupons.map(this::convertToResponse);
        
        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }
    
    /**
     * 获取有效优惠券
     */
    @Operation(summary = "获取有效优惠券", description = "获取当前有效的优惠券列表")
    @GetMapping("/valid")
    public ResponseEntity<ApiResult<Page<CouponResponse>>> getValidCoupons(
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("获取有效优惠券列表");
        
        Page<Coupon> coupons = couponService.getValidCoupons(pageable);
        Page<CouponResponse> response = coupons.map(this::convertToResponse);
        
        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }
    
    /**
     * 获取新用户优惠券
     */
    @Operation(summary = "获取新用户优惠券", description = "获取新用户专用优惠券")
    @GetMapping("/new-user")
    public ResponseEntity<ApiResult<List<CouponResponse>>> getNewUserCoupons() {
        log.info("获取新用户优惠券");
        
        List<Coupon> coupons = couponService.getNewUserCoupons();
        List<CouponResponse> response = coupons.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }
    
    /**
     * 获取生日特惠券
     */
    @Operation(summary = "获取生日特惠券", description = "获取生日特惠优惠券")
    @GetMapping("/birthday")
    public ResponseEntity<ApiResult<List<CouponResponse>>> getBirthdayCoupons() {
        log.info("获取生日特惠券");
        
        List<Coupon> coupons = couponService.getBirthdayCoupons();
        List<CouponResponse> response = coupons.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }
    
    /**
     * 验证优惠券
     */
    @Operation(summary = "验证优惠券", description = "验证优惠券是否可用")
    @GetMapping("/validate/{code}")
    public ResponseEntity<ApiResult<Boolean>> validateCoupon(
            @Parameter(description = "优惠券代码") @PathVariable String code,
            @Parameter(description = "订单金额") @RequestParam BigDecimal orderAmount) {
        log.info("验证优惠券: code={}, amount={}", code, orderAmount);
        
        Long userId = SecurityUtils.getCurrentUserId();
        boolean isValid = couponService.validateCoupon(code, userId, orderAmount);
        
        return ResponseEntity.ok(ApiResult.success("验证完成", isValid));
    }
    
    /**
     * 计算优惠券折扣
     */
    @Operation(summary = "计算优惠券折扣", description = "计算优惠券能节省的金额")
    @GetMapping("/calculate/{code}")
    public ResponseEntity<ApiResult<BigDecimal>> calculateDiscount(
            @Parameter(description = "优惠券代码") @PathVariable String code,
            @Parameter(description = "订单金额") @RequestParam BigDecimal orderAmount) {
        log.info("计算优惠券折扣: code={}, amount={}", code, orderAmount);
        
        BigDecimal discount = couponService.calculateDiscount(code, orderAmount);
        
        return ResponseEntity.ok(ApiResult.success("计算完成", discount));
    }
    
    /**
     * 使用优惠券
     */
    @Operation(summary = "使用优惠券", description = "使用优惠券并创建使用记录")
    @PostMapping("/use")
    public ResponseEntity<ApiResult<CouponUsageResponse>> useCoupon(
            @Validated @RequestBody UseCouponRequest request,
            HttpServletRequest httpRequest) {
        log.info("使用优惠券: {}", request.getCode());
        
        Long userId = SecurityUtils.getCurrentUserId();
        String clientIp = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        CouponUsage usage = couponService.validateAndUseCoupon(
                request.getCode(), userId, request.getOrderNumber(), 
                request.getOrderAmount(), clientIp, userAgent);
        
        CouponUsageResponse response = convertToUsageResponse(usage);
        
        return ResponseEntity.ok(ApiResult.success("优惠券使用成功", response));
    }
    
    /**
     * 激活优惠券
     */
    @Operation(summary = "激活优惠券", description = "激活指定的优惠券")
    @PostMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResult<Void>> activateCoupon(
            @Parameter(description = "优惠券ID") @PathVariable Long id) {
        log.info("激活优惠券: {}", id);
        
        couponService.activateCoupon(id);
        
        return ResponseEntity.ok(ApiResult.success("优惠券激活成功", null));
    }
    
    /**
     * 停用优惠券
     */
    @Operation(summary = "停用优惠券", description = "停用指定的优惠券")
    @PostMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResult<Void>> deactivateCoupon(
            @Parameter(description = "优惠券ID") @PathVariable Long id) {
        log.info("停用优惠券: {}", id);
        
        couponService.deactivateCoupon(id);
        
        return ResponseEntity.ok(ApiResult.success("优惠券停用成功", null));
    }
    
    /**
     * 删除优惠券
     */
    @Operation(summary = "删除优惠券", description = "删除指定的优惠券")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResult<Void>> deleteCoupon(
            @Parameter(description = "优惠券ID") @PathVariable Long id) {
        log.info("删除优惠券: {}", id);
        
        couponService.deleteCoupon(id);
        
        return ResponseEntity.ok(ApiResult.success("优惠券删除成功", null));
    }
    
    /**
     * 获取用户优惠券使用记录
     */
    @Operation(summary = "获取用户优惠券使用记录", description = "分页获取当前用户的优惠券使用记录")
    @GetMapping("/usage/my")
    public ResponseEntity<ApiResult<Page<CouponUsageResponse>>> getMyUsages(
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("获取用户优惠券使用记录");
        
        Long userId = SecurityUtils.getCurrentUserId();
        Page<CouponUsage> usages = couponService.getUserCouponUsages(userId, pageable);
        Page<CouponUsageResponse> response = usages.map(this::convertToUsageResponse);
        
        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }
    
    /**
     * 获取优惠券使用记录
     */
    @Operation(summary = "获取优惠券使用记录", description = "分页获取指定优惠券的使用记录")
    @GetMapping("/{id}/usage")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResult<Page<CouponUsageResponse>>> getCouponUsages(
            @Parameter(description = "优惠券ID") @PathVariable Long id,
            @PageableDefault(size = 20) Pageable pageable) {
        log.info("获取优惠券使用记录: {}", id);
        
        Page<CouponUsage> usages = couponService.getCouponUsages(id, pageable);
        Page<CouponUsageResponse> response = usages.map(this::convertToUsageResponse);
        
        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }
    
    /**
     * 获取用户总节省金额
     */
    @Operation(summary = "获取用户总节省金额", description = "获取当前用户使用优惠券的总节省金额")
    @GetMapping("/savings/my")
    public ResponseEntity<ApiResult<BigDecimal>> getMySavings() {
        log.info("获取用户总节省金额");
        
        Long userId = SecurityUtils.getCurrentUserId();
        BigDecimal totalSavings = couponService.getUserTotalSavings(userId);
        
        return ResponseEntity.ok(ApiResult.success("获取成功", totalSavings));
    }
    
    /**
     * 更新过期优惠券状态
     */
    @Operation(summary = "更新过期优惠券状态", description = "批量更新过期优惠券的状态")
    @PostMapping("/update-expired")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResult<Void>> updateExpiredCoupons() {
        log.info("更新过期优惠券状态");
        
        couponService.updateExpiredCoupons();
        
        return ResponseEntity.ok(ApiResult.success("更新完成", null));
    }
    
    /**
     * 转换创建请求为实体
     */
    private Coupon convertToEntity(CreateCouponRequest request) {
        Coupon coupon = new Coupon();
        BeanUtils.copyProperties(request, coupon);
        return coupon;
    }
    
    /**
     * 转换更新请求为实体
     */
    private Coupon convertToEntity(UpdateCouponRequest request) {
        Coupon coupon = new Coupon();
        BeanUtils.copyProperties(request, coupon);
        return coupon;
    }
    
    /**
     * 转换实体为响应DTO
     */
    private CouponResponse convertToResponse(Coupon coupon) {
        CouponResponse response = new CouponResponse();
        BeanUtils.copyProperties(coupon, response);
        
        // 设置枚举描述
        if (coupon.getCouponType() != null) {
            response.setCouponTypeDescription(coupon.getCouponType().getDescription());
        }
        if (coupon.getDiscountType() != null) {
            response.setDiscountTypeDescription(coupon.getDiscountType().getDescription());
        }
        if (coupon.getApplicableScope() != null) {
            response.setApplicableScopeDescription(coupon.getApplicableScope().getDescription());
        }
        if (coupon.getUserRestriction() != null) {
            response.setUserRestrictionDescription(coupon.getUserRestriction().getDescription());
        }
        
        // 设置状态
        response.setIsValid(coupon.isValid());
        response.setIsExpired(coupon.isExpired());
        response.setIsUsedUp(coupon.isUsedUp());
        
        // 计算剩余天数
        if (coupon.getValidTo() != null) {
            long days = ChronoUnit.DAYS.between(LocalDateTime.now(), coupon.getValidTo());
            response.setRemainingDays(Math.max(0, days));
        }
        
        // 计算使用率
        if (coupon.getTotalQuantity() != null && coupon.getTotalQuantity() > 0) {
            BigDecimal usageRate = BigDecimal.valueOf(coupon.getUsedQuantity() == null ? 0 : coupon.getUsedQuantity())
                    .divide(BigDecimal.valueOf(coupon.getTotalQuantity()), 4, BigDecimal.ROUND_HALF_UP)
                    .multiply(new BigDecimal("100"));
            response.setUsageRate(usageRate);
        }
        
        return response;
    }
    
    /**
     * 转换使用记录为响应DTO
     */
    private CouponUsageResponse convertToUsageResponse(CouponUsage usage) {
        CouponUsageResponse response = new CouponUsageResponse();
        BeanUtils.copyProperties(usage, response);
        
        // 设置优惠券信息
        if (usage.getCoupon() != null) {
            response.setCouponCode(usage.getCoupon().getCode());
            response.setCouponName(usage.getCoupon().getName());
        }
        
        // 设置用户信息
        if (usage.getUser() != null) {
            response.setUsername(usage.getUser().getUsername());
        }
        
        // 设置计算字段
        response.setSavingsPercentage(usage.getSavingsPercentage());
        response.setIsValidUsage(usage.isValidUsage());
        
        return response;
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}