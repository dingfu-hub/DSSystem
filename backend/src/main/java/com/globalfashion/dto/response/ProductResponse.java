package com.globalfashion.dto.response;

import java.math.BigDecimal;

import com.globalfashion.dto.base.BaseDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 产品响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "产品响应")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class ProductResponse extends BaseDTO {

    @Schema(description = "产品名称", example = "时尚运动鞋")
    private String name;

    @Schema(description = "产品详细描述")
    private String description;

    @Schema(description = "产品简介")
    private String shortDescription;

    @Schema(description = "产品价格", example = "199.99")
    private BigDecimal price;

    @Schema(description = "产品原价", example = "299.99")
    private BigDecimal originalPrice;

    @Schema(description = "库存数量", example = "100")
    private Integer stockQuantity;

    @Schema(description = "产品SKU", example = "SHOE-001")
    private String sku;

    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "品牌ID", example = "1")
    private Long brandId;

    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;

    @Schema(description = "主图片URL")
    private String mainImage;

    @Schema(description = "重量(kg)", example = "0.5")
    private BigDecimal weight;

    @Schema(description = "尺寸信息", example = "25x15x8cm")
    private String dimensions;

    @Schema(description = "销量", example = "50")
    private Integer salesCount;

    @Schema(description = "浏览量", example = "1000")
    private Integer viewCount;

    @Schema(description = "是否有库存", example = "true")
    private Boolean hasStock;

    @Schema(description = "是否有折扣", example = "true")
    private Boolean hasDiscount;

    @Schema(description = "折扣率", example = "33.33")
    private BigDecimal discountRate;


}