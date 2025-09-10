package com.globalfashion.entity;

import java.math.BigDecimal;
import com.globalfashion.entity.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 产品实体类
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_product_sku", columnList = "sku", unique = true),
    @Index(name = "idx_product_category", columnList = "category_id"),
    @Index(name = "idx_product_brand", columnList = "brand_id"),
    @Index(name = "idx_product_status", columnList = "is_active"),
    @Index(name = "idx_product_price", columnList = "price")
})
@Schema(description = "产品信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Product extends BaseEntity {
    
    @NotBlank(message = "产品名称不能为空")
    @Size(max = 200, message = "产品名称长度不能超过200个字符")
    @Column(name = "name", nullable = false, length = 200)
    @Schema(description = "产品名称", example = "时尚运动鞋")
    private String name;
    
    @Column(name = "description", columnDefinition = "TEXT")
    @Schema(description = "产品详细描述")
    private String description;
    
    @Size(max = 500, message = "产品简介长度不能超过500个字符")
    @Column(name = "short_description", length = 500)
    @Schema(description = "产品简介")
    private String shortDescription;
    
    @NotNull(message = "产品价格不能为空")
    @DecimalMin(value = "0.01", message = "产品价格必须大于0")
    @Digits(integer = 8, fraction = 2, message = "价格格式不正确")
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    @Schema(description = "产品价格", example = "199.99")
    private BigDecimal price;
    
    @DecimalMin(value = "0.01", message = "原价必须大于0")
    @Digits(integer = 8, fraction = 2, message = "原价格式不正确")
    @Column(name = "original_price", precision = 10, scale = 2)
    @Schema(description = "产品原价", example = "299.99")
    private BigDecimal originalPrice;
    
    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能为负数")
    @Column(name = "stock_quantity", nullable = false)
    @Schema(description = "库存数量", example = "100")
    private Integer stockQuantity = 0;
    
    @NotBlank(message = "产品SKU不能为空")
    @Size(max = 50, message = "SKU长度不能超过50个字符")
    @Column(name = "sku", unique = true, nullable = false, length = 50)
    @Schema(description = "产品SKU", example = "SHOE-001")
    private String sku;
    
    @Column(name = "category_id")
    @Schema(description = "分类ID", example = "1")
    private Long categoryId;
    
    @Column(name = "brand_id")
    @Schema(description = "品牌ID", example = "1")
    private Long brandId;
    
    @NotNull(message = "产品状态不能为空")
    @Column(name = "is_active", nullable = false)
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;
    
    @Size(max = 1000, message = "产品图片URL长度不能超过1000个字符")
    @Column(name = "main_image", length = 1000)
    @Schema(description = "主图片URL")
    private String mainImage;
    
    @Min(value = 0, message = "重量不能为负数")
    @Column(name = "weight", precision = 8, scale = 3)
    @Schema(description = "重量(kg)", example = "0.5")
    private BigDecimal weight;
    
    @Size(max = 100, message = "尺寸信息长度不能超过100个字符")
    @Column(name = "dimensions", length = 100)
    @Schema(description = "尺寸信息", example = "25x15x8cm")
    private String dimensions;
    
    @Min(value = 0, message = "销量不能为负数")
    @Column(name = "sales_count")
    @Schema(description = "销量", example = "50")
    private Integer salesCount = 0;
    
    @Min(value = 0, message = "浏览量不能为负数")
    @Column(name = "view_count")
    @Schema(description = "浏览量", example = "1000")
    private Integer viewCount = 0;
    
    @Min(value = 0, message = "评价数量不能为负数")
    @Column(name = "review_count")
    @Schema(description = "评价数量", example = "25")
    private Integer reviewCount = 0;
    
    @DecimalMin(value = "0.0", message = "平均评分不能为负数")
    @Digits(integer = 1, fraction = 1, message = "评分格式不正确")
    @Column(name = "average_rating", precision = 2, scale = 1)
    @Schema(description = "平均评分", example = "4.5")
    private BigDecimal averageRating = BigDecimal.ZERO;
    
    /**
     * 是否有库存
     */
    public boolean hasStock() {
        return stockQuantity != null && stockQuantity > 0;
    }
    
    /**
     * 是否库存不足
     */
    public boolean isLowStock(int threshold) {
        return stockQuantity != null && stockQuantity <= threshold;
    }
    
    /**
     * 是否有折扣
     */
    public boolean hasDiscount() {
        return originalPrice != null && price != null && 
               originalPrice.compareTo(price) > 0;
    }
    
    /**
     * 获取折扣率
     */
    public BigDecimal getDiscountRate() {
        if (!hasDiscount()) {
            return BigDecimal.ZERO;
        }
        BigDecimal discount = originalPrice.subtract(price);
        return discount.divide(originalPrice, 4, java.math.RoundingMode.HALF_UP)
                      .multiply(BigDecimal.valueOf(100));
    }
    
    /**
     * 增加销量
     */
    public void increaseSalesCount(int quantity) {
        if (quantity > 0) {
            this.salesCount = (this.salesCount == null ? 0 : this.salesCount) + quantity;
        }
    }
    
    /**
     * 增加浏览量
     */
    public void increaseViewCount() {
        this.viewCount = (this.viewCount == null ? 0 : this.viewCount) + 1;
    }
    
    /**
     * 增加评价数量
     */
    public void increaseReviewCount() {
        this.reviewCount = (this.reviewCount == null ? 0 : this.reviewCount) + 1;
    }
    
    /**
     * 更新平均评分
     */
    public void updateAverageRating(BigDecimal newRating) {
        if (newRating != null) {
            this.averageRating = newRating;
        }
    }
    

    
    /**
     * 减少库存
     */
    public void decreaseStock(int quantity) {
        if (quantity > 0 && stockQuantity != null && stockQuantity >= quantity) {
            this.stockQuantity -= quantity;
        }
    }
    
    /**
     * 增加库存
     */
    public void increaseStock(int quantity) {
        if (quantity > 0) {
            this.stockQuantity = (this.stockQuantity == null ? 0 : this.stockQuantity) + quantity;
        }
    }
    

}