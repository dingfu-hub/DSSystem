package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.util.List;

import com.globalfashion.dto.base.BaseDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 购物车响应DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "购物车响应信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CartResponse extends BaseDTO {

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "购物车项列表")
    private List<CartItemResponse> cartItems;

    @Schema(description = "购物车总金额", example = "999.97")
    private BigDecimal totalAmount;

    @Schema(description = "购物车总商品数量", example = "5")
    private Integer totalQuantity;

    @Schema(description = "已选商品总金额", example = "599.98")
    private BigDecimal selectedAmount;

    @Schema(description = "已选商品总数量", example = "3")
    private Integer selectedQuantity;

    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;
}
