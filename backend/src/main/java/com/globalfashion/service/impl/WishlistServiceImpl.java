package com.globalfashion.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.entity.Wishlist;
import com.globalfashion.exception.BusinessException;
import com.globalfashion.repository.WishlistRepository;
import com.globalfashion.service.WishlistService;

import lombok.extern.slf4j.Slf4j;

/**
 * 收藏服务实现类
 *
 * @author GlobalFashion
 */
@Slf4j
@Service
@Transactional
public class WishlistServiceImpl implements WishlistService {
    
    @Autowired
    private WishlistRepository wishlistRepository;
    
    @Override
    public Wishlist addToWishlist(Long userId, Wishlist.TargetType targetType, Long targetId, String notes) {
        log.info("添加收藏: userId={}, targetType={}, targetId={}", userId, targetType, targetId);
        
        // 检查是否已收藏
        if (wishlistRepository.existsByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId)) {
            throw new BusinessException("已收藏该" + targetType.getDescription());
        }
        
        // 创建收藏记录
        Wishlist wishlist = Wishlist.builder()
                .userId(userId)
                .targetType(targetType)
                .targetId(targetId)
                .notes(notes)
                .build();
        
        return wishlistRepository.save(wishlist);
    }
    
    @Override
    public void removeFromWishlist(Long userId, Wishlist.TargetType targetType, Long targetId) {
        log.info("移除收藏: userId={}, targetType={}, targetId={}", userId, targetType, targetId);
        
        wishlistRepository.deleteByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId);
    }
    
    @Override
    public void removeFromWishlistById(Long wishlistId, Long userId) {
        log.info("根据ID移除收藏: wishlistId={}, userId={}", wishlistId, userId);
        
        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new BusinessException("收藏记录不存在"));
        
        // 验证用户权限
        if (!wishlist.getUserId().equals(userId)) {
            throw new BusinessException("无权限删除该收藏");
        }
        
        wishlistRepository.delete(wishlist);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isInWishlist(Long userId, Wishlist.TargetType targetType, Long targetId) {
        return wishlistRepository.existsByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Wishlist> getUserWishlists(Long userId, Pageable pageable) {
        return wishlistRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Wishlist> getUserWishlistsByType(Long userId, Wishlist.TargetType targetType, Pageable pageable) {
        return wishlistRepository.findByUserIdAndTargetTypeOrderByCreatedAtDesc(userId, targetType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Wishlist> getUserProductWishlists(Long userId, Pageable pageable) {
        return wishlistRepository.findUserProductWishlists(userId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Wishlist> getUserBrandWishlists(Long userId, Pageable pageable) {
        return wishlistRepository.findUserBrandWishlists(userId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Wishlist> getUserCategoryWishlists(Long userId, Pageable pageable) {
        return wishlistRepository.findUserCategoryWishlists(userId, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countUserWishlists(Long userId) {
        return wishlistRepository.countByUserId(userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countUserWishlistsByType(Long userId, Wishlist.TargetType targetType) {
        return wishlistRepository.countByUserIdAndTargetType(userId, targetType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public long countTargetWishlists(Wishlist.TargetType targetType, Long targetId) {
        return wishlistRepository.countByTargetTypeAndTargetId(targetType, targetId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Wishlist> searchUserWishlistsByNotes(Long userId, String keyword, Pageable pageable) {
        return wishlistRepository.searchUserWishlistsByNotes(userId, keyword, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<Long, Boolean> batchCheckWishlistStatus(Long userId, Wishlist.TargetType targetType, List<Long> targetIds) {
        List<Long> favoriteTargetIds = wishlistRepository.findFavoriteTargetIds(userId, targetType, targetIds);
        
        return targetIds.stream()
                .collect(Collectors.toMap(
                    targetId -> targetId,
                    favoriteTargetIds::contains
                ));
    }
    
    @Override
    public List<Wishlist> batchAddToWishlist(Long userId, Wishlist.TargetType targetType, List<Long> targetIds) {
        log.info("批量添加收藏: userId={}, targetType={}, count={}", userId, targetType, targetIds.size());
        
        List<Wishlist> wishlists = targetIds.stream()
                .filter(targetId -> !wishlistRepository.existsByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId))
                .map(targetId -> Wishlist.builder()
                        .userId(userId)
                        .targetType(targetType)
                        .targetId(targetId)
                        .build())
                .collect(Collectors.toList());
        
        return wishlistRepository.saveAll(wishlists);
    }
    
    @Override
    public void batchRemoveFromWishlist(Long userId, List<Long> wishlistIds) {
        log.info("批量移除收藏: userId={}, count={}", userId, wishlistIds.size());
        
        List<Wishlist> wishlists = wishlistRepository.findAllById(wishlistIds);
        
        // 验证用户权限
        List<Wishlist> userWishlists = wishlists.stream()
                .filter(wishlist -> wishlist.getUserId().equals(userId))
                .collect(Collectors.toList());
        
        if (userWishlists.size() != wishlistIds.size()) {
            throw new BusinessException("包含无权限删除的收藏记录");
        }
        
        wishlistRepository.deleteAll(userWishlists);
    }
    
    @Override
    public void clearUserWishlists(Long userId) {
        log.info("清空用户收藏: userId={}", userId);
        wishlistRepository.deleteByUserId(userId);
    }
    
    @Override
    public void clearUserWishlistsByType(Long userId, Wishlist.TargetType targetType) {
        log.info("清空用户指定类型收藏: userId={}, targetType={}", userId, targetType);
        
        Page<Wishlist> wishlists = wishlistRepository.findByUserIdAndTargetTypeOrderByCreatedAtDesc(
                userId, targetType, PageRequest.of(0, Integer.MAX_VALUE));
        
        wishlistRepository.deleteAll(wishlists.getContent());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getMostFavoriteProducts(int limit) {
        return wishlistRepository.findMostFavoriteProducts(PageRequest.of(0, limit));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getMostFavoriteBrands(int limit) {
        return wishlistRepository.findMostFavoriteBrands(PageRequest.of(0, limit));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getMostFavoriteCategories(int limit) {
        return wishlistRepository.findMostFavoriteCategories(PageRequest.of(0, limit));
    }
    
    @Override
    public void updateTargetSnapshot(Long wishlistId, String targetName, String targetImage, java.math.BigDecimal targetPrice) {
        log.info("更新收藏目标快照: wishlistId={}", wishlistId);
        
        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new BusinessException("收藏记录不存在"));
        
        wishlist.updateTargetSnapshot(targetName, targetImage, targetPrice);
        wishlistRepository.save(wishlist);
    }
    
    @Override
    public void removeWishlistsByTarget(Wishlist.TargetType targetType, Long targetId) {
        log.info("删除目标相关收藏: targetType={}, targetId={}", targetType, targetId);
        wishlistRepository.deleteByTargetTypeAndTargetId(targetType, targetId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getWishlistStatistics(Long userId) {
        Map<String, Object> statistics = new HashMap<>();
        
        statistics.put("totalCount", countUserWishlists(userId));
        statistics.put("productCount", countUserWishlistsByType(userId, Wishlist.TargetType.PRODUCT));
        statistics.put("brandCount", countUserWishlistsByType(userId, Wishlist.TargetType.BRAND));
        statistics.put("categoryCount", countUserWishlistsByType(userId, Wishlist.TargetType.CATEGORY));
        
        return statistics;
    }
}