package com.globalfashion.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Review;
import com.globalfashion.entity.Review.ReviewStatus;

/**
 * 评价Repository接口
 * 提供评价数据访问功能
 *
 * @author GlobalFashion
 */
@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // ==================== 基础查询 ====================

    /**
     * 根据产品ID和状态查询评价
     */
    Page<Review> findByProductIdAndReviewStatus(Long productId, ReviewStatus reviewStatus, Pageable pageable);

    /**
     * 根据产品ID和状态查询评价列表
     */
    List<Review> findByProductIdAndReviewStatus(Long productId, ReviewStatus reviewStatus);

    /**
     * 根据用户ID查询评价
     */
    Page<Review> findByUserId(Long userId, Pageable pageable);

    /**
     * 根据订单ID查询评价
     */
    Page<Review> findByOrderId(Long orderId, Pageable pageable);

    /**
     * 根据状态查询评价
     */
    Page<Review> findByReviewStatus(ReviewStatus reviewStatus, Pageable pageable);

    /**
     * 根据父评价ID和状态查询回复
     */
    List<Review> findByParentIdAndReviewStatusOrderByCreatedAtAsc(Long parentId, ReviewStatus reviewStatus);

    /**
     * 根据产品ID和评分范围查询评价
     */
    Page<Review> findByProductIdAndRatingBetween(Long productId, BigDecimal minRating, BigDecimal maxRating, Pageable pageable);

    /**
     * 根据关键词搜索评价标题或内容
     */
    Page<Review> findByTitleContainingOrContentContaining(String titleKeyword, String contentKeyword, Pageable pageable);

    /**
     * 根据产品ID查询有图片的评价
     */
    Page<Review> findByProductIdAndImagesIsNotNullAndReviewStatus(Long productId, ReviewStatus reviewStatus, Pageable pageable);

    // ==================== 存在性检查 ====================

    /**
     * 检查用户是否已评价过指定订单项
     */
    boolean existsByUserIdAndOrderItemId(Long userId, Long orderItemId);

    /**
     * 检查产品是否有评价
     */
    boolean existsByProductId(Long productId);

    // ==================== 统计查询 ====================

    /**
     * 统计产品的已审核评价数量
     */
    Long countByProductIdAndReviewStatus(Long productId, ReviewStatus reviewStatus);

    /**
     * 统计用户的评价数量
     */
    Long countByUserId(Long userId);

    /**
     * 统计订单的评价数量
     */
    Long countByOrderId(Long orderId);

    /**
     * 统计待审核评价数量
     */
    Long countByReviewStatus(ReviewStatus reviewStatus);

    // ==================== 自定义查询 ====================

    /**
     * 获取产品的评分分布统计
     */
    @Query("SELECT r.rating, COUNT(r) FROM Review r WHERE r.productId = :productId AND r.reviewStatus = :status GROUP BY r.rating ORDER BY r.rating DESC")
    List<Object[]> getProductRatingDistribution(@Param("productId") Long productId, @Param("status") ReviewStatus status);

    /**
     * 获取产品的平均评分
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.productId = :productId AND r.reviewStatus = :status")
    BigDecimal getProductAverageRating(@Param("productId") Long productId, @Param("status") ReviewStatus status);

    /**
     * 获取用户的平均评分
     */
    @Query("SELECT AVG(r.rating) FROM Review r WHERE r.userId = :userId")
    BigDecimal getUserAverageRating(@Param("userId") Long userId);

    /**
     * 获取最受欢迎的评价（按有用数排序）
     */
    @Query("SELECT r FROM Review r WHERE r.productId = :productId AND r.reviewStatus = :status ORDER BY r.helpfulCount DESC")
    Page<Review> findMostHelpfulReviewsByProduct(@Param("productId") Long productId, @Param("status") ReviewStatus status, Pageable pageable);

    /**
     * 获取最新的评价
     */
    @Query("SELECT r FROM Review r WHERE r.productId = :productId AND r.reviewStatus = :status ORDER BY r.createdAt DESC")
    Page<Review> findLatestReviewsByProduct(@Param("productId") Long productId, @Param("status") ReviewStatus status, Pageable pageable);

    /**
     * 获取高质量评价（评分高且内容丰富）
     */
    @Query("SELECT r FROM Review r WHERE r.productId = :productId AND r.reviewStatus = :status AND r.rating >= :minRating AND LENGTH(r.content) >= :minContentLength ORDER BY r.rating DESC, r.helpfulCount DESC")
    Page<Review> findHighQualityReviews(@Param("productId") Long productId, @Param("status") ReviewStatus status, 
                                      @Param("minRating") BigDecimal minRating, @Param("minContentLength") int minContentLength, Pageable pageable);

    /**
     * 获取商家回复的评价
     */
    @Query("SELECT r FROM Review r WHERE r.parentId = :parentId AND r.isMerchantReply = true AND r.reviewStatus = :status")
    List<Review> findMerchantRepliesByParent(@Param("parentId") Long parentId, @Param("status") ReviewStatus status);

    /**
     * 获取用户近期评价
     */
    @Query("SELECT r FROM Review r WHERE r.userId = :userId AND r.createdAt >= :startDate ORDER BY r.createdAt DESC")
    List<Review> findUserRecentReviews(@Param("userId") Long userId, @Param("startDate") java.time.LocalDateTime startDate);

    /**
     * 根据产品分类获取评价统计
     */
    @Query("SELECT p.categoryId, COUNT(r), AVG(r.rating) FROM Review r JOIN Product p ON r.productId = p.id WHERE r.reviewStatus = :status GROUP BY p.categoryId")
    List<Object[]> getCategoryReviewStatistics(@Param("status") ReviewStatus status);

    /**
     * 获取月度评价统计
     */
    @Query("SELECT YEAR(r.createdAt), MONTH(r.createdAt), COUNT(r), AVG(r.rating) FROM Review r WHERE r.reviewStatus = :status GROUP BY YEAR(r.createdAt), MONTH(r.createdAt) ORDER BY YEAR(r.createdAt) DESC, MONTH(r.createdAt) DESC")
    List<Object[]> getMonthlyReviewStatistics(@Param("status") ReviewStatus status);

    /**
     * 获取需要商家回复的评价
     * TODO: 临时注释，等Product实体添加merchantId字段后再启用
     */
    // @Query("SELECT r FROM Review r WHERE r.productId IN (SELECT p.id FROM Product p WHERE p.merchantId = :merchantId) AND r.reviewStatus = :status AND r.parentId IS NULL AND NOT EXISTS (SELECT 1 FROM Review reply WHERE reply.parentId = r.id AND reply.isMerchantReply = true)")
    // Page<Review> findReviewsNeedingMerchantReply(@Param("merchantId") Long merchantId, @Param("status") ReviewStatus status, Pageable pageable);

    /**
     * 删除产品相关的所有评价
     */
    void deleteByProductId(Long productId);

    /**
     * 删除用户的所有评价
     */
    void deleteByUserId(Long userId);

    /**
     * 批量更新评价状态
     */
    @Query("UPDATE Review r SET r.reviewStatus = :newStatus, r.auditTime = :auditTime, r.auditUserId = :auditUserId WHERE r.id IN :reviewIds")
    int batchUpdateReviewStatus(@Param("reviewIds") List<Long> reviewIds, @Param("newStatus") ReviewStatus newStatus, 
                               @Param("auditTime") java.time.LocalDateTime auditTime, @Param("auditUserId") Long auditUserId);
}