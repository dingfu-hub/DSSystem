package com.globalfashion.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量权限操作请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "批量权限操作请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchPermissionRequest {
    
    @NotEmpty(message = "权限ID列表不能为空")
    @Schema(description = "权限ID列表", example = "[1, 2, 3]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> permissionIds;
}