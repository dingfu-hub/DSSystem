package com.globalfashion.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Product;

/**
 * 产品Repository
 * 
 * @author GlobalFashion
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    
    /**
     * 根据SKU查找产品
     */
    Optional<Product> findBySku(String sku);
    
    /**
     * 根据SKU查找产品（排除指定ID）
     */
    Optional<Product> findBySkuAndIdNot(String sku, Long id);
    
    /**
     * 根据分类ID查找产品
     */
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);
    
    /**
     * 根据分类ID查找产品（List形式）
     */
    List<Product> findByCategoryId(Long categoryId);
    
    /**
     * 根据品牌ID查找产品
     */
    Page<Product> findByBrandId(Long brandId, Pageable pageable);
    
    /**
     * 根据品牌ID查找产品（List形式）
     */
    List<Product> findByBrandId(Long brandId);
    
    /**
     * 查找活跃产品
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.createdAt DESC")
    Page<Product> findActiveProducts(Pageable pageable);
    
    /**
     * 查找所有活跃产品（List形式）
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.createdAt DESC")
    List<Product> findActiveProducts();
    
    /**
     * 根据价格范围查找产品
     */
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice AND p.isActive = true ORDER BY p.price ASC")
    Page<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                   @Param("maxPrice") BigDecimal maxPrice, 
                                   Pageable pageable);
    
    /**
     * 根据价格范围查找产品（List形式）
     */
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice AND p.isActive = true ORDER BY p.price ASC")
    List<Product> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                   @Param("maxPrice") BigDecimal maxPrice);
    
    /**
     * 根据名称模糊查找产品
     */
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:name% AND p.isActive = true ORDER BY p.createdAt DESC")
    Page<Product> findByNameContaining(@Param("name") String name, Pageable pageable);
    
    /**
     * 根据名称模糊查找产品（List形式）
     */
    @Query("SELECT p FROM Product p WHERE p.name LIKE %:name% AND p.isActive = true ORDER BY p.createdAt DESC")
    List<Product> findByNameContaining(@Param("name") String name);
    
    /**
     * 查找库存低于指定数量的产品
     */
    @Query("SELECT p FROM Product p WHERE p.stockQuantity < :quantity AND p.isActive = true ORDER BY p.stockQuantity ASC")
    Page<Product> findLowStockProducts(@Param("quantity") Integer quantity, Pageable pageable);
    
    /**
     * 查找库存低于指定数量的产品（List形式）
     */
    @Query("SELECT p FROM Product p WHERE p.stockQuantity < :quantity AND p.isActive = true ORDER BY p.stockQuantity ASC")
    List<Product> findLowStockProducts(@Param("quantity") Integer quantity);
    
    /**
     * 查找有折扣的产品
     */
    @Query("SELECT p FROM Product p WHERE p.originalPrice IS NOT NULL AND p.originalPrice > p.price AND p.isActive = true ORDER BY (p.originalPrice - p.price) / p.originalPrice DESC")
    Page<Product> findDiscountProducts(Pageable pageable);
    
    /**
     * 查找热销产品
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.salesCount DESC, p.viewCount DESC")
    Page<Product> findHotProducts(Pageable pageable);
    
    /**
     * 查找最新产品
     */
    @Query("SELECT p FROM Product p WHERE p.isActive = true ORDER BY p.createdAt DESC")
    Page<Product> findLatestProducts(Pageable pageable);
    
    /**
     * 按分类和品牌查找产品
     */
    @Query("SELECT p FROM Product p WHERE (:categoryId IS NULL OR p.categoryId = :categoryId) AND (:brandId IS NULL OR p.brandId = :brandId) AND p.isActive = true ORDER BY p.createdAt DESC")
    Page<Product> findByCategoryAndBrand(@Param("categoryId") Long categoryId, 
                                         @Param("brandId") Long brandId, 
                                         Pageable pageable);
    
    /**
     * 统计活跃产品数量
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.isActive = true")
    Long countActiveProducts();
    
    /**
     * 统计按分类的产品数量
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.categoryId = :categoryId AND p.isActive = true")
    Long countByCategoryId(@Param("categoryId") Long categoryId);
    
    /**
     * 统计按品牌的产品数量
     */
    @Query("SELECT COUNT(p) FROM Product p WHERE p.brandId = :brandId AND p.isActive = true")
    Long countByBrandId(@Param("brandId") Long brandId);
    
    /**
     * 批量更新产品状态
     */
    @Modifying
    @Query("UPDATE Product p SET p.isActive = :isActive WHERE p.id IN :ids")
    int batchUpdateStatus(@Param("ids") List<Long> ids, @Param("isActive") Boolean isActive);
    
    /**
     * 批量更新产品分类
     */
    @Modifying
    @Query("UPDATE Product p SET p.categoryId = :categoryId WHERE p.id IN :ids")
    int batchUpdateCategory(@Param("ids") List<Long> ids, @Param("categoryId") Long categoryId);
    
    /**
     * 批量更新产品品牌
     */
    @Modifying
    @Query("UPDATE Product p SET p.brandId = :brandId WHERE p.id IN :ids")
    int batchUpdateBrand(@Param("ids") List<Long> ids, @Param("brandId") Long brandId);
    
    /**
     * 增加产品浏览量
     */
    @Modifying
    @Query("UPDATE Product p SET p.viewCount = p.viewCount + 1 WHERE p.id = :id")
    int increaseViewCount(@Param("id") Long id);
    
    /**
     * 增加产品销量
     */
    @Modifying
    @Query("UPDATE Product p SET p.salesCount = p.salesCount + :quantity WHERE p.id = :id")
    int increaseSalesCount(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    /**
     * 减少产品库存
     */
    @Modifying
    @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity - :quantity WHERE p.id = :id AND p.stockQuantity >= :quantity")
    int decreaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    /**
     * 增加产品库存
     */
    @Modifying
    @Query("UPDATE Product p SET p.stockQuantity = p.stockQuantity + :quantity WHERE p.id = :id")
    int increaseStock(@Param("id") Long id, @Param("quantity") Integer quantity);
    
    /**
     * 查找缺货产品
     */
    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= 0 AND p.isActive = true ORDER BY p.stockQuantity ASC")
    List<Product> findByStockQuantityLessThanEqual(Integer quantity);
    
    // ===========================================
    // 推荐算法相关查询方法
    // ===========================================
    
    /**
     * 查找用户未浏览过的热门商品（基于销量和评分）
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 热门商品列表
     */
    @Query("SELECT p FROM Product p " +
           "WHERE p.isActive = true " +
           "AND p.id NOT IN (" +
           "  SELECT DISTINCT ub.productId FROM UserBehavior ub " +
           "  WHERE ub.userId = :userId AND ub.productId IS NOT NULL" +
           ") " +
           "ORDER BY (p.salesCount * 0.7 + p.averageRating * p.reviewCount * 0.3) DESC")
    List<Product> findPopularProductsNotViewedByUser(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 根据分类ID列表查找用户未互动过的商品
     * @param categoryIds 分类ID列表
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p " +
           "WHERE p.categoryId IN :categoryIds " +
           "AND p.isActive = true " +
           "AND p.id NOT IN (" +
           "  SELECT DISTINCT ub.productId FROM UserBehavior ub " +
           "  WHERE ub.userId = :userId AND ub.productId IS NOT NULL" +
           ") " +
           "ORDER BY p.averageRating DESC, p.salesCount DESC")
    List<Product> findByCategoryIdInAndIdNotInUserHistory(
            @Param("categoryIds") List<Long> categoryIds, 
            @Param("userId") Long userId, 
            Pageable pageable);
    
    /**
     * 根据品牌ID列表查找用户未互动过的商品
     * @param brandIds 品牌ID列表
     * @param userId 用户ID
     * @param pageable 分页参数
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p " +
           "WHERE p.brandId IN :brandIds " +
           "AND p.isActive = true " +
           "AND p.id NOT IN (" +
           "  SELECT DISTINCT ub.productId FROM UserBehavior ub " +
           "  WHERE ub.userId = :userId AND ub.productId IS NOT NULL" +
           ") " +
           "ORDER BY p.averageRating DESC, p.salesCount DESC")
    List<Product> findByBrandIdInAndIdNotInUserHistory(
            @Param("brandIds") List<Long> brandIds, 
            @Param("userId") Long userId, 
            Pageable pageable);
    
    /**
     * 查找与指定商品相似的商品（基于分类和价格范围）
     * @param categoryId 分类ID
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param excludeProductId 排除的商品ID
     * @param pageable 分页参数
     * @return 相似商品列表
     */
    @Query("SELECT p FROM Product p " +
           "WHERE p.categoryId = :categoryId " +
           "AND p.price BETWEEN :minPrice AND :maxPrice " +
           "AND p.id != :excludeProductId " +
           "AND p.isActive = true " +
           "ORDER BY ABS(p.price - (:minPrice + :maxPrice) / 2), p.averageRating DESC")
    List<Product> findSimilarProducts(
            @Param("categoryId") Long categoryId,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("excludeProductId") Long excludeProductId,
            Pageable pageable);
    
    /**
     * 查找指定商品ID列表对应的商品
     * @param productIds 商品ID列表
     * @return 商品列表
     */
    @Query("SELECT p FROM Product p WHERE p.id IN :productIds AND p.isActive = true ORDER BY p.averageRating DESC")
    List<Product> findByIdInAndActiveTrue(@Param("productIds") List<Long> productIds);
    
    /**
     * 获取商品的协同过滤推荐候选（购买过相同商品的用户还购买了哪些商品）
     * @param productId 商品ID
     * @param excludeUserId 排除的用户ID
     * @param pageable 分页参数
     * @return 推荐商品ID和权重
     */
    @Query("SELECT ub2.productId, COUNT(ub2.userId) as userCount " +
           "FROM UserBehavior ub1, UserBehavior ub2 " +
           "WHERE ub1.productId = :productId " +
           "AND ub1.behaviorType IN ('PURCHASE', 'ADD_TO_CART') " +
           "AND ub1.userId = ub2.userId " +
           "AND ub2.productId != :productId " +
           "AND ub2.behaviorType IN ('PURCHASE', 'ADD_TO_CART') " +
           "AND ub1.userId != :excludeUserId " +
           "GROUP BY ub2.productId " +
           "HAVING COUNT(ub2.userId) >= 2 " +
           "ORDER BY userCount DESC")
    List<Object[]> findCollaborativeFilteringCandidates(
            @Param("productId") Long productId,
            @Param("excludeUserId") Long excludeUserId,
            Pageable pageable);
    
    /**
     * 获取用户购买历史中的所有商品ID
     * @param userId 用户ID
     * @return 商品ID列表
     */
    @Query("SELECT DISTINCT ub.productId FROM UserBehavior ub " +
           "WHERE ub.userId = :userId " +
           "AND ub.behaviorType = 'PURCHASE' " +
           "AND ub.productId IS NOT NULL")
    List<Long> findUserPurchasedProductIds(@Param("userId") Long userId);
    
    /**
     * 查找趋势商品（最近热门上升的商品）
     * @param recentDays 最近天数
     * @param pageable 分页参数
     * @return 趋势商品列表
     */
    @Query("SELECT p FROM Product p " +
           "WHERE p.isActive = true " +
           "AND p.createdAt >= :startTime " +
           "ORDER BY p.viewCount DESC, p.salesCount DESC")
    List<Product> findTrendingProducts(
            @Param("startTime") java.time.LocalDateTime startTime,
            Pageable pageable);
}