package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.common.exception.DataNotFoundException;
import com.globalfashion.dto.request.AddToCartRequest;
import com.globalfashion.dto.request.SelectCartItemsRequest;
import com.globalfashion.dto.request.UpdateCartItemRequest;
import com.globalfashion.dto.response.CartItemResponse;
import com.globalfashion.dto.response.CartResponse;
import com.globalfashion.dto.response.ProductResponse;
import com.globalfashion.entity.Cart;
import com.globalfashion.entity.CartItem;
import com.globalfashion.entity.Product;
import com.globalfashion.repository.CartItemRepository;
import com.globalfashion.repository.CartRepository;
import com.globalfashion.service.CartService;
import com.globalfashion.service.ProductService;

/**
 * 购物车服务实现类
 *
 * @author GlobalFashion
 */
@Service
@Transactional
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductService productService;

    @Override
    @Transactional(readOnly = true)
    public CartResponse getUserCart(Long userId) {
        Cart cart = cartRepository.findByUserIdAndIsActiveTrue(userId)
                .orElse(null);

        if (cart == null) {
            // 返回空购物车
            return new CartResponse()
                    .setUserId(userId)
                    .setCartItems(new ArrayList<>())
                    .setTotalAmount(BigDecimal.ZERO)
                    .setTotalQuantity(0)
                    .setSelectedAmount(BigDecimal.ZERO)
                    .setSelectedQuantity(0)
                    .setIsActive(true);
        }

        return convertToCartResponse(cart);
    }

    @Override
    public CartResponse addToCart(Long userId, AddToCartRequest request) {
        // 验证商品是否存在且可售
        Product product = productService.getProductEntityById(request.getProductId());
        if (!product.getIsActive()) {
            throw new BusinessException("商品已下架，无法添加到购物车");
        }

        // 检查库存
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new BusinessException("商品库存不足，当前库存：" + product.getStockQuantity());
        }

        // 获取或创建购物车
        Cart cart = getOrCreateCart(userId);

        // 检查是否已存在相同商品
        CartItem existingItem = cartItemRepository.findByCartIdAndProductIdAndIsActiveTrue(
                cart.getId(), request.getProductId()).orElse(null);

        if (existingItem != null) {
            // 更新数量
            int newQuantity = existingItem.getQuantity() + request.getQuantity();
            if (product.getStockQuantity() < newQuantity) {
                throw new BusinessException("商品库存不足，当前库存：" + product.getStockQuantity());
            }

            existingItem.setQuantity(newQuantity);
            existingItem.updateSubtotal();
            cartItemRepository.save(existingItem);
        } else {
            // 创建新的购物车项
            CartItem cartItem = new CartItem()
                    .setCartId(cart.getId())
                    .setProductId(request.getProductId())
                    .setQuantity(request.getQuantity())
                    .setUnitPrice(request.getUnitPrice())
                    .setSpecifications(request.getSpecifications())
                    .setIsActive(true)
                    .setIsSelected(true);

            cartItem.updateSubtotal();
            cartItemRepository.save(cartItem);
        }

        // 更新购物车更新时间
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        return getUserCart(userId);
    }

    @Override
    public CartResponse updateCartItem(Long userId, Long productId, UpdateCartItemRequest request) {
        Cart cart = getCartEntity(userId);

        CartItem cartItem = cartItemRepository.findByCartIdAndProductIdAndIsActiveTrue(
                cart.getId(), productId)
                .orElseThrow(() -> new DataNotFoundException("购物车中未找到该商品"));

        // 验证库存
        Product product = productService.getProductEntityById(productId);
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new BusinessException("商品库存不足，当前库存：" + product.getStockQuantity());
        }

        // 更新数量
        cartItem.setQuantity(request.getQuantity());
        cartItem.updateSubtotal();
        cartItemRepository.save(cartItem);

        // 更新购物车更新时间
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        return getUserCart(userId);
    }

    @Override
    public CartResponse removeFromCart(Long userId, Long productId) {
        Cart cart = getCartEntity(userId);

        cartItemRepository.softDeleteByCartIdAndProductId(cart.getId(), productId);

        // 更新购物车更新时间
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        return getUserCart(userId);
    }

    @Override
    public CartResponse removeMultipleFromCart(Long userId, List<Long> productIds) {
        Cart cart = getCartEntity(userId);

        for (Long productId : productIds) {
            cartItemRepository.softDeleteByCartIdAndProductId(cart.getId(), productId);
        }

        // 更新购物车更新时间
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        return getUserCart(userId);
    }

    @Override
    public void clearCart(Long userId) {
        Cart cart = getCartEntity(userId);
        cartItemRepository.softDeleteByCartId(cart.getId());

        // 更新购物车更新时间
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    @Override
    public CartResponse selectCartItems(Long userId, SelectCartItemsRequest request) {
        Cart cart = getCartEntity(userId);

        cartItemRepository.updateSelectedStatus(
                cart.getId(), request.getProductIds(), request.getSelected());

        // 更新购物车更新时间
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);

        return getUserCart(userId);
    }

    @Override
    public CartResponse selectAllCartItems(Long userId) {
        Cart cart = getCartEntity(userId);

        List<CartItem> cartItems = cartItemRepository.findByCartIdAndIsActiveTrueOrderByCreatedAtDesc(cart.getId());
        List<Long> productIds = cartItems.stream()
                .map(CartItem::getProductId)
                .toList();

        if (!productIds.isEmpty()) {
            cartItemRepository.updateSelectedStatus(cart.getId(), productIds, true);
        }

        return getUserCart(userId);
    }

    @Override
    public CartResponse unselectAllCartItems(Long userId) {
        Cart cart = getCartEntity(userId);

        List<CartItem> cartItems = cartItemRepository.findByCartIdAndIsActiveTrueOrderByCreatedAtDesc(cart.getId());
        List<Long> productIds = cartItems.stream()
                .map(CartItem::getProductId)
                .toList();

        if (!productIds.isEmpty()) {
            cartItemRepository.updateSelectedStatus(cart.getId(), productIds, false);
        }

        return getUserCart(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getCartItemCount(Long userId) {
        return cartRepository.countTotalItemsByUserId(userId);
    }

    @Override
    public CartResponse mergeCart(Long userId, Cart guestCart) {
        if (guestCart == null || guestCart.getCartItems().isEmpty()) {
            return getUserCart(userId);
        }

        Cart userCart = getOrCreateCart(userId);

        // 合并购物车项
        for (CartItem guestItem : guestCart.getCartItems()) {
            if (!guestItem.getIsActive()) {
                continue;
            }

            CartItem existingItem = cartItemRepository.findByCartIdAndProductIdAndIsActiveTrue(
                    userCart.getId(), guestItem.getProductId()).orElse(null);

            if (existingItem != null) {
                // 合并数量
                existingItem.setQuantity(existingItem.getQuantity() + guestItem.getQuantity());
                existingItem.updateSubtotal();
                cartItemRepository.save(existingItem);
            } else {
                // 创建新的购物车项
                CartItem newItem = new CartItem()
                        .setCartId(userCart.getId())
                        .setProductId(guestItem.getProductId())
                        .setQuantity(guestItem.getQuantity())
                        .setUnitPrice(guestItem.getUnitPrice())
                        .setSpecifications(guestItem.getSpecifications())
                        .setIsActive(true)
                        .setIsSelected(true);

                newItem.updateSubtotal();
                cartItemRepository.save(newItem);
            }
        }

        return getUserCart(userId);
    }

    @Override
    public CartResponse checkCartStock(Long userId) {
        CartResponse cartResponse = getUserCart(userId);

        // 检查每个商品的库存状态
        for (CartItemResponse item : cartResponse.getCartItems()) {
            Product product = productService.getProductEntityById(item.getProductId());

            item.setStockQuantity(product.getStockQuantity());
            item.setIsAvailable(product.getIsActive() && product.getStockQuantity() >= item.getQuantity());
        }

        return cartResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public Cart getCartEntity(Long userId) {
        return cartRepository.findByUserIdAndIsActiveTrue(userId)
                .orElseThrow(() -> new DataNotFoundException("购物车不存在"));
    }

    @Override
    public Cart getOrCreateCart(Long userId) {
        return cartRepository.findByUserIdAndIsActiveTrue(userId)
                .orElseGet(() -> {
                    Cart newCart = new Cart()
                            .setUserId(userId)
                            .setIsActive(true);
                    return cartRepository.save(newCart);
                });
    }

    /**
     * 转换为购物车响应DTO
     */
    private CartResponse convertToCartResponse(Cart cart) {
        List<CartItem> cartItems = cartItemRepository.findByCartIdAndIsActiveTrueOrderByCreatedAtDesc(cart.getId());

        List<CartItemResponse> itemResponses = cartItems.stream()
                .map(this::convertToCartItemResponse)
                .toList();

        // 计算总金额和总数量
        BigDecimal totalAmount = cartItems.stream()
                .map(CartItem::getSubtotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Integer totalQuantity = cartItems.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        // 计算已选商品金额和数量
        BigDecimal selectedAmount = cartItems.stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsSelected()))
                .map(CartItem::getSubtotal)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Integer selectedQuantity = cartItems.stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsSelected()))
                .mapToInt(CartItem::getQuantity)
                .sum();

        CartResponse response = new CartResponse();
        response.setId(cart.getId());
        response.setUserId(cart.getUserId());
        response.setCartItems(itemResponses);
        response.setTotalAmount(totalAmount);
        response.setTotalQuantity(totalQuantity);
        response.setSelectedAmount(selectedAmount);
        response.setSelectedQuantity(selectedQuantity);
        response.setIsActive(cart.getIsActive());
        response.setCreatedAt(cart.getCreatedAt());
        response.setUpdatedAt(cart.getUpdatedAt());
        return response;
    }

    /**
     * 转换为购物车项响应DTO
     */
    private CartItemResponse convertToCartItemResponse(CartItem cartItem) {
        ProductResponse product = productService.getProductResponseById(cartItem.getProductId());

        CartItemResponse response = new CartItemResponse();
        response.setId(cartItem.getId());
        response.setCartId(cartItem.getCartId());
        response.setProductId(cartItem.getProductId());
        response.setProduct(product);
        response.setQuantity(cartItem.getQuantity());
        response.setUnitPrice(cartItem.getUnitPrice());
        response.setSubtotal(cartItem.getSubtotal());
        response.setSpecifications(cartItem.getSpecifications());
        response.setIsActive(cartItem.getIsActive());
        response.setIsSelected(cartItem.getIsSelected());
        response.setStockQuantity(product.getStockQuantity());
        response.setIsAvailable(product.getIsActive() && product.getStockQuantity() >= cartItem.getQuantity());
        response.setCreatedAt(cartItem.getCreatedAt());
        response.setUpdatedAt(cartItem.getUpdatedAt());
        return response;
    }
}
