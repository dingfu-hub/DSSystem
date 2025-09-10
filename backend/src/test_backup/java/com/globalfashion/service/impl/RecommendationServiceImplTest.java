package com.globalfashion.service.impl;

import com.globalfashion.entity.Recommendation;
import com.globalfashion.entity.Product;
import com.globalfashion.entity.User;
import com.globalfashion.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * RecommendationServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class RecommendationServiceImplTest {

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

    private Recommendation testRecommendation;
    private Product testProduct;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .retailPrice(new BigDecimal("99.99"))
                .averageRating(4.5f)
                .salesCount(100L)
                .build();

        testRecommendation = Recommendation.builder()
                .id(1L)
                .userId(1L)
                .productId(1L)
                .algorithm(Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING)
                .score(0.85)
                .reason("基于用户行为推荐")
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testGetRecommendationsForUser_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(recommendationRepository.findByUserIdOrderByScoreDescCreatedAtDesc(eq(1L), any()))
                .thenReturn(Arrays.asList(testRecommendation));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));

        // When
        List<Recommendation> result = recommendationService.getRecommendationsForUser(1L, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getProductId());
        verify(recommendationRepository).findByUserIdOrderByScoreDescCreatedAtDesc(eq(1L), any());
    }

    @Test
    void testGenerateRecommendations_CollaborativeFiltering_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userBehaviorRepository.findSimilarUsers(eq(1L), any()))
                .thenReturn(Arrays.asList(2L, 3L));
        when(productRepository.findPopularProductsNotViewedByUser(eq(1L), any()))
                .thenReturn(Arrays.asList(testProduct));
        when(recommendationRepository.saveAll(any())).thenReturn(Arrays.asList(testRecommendation));

        // When
        List<Recommendation> result = recommendationService.generateRecommendations(
                1L, Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, 10);

        // Then
        assertNotNull(result);
        verify(userBehaviorRepository).findSimilarUsers(eq(1L), any());
        verify(recommendationRepository).saveAll(any());
    }

    @Test
    void testGenerateRecommendations_ContentBased_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userBehaviorRepository.getUserPreferredCategories(1L))
                .thenReturn(Arrays.asList(1L, 2L));
        when(productRepository.findByCategoryIdInAndIdNotInUserHistory(any(), eq(1L), any()))
                .thenReturn(Arrays.asList(testProduct));
        when(recommendationRepository.saveAll(any())).thenReturn(Arrays.asList(testRecommendation));

        // When
        List<Recommendation> result = recommendationService.generateRecommendations(
                1L, Recommendation.RecommendationAlgorithm.CONTENT_BASED, 10);

        // Then
        assertNotNull(result);
        verify(userBehaviorRepository).getUserPreferredCategories(1L);
        verify(recommendationRepository).saveAll(any());
    }

    @Test
    void testGenerateRecommendations_PopularityBased_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findPopularProductsNotViewedByUser(eq(1L), any()))
                .thenReturn(Arrays.asList(testProduct));
        when(recommendationRepository.saveAll(any())).thenReturn(Arrays.asList(testRecommendation));

        // When
        List<Recommendation> result = recommendationService.generateRecommendations(
                1L, Recommendation.RecommendationAlgorithm.POPULARITY_BASED, 10);

        // Then
        assertNotNull(result);
        verify(productRepository).findPopularProductsNotViewedByUser(eq(1L), any());
        verify(recommendationRepository).saveAll(any());
    }

    @Test
    void testUpdateRecommendationScore_Success() {
        // Given
        when(recommendationRepository.findById(1L)).thenReturn(Optional.of(testRecommendation));
        when(recommendationRepository.save(any(Recommendation.class))).thenReturn(testRecommendation);

        // When
        recommendationService.updateRecommendationScore(1L, 0.95);

        // Then
        verify(recommendationRepository).findById(1L);
        verify(recommendationRepository).save(any(Recommendation.class));
    }

    @Test
    void testMarkAsClicked_Success() {
        // Given
        when(recommendationRepository.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(testRecommendation));
        when(recommendationRepository.save(any(Recommendation.class))).thenReturn(testRecommendation);

        // When
        recommendationService.markAsClicked(1L, 1L);

        // Then
        verify(recommendationRepository).findByUserIdAndProductId(1L, 1L);
        verify(recommendationRepository).save(any(Recommendation.class));
    }

    @Test
    void testMarkAsConverted_Success() {
        // Given
        when(recommendationRepository.findByUserIdAndProductId(1L, 1L))
                .thenReturn(Optional.of(testRecommendation));
        when(recommendationRepository.save(any(Recommendation.class))).thenReturn(testRecommendation);

        // When
        recommendationService.markAsConverted(1L, 1L);

        // Then
        verify(recommendationRepository).findByUserIdAndProductId(1L, 1L);
        verify(recommendationRepository).save(any(Recommendation.class));
    }

    @Test
    void testGetRecommendationClickRate_Success() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusDays(7);
        LocalDateTime endTime = LocalDateTime.now();
        
        when(recommendationRepository.countByAlgorithmAndCreatedAtBetween(
                Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, startTime, endTime))
                .thenReturn(100L);
        when(recommendationRepository.countByAlgorithmAndIsClickedAndCreatedAtBetween(
                Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, true, startTime, endTime))
                .thenReturn(25L);

        // When
        double result = recommendationService.getRecommendationClickRate(
                Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, startTime, endTime);

        // Then
        assertEquals(0.25, result, 0.001);
        verify(recommendationRepository).countByAlgorithmAndCreatedAtBetween(
                Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, startTime, endTime);
    }

    @Test
    void testGetRecommendationConversionRate_Success() {
        // Given
        LocalDateTime startTime = LocalDateTime.now().minusDays(7);
        LocalDateTime endTime = LocalDateTime.now();
        
        when(recommendationRepository.countByAlgorithmAndCreatedAtBetween(
                Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, startTime, endTime))
                .thenReturn(100L);
        when(recommendationRepository.countByAlgorithmAndIsConvertedAndCreatedAtBetween(
                Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, true, startTime, endTime))
                .thenReturn(10L);

        // When
        double result = recommendationService.getRecommendationConversionRate(
                Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, startTime, endTime);

        // Then
        assertEquals(0.10, result, 0.001);
        verify(recommendationRepository).countByAlgorithmAndIsConvertedAndCreatedAtBetween(
                Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING, true, startTime, endTime);
    }

    @Test
    void testCalculateRecommendationScore_CollaborativeFiltering_Success() {
        // When
        double result = recommendationService.calculateRecommendationScore(
                testProduct, Recommendation.RecommendationAlgorithm.COLLABORATIVE_FILTERING);

        // Then
        assertTrue(result > 0);
        assertTrue(result <= 1.0);
    }

    @Test
    void testCalculateRecommendationScore_ContentBased_Success() {
        // When
        double result = recommendationService.calculateRecommendationScore(
                testProduct, Recommendation.RecommendationAlgorithm.CONTENT_BASED);

        // Then
        assertTrue(result > 0);
        assertTrue(result <= 1.0);
    }

    @Test
    void testCalculateRecommendationScore_PopularityBased_Success() {
        // When
        double result = recommendationService.calculateRecommendationScore(
                testProduct, Recommendation.RecommendationAlgorithm.POPULARITY_BASED);

        // Then
        assertTrue(result > 0);
        assertTrue(result <= 1.0);
    }

    @Test
    void testCleanupOldRecommendations_Success() {
        // Given
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
        when(recommendationRepository.findByCreatedAtBefore(cutoffDate))
                .thenReturn(Arrays.asList(testRecommendation));

        // When
        recommendationService.cleanupOldRecommendations(30);

        // Then
        verify(recommendationRepository).findByCreatedAtBefore(cutoffDate);
        verify(recommendationRepository).deleteAll(Arrays.asList(testRecommendation));
    }

    @Test
    void testGetRecommendationStatistics_Success() {
        // Given
        when(recommendationRepository.count()).thenReturn(1000L);
        when(recommendationRepository.countByIsClicked(true)).thenReturn(250L);
        when(recommendationRepository.countByIsConverted(true)).thenReturn(50L);

        // When
        var result = recommendationService.getRecommendationStatistics();

        // Then
        assertNotNull(result);
        assertTrue(result.containsKey("totalRecommendations"));
        assertTrue(result.containsKey("totalClicks"));
        assertTrue(result.containsKey("totalConversions"));
        assertTrue(result.containsKey("clickRate"));
        assertTrue(result.containsKey("conversionRate"));
        
        verify(recommendationRepository).count();
        verify(recommendationRepository).countByIsClicked(true);
        verify(recommendationRepository).countByIsConverted(true);
    }
}