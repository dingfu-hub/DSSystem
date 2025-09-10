package com.globalfashion.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.CreateReviewRequest;
import com.globalfashion.dto.request.ReplyReviewRequest;
import com.globalfashion.dto.request.UpdateReviewRequest;
import com.globalfashion.dto.response.ReviewResponse;
import com.globalfashion.dto.response.ReviewStatisticsResponse;
import com.globalfashion.entity.Review.ReviewStatus;
import com.globalfashion.service.ReviewService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 评价控制器
 * 提供商品评价、回复、审核等功能的API接口
 *
 * @author GlobalFashion
 */
@Tag(name = "评价管理", description = "商品评价、回复、审核、统计API")
@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Slf4j
@Validated
public class ReviewController {

    private final ReviewService reviewService;

    // ==================== 评价管理 ====================

    @PostMapping
    @Operation(summary = "创建评价", description = "用户对购买的商品进行评价")
    public ResponseEntity<ApiResult<ReviewResponse>> createReview(
            @Valid @RequestBody CreateReviewRequest request,
            HttpServletRequest httpRequest) {

        Long userId = getUserIdFromRequest(httpRequest);
        ReviewResponse response = reviewService.createReview(request, userId);

        return ResponseEntity.ok(ApiResult.success("评价创建成功", response));
    }

    @PutMapping("/{reviewId}")
    @Operation(summary = "更新评价", description = "用户修改自己的评价")
    public ResponseEntity<ApiResult<ReviewResponse>> updateReview(
            @Parameter(description = "评价ID") @PathVariable Long reviewId,
            @Valid @RequestBody UpdateReviewRequest request,
            HttpServletRequest httpRequest) {

        Long userId = getUserIdFromRequest(httpRequest);
        ReviewResponse response = reviewService.updateReview(reviewId, request, userId);

        return ResponseEntity.ok(ApiResult.success("评价更新成功", response));
    }

    @DeleteMapping("/{reviewId}")
    @Operation(summary = "删除评价", description = "用户删除自己的评价")
    public ResponseEntity<ApiResult<Void>> deleteReview(
            @Parameter(description = "评价ID") @PathVariable Long reviewId,
            HttpServletRequest httpRequest) {

        Long userId = getUserIdFromRequest(httpRequest);
        reviewService.deleteReview(reviewId, userId);

        return ResponseEntity.ok(ApiResult.success("评价删除成功", null));
    }

