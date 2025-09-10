package com.globalfashion.service;

import java.util.List;

import com.globalfashion.dto.request.AddToCartRequest;
import com.globalfashion.dto.request.SelectCartItemsRequest;
import com.globalfashion.dto.request.UpdateCartItemRequest;
import com.globalfashion.dto.response.CartResponse;
import com.globalfashion.entity.Cart;

/**
 * 购物车服务接口
 *
 * @author GlobalFashion
 */
public interface CartService {

    /**
     * 获取用户购物车
     */
    CartResponse getUserCart(Long userId);

    /**
     * 添加商品到购物车
     */
    CartResponse addToCart(Long userId, AddToCartRequest request);

    /**
     * 更新购物车商品数量
     */
    CartResponse updateCartItem(Long userId, Long productId, UpdateCartItemRequest request);

    /**
     * 从购物车移除商品
     */
    CartResponse removeFromCart(Long userId, Long productId);

    /**
     * 批量移除购物车商品
     */
    CartResponse removeMultipleFromCart(Long userId, List<Long> productIds);

    /**
     * 清空购物车
     */
    void clearCart(Long userId);

    /**
     * 选择/取消选择购物车商品
     */
    CartResponse selectCartItems(Long userId, SelectCartItemsRequest request);

    /**
     * 全选购物车商品
     */
    CartResponse selectAllCartItems(Long userId);

    /**
     * 取消全选购物车商品
     */
    CartResponse unselectAllCartItems(Long userId);

    /**
     * 获取购物车商品总数量（用于显示徽章）
     */
    Integer getCartItemCount(Long userId);

    /**
     * 合并购物车（用户登录时合并游客购物车）
     */
    CartResponse mergeCart(Long userId, Cart guestCart);

    /**
     * 检查购物车商品库存
     */
    CartResponse checkCartStock(Long userId);

    /**
     * 获取购物车实体（内部使用）
     */
    Cart getCartEntity(Long userId);

    /**
     * 创建或获取用户购物车
     */
    Cart getOrCreateCart(Long userId);
}
