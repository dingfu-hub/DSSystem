package com.globalfashion.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 批量选择购物车商品请求DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "批量选择购物车商品请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class SelectCartItemsRequest {

    @NotEmpty(message = "商品ID列表不能为空")
    @Schema(description = "商品ID列表", required = true)
    private List<Long> productIds;

    @NotNull(message = "选择状态不能为空")
    @Schema(description = "是否选中", example = "true", required = true)
    private Boolean selected;
}
