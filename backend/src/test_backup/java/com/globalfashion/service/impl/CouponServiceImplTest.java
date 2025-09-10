package com.globalfashion.service.impl;

import com.globalfashion.entity.*;
import com.globalfashion.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CouponServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class CouponServiceImplTest {

    @Mock
    private CouponRepository couponRepository;
    
    @Mock
    private CouponUsageRepository couponUsageRepository;
    
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CouponServiceImpl couponService;

    private Coupon testCoupon;
    private CouponUsage testCouponUsage;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .build();

        testCoupon = Coupon.builder()
                .id(1L)
                .code("TEST10")
                .name("测试优惠券")
                .description("测试用优惠券")
                .discountType(Coupon.DiscountType.PERCENTAGE)
                .discountValue(new BigDecimal("10"))
                .minOrderAmount(new BigDecimal("100"))
                .maxDiscountAmount(new BigDecimal("50"))
                .totalQuantity(100)
                .usedQuantity(10)
                .status(Coupon.CouponStatus.ACTIVE)
                .startTime(LocalDateTime.now().minusDays(1))
                .endTime(LocalDateTime.now().plusDays(30))
                .createdAt(LocalDateTime.now())
                .build();

        testCouponUsage = CouponUsage.builder()
                .id(1L)
                .couponId(1L)
                .userId(1L)
                .orderNumber("ORD-20240907-001")
                .discountAmount(new BigDecimal("10"))
                .usedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateCoupon_Success() {
        // Given
        when(couponRepository.existsByCode("TEST10")).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenReturn(testCoupon);

        // When
        Coupon result = couponService.createCoupon(testCoupon);

        // Then
        assertNotNull(result);
        assertEquals("TEST10", result.getCode());
        assertEquals("测试优惠券", result.getName());
        verify(couponRepository).existsByCode("TEST10");
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void testCreateCoupon_DuplicateCode_ThrowsException() {
        // Given
        when(couponRepository.existsByCode("TEST10")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> couponService.createCoupon(testCoupon));
        assertTrue(exception.getMessage().contains("优惠券代码已存在"));
        
        verify(couponRepository).existsByCode("TEST10");
        verify(couponRepository, never()).save(any());
    }

    @Test
    void testValidateAndUseCoupon_Success() {
        // Given
        when(couponRepository.findByCodeAndStatus("TEST10", Coupon.CouponStatus.ACTIVE))
                .thenReturn(Optional.of(testCoupon));
        when(couponUsageRepository.existsByCouponIdAndUserId(1L, 1L)).thenReturn(false);
        when(couponRepository.save(any(Coupon.class))).thenReturn(testCoupon);
        when(couponUsageRepository.save(any(CouponUsage.class))).thenReturn(testCouponUsage);

        // When
        Coupon result = couponService.validateAndUseCoupon("TEST10", 1L, new BigDecimal("200"));

        // Then
        assertNotNull(result);
        verify(couponRepository).findByCodeAndStatus("TEST10", Coupon.CouponStatus.ACTIVE);
        verify(couponUsageRepository).save(any(CouponUsage.class));
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void testValidateAndUseCoupon_CouponNotFound_ThrowsException() {
        // Given
        when(couponRepository.findByCodeAndStatus("INVALID", Coupon.CouponStatus.ACTIVE))
                .thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> couponService.validateAndUseCoupon("INVALID", 1L, new BigDecimal("200")));
        assertTrue(exception.getMessage().contains("优惠券不存在或已失效"));
        
        verify(couponUsageRepository, never()).save(any());
    }

    @Test
    void testValidateAndUseCoupon_AlreadyUsed_ThrowsException() {
        // Given
        when(couponRepository.findByCodeAndStatus("TEST10", Coupon.CouponStatus.ACTIVE))
                .thenReturn(Optional.of(testCoupon));
        when(couponUsageRepository.existsByCouponIdAndUserId(1L, 1L)).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> couponService.validateAndUseCoupon("TEST10", 1L, new BigDecimal("200")));
        assertTrue(exception.getMessage().contains("您已使用过此优惠券"));
        
        verify(couponUsageRepository, never()).save(any());
    }

    @Test
    void testCalculateDiscount_PercentageType_Success() {
        // When
        BigDecimal discount = couponService.calculateDiscount(testCoupon, new BigDecimal("200"));

        // Then
        assertEquals(new BigDecimal("20.00"), discount);
    }

    @Test
    void testCalculateDiscount_FixedAmountType_Success() {
        // Given
        testCoupon.setDiscountType(Coupon.DiscountType.FIXED_AMOUNT);
        testCoupon.setDiscountValue(new BigDecimal("15"));

        // When
        BigDecimal discount = couponService.calculateDiscount(testCoupon, new BigDecimal("200"));

        // Then
        assertEquals(new BigDecimal("15"), discount);
    }

    @Test
    void testGetCouponById_Success() {
        // Given
        when(couponRepository.findById(1L)).thenReturn(Optional.of(testCoupon));

        // When
        Optional<Coupon> result = couponService.getCouponById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("TEST10", result.get().getCode());
        verify(couponRepository).findById(1L);
    }

    @Test
    void testUpdateCoupon_Success() {
        // Given
        Coupon updatedCoupon = Coupon.builder()
                .name("更新的优惠券")
                .description("更新的描述")
                .build();
                
        when(couponRepository.findById(1L)).thenReturn(Optional.of(testCoupon));
        when(couponRepository.save(any(Coupon.class))).thenReturn(testCoupon);

        // When
        Coupon result = couponService.updateCoupon(1L, updatedCoupon);

        // Then
        assertNotNull(result);
        verify(couponRepository).findById(1L);
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void testDeleteCoupon_Success() {
        // Given
        when(couponRepository.findById(1L)).thenReturn(Optional.of(testCoupon));

        // When
        couponService.deleteCoupon(1L);

        // Then
        verify(couponRepository).findById(1L);
        verify(couponRepository).delete(testCoupon);
    }

    @Test
    void testGetActiveCoupons_Success() {
        // Given
        Page<Coupon> couponPage = new PageImpl<>(Arrays.asList(testCoupon));
        when(couponRepository.findByStatusAndStartTimeBeforeAndEndTimeAfter(
                eq(Coupon.CouponStatus.ACTIVE), any(), any(), any()))
                .thenReturn(couponPage);

        // When
        Page<Coupon> result = couponService.getActiveCoupons(PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(couponRepository).findByStatusAndStartTimeBeforeAndEndTimeAfter(
                eq(Coupon.CouponStatus.ACTIVE), any(), any(), any());
    }

    @Test
    void testGetUserCoupons_Success() {
        // Given
        when(couponUsageRepository.findByUserIdOrderByUsedAtDesc(eq(1L), any()))
                .thenReturn(new PageImpl<>(Arrays.asList(testCouponUsage)));

        // When
        Page<CouponUsage> result = couponService.getUserCoupons(1L, PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(couponUsageRepository).findByUserIdOrderByUsedAtDesc(eq(1L), any());
    }

    @Test
    void testActivateCoupon_Success() {
        // Given
        testCoupon.setStatus(Coupon.CouponStatus.INACTIVE);
        when(couponRepository.findById(1L)).thenReturn(Optional.of(testCoupon));
        when(couponRepository.save(any(Coupon.class))).thenReturn(testCoupon);

        // When
        couponService.activateCoupon(1L);

        // Then
        verify(couponRepository).findById(1L);
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void testDeactivateCoupon_Success() {
        // Given
        when(couponRepository.findById(1L)).thenReturn(Optional.of(testCoupon));
        when(couponRepository.save(any(Coupon.class))).thenReturn(testCoupon);

        // When
        couponService.deactivateCoupon(1L);

        // Then
        verify(couponRepository).findById(1L);
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void testGetCouponStatistics_Success() {
        // Given
        when(couponRepository.count()).thenReturn(50L);
        when(couponRepository.countByStatus(Coupon.CouponStatus.ACTIVE)).thenReturn(30L);
        when(couponUsageRepository.count()).thenReturn(200L);

        // When
        var result = couponService.getCouponStatistics();

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("totalCoupons"));
        assertTrue(result.containsKey("activeCoupons"));
        assertTrue(result.containsKey("totalUsage"));
        
        verify(couponRepository).count();
        verify(couponRepository).countByStatus(Coupon.CouponStatus.ACTIVE);
        verify(couponUsageRepository).count();
    }

    @Test
    void testExpireCoupons_Success() {
        // Given
        when(couponRepository.findByStatusAndEndTimeBefore(eq(Coupon.CouponStatus.ACTIVE), any()))
                .thenReturn(Arrays.asList(testCoupon));
        when(couponRepository.saveAll(any())).thenReturn(Arrays.asList(testCoupon));

        // When
        couponService.expireCoupons();

        // Then
        verify(couponRepository).findByStatusAndEndTimeBefore(eq(Coupon.CouponStatus.ACTIVE), any());
        verify(couponRepository).saveAll(any());
    }
}