package com.globalfashion.service.impl;

import com.globalfashion.entity.Product;
import com.globalfashion.entity.Brand;
import com.globalfashion.entity.Category;
import com.globalfashion.entity.ProductVariant;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.repository.BrandRepository;
import com.globalfashion.repository.CategoryRepository;
import com.globalfashion.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ProductServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private BrandRepository brandRepository;
    
    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProductServiceImpl productService;

    private Product testProduct;
    private Brand testBrand;
    private Category testCategory;
    private ProductVariant testVariant;

    @BeforeEach
    void setUp() {
        // 创建测试品牌
        testBrand = Brand.builder()
                .id(1L)
                .name("Nike")
                .description("Just Do It")
                .logo("nike-logo.png")
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        // 创建测试分类
        testCategory = Category.builder()
                .id(1L)
                .name("Running Shoes")
                .description("Professional running shoes")
                .parentId(null)
                .level(1)
                .sortOrder(1)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .build();

        // 创建测试产品变体
        testVariant = ProductVariant.builder()
                .id(1L)
                .sku("NIKE-001-42")
                .color("Black")
                .size("42")
                .stockQuantity(100)
                .additionalPrice(BigDecimal.ZERO)
                .isDefault(true)
                .createdAt(LocalDateTime.now())
                .build();

        // 创建测试产品
        testProduct = Product.builder()
                .id(1L)
                .name("Nike Air Max 270")
                .description("Comfortable running shoes with air cushioning")
                .sku("NIKE-001")
                .brand(testBrand)
                .category(testCategory)
                .retailPrice(new BigDecimal("899.00"))
                .salePrice(new BigDecimal("699.00"))
                .stockQuantity(100)
                .status(Product.ProductStatus.PUBLISHED)
                .averageRating(4.5f)
                .reviewCount(128L)
                .salesCount(256L)
                .variants(Arrays.asList(testVariant))
                .tags(Arrays.asList("running", "comfort", "nike"))
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateProduct_Success() {
        // Given
        when(brandRepository.findById(1L)).thenReturn(Optional.of(testBrand));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(productRepository.existsBySku("NIKE-001")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        Product result = productService.createProduct(testProduct);

        // Then
        assertNotNull(result);
        assertEquals("Nike Air Max 270", result.getName());
        assertEquals("NIKE-001", result.getSku());
        assertEquals(Product.ProductStatus.PUBLISHED, result.getStatus());
        
        verify(productRepository).existsBySku("NIKE-001");
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testCreateProduct_DuplicateSku_ThrowsException() {
        // Given
        when(productRepository.existsBySku("NIKE-001")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> productService.createProduct(testProduct));
        assertEquals("SKU already exists: NIKE-001", exception.getMessage());
        
        verify(productRepository).existsBySku("NIKE-001");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testUpdateProduct_Success() {
        // Given
        Long productId = 1L;
        Product updatedProduct = Product.builder()
                .name("Nike Air Max 270 Updated")
                .description("Updated description")
                .retailPrice(new BigDecimal("999.00"))
                .build();
                
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        Product result = productService.updateProduct(productId, updatedProduct);

        // Then
        assertNotNull(result);
        verify(productRepository).findById(productId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testUpdateProduct_NotFound_ThrowsException() {
        // Given
        Long productId = 999L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> productService.updateProduct(productId, testProduct));
        assertEquals("Product not found with id: " + productId, exception.getMessage());
        
        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testGetProductById_Success() {
        // Given
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));

        // When
        Optional<Product> result = productService.getProductById(productId);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Nike Air Max 270", result.get().getName());
        verify(productRepository).findById(productId);
    }

    @Test
    void testGetProductById_NotFound() {
        // Given
        Long productId = 999L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When
        Optional<Product> result = productService.getProductById(productId);

        // Then
        assertFalse(result.isPresent());
        verify(productRepository).findById(productId);
    }

    @Test
    void testGetAllProducts_Success() {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findAll(pageable)).thenReturn(productPage);

        // When
        Page<Product> result = productService.getAllProducts(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Nike Air Max 270", result.getContent().get(0).getName());
        verify(productRepository).findAll(pageable);
    }

    @Test
    void testDeleteProduct_Success() {
        // Given
        Long productId = 1L;
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));

        // When
        productService.deleteProduct(productId);

        // Then
        verify(productRepository).findById(productId);
        verify(productRepository).delete(testProduct);
    }

    @Test
    void testDeleteProduct_NotFound_ThrowsException() {
        // Given
        Long productId = 999L;
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> productService.deleteProduct(productId));
        assertEquals("Product not found with id: " + productId, exception.getMessage());
        
        verify(productRepository).findById(productId);
        verify(productRepository, never()).delete(any(Product.class));
    }

    @Test
    void testSearchProductsByName_Success() {
        // Given
        String searchTerm = "Nike";
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findByNameContainingIgnoreCase(searchTerm, pageable))
            .thenReturn(productPage);

        // When
        Page<Product> result = productService.searchProductsByName(searchTerm, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Nike Air Max 270", result.getContent().get(0).getName());
        verify(productRepository).findByNameContainingIgnoreCase(searchTerm, pageable);
    }

    @Test
    void testGetProductsByCategory_Success() {
        // Given
        Long categoryId = 1L;
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findByCategoryId(categoryId, pageable))
            .thenReturn(productPage);

        // When
        Page<Product> result = productService.getProductsByCategory(categoryId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(productRepository).findByCategoryId(categoryId, pageable);
    }

    @Test
    void testGetProductsByBrand_Success() {
        // Given
        Long brandId = 1L;
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findByBrandId(brandId, pageable))
            .thenReturn(productPage);

        // When
        Page<Product> result = productService.getProductsByBrand(brandId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(productRepository).findByBrandId(brandId, pageable);
    }

    @Test
    void testGetProductsByPriceRange_Success() {
        // Given
        BigDecimal minPrice = new BigDecimal("500.00");
        BigDecimal maxPrice = new BigDecimal("1000.00");
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findByRetailPriceBetween(minPrice, maxPrice, pageable))
            .thenReturn(productPage);

        // When
        Page<Product> result = productService.getProductsByPriceRange(minPrice, maxPrice, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(productRepository).findByRetailPriceBetween(minPrice, maxPrice, pageable);
    }

    @Test
    void testUpdateStock_Success() {
        // Given
        Long productId = 1L;
        Integer newStock = 50;
        
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));
        when(productRepository.save(any(Product.class))).thenReturn(testProduct);

        // When
        Product result = productService.updateStock(productId, newStock);

        // Then
        assertNotNull(result);
        verify(productRepository).findById(productId);
        verify(productRepository).save(any(Product.class));
    }

    @Test
    void testUpdateStock_InsufficientStock_ThrowsException() {
        // Given
        Long productId = 1L;
        Integer newStock = -10; // 负数库存
        
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> productService.updateStock(productId, newStock));
        assertTrue(exception.getMessage().contains("Insufficient stock"));
        
        verify(productRepository).findById(productId);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void testGetPopularProducts_Success() {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findByStatusOrderBySalesCountDesc(Product.ProductStatus.PUBLISHED, pageable))
            .thenReturn(products);

        // When
        List<Product> result = productService.getPopularProducts(10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository).findByStatusOrderBySalesCountDesc(any(), any());
    }

    @Test
    void testGetFeaturedProducts_Success() {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(productRepository.findByIsFeaturedTrueAndStatusOrderByCreatedAtDesc(Product.ProductStatus.PUBLISHED, pageable))
            .thenReturn(products);

        // When
        List<Product> result = productService.getFeaturedProducts(10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(productRepository).findByIsFeaturedTrueAndStatusOrderByCreatedAtDesc(any(), any());
    }
}