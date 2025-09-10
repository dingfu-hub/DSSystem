package com.globalfashion.dto.request;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 添加商品到购物车请求DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "添加商品到购物车请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class AddToCartRequest {

    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", example = "1", required = true)
    private Long productId;

    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量必须大于0")
    @Schema(description = "商品数量", example = "2", required = true)
    private Integer quantity;

    @NotNull(message = "商品单价不能为空")
    @DecimalMin(value = "0.01", message = "商品单价必须大于0")
    @Digits(integer = 10, fraction = 2, message = "商品单价格式不正确")
    @Schema(description = "商品单价", example = "199.99", required = true)
    private BigDecimal unitPrice;

    @Size(max = 500, message = "商品规格长度不能超过500个字符")
    @Schema(description = "商品规格", example = "颜色:红色,尺寸:L")
    private String specifications;
}
