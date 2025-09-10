package com.globalfashion.dto.request;

import com.globalfashion.entity.Role;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建角色请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "创建角色请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateRoleRequest {
    
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 100, message = "角色名称长度不能超过100个字符")
    @Schema(description = "角色名称", example = "系统管理员", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @NotBlank(message = "角色代码不能为空")
    @Size(max = 100, message = "角色代码长度不能超过100个字符")
    @Schema(description = "角色代码", example = "admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @Size(max = 500, message = "角色描述长度不能超过500个字符")
    @Schema(description = "角色描述", example = "系统管理员角色，拥有所有权限")
    private String description;
    
    @NotNull(message = "角色类型不能为空")
    @Schema(description = "角色类型", example = "SYSTEM", requiredMode = Schema.RequiredMode.REQUIRED)
    private Role.RoleType roleType;
    
    @Builder.Default
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;
    
    @Builder.Default
    @Schema(description = "是否为默认角色", example = "false")
    private Boolean isDefault = false;
    
    @Schema(description = "排序权重", example = "10")
    private Integer sortOrder;
}