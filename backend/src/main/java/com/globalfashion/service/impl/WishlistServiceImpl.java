package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.entity.Wishlist;
import com.globalfashion.repository.WishlistRepository;
import com.globalfashion.service.WishlistService;

/**
 * 收藏服务实现类
 *
 * @author GlobalFashion
 */
@Service
@Transactional
public class WishlistServiceImpl implements WishlistService {
    
    @Autowired
    private WishlistRepository wishlistRepository;
    
    @Override
    public Wishlist addToWishlist(Long userId, Wishlist.TargetType targetType, Long targetId, String notes) {
        // 检查是否已存在
        if (wishlistRepository.existsByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId)) {
            throw new BusinessException("该项目已在收藏列表中");
        }
        
        Wishlist wishlist = new Wishlist();
        wishlist.setUserId(userId);
        wishlist.setTargetType(targetType);
        wishlist.setTargetId(targetId);
        wishlist.setNotes(notes);
        
        return wishlistRepository.save(wishlist);
    }
    
    @Override
    public void removeFromWishlist(Long userId, Wishlist.TargetType targetType, Long targetId) {
        wishlistRepository.deleteByUserIdAndTargetTypeAndTargetId(userId, targetType, targetId);
    }
    
    @Override
    public void removeFromWishlistById(Long wishlistId, Long userId) {
        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new BusinessException("收藏不存在: " + wishlistId));
        
        if (!wishlist.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该收藏");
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
        return getUserWishlistsByType(userId, Wishlist.TargetType.PRODUCT, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Wishlist> getUserBrandWishlists(Long userId, Pageable pageable) {
        return getUserWishlistsByType(userId, Wishlist.TargetType.BRAND, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Wishlist> getUserCategoryWishlists(Long userId, Pageable pageable) {
        return getUserWishlistsByType(userId, Wishlist.TargetType.CATEGORY, pageable);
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
        return wishlistRepository.findByUserIdAndNotesContainingIgnoreCaseOrderByCreatedAtDesc(
                userId, keyword, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<Long, Boolean> batchCheckWishlistStatus(Long userId, Wishlist.TargetType targetType, List<Long> targetIds) {
        List<Wishlist> wishlists = wishlistRepository.findByUserIdAndTargetTypeAndTargetIdIn(
                userId, targetType, targetIds);
        
        Map<Long, Boolean> statusMap = new HashMap<>();
        Set<Long> wishlistedIds = wishlists.stream()
                .map(Wishlist::getTargetId)
                .collect(Collectors.toSet());
        
        for (Long targetId : targetIds) {
            statusMap.put(targetId, wishlistedIds.contains(targetId));
        }
        
        return statusMap;
    }
    
    @Override
    public List<Wishlist> batchAddToWishlist(Long userId, Wishlist.TargetType targetType, List<Long> targetIds) {
        List<Wishlist> newWishlists = new ArrayList<>();
        
        for (Long targetId : targetIds) {
            if (!isInWishlist(userId, targetType, targetId)) {
                Wishlist wishlist = new Wishlist();
                wishlist.setUserId(userId);
                wishlist.setTargetType(targetType);
                wishlist.setTargetId(targetId);
                newWishlists.add(wishlist);
            }
        }
        
        return wishlistRepository.saveAll(newWishlists);
    }
    
    @Override
    public void batchRemoveFromWishlist(Long userId, List<Long> wishlistIds) {
        List<Wishlist> wishlists = wishlistRepository.findAllById(wishlistIds);
        
        // 验证所有收藏都属于该用户
        for (Wishlist wishlist : wishlists) {
            if (!wishlist.getUserId().equals(userId)) {
                throw new BusinessException("无权操作该收藏: " + wishlist.getId());
            }
        }
        
        wishlistRepository.deleteAll(wishlists);
    }
    
    @Override
    public void clearUserWishlists(Long userId) {
        wishlistRepository.deleteByUserId(userId);
    }
    
    @Override
    public void clearUserWishlistsByType(Long userId, Wishlist.TargetType targetType) {
        wishlistRepository.deleteByUserIdAndTargetType(userId, targetType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getMostFavoriteProducts(int limit) {
        return wishlistRepository.findMostFavoriteProducts(limit);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getMostFavoriteBrands(int limit) {
        return wishlistRepository.findMostFavoriteBrands(limit);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getMostFavoriteCategories(int limit) {
        return wishlistRepository.findMostFavoriteCategories(limit);
    }
    
    @Override
    public void updateTargetSnapshot(Long wishlistId, String targetName, String targetImage, BigDecimal targetPrice) {
        Wishlist wishlist = wishlistRepository.findById(wishlistId)
                .orElseThrow(() -> new BusinessException("收藏不存在: " + wishlistId));
        
        wishlist.setTargetName(targetName);
        wishlist.setTargetImage(targetImage);
        wishlist.setTargetPrice(targetPrice);
        
        wishlistRepository.save(wishlist);
    }
    
    @Override
    public void removeWishlistsByTarget(Wishlist.TargetType targetType, Long targetId) {
        wishlistRepository.deleteByTargetTypeAndTargetId(targetType, targetId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getWishlistStatistics(Long userId) {
        Map<String, Object> statistics = new HashMap<>();
        
        long totalCount = countUserWishlists(userId);
        long productCount = countUserWishlistsByType(userId, Wishlist.TargetType.PRODUCT);
        long brandCount = countUserWishlistsByType(userId, Wishlist.TargetType.BRAND);
        long categoryCount = countUserWishlistsByType(userId, Wishlist.TargetType.CATEGORY);
        
        statistics.put("totalCount", totalCount);
        statistics.put("productCount", productCount);
        statistics.put("brandCount", brandCount);
        statistics.put("categoryCount", categoryCount);
        
        return statistics;
    }
}