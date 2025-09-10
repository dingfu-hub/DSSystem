package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.request.SearchRequest;
import com.globalfashion.dto.response.SearchResponse;
import com.globalfashion.entity.Brand;
import com.globalfashion.entity.Category;
import com.globalfashion.entity.Product;
import com.globalfashion.entity.SearchRecord;
import com.globalfashion.entity.SearchSuggestion;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.repository.SearchRecordRepository;
import com.globalfashion.repository.SearchSuggestionRepository;

/**
 * SearchServiceImpl单元测试
 * 测试搜索服务的所有核心功能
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
    private SearchRequest testSearchRequest;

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
                .name("Shoes")
                .description("Footwear collection")
                .productCount(100L)
                .build();

        // 创建测试产品
        testProduct = Product.builder()
                .id(1L)
                .name("Nike Air Max 270")
                .description("Comfortable running shoes for daily training")
                .shortDescription("Nike running shoes")
                .sku("NIKE-001")
                .categoryId(1L)
                .brandId(1L)
                .retailPrice(new BigDecimal("899.00"))
                .wholesalePrice(new BigDecimal("600.00"))
                .status(Product.ProductStatus.PUBLISHED)
                .stockQuantity(100)
                .salesCount(50)
                .averageRating(4.5f)
                .reviewCount(20)
                .images("image1.jpg,image2.jpg")
                .tags("sport,running,comfortable")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        // 创建测试搜索请求
        testSearchRequest = SearchRequest.builder()
                .keyword("nike shoes")
                .categoryId(1L)
                .brandId(1L)
                .minPrice(new BigDecimal("100.00"))
                .maxPrice(new BigDecimal("1000.00"))
                .tag("sport")
                .sortBy("price_asc")
                .page(0)
                .size(20)
                .userId(100L)
                .build();
    }

    @Test
    void testSearch_WithSearchRequest_Success() {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        List<Brand> brands = Arrays.asList(testBrand);
        List<Category> categories = Arrays.asList(testCategory);
        List<SearchSuggestion> suggestions = Arrays.asList(testSearchSuggestion);
        
        when(productRepository.searchByKeyword(eq("nike shoes"), any(Pageable.class)))
            .thenReturn(productPage);
        when(brandRepository.findByNameContainingIgnoreCaseOrderByProductCountDesc(eq("nike shoes"), any(Pageable.class)))
            .thenReturn(brands);
        when(categoryRepository.findByNameContainingIgnoreCaseOrderByProductCountDesc(eq("nike shoes"), any(Pageable.class)))
            .thenReturn(categories);
        when(searchSuggestionRepository.findByKeywordStartingWithIgnoreCaseAndEnabledTrue(eq("nike shoes"), any(Pageable.class)))
            .thenReturn(suggestions);
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(testSearchRecord);

        // When
        SearchResponse result = searchService.search(testSearchRequest, "Mozilla/5.0", "192.168.1.1");

        // Then
        assertNotNull(result);
        assertEquals("nike shoes", result.getKeyword());
        assertEquals(1, result.getProducts().size());
        assertEquals("Nike Air Max 270", result.getProducts().get(0).getName());
        assertEquals(1L, result.getTotalElements());
        assertEquals(1, result.getSuggestions().size());
        assertEquals("database", result.getSource());
        assertFalse(result.getFallback());
        
        verify(searchRecordRepository).save(any(SearchRecord.class));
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
    void testDeleteSearchHistory_Success() {
        // Given
        when(searchRecordRepository.findById(1L)).thenReturn(Optional.of(testSearchRecord));

        // When
        boolean result = searchService.deleteSearchHistory(100L, 1L);

        // Then
        assertTrue(result);
        verify(searchRecordRepository).findById(1L);
        verify(searchRecordRepository).deleteById(1L);
    }

    @Test
    void testDeleteSearchHistory_WrongUser_ReturnsFalse() {
        // Given
        when(searchRecordRepository.findById(1L)).thenReturn(Optional.of(testSearchRecord));

        // When
        boolean result = searchService.deleteSearchHistory(999L, 1L); // 不同的用户ID

        // Then
        assertFalse(result);
        verify(searchRecordRepository).findById(1L);
        verify(searchRecordRepository, never()).deleteById(1L);
    }

    @Test
    void testClearSearchHistory_Success() {
        // Given
        when(searchRecordRepository.deleteByUserId(100L)).thenReturn(5);

        // When
        int result = searchService.clearSearchHistory(100L);

        // Then
        assertEquals(5, result);
        verify(searchRecordRepository).deleteByUserId(100L);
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

    @Test
    void testPerformDatabaseSearch_CallsSearchMethod() {
        // Given
        String keyword = "nike";
        Map<String, Object> filters = new HashMap<>();
        
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productRepository.searchByKeyword(eq(keyword), any(Pageable.class)))
            .thenReturn(productPage);
        when(searchRecordRepository.save(any(SearchRecord.class))).thenReturn(testSearchRecord);

        // When
        Map<String, Object> result = searchService.performDatabaseSearch(
            keyword, filters, "price_asc", 0, 20, 100L, "192.168.1.1");

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("products"));
        verify(productRepository).searchByKeyword(eq(keyword), any(Pageable.class));
    }

    @Test
    void testCleanupExpiredRecords_Success() {
        // Given
        when(searchRecordRepository.deleteByCreatedAtBefore(any(LocalDateTime.class))).thenReturn(10);

        // When
        int result = searchService.cleanupExpiredRecords(30);

        // Then
        assertEquals(10, result);
        verify(searchRecordRepository).deleteByCreatedAtBefore(any(LocalDateTime.class));
    }

    @Test
    void testIsDuplicateSuggestion_ExistingKeyword_ReturnsTrue() {
        // Given
        when(searchSuggestionRepository.findByKeywordIgnoreCase("nike"))
            .thenReturn(Optional.of(testSearchSuggestion));

        // When
        boolean result = searchService.isDuplicateSuggestion("nike");

        // Then
        assertTrue(result);
        verify(searchSuggestionRepository).findByKeywordIgnoreCase("nike");
    }

    @Test
    void testIsDuplicateSuggestion_NewKeyword_ReturnsFalse() {
        // Given
        when(searchSuggestionRepository.findByKeywordIgnoreCase("adidas"))
            .thenReturn(Optional.empty());

        // When
        boolean result = searchService.isDuplicateSuggestion("adidas");

        // Then
        assertFalse(result);
        verify(searchSuggestionRepository).findByKeywordIgnoreCase("adidas");
    }

    @Test
    void testGetSmartSuggestions_ReturnsTrendingSearches() {
        // Given
        List<SearchSuggestion> trending = Arrays.asList(testSearchSuggestion);
        
        when(searchSuggestionRepository.findTrendingSearches(any(LocalDateTime.class), any(Pageable.class)))
            .thenReturn(trending);

        // When
        List<SearchSuggestion> result = searchService.getSmartSuggestions(100L, 5);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(searchSuggestionRepository).findTrendingSearches(any(LocalDateTime.class), any(Pageable.class));
    }
}