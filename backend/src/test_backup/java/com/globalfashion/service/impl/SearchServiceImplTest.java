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
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * SearchServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class SearchServiceImplTest {

    @Mock
    private SearchRecordRepository searchRecordRepository;
    
    @Mock
    private SearchSuggestionRepository searchSuggestionRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private CategoryRepository categoryRepository;
    
    @Mock
    private BrandRepository brandRepository;

    @InjectMocks
    private SearchServiceImpl searchService;

    private SearchRecord testSearchRecord;
    private SearchSuggestion testSearchSuggestion;
    private Product testProduct;
    private Brand testBrand;
    private Category testCategory;

    @BeforeEach
    void setUp() {
        // 创建测试搜索记录
        testSearchRecord = SearchRecord.builder()
                .id(1L)
                .keyword("nike shoes")
                .userId(100L)
                .ipAddress("192.168.1.1")
                .resultCount(15L)
                .filters("{\"category\":\"shoes\"}")
                .createdAt(LocalDateTime.now())
                .build();

        // 创建测试搜索建议
        testSearchSuggestion = SearchSuggestion.builder()
                .id(1L)
                .keyword("nike")
                .searchCount(150L)
                .enabled(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // 创建测试品牌
        testBrand = Brand.builder()
                .id(1L)
                .name("Nike")
                .description("Just Do It")
                .logo("nike-logo.png")
                .productCount(50L)
                .build();

        // 创建测试分类
        testCategory = Category.builder()
                .id(1L)
                .name("Running Shoes")
                .description("Professional running shoes")
                .productCount(25L)
                .build();

        // 创建测试产品
        testProduct = Product.builder()
                .id(1L)
                .name("Nike Air Max 270")
                .description("Comfortable running shoes")
                .sku("NIKE-001")
                .retailPrice(new BigDecimal("899.00"))
                .salePrice(new BigDecimal("699.00"))
                .status(Product.ProductStatus.PUBLISHED)
                .averageRating(4.5f)
                .salesCount(100L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testSearch_WithKeyword_Success() {
        // Given
        String keyword = "nike shoes";
        Map<String, Object> filters = new HashMap<>();
        filters.put("category", "shoes");
        
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        List<Brand> brands = Arrays.asList(testBrand);
        List<Category> categories = Arrays.asList(testCategory);
        List<SearchSuggestion> suggestions = Arrays.asList(testSearchSuggestion);
        
        Pageable pageable = PageRequest.of(0, 20);
        
        when(productRepository.searchByKeyword(eq(keyword), any(Pageable.class)))
            .thenReturn(productPage);
        when(brandRepository.findByNameContainingIgnoreCaseOrderByProductCountDesc(eq(keyword), any(Pageable.class)))
            .thenReturn(brands);
        when(categoryRepository.findByNameContainingIgnoreCaseOrderByProductCountDesc(eq(keyword), any(Pageable.class)))
            .thenReturn(categories);
        when(searchSuggestionRepository.findByKeywordStartingWithIgnoreCaseAndEnabledTrue(eq(keyword), any(Pageable.class)))
            .thenReturn(suggestions);
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(testSearchRecord);

        // When
        Map<String, Object> result = searchService.search(keyword, filters, "price_asc", 0, 20, 100L, "192.168.1.1");

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("products"));
        assertTrue(result.containsKey("brands"));
        assertTrue(result.containsKey("categories"));
        assertTrue(result.containsKey("suggestions"));
        assertTrue(result.containsKey("statistics"));
        
        Page<Product> resultProducts = (Page<Product>) result.get("products");
        assertEquals(1, resultProducts.getContent().size());
        assertEquals("Nike Air Max 270", resultProducts.getContent().get(0).getName());
        
        verify(searchRecordRepository).save(any(SearchRecord.class));
    }

    @Test
    void testSearch_EmptyKeyword_ReturnsPublishedProducts() {
        // Given
        String keyword = "";
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productRepository.findByStatusAndDeletedAtIsNull(eq(Product.ProductStatus.PUBLISHED), any(Pageable.class)))
            .thenReturn(productPage);
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(testSearchRecord);

        // When
        Map<String, Object> result = searchService.search(keyword, null, "price_asc", 0, 20, null, "192.168.1.1");

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("products"));
        
        Page<Product> resultProducts = (Page<Product>) result.get("products");
        assertEquals(1, resultProducts.getContent().size());
        
        verify(productRepository).findByStatusAndDeletedAtIsNull(eq(Product.ProductStatus.PUBLISHED), any(Pageable.class));
    }

    @Test
    void testSearch_Exception_ReturnsEmptyResult() {
        // Given
        String keyword = "test";
        when(productRepository.searchByKeyword(anyString(), any(Pageable.class)))
            .thenThrow(new RuntimeException("Database error"));

        // When
        Map<String, Object> result = searchService.search(keyword, null, null, 0, 20, null, "192.168.1.1");

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("products"));
        assertTrue(result.containsKey("brands"));
        assertTrue(result.containsKey("categories"));
        assertTrue(result.containsKey("suggestions"));
        
        Page<Product> resultProducts = (Page<Product>) result.get("products");
        assertEquals(0, resultProducts.getTotalElements());
    }

    @Test
    void testRecordSearch_Success() {
        // Given
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(testSearchRecord);

        // When
        SearchRecord result = searchService.recordSearch(testSearchRecord);

        // Then
        assertNotNull(result);
        assertEquals("nike shoes", result.getKeyword());
        assertEquals(100L, result.getUserId());
        
        verify(searchRecordRepository).save(testSearchRecord);
    }

    @Test
    void testRecordSearch_Exception_ThrowsException() {
        // Given
        when(searchRecordRepository.save(any(SearchRecord.class)))
            .thenThrow(new RuntimeException("Save failed"));

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
            () -> searchService.recordSearch(testSearchRecord));
        assertEquals("Save failed", exception.getMessage());
    }

    @Test
    void testGetSuggestions_ValidPrefix_ReturnsSuggestions() {
        // Given
        String prefix = "ni";
        List<SearchSuggestion> suggestions = Arrays.asList(testSearchSuggestion);
        
        when(searchSuggestionRepository.findByKeywordStartingWithIgnoreCaseAndEnabledTrue(eq(prefix), any(Pageable.class)))
            .thenReturn(suggestions);

        // When
        List<SearchSuggestion> result = searchService.getSuggestions(prefix, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("nike", result.get(0).getKeyword());
        
        verify(searchSuggestionRepository).findByKeywordStartingWithIgnoreCaseAndEnabledTrue(eq(prefix), any(Pageable.class));
    }

    @Test
    void testGetSuggestions_ShortPrefix_ReturnsEmpty() {
        // Given
        String prefix = "n";

        // When
        List<SearchSuggestion> result = searchService.getSuggestions(prefix, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        
        verify(searchSuggestionRepository, never()).findByKeywordStartingWithIgnoreCaseAndEnabledTrue(anyString(), any(Pageable.class));
    }

    @Test
    void testGetSuggestions_Exception_ReturnsEmpty() {
        // Given
        String prefix = "nike";
        when(searchSuggestionRepository.findByKeywordStartingWithIgnoreCaseAndEnabledTrue(anyString(), any(Pageable.class)))
            .thenThrow(new RuntimeException("Database error"));

        // When
        List<SearchSuggestion> result = searchService.getSuggestions(prefix, 10);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetTrendingSearches_Success() {
        // Given
        List<SearchSuggestion> trending = Arrays.asList(testSearchSuggestion);
        
        when(searchSuggestionRepository.findTrendingSearches(any(LocalDateTime.class), any(Pageable.class)))
            .thenReturn(trending);

        // When
        List<SearchSuggestion> result = searchService.getTrendingSearches(5);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("nike", result.get(0).getKeyword());
        
        verify(searchSuggestionRepository).findTrendingSearches(any(LocalDateTime.class), any(Pageable.class));
    }

    @Test
    void testGetTrendingSearches_Exception_ReturnsEmpty() {
        // Given
        when(searchSuggestionRepository.findTrendingSearches(any(LocalDateTime.class), any(Pageable.class)))
            .thenThrow(new RuntimeException("Database error"));

        // When
        List<SearchSuggestion> result = searchService.getTrendingSearches(5);

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetSearchHistory_ValidUserId_ReturnsHistory() {
        // Given
        Long userId = 100L;
        List<SearchRecord> history = Arrays.asList(testSearchRecord);
        Page<SearchRecord> historyPage = new PageImpl<>(history);
        Pageable pageable = PageRequest.of(0, 10);
        
        when(searchRecordRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable))
            .thenReturn(historyPage);

        // When
        Page<SearchRecord> result = searchService.getSearchHistory(userId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("nike shoes", result.getContent().get(0).getKeyword());
        
        verify(searchRecordRepository).findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    @Test
    void testGetSearchHistory_NullUserId_ReturnsEmpty() {
        // Given
        Long userId = null;
        Pageable pageable = PageRequest.of(0, 10);

        // When
        Page<SearchRecord> result = searchService.getSearchHistory(userId, pageable);

        // Then
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        
        verify(searchRecordRepository, never()).findByUserIdOrderByCreatedAtDesc(any(), any());
    }

    @Test
    void testCreateSuggestion_NewKeyword_CreatesSuggestion() {
        // Given
        SearchSuggestion newSuggestion = SearchSuggestion.builder()
                .keyword("adidas")
                .build();
        
        when(searchSuggestionRepository.findByKeywordIgnoreCase("adidas"))
            .thenReturn(Optional.empty());
        when(searchSuggestionRepository.save(any(SearchSuggestion.class)))
            .thenReturn(newSuggestion);

        // When
        SearchSuggestion result = searchService.createSuggestion(newSuggestion);

        // Then
        assertNotNull(result);
        verify(searchSuggestionRepository).findByKeywordIgnoreCase("adidas");
        verify(searchSuggestionRepository).save(any(SearchSuggestion.class));
    }

    @Test
    void testCreateSuggestion_ExistingKeyword_UpdatesCount() {
        // Given
        SearchSuggestion newSuggestion = SearchSuggestion.builder()
                .keyword("nike")
                .build();
        
        when(searchSuggestionRepository.findByKeywordIgnoreCase("nike"))
            .thenReturn(Optional.of(testSearchSuggestion));
        when(searchSuggestionRepository.save(any(SearchSuggestion.class)))
            .thenReturn(testSearchSuggestion);

        // When
        SearchSuggestion result = searchService.createSuggestion(newSuggestion);

        // Then
        assertNotNull(result);
        verify(searchSuggestionRepository).findByKeywordIgnoreCase("nike");
        verify(searchSuggestionRepository).save(testSearchSuggestion);
    }

    @Test
    void testUpdateSearchStatistics_Success() {
        // Given
        doNothing().when(searchSuggestionRepository).incrementSearchCount("nike shoes");

        // When
        searchService.updateSearchStatistics(testSearchRecord);

        // Then
        verify(searchSuggestionRepository).incrementSearchCount("nike shoes");
    }
}