package com.globalfashion.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 批量库存操作请求DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "批量库存操作请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class BatchInventoryOperationRequest {

    @NotEmpty(message = "操作列表不能为空")
    @Size(max = 100, message = "单次批量操作最多支持100个商品")
    @Valid
    @Schema(description = "库存操作列表")
    private List<InventoryOperationRequest> operations;

    @Size(max = 500, message = "批量操作备注长度不能超过500个字符")
    @Schema(description = "批量操作备注")
    private String batchRemark;
}
