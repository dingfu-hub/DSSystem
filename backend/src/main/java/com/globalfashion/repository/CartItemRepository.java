package com.globalfashion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.CartItem;

/**
 * 购物车项数据访问层
 *
 * @author GlobalFashion
 */
@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    /**
     * 根据购物车ID查找所有购物车项
     */
    List<CartItem> findByCartIdAndIsActiveTrueOrderByCreatedAtDesc(Long cartId);

    /**
     * 根据购物车ID和商品ID查找购物车项
     */
    Optional<CartItem> findByCartIdAndProductIdAndIsActiveTrue(Long cartId, Long productId);

    /**
     * 根据购物车ID查找选中的购物车项
     */
    List<CartItem> findByCartIdAndIsActiveTrueAndIsSelectedTrueOrderByCreatedAtDesc(Long cartId);

    /**
     * 根据用户ID查找所有购物车项
     */
    @Query("SELECT ci FROM CartItem ci JOIN ci.cart c "
            + "WHERE c.userId = :userId AND c.isActive = true AND ci.isActive = true "
            + "ORDER BY ci.createdAt DESC")
    List<CartItem> findByUserIdAndIsActiveTrue(@Param("userId") Long userId);

    /**
     * 根据商品ID查找所有相关购物车项
     */
    List<CartItem> findByProductIdAndIsActiveTrue(Long productId);

    /**
     * 软删除购物车的所有商品
     */
    @Modifying
    @Query("UPDATE CartItem ci SET ci.isActive = false WHERE ci.cartId = :cartId")
    void softDeleteByCartId(@Param("cartId") Long cartId);

    /**
     * 软删除指定购物车项
     */
    @Modifying
    @Query("UPDATE CartItem ci SET ci.isActive = false WHERE ci.cartId = :cartId AND ci.productId = :productId")
    void softDeleteByCartIdAndProductId(@Param("cartId") Long cartId, @Param("productId") Long productId);

    /**
     * 更新购物车项选择状态
     */
    @Modifying
    @Query("UPDATE CartItem ci SET ci.isSelected = :selected "
            + "WHERE ci.cartId = :cartId AND ci.productId IN :productIds AND ci.isActive = true")
    void updateSelectedStatus(@Param("cartId") Long cartId,
            @Param("productIds") List<Long> productIds,
            @Param("selected") Boolean selected);

    /**
     * 统计购物车商品总数
     */
    @Query("SELECT COUNT(ci) FROM CartItem ci WHERE ci.cartId = :cartId AND ci.isActive = true")
    Integer countByCartIdAndIsActiveTrue(@Param("cartId") Long cartId);

    /**
     * 统计购物车商品总数量
     */
    @Query("SELECT SUM(ci.quantity) FROM CartItem ci "
            + "WHERE ci.cartId = :cartId AND ci.isActive = true")
    Integer sumQuantityByCartIdAndIsActiveTrue(@Param("cartId") Long cartId);

    /**
     * 检查商品是否在购物车中
     */
    boolean existsByCartIdAndProductIdAndIsActiveTrue(Long cartId, Long productId);
}
