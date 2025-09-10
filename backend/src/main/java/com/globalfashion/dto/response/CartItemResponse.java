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
 * 购物车项响应DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "购物车项响应信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CartItemResponse extends BaseDTO {

    @Schema(description = "购物车ID", example = "1")
    private Long cartId;

    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @Schema(description = "商品信息")
    private ProductResponse product;

    @Schema(description = "商品数量", example = "2")
    private Integer quantity;

    @Schema(description = "商品单价", example = "199.99")
    private BigDecimal unitPrice;

    @Schema(description = "商品小计", example = "399.98")
    private BigDecimal subtotal;

    @Schema(description = "商品规格", example = "颜色:红色,尺寸:L")
    private String specifications;

    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;

    @Schema(description = "是否选中", example = "true")
    private Boolean isSelected;

    @Schema(description = "商品库存", example = "100")
    private Integer stockQuantity;

    @Schema(description = "商品是否可用", example = "true")
    private Boolean isAvailable;
}
