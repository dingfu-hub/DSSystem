package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.UserBehavior;

/**
 * 用户行为数据访问接口
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Repository
public interface UserBehaviorRepository extends JpaRepository<UserBehavior, Long> {

    /**
     * 查找用户在指定时间范围内的行为记录
     */
    List<UserBehavior> findByUserIdAndCreatedAtBetween(
            Long userId, 
            LocalDateTime startTime, 
            LocalDateTime endTime);

    /**
     * 查找用户对指定商品的行为记录
     */
    List<UserBehavior> findByUserIdAndProductId(Long userId, Long productId);

    /**
     * 查找用户的指定类型行为记录
     */
    List<UserBehavior> findByUserIdAndBehaviorType(
            Long userId, 
            UserBehavior.BehaviorType behaviorType);

    /**
     * 查找与目标用户有相似行为的用户ID列表（协同过滤）
     */
    @Query("SELECT ub2.userId, COUNT(ub2.productId) as commonProducts " +
           "FROM UserBehavior ub1, UserBehavior ub2 " +
           "WHERE ub1.userId = :userId " +
           "AND ub1.productId = ub2.productId " +
           "AND ub2.userId != :userId " +
           "AND ub1.behaviorType IN ('PURCHASE', 'ADD_TO_CART', 'FAVORITE') " +
           "AND ub2.behaviorType IN ('PURCHASE', 'ADD_TO_CART', 'FAVORITE') " +
           "AND ub1.createdAt >= :startTime " +
           "AND ub2.createdAt >= :startTime " +
           "GROUP BY ub2.userId " +
           "HAVING COUNT(ub2.productId) >= :minCommonProducts " +
           "ORDER BY commonProducts DESC")
    List<Object[]> findSimilarUsersRaw(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("minCommonProducts") long minCommonProducts,
            Pageable pageable);

    /**
     * 获取相似用户ID列表
     */
    default List<Long> findSimilarUsers(Long userId, Pageable pageable) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(90); // 最近90天
        return findSimilarUsersRaw(userId, startTime, 2L, pageable)
                .stream()
                .map(row -> (Long) row[0])
                .toList();
    }

    /**
     * 获取用户偏好的商品分类
     */
    @Query("SELECT ub.categoryId, COUNT(ub.id) as behaviorCount, " +
           "SUM(CASE ub.behaviorType " +
           "    WHEN 'PURCHASE' THEN 5.0 " +
           "    WHEN 'ADD_TO_CART' THEN 3.0 " +
           "    WHEN 'FAVORITE' THEN 2.5 " +
           "    WHEN 'VIEW' THEN 1.0 " +
           "    ELSE 1.0 END) as weightedScore " +
           "FROM UserBehavior ub " +
           "WHERE ub.userId = :userId " +
           "AND ub.categoryId IS NOT NULL " +
           "AND ub.createdAt >= :startTime " +
           "GROUP BY ub.categoryId " +
           "ORDER BY weightedScore DESC, behaviorCount DESC")
    List<Object[]> getUserPreferredCategoriesWithScore(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            Pageable pageable);

    /**
     * 获取用户偏好分类ID列表
     */
    default List<Long> getUserPreferredCategories(Long userId) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(60); // 最近60天
        return getUserPreferredCategoriesWithScore(userId, startTime, Pageable.ofSize(10))
                .stream()
                .map(row -> (Long) row[0])
                .toList();
    }

    /**
     * 获取用户偏好的品牌
     */
    @Query("SELECT ub.brandId, COUNT(ub.id) as behaviorCount, " +
           "SUM(CASE ub.behaviorType " +
           "    WHEN 'PURCHASE' THEN 5.0 " +
           "    WHEN 'ADD_TO_CART' THEN 3.0 " +
           "    WHEN 'FAVORITE' THEN 2.5 " +
           "    WHEN 'VIEW' THEN 1.0 " +
           "    ELSE 1.0 END) as weightedScore " +
           "FROM UserBehavior ub " +
           "WHERE ub.userId = :userId " +
           "AND ub.brandId IS NOT NULL " +
           "AND ub.createdAt >= :startTime " +
           "GROUP BY ub.brandId " +
           "ORDER BY weightedScore DESC, behaviorCount DESC")
    List<Object[]> getUserPreferredBrandsWithScore(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            Pageable pageable);

    /**
     * 获取用户偏好品牌ID列表
     */
    default List<Long> getUserPreferredBrands(Long userId) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(60); // 最近60天
        return getUserPreferredBrandsWithScore(userId, startTime, Pageable.ofSize(10))
                .stream()
                .map(row -> (Long) row[0])
                .toList();
    }

    /**
     * 统计用户在指定时间范围内的行为活跃度
     */
    @Query("SELECT COUNT(ub.id) as totalBehaviors, " +
           "COUNT(DISTINCT ub.productId) as uniqueProducts, " +
           "COUNT(DISTINCT ub.categoryId) as uniqueCategories, " +
           "SUM(CASE WHEN ub.behaviorType = 'PURCHASE' THEN 1 ELSE 0 END) as purchases " +
           "FROM UserBehavior ub " +
           "WHERE ub.userId = :userId " +
           "AND ub.createdAt BETWEEN :startTime AND :endTime")
    Object[] getUserActivityStats(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 获取商品的热门程度（基于用户行为）
     */
    @Query("SELECT ub.productId, COUNT(ub.id) as totalBehaviors, " +
           "COUNT(DISTINCT ub.userId) as uniqueUsers, " +
           "SUM(CASE ub.behaviorType " +
           "    WHEN 'PURCHASE' THEN 5.0 " +
           "    WHEN 'ADD_TO_CART' THEN 3.0 " +
           "    WHEN 'FAVORITE' THEN 2.5 " +
           "    WHEN 'VIEW' THEN 1.0 " +
           "    ELSE 1.0 END) as popularityScore " +
           "FROM UserBehavior ub " +
           "WHERE ub.productId IS NOT NULL " +
           "AND ub.createdAt >= :startTime " +
           "GROUP BY ub.productId " +
           "HAVING COUNT(DISTINCT ub.userId) >= :minUsers " +
           "ORDER BY popularityScore DESC, uniqueUsers DESC")
    List<Object[]> getProductPopularityStats(
            @Param("startTime") LocalDateTime startTime,
            @Param("minUsers") long minUsers,
            Pageable pageable);

    /**
     * 获取用户最近浏览的商品ID列表
     */
    @Query("SELECT DISTINCT ub.productId " +
           "FROM UserBehavior ub " +
           "WHERE ub.userId = :userId " +
           "AND ub.productId IS NOT NULL " +
           "AND ub.behaviorType IN ('VIEW', 'ADD_TO_CART', 'FAVORITE', 'PURCHASE') " +
           "ORDER BY ub.createdAt DESC")
    List<Long> getUserRecentlyViewedProducts(@Param("userId") Long userId, Pageable pageable);

    /**
     * 查找用户的购买历史商品ID
     */
    @Query("SELECT DISTINCT ub.productId " +
           "FROM UserBehavior ub " +
           "WHERE ub.userId = :userId " +
           "AND ub.behaviorType = 'PURCHASE' " +
           "ORDER BY ub.createdAt DESC")
    List<Long> getUserPurchaseHistory(@Param("userId") Long userId);

    /**
     * 统计指定时间范围内的用户行为分布
     */
    @Query("SELECT ub.behaviorType, COUNT(ub.id) as behaviorCount " +
           "FROM UserBehavior ub " +
           "WHERE ub.createdAt BETWEEN :startTime AND :endTime " +
           "GROUP BY ub.behaviorType " +
           "ORDER BY behaviorCount DESC")
    List<Object[]> getBehaviorDistribution(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 查找用户的实时行为模式（最近1小时）
     */
    @Query("SELECT ub.behaviorType, COUNT(ub.id) as recentCount " +
           "FROM UserBehavior ub " +
           "WHERE ub.userId = :userId " +
           "AND ub.createdAt >= :recentTime " +
           "GROUP BY ub.behaviorType " +
           "ORDER BY recentCount DESC")
    List<Object[]> getUserRecentBehaviorPattern(
            @Param("userId") Long userId,
            @Param("recentTime") LocalDateTime recentTime);
}