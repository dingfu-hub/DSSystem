package com.globalfashion.entity;

import java.math.BigDecimal;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 购物车项实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "cart_items")
@Schema(description = "购物车项信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CartItem extends BaseEntity {

    @NotNull(message = "购物车ID不能为空")
    @Column(name = "cart_id", nullable = false)
    @Schema(description = "购物车ID", example = "1")
    private Long cartId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cart_id", insertable = false, updatable = false)
    @Schema(description = "购物车信息")
    private Cart cart;

    @NotNull(message = "商品ID不能为空")
    @Column(name = "product_id", nullable = false)
    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    @Schema(description = "商品信息")
    private Product product;

    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量必须大于0")
    @Column(name = "quantity", nullable = false)
    @Schema(description = "商品数量", example = "2")
    private Integer quantity;

    @NotNull(message = "商品单价不能为空")
    @DecimalMin(value = "0.01", message = "商品单价必须大于0")
    @Digits(integer = 10, fraction = 2, message = "商品单价格式不正确")
    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    @Schema(description = "商品单价", example = "199.99")
    private BigDecimal unitPrice;

    @DecimalMin(value = "0.00", message = "商品小计不能为负数")
    @Digits(integer = 10, fraction = 2, message = "商品小计格式不正确")
    @Column(name = "subtotal", precision = 12, scale = 2)
    @Schema(description = "商品小计", example = "399.98")
    private BigDecimal subtotal;

    @Column(name = "specifications", length = 500)
    @Schema(description = "商品规格", example = "颜色:红色,尺寸:L")
    private String specifications;

    @Column(name = "product_snapshot", length = 2000)
    @Schema(description = "商品快照信息")
    private String productSnapshot;

    @Column(name = "is_active")
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;

    @Column(name = "is_selected")
    @Schema(description = "是否选中", example = "true")
    private Boolean isSelected = true;

    /**
     * 更新小计金额
     */
    public void updateSubtotal() {
        if (unitPrice != null && quantity != null) {
            this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        }
    }

    /**
     * 增加数量
     */
    public void increaseQuantity(Integer amount) {
        if (amount > 0) {
            this.quantity += amount;
            updateSubtotal();
        }
    }

    /**
     * 减少数量
     */
    public void decreaseQuantity(Integer amount) {
        if (amount > 0 && this.quantity > amount) {
            this.quantity -= amount;
            updateSubtotal();
        }
    }

    /**
     * 是否有效（激活且选中）
     */
    public boolean isValid() {
        return Boolean.TRUE.equals(isActive) && Boolean.TRUE.equals(isSelected);
    }
}
