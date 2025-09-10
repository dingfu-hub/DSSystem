package com.globalfashion.entity;

import java.math.BigDecimal;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 订单项实体类
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "order_items", indexes = {
    @Index(name = "idx_order_item_order", columnList = "order_id"),
    @Index(name = "idx_order_item_product", columnList = "product_id")
})
@Schema(description = "订单项信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class OrderItem extends BaseEntity {
    
    @NotNull(message = "订单ID不能为空")
    @Column(name = "order_id", nullable = false)
    @Schema(description = "订单ID", example = "1")
    private Long orderId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @Schema(description = "订单信息")
    private Order order;
    
    @NotNull(message = "产品ID不能为空")
    @Column(name = "product_id", nullable = false)
    @Schema(description = "产品ID", example = "1")
    private Long productId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    @Schema(description = "产品信息")
    private Product product;
    
    @Size(max = 200, message = "产品名称长度不能超过200个字符")
    @Column(name = "product_name", length = 200)
    @Schema(description = "产品名称快照", example = "时尚运动鞋")
    private String productName;
    
    @Size(max = 50, message = "产品SKU长度不能超过50个字符")
    @Column(name = "product_sku", length = 50)
    @Schema(description = "产品SKU快照", example = "SHOE-001")
    private String productSku;
    
    @Size(max = 1000, message = "产品图片URL长度不能超过1000个字符")
    @Column(name = "product_image", length = 1000)
    @Schema(description = "产品图片快照")
    private String productImage;
    
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.01", message = "单价必须大于0")
    @Digits(integer = 8, fraction = 2, message = "单价格式不正确")
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    @Schema(description = "购买时单价", example = "199.99")
    private BigDecimal unitPrice;
    
    @NotNull(message = "购买数量不能为空")
    @Min(value = 1, message = "购买数量必须大于0")
    @Column(name = "quantity", nullable = false)
    @Schema(description = "购买数量", example = "2")
    private Integer quantity;
    
    @NotNull(message = "小计金额不能为空")
    @DecimalMin(value = "0.01", message = "小计金额必须大于0")
    @Digits(integer = 10, fraction = 2, message = "小计金额格式不正确")
    @Column(name = "subtotal", nullable = false, precision = 12, scale = 2)
    @Schema(description = "小计金额", example = "399.98")
    private BigDecimal subtotal;
    
    @DecimalMin(value = "0.00", message = "折扣金额不能为负数")
    @Digits(integer = 8, fraction = 2, message = "折扣金额格式不正确")
    @Column(name = "discount_amount", precision = 10, scale = 2)
    @Schema(description = "该项折扣金额", example = "19.99")
    private BigDecimal discountAmount = BigDecimal.ZERO;
    
    @Size(max = 100, message = "规格信息长度不能超过100个字符")
    @Column(name = "specifications", length = 100)
    @Schema(description = "商品规格", example = "颜色:黑色,尺码:42")
    private String specifications;
    
    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Column(name = "notes", length = 500)
    @Schema(description = "订单项备注")
    private String notes;
    
    /**
     * 计算小计金额
     */
    public void calculateSubtotal() {
        if (unitPrice != null && quantity != null) {
            this.subtotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
            if (discountAmount != null) {
                this.subtotal = this.subtotal.subtract(discountAmount);
            }
        }
    }
    
    /**
     * 获取实际支付金额（扣除折扣后）
     */
    public BigDecimal getActualAmount() {
        if (subtotal != null) {
            BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
            return subtotal.subtract(discount);
        }
        return BigDecimal.ZERO;
    }
    
    /**
     * 检查库存是否足够
     */
    public boolean hasEnoughStock() {
        return product != null && product.getStockQuantity() != null && 
               product.getStockQuantity() >= quantity;
    }
}