package com.globalfashion.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.dto.request.AddToWishlistRequest;
import com.globalfashion.dto.request.BatchAddToWishlistRequest;
import com.globalfashion.dto.request.BatchCheckWishlistRequest;
import com.globalfashion.dto.request.BatchRemoveFromWishlistRequest;
import com.globalfashion.dto.response.WishlistResponse;
import com.globalfashion.dto.response.WishlistStatisticsResponse;
import com.globalfashion.entity.Wishlist;
import com.globalfashion.security.SecurityUtils;
import com.globalfashion.service.WishlistService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * 收藏管理控制器
 *
 * @author GlobalFashion
 */
@Slf4j
@RestController
@RequestMapping("/api/wishlist")
@Tag(name = "收藏管理", description = "收藏功能相关接口")
public class WishlistController {
    
    @Autowired
    private WishlistService wishlistService;
    
    @PostMapping("/add")
    @Operation(summary = "添加收藏", description = "将指定目标添加到用户收藏")
    public ResponseEntity<WishlistResponse> addToWishlist(@Valid @RequestBody AddToWishlistRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("添加收藏: userId={}, request={}", userId, request);
        
        Wishlist wishlist = wishlistService.addToWishlist(
            userId, 
            request.getTargetType(), 
            request.getTargetId(), 
            request.getNotes()
        );
        
        WishlistResponse response = WishlistResponse.fromEntity(wishlist);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/remove")
    @Operation(summary = "移除收藏", description = "从用户收藏中移除指定目标")
    public ResponseEntity<Void> removeFromWishlist(
            @Parameter(description = "目标类型") @RequestParam Wishlist.TargetType targetType,
            @Parameter(description = "目标ID") @RequestParam Long targetId) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("移除收藏: userId={}, targetType={}, targetId={}", userId, targetType, targetId);
        
        wishlistService.removeFromWishlist(userId, targetType, targetId);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{wishlistId}")
    @Operation(summary = "根据ID移除收藏", description = "根据收藏ID移除收藏")
    public ResponseEntity<Void> removeFromWishlistById(@PathVariable Long wishlistId) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("根据ID移除收藏: userId={}, wishlistId={}", userId, wishlistId);
        
        wishlistService.removeFromWishlistById(wishlistId, userId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/check")
    @Operation(summary = "检查收藏状态", description = "检查用户是否已收藏指定目标")
    public ResponseEntity<Boolean> isInWishlist(
            @Parameter(description = "目标类型") @RequestParam Wishlist.TargetType targetType,
            @Parameter(description = "目标ID") @RequestParam Long targetId) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        boolean isInWishlist = wishlistService.isInWishlist(userId, targetType, targetId);
        return ResponseEntity.ok(isInWishlist);
    }
    
    @GetMapping("/list")
    @Operation(summary = "获取用户收藏列表", description = "分页获取用户的收藏列表")
    public ResponseEntity<Page<WishlistResponse>> getUserWishlists(
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Wishlist> wishlists = wishlistService.getUserWishlists(userId, pageable);
        Page<WishlistResponse> response = wishlists.map(WishlistResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/list/type")
    @Operation(summary = "根据类型获取收藏", description = "根据目标类型分页获取用户收藏")
    public ResponseEntity<Page<WishlistResponse>> getUserWishlistsByType(
            @Parameter(description = "目标类型") @RequestParam Wishlist.TargetType targetType,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Wishlist> wishlists = wishlistService.getUserWishlistsByType(userId, targetType, pageable);
        Page<WishlistResponse> response = wishlists.map(WishlistResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/products")
    @Operation(summary = "获取产品收藏", description = "获取用户的产品收藏列表")
    public ResponseEntity<Page<WishlistResponse>> getUserProductWishlists(
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Wishlist> wishlists = wishlistService.getUserProductWishlists(userId, pageable);
        Page<WishlistResponse> response = wishlists.map(WishlistResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/brands")
    @Operation(summary = "获取品牌收藏", description = "获取用户的品牌收藏列表")
    public ResponseEntity<Page<WishlistResponse>> getUserBrandWishlists(
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Wishlist> wishlists = wishlistService.getUserBrandWishlists(userId, pageable);
        Page<WishlistResponse> response = wishlists.map(WishlistResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/categories")
    @Operation(summary = "获取分类收藏", description = "获取用户的分类收藏列表")
    public ResponseEntity<Page<WishlistResponse>> getUserCategoryWishlists(
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Wishlist> wishlists = wishlistService.getUserCategoryWishlists(userId, pageable);
        Page<WishlistResponse> response = wishlists.map(WishlistResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/count")
    @Operation(summary = "统计收藏数量", description = "统计用户收藏总数")
    public ResponseEntity<Long> countUserWishlists() {
        Long userId = SecurityUtils.getCurrentUserId();
        
        long count = wishlistService.countUserWishlists(userId);
        return ResponseEntity.ok(count);
    }
    
    @GetMapping("/count/type")
    @Operation(summary = "按类型统计收藏", description = "统计用户指定类型的收藏数量")
    public ResponseEntity<Long> countUserWishlistsByType(
            @Parameter(description = "目标类型") @RequestParam Wishlist.TargetType targetType) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        long count = wishlistService.countUserWishlistsByType(userId, targetType);
        return ResponseEntity.ok(count);
    }
    
    @GetMapping("/search")
    @Operation(summary = "搜索收藏", description = "根据备注关键词搜索用户收藏")
    public ResponseEntity<Page<WishlistResponse>> searchUserWishlistsByNotes(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        
        Page<Wishlist> wishlists = wishlistService.searchUserWishlistsByNotes(userId, keyword, pageable);
        Page<WishlistResponse> response = wishlists.map(WishlistResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/batch/check")
    @Operation(summary = "批量检查收藏状态", description = "批量检查用户对多个目标的收藏状态")
    public ResponseEntity<Map<Long, Boolean>> batchCheckWishlistStatus(
            @Valid @RequestBody BatchCheckWishlistRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        Map<Long, Boolean> result = wishlistService.batchCheckWishlistStatus(
            userId, 
            request.getTargetType(), 
            request.getTargetIds()
        );
        
        return ResponseEntity.ok(result);
    }
    
    @PostMapping("/batch/add")
    @Operation(summary = "批量添加收藏", description = "批量将多个目标添加到收藏")
    public ResponseEntity<List<WishlistResponse>> batchAddToWishlist(
            @Valid @RequestBody BatchAddToWishlistRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("批量添加收藏: userId={}, request={}", userId, request);
        
        List<Wishlist> wishlists = wishlistService.batchAddToWishlist(
            userId, 
            request.getTargetType(), 
            request.getTargetIds()
        );
        
        List<WishlistResponse> response = wishlists.stream()
                .map(WishlistResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/batch/remove")
    @Operation(summary = "批量移除收藏", description = "批量移除多个收藏")
    public ResponseEntity<Void> batchRemoveFromWishlist(
            @Valid @RequestBody BatchRemoveFromWishlistRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("批量移除收藏: userId={}, wishlistIds={}", userId, request.getWishlistIds());
        
        wishlistService.batchRemoveFromWishlist(userId, request.getWishlistIds());
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/clear")
    @Operation(summary = "清空收藏", description = "清空用户所有收藏")
    public ResponseEntity<Void> clearUserWishlists() {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("清空用户收藏: userId={}", userId);
        
        wishlistService.clearUserWishlists(userId);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/clear/type")
    @Operation(summary = "按类型清空收藏", description = "清空用户指定类型的收藏")
    public ResponseEntity<Void> clearUserWishlistsByType(
            @Parameter(description = "目标类型") @RequestParam Wishlist.TargetType targetType) {
        Long userId = SecurityUtils.getCurrentUserId();
        log.info("清空用户指定类型收藏: userId={}, targetType={}", userId, targetType);
        
        wishlistService.clearUserWishlistsByType(userId, targetType);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/popular/products")
    @Operation(summary = "最受欢迎产品", description = "获取最受欢迎的产品（根据收藏数）")
    public ResponseEntity<List<Object[]>> getMostFavoriteProducts(
            @Parameter(description = "返回数量限制") @RequestParam(defaultValue = "10") int limit) {
        
        List<Object[]> result = wishlistService.getMostFavoriteProducts(limit);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/popular/brands")
    @Operation(summary = "最受欢迎品牌", description = "获取最受欢迎的品牌（根据收藏数）")
    public ResponseEntity<List<Object[]>> getMostFavoriteBrands(
            @Parameter(description = "返回数量限制") @RequestParam(defaultValue = "10") int limit) {
        
        List<Object[]> result = wishlistService.getMostFavoriteBrands(limit);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/popular/categories")
    @Operation(summary = "最受欢迎分类", description = "获取最受欢迎的分类（根据收藏数）")
    public ResponseEntity<List<Object[]>> getMostFavoriteCategories(
            @Parameter(description = "返回数量限制") @RequestParam(defaultValue = "10") int limit) {
        
        List<Object[]> result = wishlistService.getMostFavoriteCategories(limit);
        return ResponseEntity.ok(result);
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "收藏统计", description = "获取用户收藏统计信息")
    public ResponseEntity<WishlistStatisticsResponse> getWishlistStatistics() {
        Long userId = SecurityUtils.getCurrentUserId();
        
        Map<String, Object> statistics = wishlistService.getWishlistStatistics(userId);
        WishlistStatisticsResponse response = WishlistStatisticsResponse.fromMap(statistics);
        
        return ResponseEntity.ok(response);
    }
}