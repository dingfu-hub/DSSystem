package com.globalfashion.service.impl;

import com.globalfashion.entity.Review;
import com.globalfashion.entity.Product;
import com.globalfashion.entity.User;
import com.globalfashion.repository.ReviewRepository;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.repository.UserRepository;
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
 * ReviewServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class ReviewServiceImplTest {

    @Mock
    private ReviewRepository reviewRepository;
    
    @Mock
    private ProductRepository productRepository;
    
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ReviewServiceImpl reviewService;

    private Review testReview;
    private Product testProduct;
    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .nickname("Test User")
                .build();

        testProduct = Product.builder()
                .id(1L)
                .name("Test Product")
                .averageRating(4.5f)
                .reviewCount(10L)
                .build();

        testReview = Review.builder()
                .id(1L)
                .productId(1L)
                .userId(1L)
                .rating(5)
                .title("Great Product")
                .content("I love this product!")
                .status(Review.ReviewStatus.APPROVED)
                .isAnonymous(false)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateReview_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(reviewRepository.existsByUserIdAndProductId(1L, 1L)).thenReturn(false);
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);

        // When
        Review result = reviewService.createReview(testReview);

        // Then
        assertNotNull(result);
        assertEquals("Great Product", result.getTitle());
        assertEquals(5, result.getRating());
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void testCreateReview_DuplicateReview_ThrowsException() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(productRepository.findById(1L)).thenReturn(Optional.of(testProduct));
        when(reviewRepository.existsByUserIdAndProductId(1L, 1L)).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> reviewService.createReview(testReview));
        assertTrue(exception.getMessage().contains("您已经评价过此产品"));
        
        verify(reviewRepository, never()).save(any());
    }

    @Test
    void testGetReviewById_Success() {
        // Given
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(testReview));

        // When
        Optional<Review> result = reviewService.getReviewById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("Great Product", result.get().getTitle());
        verify(reviewRepository).findById(1L);
    }

    @Test
    void testUpdateReview_Success() {
        // Given
        Review updatedReview = Review.builder()
                .title("Updated Title")
                .content("Updated content")
                .rating(4)
                .build();
                
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(testReview));
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);

        // When
        Review result = reviewService.updateReview(1L, updatedReview);

        // Then
        assertNotNull(result);
        verify(reviewRepository).findById(1L);
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void testDeleteReview_Success() {
        // Given
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(testReview));

        // When
        reviewService.deleteReview(1L);

        // Then
        verify(reviewRepository).findById(1L);
        verify(reviewRepository).delete(testReview);
    }

    @Test
    void testGetReviewsByProduct_Success() {
        // Given
        Page<Review> reviewPage = new PageImpl<>(Arrays.asList(testReview));
        when(reviewRepository.findByProductIdAndStatus(eq(1L), eq(Review.ReviewStatus.APPROVED), any()))
                .thenReturn(reviewPage);

        // When
        Page<Review> result = reviewService.getReviewsByProduct(1L, PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(reviewRepository).findByProductIdAndStatus(eq(1L), eq(Review.ReviewStatus.APPROVED), any());
    }

    @Test
    void testGetReviewsByUser_Success() {
        // Given
        Page<Review> reviewPage = new PageImpl<>(Arrays.asList(testReview));
        when(reviewRepository.findByUserIdOrderByCreatedAtDesc(eq(1L), any()))
                .thenReturn(reviewPage);

        // When
        Page<Review> result = reviewService.getReviewsByUser(1L, PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(reviewRepository).findByUserIdOrderByCreatedAtDesc(eq(1L), any());
    }

    @Test
    void testApproveReview_Success() {
        // Given
        testReview.setStatus(Review.ReviewStatus.PENDING);
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(testReview));
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);

        // When
        reviewService.approveReview(1L);

        // Then
        verify(reviewRepository).findById(1L);
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void testRejectReview_Success() {
        // Given
        testReview.setStatus(Review.ReviewStatus.PENDING);
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(testReview));
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);

        // When
        reviewService.rejectReview(1L, "Inappropriate content");

        // Then
        verify(reviewRepository).findById(1L);
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void testAddReplyToReview_Success() {
        // Given
        when(reviewRepository.findById(1L)).thenReturn(Optional.of(testReview));
        when(reviewRepository.save(any(Review.class))).thenReturn(testReview);

        // When
        Review result = reviewService.addReplyToReview(1L, "Thank you for your review!");

        // Then
        assertNotNull(result);
        verify(reviewRepository).findById(1L);
        verify(reviewRepository).save(any(Review.class));
    }

    @Test
    void testCalculateAverageRating_Success() {
        // Given
        when(reviewRepository.calculateAverageRatingByProductId(1L)).thenReturn(4.2);

        // When
        Double result = reviewService.calculateAverageRating(1L);

        // Then
        assertEquals(4.2, result);
        verify(reviewRepository).calculateAverageRatingByProductId(1L);
    }

    @Test
    void testGetReviewsWithImages_Success() {
        // Given
        Page<Review> reviewPage = new PageImpl<>(Arrays.asList(testReview));
        when(reviewRepository.findByProductIdAndStatusAndImagesIsNotEmptyOrderByCreatedAtDesc(eq(1L), eq(Review.ReviewStatus.APPROVED), any()))
                .thenReturn(reviewPage);

        // When
        Page<Review> result = reviewService.getReviewsWithImages(1L, PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        verify(reviewRepository).findByProductIdAndStatusAndImagesIsNotEmptyOrderByCreatedAtDesc(eq(1L), eq(Review.ReviewStatus.APPROVED), any());
    }

    @Test
    void testGetPendingReviews_Success() {
        // Given
        Page<Review> reviewPage = new PageImpl<>(Arrays.asList(testReview));
        when(reviewRepository.findByStatusOrderByCreatedAtAsc(eq(Review.ReviewStatus.PENDING), any()))
                .thenReturn(reviewPage);

        // When
        Page<Review> result = reviewService.getPendingReviews(PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        verify(reviewRepository).findByStatusOrderByCreatedAtAsc(eq(Review.ReviewStatus.PENDING), any());
    }
}