package com.globalfashion.controller;

import com.globalfashion.entity.Product;
import com.globalfashion.entity.Category;
import com.globalfashion.entity.Brand;
import com.globalfashion.service.ProductService;
import com.globalfashion.service.RecommendationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;

/**
 * ProductController单元测试
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @MockBean
    private RecommendationService recommendationService;

    @Autowired
    private ObjectMapper objectMapper;

    private Product testProduct;
    private Category testCategory;
    private Brand testBrand;

    @BeforeEach
    void setUp() {
        testCategory = Category.builder()
                .id(1L)
                .name("Running Shoes")
                .description("Professional running shoes")
                .build();

        testBrand = Brand.builder()
                .id(1L)
                .name("Nike")
                .description("Just Do It")
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Nike Air Max 270")
                .description("Comfortable running shoes for daily training")
                .shortDescription("Nike running shoes")
                .sku("NIKE-001")
                .retailPrice(new BigDecimal("899.00"))
                .salePrice(new BigDecimal("699.00"))
                .category(testCategory)
                .brand(testBrand)
                .status(Product.ProductStatus.PUBLISHED)
                .stockQuantity(100)
                .averageRating(4.5f)
                .salesCount(50)
                .reviewCount(20)
                .images("image1.jpg,image2.jpg")
                .tags("nike,shoes,running,sport")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isFeatured(true)
                .build();
    }

    @Test
    void testGetAllProducts_Success() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productService.getAllProducts(any())).thenReturn(productPage);

        // When & Then
        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].name").value("Nike Air Max 270"))
                .andExpect(jsonPath("$.content[0].sku").value("NIKE-001"))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(productService).getAllProducts(any());
    }

    @Test
    void testGetProductById_Success() throws Exception {
        // Given
        when(productService.getProductById(1L)).thenReturn(Optional.of(testProduct));

        // When & Then
        mockMvc.perform(get("/api/products/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Nike Air Max 270"))
                .andExpected(jsonPath("$.sku").value("NIKE-001"))
                .andExpect(jsonPath("$.retailPrice").value(899.00));

        verify(productService).getProductById(1L);
        verify(recommendationService).trackProductView(isNull(), anyString(), eq(1L), 
                anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void testGetProductById_NotFound() throws Exception {
        // Given
        when(productService.getProductById(999L)).thenReturn(Optional.empty());

        // When & Then
        mockMvc.perform(get("/api/products/{id}", 999L))
                .andExpect(status().isNotFound());

        verify(productService).getProductById(999L);
        verifyNoInteractions(recommendationService);
    }

    @Test
    void testSearchProducts_Success() throws Exception {
        // Given
        Map<String, Object> searchResult = new HashMap<>();
        List<Product> products = Arrays.asList(testProduct);
        searchResult.put("products", new PageImpl<>(products));
        searchResult.put("totalElements", 1L);
        
        when(productService.searchProducts(eq("nike"), any(), eq("price_asc"), eq(0), eq(20)))
                .thenReturn(searchResult);

        // When & Then
        mockMvc.perform(get("/api/products/search")
                        .param("keyword", "nike")
                        .param("sortBy", "price_asc")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.products").exists())
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(productService).searchProducts(eq("nike"), any(), eq("price_asc"), eq(0), eq(20));
    }

    @Test
    void testGetProductsByCategory_Success() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productService.getProductsByCategory(eq(1L), any()))
                .thenReturn(productPage);

        // When & Then
        mockMvc.perform(get("/api/products/category/{categoryId}", 1L)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].name").value("Nike Air Max 270"));

        verify(productService).getProductsByCategory(eq(1L), any());
    }

    @Test
    void testGetProductsByBrand_Success() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productService.getProductsByBrand(eq(1L), any()))
                .thenReturn(productPage);

        // When & Then
        mockMvc.perform(get("/api/products/brand/{brandId}", 1L)
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].name").value("Nike Air Max 270"));

        verify(productService).getProductsByBrand(eq(1L), any());
    }

    @Test
    void testGetFeaturedProducts_Success() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productService.getFeaturedProducts(any())).thenReturn(productPage);

        // When & Then
        mockMvc.perform(get("/api/products/featured")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].isFeatured").value(true));

        verify(productService).getFeaturedProducts(any());
    }

    @Test
    void testGetNewArrivals_Success() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productService.getNewArrivals(any())).thenReturn(productPage);

        // When & Then
        mockMvc.perform(get("/api/products/new-arrivals")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.content").isArray());

        verify(productService).getNewArrivals(any());
    }

    @Test
    void testGetBestSellers_Success() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        Page<Product> productPage = new PageImpl<>(products);
        
        when(productService.getBestSellers(any())).thenReturn(productPage);

        // When & Then
        mockMvc.perform(get("/api/products/best-sellers")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpected(jsonPath("$.content").isArray());

        verify(productService).getBestSellers(any());
    }

    @Test
    void testGetProductRecommendations_Success() throws Exception {
        // Given
        List<Product> products = Arrays.asList(testProduct);
        
        when(productService.getRelatedProducts(1L)).thenReturn(products);

        // When & Then
        mockMvc.perform(get("/api/products/{id}/recommendations", 1L))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("Nike Air Max 270"));

        verify(productService).getRelatedProducts(1L);
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testCreateProduct_Success() throws Exception {
        // Given
        when(productService.createProduct(any(Product.class))).thenReturn(testProduct);

        // When & Then
        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProduct)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Nike Air Max 270"))
                .andExpect(jsonPath("$.sku").value("NIKE-001"));

        verify(productService).createProduct(any(Product.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testUpdateProduct_Success() throws Exception {
        // Given
        when(productService.updateProduct(eq(1L), any(Product.class))).thenReturn(testProduct);

        // When & Then
        mockMvc.perform(put("/api/products/{id}", 1L)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProduct)))
                .andExpected(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Nike Air Max 270"));

        verify(productService).updateProduct(eq(1L), any(Product.class));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void testDeleteProduct_Success() throws Exception {
        // Given
        doNothing().when(productService).deleteProduct(1L);

        // When & Then
        mockMvc.perform(delete("/api/products/{id}", 1L)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        verify(productService).deleteProduct(1L);
    }

    @Test
    void testCreateProduct_Unauthorized() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testProduct)))
                .andExpect(status().isUnauthorized());

        verifyNoInteractions(productService);
    }

    @Test
    void testGetProductStatistics_Success() throws Exception {
        // Given
        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalProducts", 100L);
        statistics.put("publishedProducts", 80L);
        statistics.put("featuredProducts", 20L);
        statistics.put("outOfStockProducts", 5L);
        
        when(productService.getProductStatistics()).thenReturn(statistics);

        // When & Then
        mockMvc.perform(get("/api/products/statistics"))
                .andExpected(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.totalProducts").value(100))
                .andExpect(jsonPath("$.publishedProducts").value(80))
                .andExpect(jsonPath("$.featuredProducts").value(20))
                .andExpect(jsonPath("$.outOfStockProducts").value(5));

        verify(productService).getProductStatistics();
    }
}