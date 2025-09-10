package com.globalfashion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Cart;

/**
 * 购物车数据访问层
 *
 * @author GlobalFashion
 */
@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {

    /**
     * 根据用户ID查找购物车
     */
    Optional<Cart> findByUserIdAndIsActiveTrue(Long userId);

    /**
     * 根据用户ID查找所有购物车（包括未激活的）
     */
    List<Cart> findByUserId(Long userId);

    /**
     * 检查用户是否有激活的购物车
     */
    boolean existsByUserIdAndIsActiveTrue(Long userId);

    /**
     * 软删除用户购物车
     */
    @Modifying
    @Query("UPDATE Cart c SET c.isActive = false WHERE c.userId = :userId")
    void softDeleteByUserId(@Param("userId") Long userId);

    /**
     * 激活用户购物车
     */
    @Modifying
    @Query("UPDATE Cart c SET c.isActive = true WHERE c.userId = :userId")
    void activateByUserId(@Param("userId") Long userId);

    /**
     * 清理过期购物车（超过30天未更新）
     */
    @Modifying
    @Query("DELETE FROM Cart c WHERE c.updatedAt < :expiryDate")
    void deleteExpiredCarts(@Param("expiryDate") java.time.LocalDateTime expiryDate);

    /**
     * 统计用户购物车商品总数
     */
    @Query("SELECT SUM(ci.quantity) FROM Cart c JOIN c.cartItems ci "
            + "WHERE c.userId = :userId AND c.isActive = true AND ci.isActive = true")
    Integer countTotalItemsByUserId(@Param("userId") Long userId);
}
