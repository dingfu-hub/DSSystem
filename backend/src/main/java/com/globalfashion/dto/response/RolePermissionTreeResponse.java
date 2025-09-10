package com.globalfashion.dto.response;

import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 角色权限树响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "角色权限树响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionTreeResponse {
    
    @Schema(description = "角色ID", example = "1")
    private Long roleId;
    
    @Schema(description = "角色名称", example = "系统管理员")
    private String roleName;
    
    @Schema(description = "权限列表")
    private List<PermissionNode> permissions;
    
    /**
     * 权限节点
     */
    @Schema(description = "权限节点")
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PermissionNode {
        
        @Schema(description = "权限ID", example = "1")
        private Long id;
        
        @Schema(description = "权限名称", example = "用户管理")
        private String name;
        
        @Schema(description = "权限代码", example = "user:manage")
        private String code;
        
        @Schema(description = "权限类型", example = "MENU")
        private String type;
        
        @Schema(description = "父权限ID", example = "1")
        private Long parentId;
    }
    
    /**
     * 从Map转换为响应DTO
     */
    @SuppressWarnings("unchecked")
    public static RolePermissionTreeResponse fromMap(Map<String, Object> tree) {
        List<Map<String, Object>> permissionMaps = (List<Map<String, Object>>) tree.get("permissions");
        
        List<PermissionNode> permissions = permissionMaps.stream()
                .map(permissionMap -> PermissionNode.builder()
                        .id(getLongValue(permissionMap, "id"))
                        .name(getStringValue(permissionMap, "name"))
                        .code(getStringValue(permissionMap, "code"))
                        .type(getStringValue(permissionMap, "type"))
                        .parentId(getLongValue(permissionMap, "parentId"))
                        .build())
                .toList();
        
        return RolePermissionTreeResponse.builder()
                .roleId(getLongValue(tree, "roleId"))
                .roleName(getStringValue(tree, "roleName"))
                .permissions(permissions)
                .build();
    }
    
    private static Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return null;
    }
    
    private static String getStringValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value != null ? value.toString() : null;
    }
}