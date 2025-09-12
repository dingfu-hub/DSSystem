package com.globalfashion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Wishlist;

/**
 * 收藏数据访问接口
 *
 * @author GlobalFashion
 */
@Repository
public interface WishlistRepository extends JpaRepository<Wishlist, Long> {
    
    /**
     * 根据用户ID查找收藏
     */
    Page<Wishlist> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    /**
     * 根据用户ID和目标类型查找收藏
     */
    Page<Wishlist> findByUserIdAndTargetTypeOrderByCreatedAtDesc(Long userId, 
                                                               Wishlist.TargetType targetType, 
                                                               Pageable pageable);
    
    /**
     * 根据用户ID、目标类型和目标ID查找收藏
     */
    Optional<Wishlist> findByUserIdAndTargetTypeAndTargetId(Long userId, 
                                                          Wishlist.TargetType targetType, 
                                                          Long targetId);
    
    /**
     * 检查用户是否已收藏指定目标
     */
    boolean existsByUserIdAndTargetTypeAndTargetId(Long userId, 
                                                  Wishlist.TargetType targetType, 
                                                  Long targetId);
    
    /**
     * 统计用户收藏总数
     */
    long countByUserId(Long userId);
    
    /**
     * 统计用户指定类型的收藏数量
     */
    long countByUserIdAndTargetType(Long userId, Wishlist.TargetType targetType);
    
    /**
     * 根据目标类型和目标ID查找收藏
     */
    Page<Wishlist> findByTargetTypeAndTargetIdOrderByCreatedAtDesc(Wishlist.TargetType targetType, 
                                                                 Long targetId, 
                                                                 Pageable pageable);
    
    /**
     * 统计指定目标的收藏数量
     */
    long countByTargetTypeAndTargetId(Wishlist.TargetType targetType, Long targetId);
    
    /**
     * 根据用户ID和目标类型删除收藏
     */
    void deleteByUserIdAndTargetTypeAndTargetId(Long userId, 
                                               Wishlist.TargetType targetType, 
                                               Long targetId);
    
    /**
     * 根据用户ID删除所有收藏
     */
    void deleteByUserId(Long userId);
    
    /**
     * 根据用户ID和目标类型删除收藏
     */
    void deleteByUserIdAndTargetType(Long userId, Wishlist.TargetType targetType);
    
    /**
     * 根据目标类型和目标ID删除相关收藏
     */
    void deleteByTargetTypeAndTargetId(Wishlist.TargetType targetType, Long targetId);
    
    /**
     * 根据用户ID、备注关键字搜索收藏
     */
    Page<Wishlist> findByUserIdAndNotesContainingIgnoreCaseOrderByCreatedAtDesc(Long userId, String keyword, Pageable pageable);
    
    /**
     * 根据用户ID、目标类型和目标ID列表查找收藏
     */
    List<Wishlist> findByUserIdAndTargetTypeAndTargetIdIn(Long userId, Wishlist.TargetType targetType, List<Long> targetIds);
    
    /**
     * 查找用户的产品收藏
     */
    @Query("SELECT w FROM Wishlist w WHERE w.userId = :userId AND w.targetType = 'PRODUCT' ORDER BY w.createdAt DESC")
    Page<Wishlist> findUserProductWishlists(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 查找用户的品牌收藏
     */
    @Query("SELECT w FROM Wishlist w WHERE w.userId = :userId AND w.targetType = 'BRAND' ORDER BY w.createdAt DESC")
    Page<Wishlist> findUserBrandWishlists(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 查找用户的分类收藏
     */
    @Query("SELECT w FROM Wishlist w WHERE w.userId = :userId AND w.targetType = 'CATEGORY' ORDER BY w.createdAt DESC")
    Page<Wishlist> findUserCategoryWishlists(@Param("userId") Long userId, Pageable pageable);
    
    /**
     * 查找最受欢迎的产品（根据收藏数）- 指定数量
     */
    @Query(value = "SELECT w.target_id, COUNT(w.id) as favorite_count FROM wishlists w " +
           "WHERE w.target_type = 'PRODUCT' " +
           "GROUP BY w.target_id " +
           "ORDER BY favorite_count DESC " +
           "LIMIT :limit", nativeQuery = true)
    List<Object[]> findMostFavoriteProducts(@Param("limit") int limit);
    
    /**
     * 查找最受欢迎的品牌（根据收藏数）- 指定数量
     */
    @Query(value = "SELECT w.target_id, COUNT(w.id) as favorite_count FROM wishlists w " +
           "WHERE w.target_type = 'BRAND' " +
           "GROUP BY w.target_id " +
           "ORDER BY favorite_count DESC " +
           "LIMIT :limit", nativeQuery = true)
    List<Object[]> findMostFavoriteBrands(@Param("limit") int limit);
    
    /**
     * 查找最受欢迎的分类（根据收藏数）- 指定数量
     */
    @Query(value = "SELECT w.target_id, COUNT(w.id) as favorite_count FROM wishlists w " +
           "WHERE w.target_type = 'CATEGORY' " +
           "GROUP BY w.target_id " +
           "ORDER BY favorite_count DESC " +
           "LIMIT :limit", nativeQuery = true)
    List<Object[]> findMostFavoriteCategories(@Param("limit") int limit);
}