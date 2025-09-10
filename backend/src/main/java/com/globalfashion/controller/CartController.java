package com.globalfashion.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.AddToCartRequest;
import com.globalfashion.dto.request.SelectCartItemsRequest;
import com.globalfashion.dto.request.UpdateCartItemRequest;
import com.globalfashion.dto.response.CartResponse;
import com.globalfashion.service.CartService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * 购物车控制器
 *
 * @author GlobalFashion
 */
@RestController
@RequestMapping("/api/cart")
@Tag(name = "购物车管理", description = "购物车相关功能")
public class CartController {

    @Autowired
    private CartService cartService;

    @Operation(summary = "获取购物车", description = "获取当前用户的购物车信息")
    @GetMapping
    public ResponseEntity<ApiResult<CartResponse>> getCart(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId) {
        CartResponse cart = cartService.getUserCart(userId);
        return ResponseEntity.ok(ApiResult.success(cart));
    }

    @Operation(summary = "添加商品到购物车", description = "将指定商品添加到购物车")
    @PostMapping("/items")
    public ResponseEntity<ApiResult<CartResponse>> addToCart(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody AddToCartRequest request) {
        CartResponse cart = cartService.addToCart(userId, request);
        return ResponseEntity.ok(ApiResult.success("商品已添加到购物车", cart));
    }

    @Operation(summary = "更新购物车商品数量", description = "更新购物车中指定商品的数量")
    @PutMapping("/items/{productId}")
    public ResponseEntity<ApiResult<CartResponse>> updateCartItem(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long productId,
            @Valid @RequestBody UpdateCartItemRequest request) {
        CartResponse cart = cartService.updateCartItem(userId, productId, request);
        return ResponseEntity.ok(ApiResult.success("购物车商品数量已更新", cart));
    }

    @Operation(summary = "从购物车移除商品", description = "从购物车中移除指定商品")
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<ApiResult<CartResponse>> removeFromCart(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "商品ID", required = true)
            @PathVariable Long productId) {
        CartResponse cart = cartService.removeFromCart(userId, productId);
        return ResponseEntity.ok(ApiResult.success("商品已从购物车移除", cart));
    }

    @Operation(summary = "批量移除购物车商品", description = "从购物车中批量移除多个商品")
    @DeleteMapping("/items/batch")
    public ResponseEntity<ApiResult<CartResponse>> removeMultipleFromCart(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "商品ID列表", required = true)
            @RequestParam List<Long> productIds) {
        CartResponse cart = cartService.removeMultipleFromCart(userId, productIds);
        return ResponseEntity.ok(ApiResult.success("已批量移除选中商品", cart));
    }

    @Operation(summary = "清空购物车", description = "清空当前用户的购物车")
    @DeleteMapping("/clear")
    public ResponseEntity<ApiResult<Void>> clearCart(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok(ApiResult.success("购物车已清空", (Void) null));
    }

    @Operation(summary = "选择购物车商品", description = "批量选择或取消选择购物车商品")
    @PutMapping("/items/select")
    public ResponseEntity<ApiResult<CartResponse>> selectCartItems(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody SelectCartItemsRequest request) {
        CartResponse cart = cartService.selectCartItems(userId, request);
        return ResponseEntity.ok(ApiResult.success("商品选择状态已更新", cart));
    }

    @Operation(summary = "全选购物车商品", description = "选择购物车中的所有商品")
    @PutMapping("/items/select-all")
    public ResponseEntity<ApiResult<CartResponse>> selectAllCartItems(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId) {
        CartResponse cart = cartService.selectAllCartItems(userId);
        return ResponseEntity.ok(ApiResult.success("已全选购物车商品", cart));
    }

    @Operation(summary = "取消全选购物车商品", description = "取消选择购物车中的所有商品")
    @PutMapping("/items/unselect-all")
    public ResponseEntity<ApiResult<CartResponse>> unselectAllCartItems(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId) {
        CartResponse cart = cartService.unselectAllCartItems(userId);
        return ResponseEntity.ok(ApiResult.success("已取消全选购物车商品", cart));
    }

    @Operation(summary = "获取购物车商品数量", description = "获取购物车中商品的总数量（用于徽章显示）")
    @GetMapping("/count")
    public ResponseEntity<ApiResult<Integer>> getCartItemCount(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId) {
        Integer count = cartService.getCartItemCount(userId);
        return ResponseEntity.ok(ApiResult.success(count));
    }

    @Operation(summary = "检查购物车商品库存", description = "检查购物车中所有商品的库存状态")
    @GetMapping("/stock-check")
    public ResponseEntity<ApiResult<CartResponse>> checkCartStock(
            @Parameter(description = "用户ID", required = true)
            @AuthenticationPrincipal Long userId) {
        CartResponse cart = cartService.checkCartStock(userId);
        return ResponseEntity.ok(ApiResult.success(cart));
    }
}
