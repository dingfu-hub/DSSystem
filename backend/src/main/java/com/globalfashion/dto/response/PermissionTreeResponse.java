package com.globalfashion.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import com.globalfashion.entity.Permission;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 权限树响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "权限树响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermissionTreeResponse {
    
    @Schema(description = "权限ID", example = "1")
    private Long id;
    
    @Schema(description = "权限名称", example = "用户管理")
    private String name;
    
    @Schema(description = "权限代码", example = "user:manage")
    private String code;
    
    @Schema(description = "权限描述", example = "用户信息的增删改查权限")
    private String description;
    
    @Schema(description = "权限类型", example = "MENU")
    private Permission.PermissionType permissionType;
    
    @Schema(description = "资源类型", example = "USER")
    private Permission.ResourceType resourceType;
    
    @Schema(description = "父权限ID", example = "1")
    private Long parentId;
    
    @Schema(description = "权限级别", example = "1")
    private Integer permissionLevel;
    
    @Schema(description = "菜单图标", example = "user")
    private String menuIcon;
    
    @Schema(description = "菜单URL", example = "/user/manage")
    private String menuUrl;
    
    @Schema(description = "是否为菜单", example = "true")
    private Boolean isMenu;
    
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;
    
    @Schema(description = "是否为系统权限", example = "false")
    private Boolean isSystem;
    
    @Schema(description = "排序权重", example = "10")
    private Integer sortOrder;
    
    @Schema(description = "子权限数量", example = "5")
    private Integer childrenCount;
    
    @Schema(description = "子权限列表")
    private List<PermissionTreeResponse> children;
    
    @Schema(description = "创建时间", example = "2023-12-01T10:00:00")
    private LocalDateTime createdAt;
    
    /**
     * 从实体转换为树形响应DTO
     */
    public static PermissionTreeResponse fromEntity(Permission permission) {
        return PermissionTreeResponse.builder()
                .id(permission.getId())
                .name(permission.getName())
                .code(permission.getCode())
                .description(permission.getDescription())
                .permissionType(permission.getPermissionType())
                .resourceType(permission.getResourceType())
                .parentId(permission.getParentId())
                .permissionLevel(permission.getPermissionLevel())
                .menuIcon(permission.getMenuIcon())
                .menuUrl(permission.getMenuUrl())
                .isMenu(permission.getIsMenu())
                .isActive(permission.getIsActive())
                .isSystem(permission.getIsSystem())
                .sortOrder(permission.getSortOrder())
                .childrenCount(permission.getChildrenCount())
                .createdAt(permission.getCreatedAt())
                .build();
    }
}