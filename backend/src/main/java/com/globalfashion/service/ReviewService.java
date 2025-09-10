package com.globalfashion.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.request.CreateReviewRequest;
import com.globalfashion.dto.request.ReplyReviewRequest;
import com.globalfashion.dto.request.UpdateReviewRequest;
import com.globalfashion.dto.response.ReviewResponse;
import com.globalfashion.dto.response.ReviewStatisticsResponse;
import com.globalfashion.entity.Review.ReviewStatus;

/**
 * 评价服务接口
 * 提供商品评价、回复、审核等功能
 *
 * @author GlobalFashion
 */
public interface ReviewService {

    // ==================== 评价管理 ====================
    /**
     * 创建评价
     */
    ReviewResponse createReview(CreateReviewRequest request, Long userId);

    /**
     * 更新评价
     */
    ReviewResponse updateReview(Long reviewId, UpdateReviewRequest request, Long userId);

    /**
     * 删除评价
     */
    void deleteReview(Long reviewId, Long userId);

    /**
     * 获取评价详情
     */
    ReviewResponse getReviewById(Long reviewId);

    /**
     * 获取产品评价列表
     */
    Page<ReviewResponse> getProductReviews(Long productId, Pageable pageable);

    /**
     * 获取用户评价列表
     */
    Page<ReviewResponse> getUserReviews(Long userId, Pageable pageable);

    /**
     * 获取订单评价列表
     */
    Page<ReviewResponse> getOrderReviews(Long orderId, Pageable pageable);

    // ==================== 评价回复 ====================
    /**
     * 回复评价
     */
    ReviewResponse replyReview(Long parentId, ReplyReviewRequest request, Long userId);

    /**
     * 商家回复评价
     */
    ReviewResponse merchantReplyReview(Long parentId, ReplyReviewRequest request, Long merchantUserId);

    /**
     * 获取评价回复列表
     */
    List<ReviewResponse> getReviewReplies(Long parentId);

    // ==================== 评价审核 ====================
    /**
     * 审核评价
     */
    ReviewResponse auditReview(Long reviewId, ReviewStatus status, String auditNotes, Long auditUserId);

    /**
     * 批量审核评价
     */
    void batchAuditReviews(List<Long> reviewIds, ReviewStatus status, String auditNotes, Long auditUserId);

    /**
     * 获取待审核评价列表
     */
    Page<ReviewResponse> getPendingReviews(Pageable pageable);

    // ==================== 评价有用性 ====================
    /**
     * 标记评价有用
     */
    void markReviewHelpful(Long reviewId, Long userId);

    /**
     * 标记评价无用
     */
    void markReviewUnhelpful(Long reviewId, Long userId);

    /**
     * 取消有用性标记
     */
    void cancelHelpfulMark(Long reviewId, Long userId);

    // ==================== 评价统计 ====================
    /**
     * 获取产品评价统计
     */
    ReviewStatisticsResponse getProductReviewStatistics(Long productId);

    /**
     * 获取用户评价统计
     */
    ReviewStatisticsResponse getUserReviewStatistics(Long userId);

    /**
     * 获取商家评价统计
     */
    ReviewStatisticsResponse getMerchantReviewStatistics(Long merchantId);

    /**
     * 计算产品平均评分
     */
    BigDecimal calculateProductAverageRating(Long productId);

    // ==================== 评价查询 ====================
    /**
     * 根据评分查询评价
     */
    Page<ReviewResponse> getReviewsByRating(Long productId, BigDecimal minRating, BigDecimal maxRating, Pageable pageable);

    /**
     * 根据关键词搜索评价
     */
    Page<ReviewResponse> searchReviews(String keyword, Pageable pageable);

    /**
     * 获取热门评价
     */
    Page<ReviewResponse> getPopularReviews(Long productId, Pageable pageable);

    /**
     * 获取最新评价
     */
    Page<ReviewResponse> getLatestReviews(Long productId, Pageable pageable);

    /**
     * 获取有图评价
     */
    Page<ReviewResponse> getReviewsWithImages(Long productId, Pageable pageable);

    // ==================== 验证方法 ====================
    /**
     * 检查用户是否可以评价该产品
     */
    boolean canUserReviewProduct(Long userId, Long productId, Long orderId);

    /**
     * 检查评价是否属于用户
     */
    boolean isReviewOwnedByUser(Long reviewId, Long userId);

    /**
     * 检查是否已经评价过该订单项
     */
    boolean hasUserReviewedOrderItem(Long userId, Long orderItemId);
}