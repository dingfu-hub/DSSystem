package com.globalfashion.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.entity.Wishlist;

/**
 * 收藏服务接口
 *
 * @author GlobalFashion
 */
public interface WishlistService {
    
    /**
     * 添加收藏
     */
    Wishlist addToWishlist(Long userId, Wishlist.TargetType targetType, Long targetId, String notes);
    
    /**
     * 移除收藏
     */
    void removeFromWishlist(Long userId, Wishlist.TargetType targetType, Long targetId);
    
    /**
     * 根据ID移除收藏
     */
    void removeFromWishlistById(Long wishlistId, Long userId);
    
    /**
     * 检查是否已收藏
     */
    boolean isInWishlist(Long userId, Wishlist.TargetType targetType, Long targetId);
    
    /**
     * 获取用户的收藏列表
     */
    Page<Wishlist> getUserWishlists(Long userId, Pageable pageable);
    
    /**
     * 根据目标类型获取用户收藏
     */
    Page<Wishlist> getUserWishlistsByType(Long userId, Wishlist.TargetType targetType, Pageable pageable);
    
    /**
     * 获取用户产品收藏
     */
    Page<Wishlist> getUserProductWishlists(Long userId, Pageable pageable);
    
    /**
     * 获取用户品牌收藏
     */
    Page<Wishlist> getUserBrandWishlists(Long userId, Pageable pageable);
    
    /**
     * 获取用户分类收藏
     */
    Page<Wishlist> getUserCategoryWishlists(Long userId, Pageable pageable);
    
    /**
     * 统计用户收藏总数
     */
    long countUserWishlists(Long userId);
    
    /**
     * 统计用户指定类型收藏数量
     */
    long countUserWishlistsByType(Long userId, Wishlist.TargetType targetType);
    
    /**
     * 统计指定目标的收藏数量
     */
    long countTargetWishlists(Wishlist.TargetType targetType, Long targetId);
    
    /**
     * 根据收藏备注搜索
     */
    Page<Wishlist> searchUserWishlistsByNotes(Long userId, String keyword, Pageable pageable);
    
    /**
     * 批量检查收藏状态
     */
    Map<Long, Boolean> batchCheckWishlistStatus(Long userId, Wishlist.TargetType targetType, List<Long> targetIds);
    
    /**
     * 批量添加到收藏
     */
    List<Wishlist> batchAddToWishlist(Long userId, Wishlist.TargetType targetType, List<Long> targetIds);
    
    /**
     * 批量移除收藏
     */
    void batchRemoveFromWishlist(Long userId, List<Long> wishlistIds);
    
    /**
     * 清空用户收藏
     */
    void clearUserWishlists(Long userId);
    
    /**
     * 清空用户指定类型的收藏
     */
    void clearUserWishlistsByType(Long userId, Wishlist.TargetType targetType);
    
    /**
     * 获取最受欢迎的产品（根据收藏数）
     */
    List<Object[]> getMostFavoriteProducts(int limit);
    
    /**
     * 获取最受欢迎的品牌（根据收藏数）
     */
    List<Object[]> getMostFavoriteBrands(int limit);
    
    /**
     * 获取最受欢迎的分类（根据收藏数）
     */
    List<Object[]> getMostFavoriteCategories(int limit);
    
    /**
     * 更新收藏的目标信息快照
     */
    void updateTargetSnapshot(Long wishlistId, String targetName, String targetImage, java.math.BigDecimal targetPrice);
    
    /**
     * 根据目标删除相关收藏
     */
    void removeWishlistsByTarget(Wishlist.TargetType targetType, Long targetId);
    
    /**
     * 获取收藏统计信息
     */
    Map<String, Object> getWishlistStatistics(Long userId);
}