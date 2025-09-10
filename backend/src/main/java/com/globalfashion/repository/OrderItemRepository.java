package com.globalfashion.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.OrderItem;

/**
 * 订单项Repository接口
 * 
 * @author GlobalFashion
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * 根据订单ID查找订单项列表
     */
    List<OrderItem> findByOrderIdOrderByCreatedAt(Long orderId);

    /**
     * 根据产品ID查找订单项列表
     */
    List<OrderItem> findByProductIdOrderByCreatedAtDesc(Long productId);

    /**
     * 根据订单ID删除订单项
     */
    void deleteByOrderId(Long orderId);

    /**
     * 检查订单中是否包含指定产品
     */
    boolean existsByOrderIdAndProductId(Long orderId, Long productId);

    /**
     * 统计产品的销售数量
     */
    @Query("SELECT COALESCE(SUM(oi.quantity), 0) FROM OrderItem oi JOIN Order o ON oi.orderId = o.id WHERE oi.productId = :productId AND o.orderStatus = 'DELIVERED'")
    Long getTotalSoldQuantityByProductId(@Param("productId") Long productId);

    /**
     * 统计产品的销售金额
     */
    @Query("SELECT COALESCE(SUM(oi.subtotal), 0) FROM OrderItem oi JOIN Order o ON oi.orderId = o.id WHERE oi.productId = :productId AND o.orderStatus = 'DELIVERED'")
    java.math.BigDecimal getTotalSalesAmountByProductId(@Param("productId") Long productId);

    /**
     * 查找热销产品
     */
    @Query("SELECT oi.productId, SUM(oi.quantity) as totalQuantity FROM OrderItem oi " +
           "JOIN Order o ON oi.orderId = o.id " +
           "WHERE o.orderStatus = 'DELIVERED' " +
           "GROUP BY oi.productId " +
           "ORDER BY totalQuantity DESC")
    List<Object[]> findBestSellingProducts(@Param("limit") int limit);

    /**
     * 查找用户购买过的产品
     */
    @Query("SELECT DISTINCT oi.productId FROM OrderItem oi JOIN Order o ON oi.orderId = o.id WHERE o.userId = :userId AND o.orderStatus = 'DELIVERED'")
    List<Long> findPurchasedProductIdsByUserId(@Param("userId") Long userId);
}