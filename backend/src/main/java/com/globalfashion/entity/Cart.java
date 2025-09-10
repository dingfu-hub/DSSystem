package com.globalfashion.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 购物车实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "carts")
@Schema(description = "购物车信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Cart extends BaseEntity {

    @NotNull(message = "用户ID不能为空")
    @Column(name = "user_id", nullable = false)
    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    @Schema(description = "用户信息")
    private User user;

    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Schema(description = "购物车项列表")
    private List<CartItem> cartItems = new ArrayList<>();

    @Column(name = "is_active")
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;

    /**
     * 计算购物车总金额
     */
    @Transient
    public BigDecimal getTotalAmount() {
        return cartItems.stream()
                .filter(item -> item.getIsActive())
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 计算购物车总商品数量
     */
    @Transient
    public Integer getTotalQuantity() {
        return cartItems.stream()
                .filter(item -> item.getIsActive())
                .mapToInt(CartItem::getQuantity)
                .sum();
    }

    /**
     * 添加商品到购物车
     */
    public void addItem(CartItem item) {
        if (cartItems == null) {
            cartItems = new ArrayList<>();
        }

        // 检查是否已存在相同商品
        CartItem existingItem = cartItems.stream()
                .filter(cartItem -> cartItem.getProductId().equals(item.getProductId())
                && cartItem.getIsActive())
                .findFirst()
                .orElse(null);

        if (existingItem != null) {
            // 如果已存在，更新数量
            existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
            existingItem.updateSubtotal();
        } else {
            // 如果不存在，添加新项
            item.setCart(this);
            cartItems.add(item);
        }
    }

    /**
     * 从购物车移除商品
     */
    public void removeItem(Long productId) {
        cartItems.removeIf(item -> item.getProductId().equals(productId));
    }

    /**
     * 清空购物车
     */
    public void clearCart() {
        cartItems.clear();
    }

    /**
     * 更新商品数量
     */
    public void updateItemQuantity(Long productId, Integer quantity) {
        CartItem item = cartItems.stream()
                .filter(cartItem -> cartItem.getProductId().equals(productId)
                && cartItem.getIsActive())
                .findFirst()
                .orElse(null);

        if (item != null) {
            if (quantity <= 0) {
                removeItem(productId);
            } else {
                item.setQuantity(quantity);
                item.updateSubtotal();
            }
        }
    }

    /**
     * 获取激活的购物车项
     */
    @Transient
    public List<CartItem> getActiveItems() {
        return cartItems.stream()
                .filter(CartItem::getIsActive)
                .toList();
    }
}
