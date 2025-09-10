package com.globalfashion.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量角色操作请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "批量角色操作请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchRoleRequest {
    
    @NotEmpty(message = "角色ID列表不能为空")
    @Schema(description = "角色ID列表", example = "[1, 2, 3]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> roleIds;
}