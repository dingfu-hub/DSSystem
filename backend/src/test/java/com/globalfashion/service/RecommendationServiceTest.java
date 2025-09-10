package com.globalfashion.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import com.globalfashion.entity.Product;
import com.globalfashion.entity.Recommendation;
import com.globalfashion.entity.User;
import com.globalfashion.entity.UserBehavior;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.repository.RecommendationRepository;
import com.globalfashion.repository.UserBehaviorRepository;
import com.globalfashion.repository.UserRepository;
import com.globalfashion.service.impl.RecommendationServiceImpl;

/**
 * 推荐系统服务测试类
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock
    private RecommendationRepository recommendationRepository;
    
    @Mock
    private UserBehaviorRepository userBehaviorRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @InjectMocks
    private RecommendationServiceImpl recommendationService;
    
    private User testUser;
    private Product testProduct;
    private List<Product> testProducts;
    
    @BeforeEach
    void setUp() {
        // 创建测试用户
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setEmail("test@example.com");
        
        // 创建测试商品
        testProduct = new Product();
        testProduct.setId(1L);
        testProduct.setName("测试商品");
        testProduct.setPrice(BigDecimal.valueOf(99.99));
        testProduct.setCategoryId(1L);
        testProduct.setBrandId(1L);
        testProduct.setSalesCount(50);
        testProduct.setViewCount(1000);
        testProduct.setReviewCount(25);
        testProduct.setAverageRating(BigDecimal.valueOf(4.5));
        testProduct.setStockQuantity(100);
        testProduct.setIsActive(true);
        
        // 创建更多测试商品
        testProducts = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Product product = new Product();
            product.setId((long) i);
            product.setName("测试商品" + i);
            product.setPrice(BigDecimal.valueOf(50.0 + i * 10));
            product.setCategoryId(1L);
            product.setBrandId(1L);
            product.setSalesCount(10 + i * 5);
            product.setViewCount(100 + i * 50);
            product.setReviewCount(5 + i * 2);
            product.setAverageRating(BigDecimal.valueOf(3.5 + i * 0.2));
            product.setStockQuantity(50 + i * 10);
            product.setIsActive(true);
            testProducts.add(product);
        }
    }
    
    @Test
    void testGetRecommendationsForUser_WithValidUser() {
        // Given
        Long userId = 1L;
        int limit = 5;
        
        when(userRepository.existsById(userId)).thenReturn(true);
        when(recommendationRepository.findValidRecommendationsByUserId(eq(userId), any(LocalDateTime.class), any(Pageable.class)))
            .thenReturn(new ArrayList<>());
        
        // Mock协同过滤数据
        when(userBehaviorRepository.findSimilarUsers(eq(userId), any(Pageable.class)))
            .thenReturn(Arrays.asList(2L, 3L, 4L));
        when(productRepository.findUserPurchasedProductIds(userId))
            .thenReturn(new ArrayList<>());
        when(userBehaviorRepository.getUserPreferredBrands(anyLong()))
            .thenReturn(Arrays.asList(1L, 2L));
        when(productRepository.findByIdInAndActiveTrue(anyList()))
            .thenReturn(testProducts);
        
        // When
        List<Recommendation> recommendations = recommendationService.getRecommendationsForUser(userId, limit);
        
        // Then
        assertNotNull(recommendations);
        verify(userRepository).existsById(userId);
        verify(recommendationRepository).findValidRecommendationsByUserId(eq(userId), any(LocalDateTime.class), any(Pageable.class));
    }
    
    @Test
    void testGetRecommendationsForUser_WithInvalidUser() {
        // Given
        Long userId = 999L;
        int limit = 5;
        
        when(userRepository.existsById(userId)).thenReturn(false);
        
        // When
        List<Recommendation> recommendations = recommendationService.getRecommendationsForUser(userId, limit);
        
        // Then
        assertNotNull(recommendations);
        assertTrue(recommendations.isEmpty());
        verify(userRepository).existsById(userId);
        verifyNoInteractions(recommendationRepository);
    }
    
    @Test
    void testGenerateRecommendations_CollaborativeFiltering() {
        // Given
        Long userId = 1L;
        int limit = 3;
        Recommendation.RecommendationAlgorithm algorithm = Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING;
        
        when(userBehaviorRepository.findSimilarUsers(eq(userId), any(Pageable.class)))
            .thenReturn(Arrays.asList(2L, 3L));
        when(productRepository.findUserPurchasedProductIds(userId))
            .thenReturn(new ArrayList<>());
        
        // 为每个相似用户返回一些商品ID作为偏好品牌（这里模拟返回商品ID）
        when(userBehaviorRepository.getUserPreferredBrands(2L))
            .thenReturn(Arrays.asList(1L, 2L));
        when(userBehaviorRepository.getUserPreferredBrands(3L))
            .thenReturn(Arrays.asList(2L, 3L));
        
        when(productRepository.findByIdInAndActiveTrue(anyList()))
            .thenReturn(testProducts.subList(0, 3));
        when(recommendationRepository.saveAll(anyList()))
            .thenReturn(new ArrayList<>());
        
        // When
        List<Recommendation> recommendations = recommendationService.generateRecommendations(userId, algorithm, limit);
        
        // Then
        assertNotNull(recommendations);
        verify(userBehaviorRepository).findSimilarUsers(eq(userId), any(Pageable.class));
        verify(recommendationRepository).saveAll(anyList());
    }
    
    @Test
    void testGenerateRecommendations_ContentBased() {
        // Given
        Long userId = 1L;
        int limit = 3;
        Recommendation.RecommendationAlgorithm algorithm = Recommendation.RecommendationAlgorithm.CONTENT_BASED;
        
        when(userBehaviorRepository.getUserPreferredCategories(userId))
            .thenReturn(Arrays.asList(1L, 2L));
        when(userBehaviorRepository.getUserPreferredBrands(userId))
            .thenReturn(Arrays.asList(1L));
        when(productRepository.findByCategoryIdInAndIdNotInUserHistory(anyList(), eq(userId), any(Pageable.class)))
            .thenReturn(testProducts.subList(0, 2));
        when(productRepository.findByBrandIdInAndIdNotInUserHistory(anyList(), eq(userId), any(Pageable.class)))
            .thenReturn(testProducts.subList(2, 3));
        when(recommendationRepository.saveAll(anyList()))
            .thenReturn(new ArrayList<>());
        
        // When
        List<Recommendation> recommendations = recommendationService.generateRecommendations(userId, algorithm, limit);
        
        // Then
        assertNotNull(recommendations);
        verify(userBehaviorRepository).getUserPreferredCategories(userId);
        verify(userBehaviorRepository).getUserPreferredBrands(userId);
        verify(recommendationRepository).saveAll(anyList());
    }
    
    @Test
    void testGetRelatedProducts() {
        // Given
        Long productId = 1L;
        int limit = 3;
        
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));
        when(productRepository.findSimilarProducts(anyLong(), any(BigDecimal.class), any(BigDecimal.class), eq(productId), any(Pageable.class)))
            .thenReturn(testProducts.subList(1, 4));
        
        // When
        List<Product> relatedProducts = recommendationService.getRelatedProducts(productId, limit);
        
        // Then
        assertNotNull(relatedProducts);
        assertEquals(3, relatedProducts.size());
        verify(productRepository).findById(productId);
        verify(productRepository).findSimilarProducts(anyLong(), any(BigDecimal.class), any(BigDecimal.class), eq(productId), any(Pageable.class));
    }
    
    @Test
    void testGetRelatedProducts_ProductNotFound() {
        // Given
        Long productId = 999L;
        int limit = 3;
        
        when(productRepository.findById(productId)).thenReturn(Optional.empty());
        
        // When
        List<Product> relatedProducts = recommendationService.getRelatedProducts(productId, limit);
        
        // Then
        assertNotNull(relatedProducts);
        assertTrue(relatedProducts.isEmpty());
        verify(productRepository).findById(productId);
        verify(productRepository, never()).findSimilarProducts(anyLong(), any(BigDecimal.class), any(BigDecimal.class), anyLong(), any(Pageable.class));
    }
    
    @Test
    void testCalculateRecommendationScore() {
        // When
        double collaborativeScore = recommendationService.calculateRecommendationScore(testProduct, Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING);
        double contentScore = recommendationService.calculateRecommendationScore(testProduct, Recommendation.RecommendationAlgorithm.CONTENT_BASED);
        double popularityScore = recommendationService.calculateRecommendationScore(testProduct, Recommendation.RecommendationAlgorithm.POPULARITY_BASED);
        
        // Then
        assertTrue(collaborativeScore >= 0.0 && collaborativeScore <= 1.0);
        assertTrue(contentScore >= 0.0 && contentScore <= 1.0);
        assertTrue(popularityScore >= 0.0 && popularityScore <= 1.0);
    }
    
    @Test
    void testMarkAsClicked() {
        // Given
        Long userId = 1L;
        Long productId = 1L;
        
        when(recommendationRepository.markAsClicked(eq(userId), eq(productId), any(LocalDateTime.class)))
            .thenReturn(1);
        when(productRepository.findById(productId)).thenReturn(Optional.of(testProduct));
        when(userBehaviorRepository.save(any(UserBehavior.class))).thenReturn(new UserBehavior());
        
        // When
        recommendationService.markAsClicked(userId, productId);
        
        // Then
        verify(recommendationRepository).markAsClicked(eq(userId), eq(productId), any(LocalDateTime.class));
        verify(userBehaviorRepository).save(any(UserBehavior.class));
    }
    
    @Test
    void testCalculateUserInterestScore() {
        // Given
        Long userId = 1L;
        Long productId = 1L;
        
        List<UserBehavior> behaviors = Arrays.asList(
            createUserBehavior(UserBehavior.BehaviorType.VIEW),
            createUserBehavior(UserBehavior.BehaviorType.ADD_TO_CART),
            createUserBehavior(UserBehavior.BehaviorType.PURCHASE)
        );
        
        when(userBehaviorRepository.findByUserIdAndProductId(userId, productId))
            .thenReturn(behaviors);
        
        // When
        double score = recommendationService.calculateUserInterestScore(userId, productId);
        
        // Then
        assertTrue(score >= 0.0 && score <= 1.0);
        verify(userBehaviorRepository).findByUserIdAndProductId(userId, productId);
    }
    
    private UserBehavior createUserBehavior(UserBehavior.BehaviorType behaviorType) {
        UserBehavior behavior = new UserBehavior();
        behavior.setUserId(1L);
        behavior.setProductId(1L);
        behavior.setBehaviorType(behaviorType);
        return behavior;
    }
}