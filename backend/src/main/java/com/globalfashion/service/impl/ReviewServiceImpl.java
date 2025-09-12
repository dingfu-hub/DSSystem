package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.common.exception.DataNotFoundException;
import com.globalfashion.dto.request.CreateReviewRequest;
import com.globalfashion.dto.request.ReplyReviewRequest;
import com.globalfashion.dto.request.UpdateReviewRequest;
import com.globalfashion.dto.response.ReviewResponse;
import com.globalfashion.dto.response.ReviewStatisticsResponse;
import com.globalfashion.entity.Order;
import com.globalfashion.entity.Product;
import com.globalfashion.entity.Review;
import com.globalfashion.entity.Review.ReviewStatus;
import com.globalfashion.repository.OrderItemRepository;
import com.globalfashion.repository.OrderRepository;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.repository.ReviewRepository;
import com.globalfashion.repository.UserRepository;
import com.globalfashion.service.ReviewService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 评价服务实现类 实现完整的评价功能，包括评价管理、回复、审核、统计等
 *
 * @author GlobalFashion
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;

    // ==================== 评价管理 ====================
    @Override
    public ReviewResponse createReview(CreateReviewRequest request, Long userId) {
        log.info("用户{}创建评价: 产品{}, 订单{}", userId, request.getProductId(), request.getOrderId());

        try {
            // 验证用户权限 - 恢复完整验证逻辑
            log.debug("开始验证用户权限");
            if (!canUserReviewProduct(userId, request.getProductId(), request.getOrderId())) {
                log.warn("用户{}无权评价产品{}", userId, request.getProductId());
                throw new BusinessException("您无权评价该产品");
            }
            log.debug("用户权限验证通过");

            // 检查是否已经评价过
            if (request.getOrderItemId() != null && hasUserReviewedOrderItem(userId, request.getOrderItemId())) {
                log.warn("用户{}已经评价过订单项{}", userId, request.getOrderItemId());
                throw new BusinessException("您已经评价过该商品");
            }
            log.debug("重复评价检查通过");

            // 验证相关实体存在
            log.debug("开始验证实体存在性");
            validateEntitiesExist(userId, request.getProductId(), request.getOrderId());
            log.debug("实体存在性验证通过");

            // 将List<String>转换为逗号分隔的字符串
            String imagesStr = request.getImages() != null && !request.getImages().isEmpty()
                    ? String.join(",", request.getImages()) : null;
            String videosStr = request.getVideos() != null && !request.getVideos().isEmpty()
                    ? String.join(",", request.getVideos()) : null;

            log.debug("开始构建Review实体");
            Review review = Review.builder()
                    .userId(userId)
                    .productId(request.getProductId())
                    .orderId(request.getOrderId())
                    .orderItemId(request.getOrderItemId())
                    .rating(request.getRating())
                    .title(request.getTitle())
                    .content(request.getContent())
                    .images(imagesStr)
                    .videos(videosStr)
                    .qualityRating(request.getQualityRating())
                    .shippingRating(request.getShippingRating())
                    .serviceRating(request.getServiceRating())
                    .purchasedSpecs(request.getPurchasedSpecs())
                    .purchasedPrice(request.getPurchasedPrice())
                    .reviewStatus(ReviewStatus.PENDING)
                    .isMerchantReply(false)
                    .helpfulCount(0)
                    .unhelpfulCount(0)
                    .replyCount(0)
                    .build();
            log.debug("Review实体构建完成");

            log.debug("开始保存Review到数据库");
            review = reviewRepository.save(review);
            log.debug("Review保存成功，ID: {}", review.getId());

            // 更新产品评价统计
            log.debug("开始更新产品评价统计");
            updateProductReviewStatistics(request.getProductId());
            log.debug("产品评价统计更新完成");

            log.info("评价创建成功: ID={}", review.getId());
            return convertToResponse(review);
        } catch (Exception e) {
            log.error("创建评价时发生异常", e);
            throw e;
        }
    }

    @Override
    public ReviewResponse updateReview(Long reviewId, UpdateReviewRequest request, Long userId) {
        log.info("用户{}更新评价: {}", userId, reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new DataNotFoundException("评价不存在: " + reviewId));

        if (!review.getUserId().equals(userId)) {
            throw new BusinessException("您无权修改此评价");
        }

        if (review.getReviewStatus() != ReviewStatus.PENDING && review.getReviewStatus() != ReviewStatus.APPROVED) {
            throw new BusinessException("该评价状态不允许修改");
        }

        // 更新评价信息
        if (request.getRating() != null) {
            review.setRating(request.getRating());
        }
        if (request.getTitle() != null) {
            review.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            review.setContent(request.getContent());
        }
        if (request.getImages() != null) {
            String imagesStr = !request.getImages().isEmpty()
                    ? String.join(",", request.getImages()) : null;
            review.setImages(imagesStr);
        }
        if (request.getVideos() != null) {
            String videosStr = !request.getVideos().isEmpty()
                    ? String.join(",", request.getVideos()) : null;
            review.setVideos(videosStr);
        }
        if (request.getQualityRating() != null) {
            review.setQualityRating(request.getQualityRating());
        }
        if (request.getShippingRating() != null) {
            review.setShippingRating(request.getShippingRating());
        }
        if (request.getServiceRating() != null) {
            review.setServiceRating(request.getServiceRating());
        }

        // 如果修改了评分，重新设置为待审核状态
        if (request.getRating() != null && !request.getRating().equals(review.getRating())) {
            review.setReviewStatus(ReviewStatus.PENDING);
        }

        review = reviewRepository.save(review);

        // 更新产品评价统计
        updateProductReviewStatistics(review.getProductId());

        log.info("评价更新成功: ID={}", reviewId);
        return convertToResponse(review);
    }

    @Override
    public void deleteReview(Long reviewId, Long userId) {
        log.info("用户{}删除评价: {}", userId, reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new DataNotFoundException("评价不存在: " + reviewId));

        if (!review.getUserId().equals(userId)) {
            throw new BusinessException("您无权删除此评价");
        }

        Long productId = review.getProductId();
        reviewRepository.delete(review);

        // 更新产品评价统计
        updateProductReviewStatistics(productId);

        log.info("评价删除成功: ID={}", reviewId);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewResponse getReviewById(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new DataNotFoundException("评价不存在: " + reviewId));
        return convertToResponse(review);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getProductReviews(Long productId, Pageable pageable) {
        log.info("获取产品{}的评价列表", productId);

        Page<Review> reviews = reviewRepository.findByProductIdAndReviewStatus(
                productId, ReviewStatus.APPROVED, pageable);

        return reviews.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getUserReviews(Long userId, Pageable pageable) {
        log.info("获取用户{}的评价列表", userId);

        Page<Review> reviews = reviewRepository.findByUserId(userId, pageable);
        return reviews.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getOrderReviews(Long orderId, Pageable pageable) {
        log.info("获取订单{}的评价列表", orderId);

        Page<Review> reviews = reviewRepository.findByOrderId(orderId, pageable);
        return reviews.map(this::convertToResponse);
    }

    // ==================== 评价回复 ====================
    @Override
    public ReviewResponse replyReview(Long parentId, ReplyReviewRequest request, Long userId) {
        log.info("用户{}回复评价: {}", userId, parentId);

        Review parentReview = reviewRepository.findById(parentId)
                .orElseThrow(() -> new DataNotFoundException("评价不存在: " + parentId));

        if (parentReview.getParentId() != null) {
            throw new BusinessException("不能回复二级评价");
        }

        Review reply = Review.builder()
                .userId(userId)
                .productId(parentReview.getProductId())
                .parentId(parentId)
                .content(request.getContent())
                .reviewStatus(ReviewStatus.APPROVED) // 回复默认审核通过
                .isMerchantReply(false)
                .helpfulCount(0)
                .unhelpfulCount(0)
                .replyCount(0)
                .build();

        reply = reviewRepository.save(reply);

        // 更新父评价的回复数
        parentReview.setReplyCount(parentReview.getReplyCount() + 1);
        reviewRepository.save(parentReview);

        log.info("评价回复成功: ID={}", reply.getId());
        return convertToResponse(reply);
    }

    @Override
    public ReviewResponse merchantReplyReview(Long parentId, ReplyReviewRequest request, Long merchantUserId) {
        log.info("商家{}回复评价: {}", merchantUserId, parentId);

        Review parentReview = reviewRepository.findById(parentId)
                .orElseThrow(() -> new DataNotFoundException("评价不存在: " + parentId));

        // TODO: 验证merchantUserId是否为该产品的商家
        Review reply = Review.builder()
                .userId(merchantUserId)
                .productId(parentReview.getProductId())
                .parentId(parentId)
                .content(request.getContent())
                .reviewStatus(ReviewStatus.APPROVED) // 商家回复默认审核通过
                .isMerchantReply(true)
                .merchantReplyTime(LocalDateTime.now())
                .helpfulCount(0)
                .unhelpfulCount(0)
                .replyCount(0)
                .build();

        reply = reviewRepository.save(reply);

        // 更新父评价的回复数
        parentReview.setReplyCount(parentReview.getReplyCount() + 1);
        reviewRepository.save(parentReview);

        log.info("商家回复成功: ID={}", reply.getId());
        return convertToResponse(reply);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewReplies(Long parentId) {
        List<Review> replies = reviewRepository.findByParentIdAndReviewStatusOrderByCreatedAtAsc(
                parentId, ReviewStatus.APPROVED);
        return replies.stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    // ==================== 评价审核 ====================
    @Override
    public ReviewResponse auditReview(Long reviewId, ReviewStatus status, String auditNotes, Long auditUserId) {
        log.info("审核评价: ID={}, 状态={}, 审核人={}", reviewId, status, auditUserId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new DataNotFoundException("评价不存在: " + reviewId));

        review.setReviewStatus(status);
        review.setAuditTime(LocalDateTime.now());
        review.setAuditUserId(auditUserId);
        review.setAuditNotes(auditNotes);

        review = reviewRepository.save(review);

        // 如果审核通过，更新产品评价统计
        if (status == ReviewStatus.APPROVED) {
            updateProductReviewStatistics(review.getProductId());
        }

        log.info("评价审核完成: ID={}, 状态={}", reviewId, status);
        return convertToResponse(review);
    }

    @Override
    public void batchAuditReviews(List<Long> reviewIds, ReviewStatus status, String auditNotes, Long auditUserId) {
        log.info("批量审核评价: 数量={}, 状态={}", reviewIds.size(), status);

        LocalDateTime auditTime = LocalDateTime.now();
        for (Long reviewId : reviewIds) {
            Review review = reviewRepository.findById(reviewId).orElse(null);
            if (review != null) {
                review.setReviewStatus(status);
                review.setAuditTime(auditTime);
                review.setAuditUserId(auditUserId);
                review.setAuditNotes(auditNotes);
                reviewRepository.save(review);

                // 如果审核通过，更新产品评价统计
                if (status == ReviewStatus.APPROVED) {
                    updateProductReviewStatistics(review.getProductId());
                }
            }
        }

        log.info("批量审核完成: 成功数量={}", reviewIds.size());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getPendingReviews(Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByReviewStatus(ReviewStatus.PENDING, pageable);
        return reviews.map(this::convertToResponse);
    }

    // ==================== 评价有用性 ====================
    @Override
    public void markReviewHelpful(Long reviewId, Long userId) {
        log.info("用户{}标记评价{}有用", userId, reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new DataNotFoundException("评价不存在: " + reviewId));

        // TODO: 检查用户是否已经标记过，避免重复标记
        review.setHelpfulCount(review.getHelpfulCount() + 1);
        reviewRepository.save(review);
    }

    @Override
    public void markReviewUnhelpful(Long reviewId, Long userId) {
        log.info("用户{}标记评价{}无用", userId, reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new DataNotFoundException("评价不存在: " + reviewId));

        // TODO: 检查用户是否已经标记过，避免重复标记
        review.setUnhelpfulCount(review.getUnhelpfulCount() + 1);
        reviewRepository.save(review);
    }

    @Override
    public void cancelHelpfulMark(Long reviewId, Long userId) {
        log.info("用户{}取消评价{}的有用性标记", userId, reviewId);

        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new DataNotFoundException("评价不存在: " + reviewId));

        // TODO: 实现取消标记逻辑
    }

    // ==================== 评价统计 ====================
    @Override
    @Transactional(readOnly = true)
    public ReviewStatisticsResponse getProductReviewStatistics(Long productId) {
        log.info("获取产品{}的评价统计", productId);

        // TODO: 实现评价统计逻辑
        return ReviewStatisticsResponse.builder()
                .totalReviews(0L)
                .averageRating(BigDecimal.ZERO)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewStatisticsResponse getUserReviewStatistics(Long userId) {
        log.info("获取用户{}的评价统计", userId);

        // TODO: 实现用户评价统计逻辑
        return ReviewStatisticsResponse.builder()
                .totalReviews(0L)
                .averageRating(BigDecimal.ZERO)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewStatisticsResponse getMerchantReviewStatistics(Long merchantId) {
        log.info("获取商家{}的评价统计", merchantId);

        // TODO: 实现商家评价统计逻辑
        return ReviewStatisticsResponse.builder()
                .totalReviews(0L)
                .averageRating(BigDecimal.ZERO)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateProductAverageRating(Long productId) {
        List<Review> reviews = reviewRepository.findByProductIdAndReviewStatus(
                productId, ReviewStatus.APPROVED);

        if (reviews.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalRating = reviews.stream()
                .map(Review::getRating)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalRating.divide(BigDecimal.valueOf(reviews.size()), 2, RoundingMode.HALF_UP);
    }

    // ==================== 评价查询 ====================
    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsByRating(Long productId, BigDecimal minRating, BigDecimal maxRating, Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByProductIdAndRatingBetween(
                productId, minRating, maxRating, pageable);
        return reviews.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> searchReviews(String keyword, Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByTitleContainingOrContentContaining(
                keyword, keyword, pageable);
        return reviews.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getPopularReviews(Long productId, Pageable pageable) {
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "helpfulCount")
        );

        Page<Review> reviews = reviewRepository.findByProductIdAndReviewStatus(
                productId, ReviewStatus.APPROVED, sortedPageable);
        return reviews.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getLatestReviews(Long productId, Pageable pageable) {
        Pageable sortedPageable = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<Review> reviews = reviewRepository.findByProductIdAndReviewStatus(
                productId, ReviewStatus.APPROVED, sortedPageable);
        return reviews.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getReviewsWithImages(Long productId, Pageable pageable) {
        Page<Review> reviews = reviewRepository.findByProductIdAndImagesIsNotNullAndReviewStatus(
                productId, ReviewStatus.APPROVED, pageable);
        return reviews.map(this::convertToResponse);
    }

    // ==================== 验证方法 ====================
    @Override
    @Transactional(readOnly = true)
    public boolean canUserReviewProduct(Long userId, Long productId, Long orderId) {
        log.debug("检查用户{}是否可以评价产品{}，订单{}", userId, productId, orderId);

        if (orderId == null) {
            log.debug("订单ID为空，不允许评价");
            return false; // 必须基于订单进行评价
        }

        // 检查订单是否存在且属于该用户
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            log.debug("订单{}不存在", orderId);
            return false;
        }

        if (!order.getUserId().equals(userId)) {
            log.debug("订单{}不属于用户{}", orderId, userId);
            return false;
        }

        log.debug("订单{}的状态为: {}", orderId, order.getOrderStatus());

        // 检查订单状态是否允许评价（已完成或已收货）
        if (order.getOrderStatus() != Order.OrderStatus.COMPLETED) {
            log.debug("订单{}状态{}不允许评价", orderId, order.getOrderStatus());
            return false;
        }

        // 检查订单中是否包含该产品
        boolean hasProduct = orderItemRepository.existsByOrderIdAndProductId(orderId, productId);
        log.debug("订单{}中{}包含产品{}", orderId, hasProduct ? "" : "不", productId);

        return hasProduct;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isReviewOwnedByUser(Long reviewId, Long userId) {
        Review review = reviewRepository.findById(reviewId).orElse(null);
        return review != null && review.getUserId().equals(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasUserReviewedOrderItem(Long userId, Long orderItemId) {
        return reviewRepository.existsByUserIdAndOrderItemId(userId, orderItemId);
    }

    // ==================== 私有辅助方法 ====================
    private void validateEntitiesExist(Long userId, Long productId, Long orderId) {
        if (!userRepository.existsById(userId)) {
            throw new DataNotFoundException("用户不存在: " + userId);
        }
        if (!productRepository.existsById(productId)) {
            throw new DataNotFoundException("产品不存在: " + productId);
        }
        if (orderId != null && !orderRepository.existsById(orderId)) {
            throw new DataNotFoundException("订单不存在: " + orderId);
        }
    }

    private void updateProductReviewStatistics(Long productId) {
        // 更新产品的评价统计信息
        BigDecimal averageRating = calculateProductAverageRating(productId);
        Long reviewCount = reviewRepository.countByProductIdAndReviewStatus(productId, ReviewStatus.APPROVED);

        Product product = productRepository.findById(productId).orElse(null);
        if (product != null) {
            product.setAverageRating(averageRating);
            product.setReviewCount(reviewCount.intValue());
            productRepository.save(product);
        }
    }

    private ReviewResponse convertToResponse(Review review) {
        // TODO: 实现完整的转换逻辑，包括用户信息、产品信息等

        // 将逗号分隔的字符串转换为List
        List<String> imageList = new ArrayList<>();
        if (review.getImages() != null && !review.getImages().trim().isEmpty()) {
            imageList = Arrays.asList(review.getImages().split(","));
        }

        List<String> videoList = new ArrayList<>();
        if (review.getVideos() != null && !review.getVideos().trim().isEmpty()) {
            videoList = Arrays.asList(review.getVideos().split(","));
        }

        return ReviewResponse.builder()
                .id(review.getId())
                .userId(review.getUserId())
                .productId(review.getProductId())
                .orderId(review.getOrderId())
                .orderItemId(review.getOrderItemId())
                .rating(review.getRating())
                .title(review.getTitle())
                .content(review.getContent())
                .images(imageList)
                .videos(videoList)
                .reviewStatus(review.getReviewStatus())
                .qualityRating(review.getQualityRating())
                .shippingRating(review.getShippingRating())
                .serviceRating(review.getServiceRating())
                .purchasedSpecs(review.getPurchasedSpecs())
                .purchasedPrice(review.getPurchasedPrice())
                .helpfulCount(review.getHelpfulCount())
                .unhelpfulCount(review.getUnhelpfulCount())
                .replyCount(review.getReplyCount())
                .parentId(review.getParentId())
                .isMerchantReply(review.getIsMerchantReply())
                .merchantReplyTime(review.getMerchantReplyTime())
                .auditTime(review.getAuditTime())
                .auditUserId(review.getAuditUserId())
                .auditNotes(review.getAuditNotes())
                .createdAt(review.getCreatedAt())
                .updatedAt(review.getUpdatedAt())
                .build();
    }
}