    @GetMapping("/{reviewId}")
    @Operation(summary = "获取评价详情", description = "根据ID获取评价的详细信息")
    public ResponseEntity<ApiResult<ReviewResponse>> getReviewById(
            @Parameter(description = "评价ID") @PathVariable Long reviewId) {

        ReviewResponse response = reviewService.getReviewById(reviewId);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    // ==================== 评价查询 ====================

    @GetMapping("/product/{productId}")
    @Operation(summary = "获取产品评价", description = "分页获取指定产品的评价列表")
    public ResponseEntity<ApiResult<Page<ReviewResponse>>> getProductReviews(
            @Parameter(description = "产品ID") @PathVariable Long productId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReviewResponse> response = reviewService.getProductReviews(productId, pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户评价", description = "分页获取指定用户的评价列表")
    public ResponseEntity<ApiResult<Page<ReviewResponse>>> getUserReviews(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReviewResponse> response = reviewService.getUserReviews(userId, pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/order/{orderId}")
    @Operation(summary = "获取订单评价", description = "分页获取指定订单的评价列表")
    public ResponseEntity<ApiResult<Page<ReviewResponse>>> getOrderReviews(
            @Parameter(description = "订单ID") @PathVariable Long orderId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReviewResponse> response = reviewService.getOrderReviews(orderId, pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/product/{productId}/rating")
    @Operation(summary = "按评分查询评价", description = "根据评分范围查询产品评价")
    public ResponseEntity<ApiResult<Page<ReviewResponse>>> getReviewsByRating(
            @Parameter(description = "产品ID") @PathVariable Long productId,
            @Parameter(description = "最低评分") @RequestParam(defaultValue = "1.0") BigDecimal minRating,
            @Parameter(description = "最高评分") @RequestParam(defaultValue = "5.0") BigDecimal maxRating,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReviewResponse> response = reviewService.getReviewsByRating(productId, minRating, maxRating, pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/search")
    @Operation(summary = "搜索评价", description = "根据关键词搜索评价内容")
    public ResponseEntity<ApiResult<Page<ReviewResponse>>> searchReviews(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReviewResponse> response = reviewService.searchReviews(keyword, pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/product/{productId}/popular")
    @Operation(summary = "获取热门评价", description = "获取产品的热门评价（按有用数排序）")
    public ResponseEntity<ApiResult<Page<ReviewResponse>>> getPopularReviews(
            @Parameter(description = "产品ID") @PathVariable Long productId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReviewResponse> response = reviewService.getPopularReviews(productId, pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/product/{productId}/latest")
    @Operation(summary = "获取最新评价", description = "获取产品的最新评价（按时间排序）")
    public ResponseEntity<ApiResult<Page<ReviewResponse>>> getLatestReviews(
            @Parameter(description = "产品ID") @PathVariable Long productId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReviewResponse> response = reviewService.getLatestReviews(productId, pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/product/{productId}/with-images")
    @Operation(summary = "获取有图评价", description = "获取产品的有图片的评价")
    public ResponseEntity<ApiResult<Page<ReviewResponse>>> getReviewsWithImages(
            @Parameter(description = "产品ID") @PathVariable Long productId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReviewResponse> response = reviewService.getReviewsWithImages(productId, pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    // ==================== 评价回复 ====================

    @PostMapping("/{parentId}/reply")
    @Operation(summary = "回复评价", description = "用户回复评价")
    public ResponseEntity<ApiResult<ReviewResponse>> replyReview(
            @Parameter(description = "父评价ID") @PathVariable Long parentId,
            @Valid @RequestBody ReplyReviewRequest request,
            HttpServletRequest httpRequest) {

        Long userId = getUserIdFromRequest(httpRequest);
        ReviewResponse response = reviewService.replyReview(parentId, request, userId);

        return ResponseEntity.ok(ApiResult.success("回复成功", response));
    }

    @PostMapping("/{parentId}/merchant-reply")
    @Operation(summary = "商家回复评价", description = "商家回复用户评价")
    public ResponseEntity<ApiResult<ReviewResponse>> merchantReplyReview(
            @Parameter(description = "父评价ID") @PathVariable Long parentId,
            @Valid @RequestBody ReplyReviewRequest request,
            HttpServletRequest httpRequest) {

        Long merchantUserId = getUserIdFromRequest(httpRequest);
        ReviewResponse response = reviewService.merchantReplyReview(parentId, request, merchantUserId);

        return ResponseEntity.ok(ApiResult.success("商家回复成功", response));
    }

    @GetMapping("/{parentId}/replies")
    @Operation(summary = "获取评价回复", description = "获取指定评价的所有回复")
    public ResponseEntity<ApiResult<List<ReviewResponse>>> getReviewReplies(
            @Parameter(description = "父评价ID") @PathVariable Long parentId) {

        List<ReviewResponse> response = reviewService.getReviewReplies(parentId);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    // ==================== 评价有用性 ====================

    @PostMapping("/{reviewId}/helpful")
    @Operation(summary = "标记有用", description = "用户标记评价为有用")
    public ResponseEntity<ApiResult<Void>> markReviewHelpful(
            @Parameter(description = "评价ID") @PathVariable Long reviewId,
            HttpServletRequest httpRequest) {

        Long userId = getUserIdFromRequest(httpRequest);
        reviewService.markReviewHelpful(reviewId, userId);

        return ResponseEntity.ok(ApiResult.success("标记成功", null));
    }

    @PostMapping("/{reviewId}/unhelpful")
    @Operation(summary = "标记无用", description = "用户标记评价为无用")
    public ResponseEntity<ApiResult<Void>> markReviewUnhelpful(
            @Parameter(description = "评价ID") @PathVariable Long reviewId,
            HttpServletRequest httpRequest) {

        Long userId = getUserIdFromRequest(httpRequest);
        reviewService.markReviewUnhelpful(reviewId, userId);

        return ResponseEntity.ok(ApiResult.success("标记成功", null));
    }

    @DeleteMapping("/{reviewId}/helpful")
    @Operation(summary = "取消有用性标记", description = "用户取消对评价的有用性标记")
    public ResponseEntity<ApiResult<Void>> cancelHelpfulMark(
            @Parameter(description = "评价ID") @PathVariable Long reviewId,
            HttpServletRequest httpRequest) {

        Long userId = getUserIdFromRequest(httpRequest);
        reviewService.cancelHelpfulMark(reviewId, userId);

        return ResponseEntity.ok(ApiResult.success("取消标记成功", null));
    }

    // ==================== 评价统计 ====================

    @GetMapping("/statistics/product/{productId}")
    @Operation(summary = "获取产品评价统计", description = "获取指定产品的评价统计信息")
    public ResponseEntity<ApiResult<ReviewStatisticsResponse>> getProductReviewStatistics(
            @Parameter(description = "产品ID") @PathVariable Long productId) {

        ReviewStatisticsResponse response = reviewService.getProductReviewStatistics(productId);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/statistics/user/{userId}")
    @Operation(summary = "获取用户评价统计", description = "获取指定用户的评价统计信息")
    public ResponseEntity<ApiResult<ReviewStatisticsResponse>> getUserReviewStatistics(
            @Parameter(description = "用户ID") @PathVariable Long userId) {

        ReviewStatisticsResponse response = reviewService.getUserReviewStatistics(userId);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/statistics/merchant/{merchantId}")
    @Operation(summary = "获取商家评价统计", description = "获取指定商家的评价统计信息")
    public ResponseEntity<ApiResult<ReviewStatisticsResponse>> getMerchantReviewStatistics(
            @Parameter(description = "商家ID") @PathVariable Long merchantId) {

        ReviewStatisticsResponse response = reviewService.getMerchantReviewStatistics(merchantId);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/product/{productId}/average-rating")
    @Operation(summary = "获取产品平均评分", description = "计算并返回产品的平均评分")
    public ResponseEntity<ApiResult<BigDecimal>> getProductAverageRating(
            @Parameter(description = "产品ID") @PathVariable Long productId) {

        BigDecimal averageRating = reviewService.calculateProductAverageRating(productId);
        return ResponseEntity.ok(ApiResult.success(averageRating));
    }

    // ==================== 管理员功能 ====================

    @GetMapping("/pending")
    @Operation(summary = "获取待审核评价", description = "管理员获取待审核的评价列表")
    public ResponseEntity<ApiResult<Page<ReviewResponse>>> getPendingReviews(
            @PageableDefault(size = 20) Pageable pageable) {

        Page<ReviewResponse> response = reviewService.getPendingReviews(pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PutMapping("/{reviewId}/audit")
    @Operation(summary = "审核评价", description = "管理员审核评价")
    public ResponseEntity<ApiResult<ReviewResponse>> auditReview(
            @Parameter(description = "评价ID") @PathVariable Long reviewId,
            @Parameter(description = "审核状态") @RequestParam ReviewStatus status,
            @Parameter(description = "审核备注") @RequestParam(required = false) String auditNotes,
            HttpServletRequest httpRequest) {

        Long auditUserId = getUserIdFromRequest(httpRequest);
        ReviewResponse response = reviewService.auditReview(reviewId, status, auditNotes, auditUserId);

        return ResponseEntity.ok(ApiResult.success("审核完成", response));
    }

    @PutMapping("/batch-audit")
    @Operation(summary = "批量审核评价", description = "管理员批量审核评价")
    public ResponseEntity<ApiResult<Void>> batchAuditReviews(
            @Parameter(description = "评价ID列表") @RequestParam List<Long> reviewIds,
            @Parameter(description = "审核状态") @RequestParam ReviewStatus status,
            @Parameter(description = "审核备注") @RequestParam(required = false) String auditNotes,
            HttpServletRequest httpRequest) {

        Long auditUserId = getUserIdFromRequest(httpRequest);
        reviewService.batchAuditReviews(reviewIds, status, auditNotes, auditUserId);

        return ResponseEntity.ok(ApiResult.success("批量审核完成", null));
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 从请求中获取用户ID
     * 实际项目中应该从JWT token或session中获取
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        // 临时实现：从请求头获取用户ID
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader != null) {
            try {
                return Long.parseLong(userIdHeader);
            } catch (NumberFormatException e) {
                log.warn("无效的用户ID格式: {}", userIdHeader);
            }
        }

        // 默认返回1（实际项目中应该抛出认证异常）
        return 1L;
    }
}