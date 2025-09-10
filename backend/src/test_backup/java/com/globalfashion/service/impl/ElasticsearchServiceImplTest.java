package com.globalfashion.service.impl;

import com.globalfashion.entity.Product;
import com.globalfashion.entity.SearchRecord;
import com.globalfashion.entity.elasticsearch.ProductDocument;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.repository.SearchRecordRepository;
import com.globalfashion.repository.SearchSuggestionRepository;
import com.globalfashion.repository.elasticsearch.ProductElasticsearchRepository;
import com.globalfashion.service.SearchService;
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
 * ElasticsearchServiceImpl单元测试
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class ElasticsearchServiceImplTest {

    @Mock
    private ProductElasticsearchRepository productElasticsearchRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private SearchRecordRepository searchRecordRepository;
    
    @Mock
    private SearchSuggestionRepository searchSuggestionRepository;
    
    @Mock
    private SearchService searchService;

    @InjectMocks
    private ElasticsearchServiceImpl elasticsearchService;

    private Product testProduct;
    private ProductDocument testProductDocument;

    @BeforeEach
    void setUp() {
        // 创建测试产品
        testProduct = Product.builder()
                .id(1L)
                .name("Nike Air Max 270")
                .description("Comfortable running shoes for daily training")
                .shortDescription("Nike running shoes")
                .sku("NIKE-001")
                .retailPrice(new BigDecimal("899.00"))
                .wholesalePrice(new BigDecimal("600.00"))
                .status(Product.ProductStatus.PUBLISHED)
                .stockQuantity(100)
                .salesCount(50)
                .averageRating(new BigDecimal("4.5"))
                .reviewCount(20)
                .images("image1.jpg,image2.jpg")
                .tags("nike,shoes,running,sport")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isFeatured(true)
                .color("Black")
                .size("42")
                .material("Mesh")
                .weight(new BigDecimal("0.8"))
                .build();

        // 创建测试文档
        testProductDocument = ProductDocument.builder()
                .id(1L)
                .name("Nike Air Max 270")
                .description("Comfortable running shoes for daily training")
                .shortDescription("Nike running shoes")
                .sku("NIKE-001")
                .retailPrice(new BigDecimal("899.00"))
                .wholesalePrice(new BigDecimal("600.00"))
                .status("PUBLISHED")
                .stockQuantity(100)
                .salesCount(50)
                .averageRating(new BigDecimal("4.5"))
                .reviewCount(20)
                .images(Arrays.asList("image1.jpg", "image2.jpg"))
                .tags(Arrays.asList("nike", "shoes", "running", "sport"))
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isActive(true)
                .isFeatured(true)
                .color("Black")
                .size("42")
                .material("Mesh")
                .weight(0.8)
                .build();
    }

    @Test
    void testSearch_WithKeyword_Success() {
        // Given
        String keyword = "nike shoes";
        Map<String, Object> filters = new HashMap<>();
        Pageable pageable = PageRequest.of(0, 20);
        
        List<ProductDocument> documents = Arrays.asList(testProductDocument);
        Page<ProductDocument> documentPage = new PageImpl<>(documents);
        List<Product> products = Arrays.asList(testProduct);
        
        when(productElasticsearchRepository.searchProducts(eq(keyword), any(Pageable.class)))
                .thenReturn(documentPage);
        when(productRepository.findAllById(anyList())).thenReturn(products);
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(new SearchRecord());

        // When
        Map<String, Object> result = elasticsearchService.search(keyword, filters, "newest", 0, 20, null, "127.0.0.1");

        // Then
        assertNotNull(result);
        assertEquals(products, result.get("products"));
        assertEquals(1L, result.get("totalElements"));
        assertEquals(1, result.get("totalPages"));
        assertEquals(0, result.get("currentPage"));
        assertTrue(result.containsKey("suggestions"));
        assertTrue(result.containsKey("statistics"));
        
        verify(productElasticsearchRepository).searchProducts(keyword, pageable);
        verify(productRepository).findAllById(Arrays.asList(1L));
    }

    @Test
    void testSearch_WithFilters_CategoryFilter() {
        // Given
        String keyword = "shoes";
        Map<String, Object> filters = new HashMap<>();
        filters.put("categoryId", 1L);
        
        List<ProductDocument> documents = Arrays.asList(testProductDocument);
        Page<ProductDocument> documentPage = new PageImpl<>(documents);
        List<Product> products = Arrays.asList(testProduct);
        
        when(productElasticsearchRepository.searchProductsByCategory(eq(keyword), eq(1L), any(Pageable.class)))
                .thenReturn(documentPage);
        when(productRepository.findAllById(anyList())).thenReturn(products);
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(new SearchRecord());

        // When
        Map<String, Object> result = elasticsearchService.search(keyword, filters, "newest", 0, 20, null, "127.0.0.1");

        // Then
        assertNotNull(result);
        verify(productElasticsearchRepository).searchProductsByCategory(keyword, 1L, PageRequest.of(0, 20));
    }

    @Test
    void testSearch_WithFilters_BrandFilter() {
        // Given
        String keyword = "shoes";
        Map<String, Object> filters = new HashMap<>();
        filters.put("brandId", 2L);
        
        List<ProductDocument> documents = Arrays.asList(testProductDocument);
        Page<ProductDocument> documentPage = new PageImpl<>(documents);
        List<Product> products = Arrays.asList(testProduct);
        
        when(productElasticsearchRepository.searchProductsByBrand(eq(keyword), eq(2L), any(Pageable.class)))
                .thenReturn(documentPage);
        when(productRepository.findAllById(anyList())).thenReturn(products);
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(new SearchRecord());

        // When
        Map<String, Object> result = elasticsearchService.search(keyword, filters, "newest", 0, 20, null, "127.0.0.1");

        // Then
        assertNotNull(result);
        verify(productElasticsearchRepository).searchProductsByBrand(keyword, 2L, PageRequest.of(0, 20));
    }

    @Test
    void testSearch_WithFilters_PriceRange() {
        // Given
        String keyword = "shoes";
        Map<String, Object> filters = new HashMap<>();
        filters.put("minPrice", 100.0);
        filters.put("maxPrice", 500.0);
        
        List<ProductDocument> documents = Arrays.asList(testProductDocument);
        Page<ProductDocument> documentPage = new PageImpl<>(documents);
        List<Product> products = Arrays.asList(testProduct);
        
        when(productElasticsearchRepository.searchProductsByPriceRange(eq(keyword), any(BigDecimal.class), any(BigDecimal.class), any(Pageable.class)))
                .thenReturn(documentPage);
        when(productRepository.findAllById(anyList())).thenReturn(products);
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(new SearchRecord());

        // When
        Map<String, Object> result = elasticsearchService.search(keyword, filters, "newest", 0, 20, null, "127.0.0.1");

        // Then
        assertNotNull(result);
        verify(productElasticsearchRepository).searchProductsByPriceRange(eq(keyword), eq(new BigDecimal("100.0")), eq(new BigDecimal("500.0")), any(Pageable.class));
    }

    @Test
    void testSearch_EmptyKeyword_ReturnsAllProducts() {
        // Given
        String keyword = "";
        List<ProductDocument> documents = Arrays.asList(testProductDocument);
        Page<ProductDocument> documentPage = new PageImpl<>(documents);
        List<Product> products = Arrays.asList(testProduct);
        
        when(productElasticsearchRepository.findAll(any(Pageable.class))).thenReturn(documentPage);
        when(productRepository.findAllById(anyList())).thenReturn(products);
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(new SearchRecord());

        // When
        Map<String, Object> result = elasticsearchService.search(keyword, null, "newest", 0, 20, null, "127.0.0.1");

        // Then
        assertNotNull(result);
        verify(productElasticsearchRepository).findAll(any(Pageable.class));
    }

    @Test
    void testSearch_Exception_FallsBackToDatabaseSearch() {
        // Given
        String keyword = "nike";
        when(productElasticsearchRepository.searchProducts(anyString(), any(Pageable.class)))
                .thenThrow(new RuntimeException("Elasticsearch error"));
        
        Map<String, Object> fallbackResult = new HashMap<>();
        fallbackResult.put("products", Collections.emptyList());
        fallbackResult.put("fallback", true);
        
        when(searchService.performDatabaseSearch(anyString(), any(), anyString(), anyInt(), anyInt(), any(), anyString()))
                .thenReturn(fallbackResult);

        // When
        Map<String, Object> result = elasticsearchService.search(keyword, null, "newest", 0, 20, null, "127.0.0.1");

        // Then
        assertNotNull(result);
        assertEquals(true, result.get("fallback"));
        verify(searchService).performDatabaseSearch(keyword, null, "newest", 0, 20, null, "127.0.0.1");
    }

    @Test
    void testIndexProduct_Success() {
        // Given
        when(productElasticsearchRepository.save(any(ProductDocument.class)))
                .thenReturn(testProductDocument);

        // When
        elasticsearchService.indexProduct(testProduct);

        // Then
        verify(productElasticsearchRepository).save(any(ProductDocument.class));
    }

    @Test
    void testIndexProduct_Exception_DoesNotThrow() {
        // Given
        when(productElasticsearchRepository.save(any(ProductDocument.class)))
                .thenThrow(new RuntimeException("Index error"));

        // When & Then - 不应该抛出异常
        assertDoesNotThrow(() -> elasticsearchService.indexProduct(testProduct));
        verify(productElasticsearchRepository).save(any(ProductDocument.class));
    }

    @Test
    void testDeleteProductIndex_Success() {
        // Given
        Long productId = 1L;

        // When
        elasticsearchService.deleteProductIndex(productId);

        // Then
        verify(productElasticsearchRepository).deleteById(productId);
    }

    @Test
    void testDeleteProductIndex_Exception_DoesNotThrow() {
        // Given
        Long productId = 1L;
        doThrow(new RuntimeException("Delete error"))
                .when(productElasticsearchRepository).deleteById(productId);

        // When & Then - 不应该抛出异常
        assertDoesNotThrow(() -> elasticsearchService.deleteProductIndex(productId));
        verify(productElasticsearchRepository).deleteById(productId);
    }

    @Test
    void testReindexAllProducts_Success() {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productRepository.findAll(any(Pageable.class))).thenReturn(productPage);
        when(productElasticsearchRepository.saveAll(anyList())).thenReturn(Arrays.asList(testProductDocument));

        // When
        elasticsearchService.reindexAllProducts();

        // Then
        verify(productElasticsearchRepository).deleteAll();
        verify(productRepository, atLeastOnce()).findAll(any(Pageable.class));
        verify(productElasticsearchRepository, atLeastOnce()).saveAll(anyList());
    }

    @Test
    void testGetSearchSuggestions_Success() {
        // Given
        String keyword = "ni";
        List<ProductDocument> documents = Arrays.asList(testProductDocument);
        
        when(productElasticsearchRepository.findSuggestions(eq(keyword), any(Pageable.class)))
                .thenReturn(documents);

        // When
        List<String> suggestions = elasticsearchService.getSearchSuggestions(keyword, 10);

        // Then
        assertNotNull(suggestions);
        assertEquals(1, suggestions.size());
        assertEquals("Nike Air Max 270", suggestions.get(0));
        verify(productElasticsearchRepository).findSuggestions(keyword, PageRequest.of(0, 10));
    }

    @Test
    void testGetSearchSuggestions_ShortKeyword_ReturnsEmpty() {
        // Given
        String keyword = "a";

        // When
        List<String> suggestions = elasticsearchService.getSearchSuggestions(keyword, 10);

        // Then
        assertNotNull(suggestions);
        assertTrue(suggestions.isEmpty());
        verifyNoInteractions(productElasticsearchRepository);
    }

    @Test
    void testGetSearchSuggestions_Exception_ReturnsEmpty() {
        // Given
        String keyword = "nike";
        when(productElasticsearchRepository.findSuggestions(anyString(), any(Pageable.class)))
                .thenThrow(new RuntimeException("Search error"));

        // When
        List<String> suggestions = elasticsearchService.getSearchSuggestions(keyword, 10);

        // Then
        assertNotNull(suggestions);
        assertTrue(suggestions.isEmpty());
    }

    @Test
    void testConvertToDocument() {
        // Given - testProduct 已在 setUp 中创建

        // When - 通过反射调用私有方法或测试公共方法的副作用
        elasticsearchService.indexProduct(testProduct);

        // Then - 验证保存时传递的文档结构正确
        verify(productElasticsearchRepository).save(argThat(document -> 
            document.getId().equals(1L) &&
            document.getName().equals("Nike Air Max 270") &&
            document.getSku().equals("NIKE-001") &&
            document.getIsActive().equals(true) &&
            document.getIsFeatured().equals(true)
        ));
    }
}