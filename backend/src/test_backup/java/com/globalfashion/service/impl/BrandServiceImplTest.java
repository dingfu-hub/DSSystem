package com.globalfashion.service.impl;

import com.globalfashion.entity.Brand;
import com.globalfashion.repository.BrandRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * BrandServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class BrandServiceImplTest {

    @Mock
    private BrandRepository brandRepository;

    @InjectMocks
    private BrandServiceImpl brandService;

    private Brand testBrand;

    @BeforeEach
    void setUp() {
        testBrand = Brand.builder()
                .id(1L)
                .name("Nike")
                .description("Just Do It")
                .logo("nike-logo.png")
                .website("https://www.nike.com")
                .isActive(true)
                .isFeatured(true)
                .productCount(100L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateBrand_Success() {
        // Given
        when(brandRepository.existsByName("Nike")).thenReturn(false);
        when(brandRepository.save(any(Brand.class))).thenReturn(testBrand);

        // When
        Brand result = brandService.createBrand(testBrand);

        // Then
        assertNotNull(result);
        assertEquals("Nike", result.getName());
        assertEquals("Just Do It", result.getDescription());
        verify(brandRepository).existsByName("Nike");
        verify(brandRepository).save(any(Brand.class));
    }

    @Test
    void testCreateBrand_DuplicateName_ThrowsException() {
        // Given
        when(brandRepository.existsByName("Nike")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> brandService.createBrand(testBrand));
        assertTrue(exception.getMessage().contains("品牌名称已存在"));
        
        verify(brandRepository).existsByName("Nike");
        verify(brandRepository, never()).save(any());
    }

    @Test
    void testGetBrandById_Success() {
        // Given
        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));

        // When
        Optional<Brand> result = brandService.getBrandById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Nike", result.get().getName());
        verify(brandRepository).findById(1L);
    }

    @Test
    void testGetBrandById_NotFound() {
        // Given
        when(brandRepository.findById(999L)).thenReturn(Optional.empty());

        // When
        Optional<Brand> result = brandService.getBrandById(999L);

        // Then
        assertFalse(result.isPresent());
        verify(brandRepository).findById(999L);
    }

    @Test
    void testUpdateBrand_Success() {
        // Given
        Brand updatedBrand = Brand.builder()
                .name("Nike Updated")
                .description("Updated description")
                .website("https://www.nike.com/updated")
                .build();
                
        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));
        when(brandRepository.save(any(Brand.class))).thenReturn(testBrand);

        // When
        Brand result = brandService.updateBrand(1L, updatedBrand);

        // Then
        assertNotNull(result);
        verify(brandRepository).findById(1L);
        verify(brandRepository).save(any(Brand.class));
    }

    @Test
    void testUpdateBrand_NotFound_ThrowsException() {
        // Given
        Brand updatedBrand = Brand.builder().name("Updated").build();
        when(brandRepository.findById(999L)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> brandService.updateBrand(999L, updatedBrand));
        assertTrue(exception.getMessage().contains("品牌不存在"));
        
        verify(brandRepository).findById(999L);
        verify(brandRepository, never()).save(any());
    }

    @Test
    void testDeleteBrand_Success() {
        // Given
        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));

        // When
        brandService.deleteBrand(1L);

        // Then
        verify(brandRepository).findById(1L);
        verify(brandRepository).delete(testBrand);
    }

    @Test
    void testGetAllBrands_Success() {
        // Given
        Page<Brand> brandPage = new PageImpl<>(Arrays.asList(testBrand));
        when(brandRepository.findAll(any(PageRequest.class))).thenReturn(brandPage);

        // When
        Page<Brand> result = brandService.getAllBrands(PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(brandRepository).findAll(any(PageRequest.class));
    }

    @Test
    void testGetActiveBrands_Success() {
        // Given
        Page<Brand> brandPage = new PageImpl<>(Arrays.asList(testBrand));
        when(brandRepository.findByIsActiveTrueOrderByNameAsc(any(PageRequest.class)))
                .thenReturn(brandPage);

        // When
        Page<Brand> result = brandService.getActiveBrands(PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(brandRepository).findByIsActiveTrueOrderByNameAsc(any(PageRequest.class));
    }

    @Test
    void testGetFeaturedBrands_Success() {
        // Given
        when(brandRepository.findByIsFeaturedTrueAndIsActiveTrueOrderByProductCountDesc(10))
                .thenReturn(Arrays.asList(testBrand));

        // When
        var result = brandService.getFeaturedBrands(10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(brandRepository).findByIsFeaturedTrueAndIsActiveTrueOrderByProductCountDesc(10);
    }

    @Test
    void testSearchBrands_Success() {
        // Given
        String keyword = "nike";
        Page<Brand> brandPage = new PageImpl<>(Arrays.asList(testBrand));
        when(brandRepository.findByNameContainingIgnoreCaseAndIsActiveTrue(eq(keyword), any(PageRequest.class)))
                .thenReturn(brandPage);

        // When
        Page<Brand> result = brandService.searchBrands(keyword, PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(brandRepository).findByNameContainingIgnoreCaseAndIsActiveTrue(eq(keyword), any(PageRequest.class));
    }

    @Test
    void testActivateBrand_Success() {
        // Given
        testBrand.setIsActive(false);
        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));
        when(brandRepository.save(any(Brand.class))).thenReturn(testBrand);

        // When
        brandService.activateBrand(1L);

        // Then
        verify(brandRepository).findById(1L);
        verify(brandRepository).save(any(Brand.class));
    }

    @Test
    void testDeactivateBrand_Success() {
        // Given
        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));
        when(brandRepository.save(any(Brand.class))).thenReturn(testBrand);

        // When
        brandService.deactivateBrand(1L);

        // Then
        verify(brandRepository).findById(1L);
        verify(brandRepository).save(any(Brand.class));
    }

    @Test
    void testSetFeatured_Success() {
        // Given
        testBrand.setIsFeatured(false);
        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));
        when(brandRepository.save(any(Brand.class))).thenReturn(testBrand);

        // When
        brandService.setFeatured(1L, true);

        // Then
        verify(brandRepository).findById(1L);
        verify(brandRepository).save(any(Brand.class));
    }

    @Test
    void testUpdateProductCount_Success() {
        // Given
        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));
        when(brandRepository.save(any(Brand.class))).thenReturn(testBrand);

        // When
        brandService.updateProductCount(1L, 150L);

        // Then
        verify(brandRepository).findById(1L);
        verify(brandRepository).save(any(Brand.class));
    }

    @Test
    void testGetBrandStatistics_Success() {
        // Given
        when(brandRepository.count()).thenReturn(50L);
        when(brandRepository.countByIsActiveTrue()).thenReturn(45L);
        when(brandRepository.countByIsFeaturedTrue()).thenReturn(10L);

        // When
        var result = brandService.getBrandStatistics();

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("totalBrands"));
        assertTrue(result.containsKey("activeBrands"));
        assertTrue(result.containsKey("featuredBrands"));
        
        verify(brandRepository).count();
        verify(brandRepository).countByIsActiveTrue();
        verify(brandRepository).countByIsFeaturedTrue();
    }
}