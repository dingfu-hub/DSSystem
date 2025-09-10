package com.globalfashion.dto.request;

import com.globalfashion.entity.Permission;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建权限请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "创建权限请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatePermissionRequest {
    
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 100, message = "权限名称长度不能超过100个字符")
    @Schema(description = "权限名称", example = "用户管理", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @NotBlank(message = "权限代码不能为空")
    @Size(max = 100, message = "权限代码长度不能超过100个字符")
    @Schema(description = "权限代码", example = "user:manage", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @Size(max = 500, message = "权限描述长度不能超过500个字符")
    @Schema(description = "权限描述", example = "用户信息的增删改查权限")
    private String description;
    
    @NotNull(message = "权限类型不能为空")
    @Schema(description = "权限类型", example = "MENU", requiredMode = Schema.RequiredMode.REQUIRED)
    private Permission.PermissionType permissionType;
    
    @Schema(description = "资源类型", example = "USER")
    private Permission.ResourceType resourceType;
    
    @Schema(description = "父权限ID", example = "1")
    private Long parentId;
    
    @Size(max = 255, message = "资源URL长度不能超过255个字符")
    @Schema(description = "资源URL", example = "/api/users")
    private String resourceUrl;
    
    @Size(max = 20, message = "HTTP方法长度不能超过20个字符")
    @Schema(description = "HTTP方法", example = "GET,POST,PUT,DELETE")
    private String httpMethod;
    
    @Size(max = 100, message = "菜单图标长度不能超过100个字符")
    @Schema(description = "菜单图标", example = "user")
    private String menuIcon;
    
    @Size(max = 255, message = "菜单URL长度不能超过255个字符")
    @Schema(description = "菜单URL", example = "/user/manage")
    private String menuUrl;
    
    @Builder.Default
    @Schema(description = "是否为菜单", example = "true")
    private Boolean isMenu = false;
    
    @Builder.Default
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;
    
    @Schema(description = "排序权重", example = "10")
    private Integer sortOrder;
}