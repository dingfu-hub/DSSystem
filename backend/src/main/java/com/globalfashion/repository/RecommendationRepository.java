package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Recommendation;

/**
 * 推荐记录数据访问接口
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Repository
public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {

    /**
     * 根据用户ID查找推荐记录，按评分和创建时间排序
     */
    List<Recommendation> findByUserIdOrderByScoreDescCreatedAtDesc(Long userId, Pageable pageable);

    /**
     * 根据用户ID和商品ID查找推荐记录
     */
    Optional<Recommendation> findByUserIdAndProductId(Long userId, Long productId);

    /**
     * 根据算法类型查找推荐记录
     */
    List<Recommendation> findByAlgorithmOrderByScoreDesc(Recommendation.RecommendationAlgorithm algorithm, Pageable pageable);

    /**
     * 查找指定时间范围内的推荐记录
     */
    List<Recommendation> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查找指定时间之前的推荐记录（用于清理）
     */
    List<Recommendation> findByCreatedAtBefore(LocalDateTime cutoffDate);

    /**
     * 统计指定算法在指定时间范围内的推荐数量
     */
    long countByAlgorithmAndCreatedAtBetween(
            Recommendation.RecommendationAlgorithm algorithm, 
            LocalDateTime startTime, 
            LocalDateTime endTime);

    /**
     * 统计指定算法在指定时间范围内被点击的推荐数量
     */
    long countByAlgorithmAndIsClickedAndCreatedAtBetween(
            Recommendation.RecommendationAlgorithm algorithm, 
            boolean isClicked,
            LocalDateTime startTime, 
            LocalDateTime endTime);

    /**
     * 统计指定算法在指定时间范围内转化的推荐数量
     */
    long countByAlgorithmAndIsConvertedAndCreatedAtBetween(
            Recommendation.RecommendationAlgorithm algorithm, 
            boolean isConverted,
            LocalDateTime startTime, 
            LocalDateTime endTime);

    /**
     * 统计总点击数
     */
    long countByIsClicked(boolean isClicked);

    /**
     * 统计总转化数
     */
    long countByIsConverted(boolean isConverted);

    /**
     * 查找用户的有效推荐（未过期）
     */
    @Query("SELECT r FROM Recommendation r WHERE r.userId = :userId AND " +
           "(r.expiresAt IS NULL OR r.expiresAt > :now) " +
           "ORDER BY r.score DESC, r.createdAt DESC")
    List<Recommendation> findValidRecommendationsByUserId(
            @Param("userId") Long userId, 
            @Param("now") LocalDateTime now, 
            Pageable pageable);

    /**
     * 查找热门推荐商品
     */
    @Query("SELECT r.productId, COUNT(r.id) as recommendCount, AVG(r.score) as avgScore " +
           "FROM Recommendation r " +
           "WHERE r.createdAt >= :startTime " +
           "GROUP BY r.productId " +
           "HAVING COUNT(r.id) >= :minRecommendCount " +
           "ORDER BY recommendCount DESC, avgScore DESC")
    List<Object[]> findHotRecommendedProducts(
            @Param("startTime") LocalDateTime startTime,
            @Param("minRecommendCount") long minRecommendCount,
            Pageable pageable);

    /**
     * 查找用户偏好的商品类别（基于推荐点击行为）
     */
    @Query("SELECT p.categoryId, COUNT(r.id) as clickCount " +
           "FROM Recommendation r " +
           "JOIN Product p ON r.productId = p.id " +
           "WHERE r.userId = :userId AND r.isClicked = true " +
           "GROUP BY p.categoryId " +
           "ORDER BY clickCount DESC")
    List<Object[]> findUserPreferredCategoriesByRecommendations(
            @Param("userId") Long userId, 
            Pageable pageable);

    /**
     * 删除过期的推荐记录
     */
    @Modifying
    @Query("DELETE FROM Recommendation r WHERE r.expiresAt IS NOT NULL AND r.expiresAt < :now")
    int deleteExpiredRecommendations(@Param("now") LocalDateTime now);

    /**
     * 批量更新推荐记录的点击状态
     */
    @Modifying
    @Query("UPDATE Recommendation r SET r.isClicked = true, r.clickedAt = :clickTime " +
           "WHERE r.userId = :userId AND r.productId = :productId AND r.isClicked = false")
    int markAsClicked(
            @Param("userId") Long userId, 
            @Param("productId") Long productId, 
            @Param("clickTime") LocalDateTime clickTime);

    /**
     * 批量更新推荐记录的转化状态
     */
    @Modifying
    @Query("UPDATE Recommendation r SET r.isConverted = true, r.convertedAt = :convertTime " +
           "WHERE r.userId = :userId AND r.productId = :productId AND r.isConverted = false")
    int markAsConverted(
            @Param("userId") Long userId, 
            @Param("productId") Long productId, 
            @Param("convertTime") LocalDateTime convertTime);

    /**
     * 查找指定批次的推荐记录（A/B测试）
     */
    List<Recommendation> findByBatchIdOrderByScoreDesc(String batchId);

    /**
     * 统计用户在指定时间范围内的推荐点击率
     */
    @Query("SELECT COUNT(r.id) as totalRecommendations, " +
           "SUM(CASE WHEN r.isClicked = true THEN 1 ELSE 0 END) as totalClicks " +
           "FROM Recommendation r " +
           "WHERE r.userId = :userId AND r.createdAt BETWEEN :startTime AND :endTime")
    Object[] getUserRecommendationStats(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 查找需要重新计算评分的推荐记录
     */
    @Query("SELECT r FROM Recommendation r WHERE r.score < :minScore OR " +
           "(r.updatedAt IS NULL OR r.updatedAt < :lastUpdateTime)")
    List<Recommendation> findRecommendationsNeedingScoreUpdate(
            @Param("minScore") Double minScore,
            @Param("lastUpdateTime") LocalDateTime lastUpdateTime,
            Pageable pageable);
}