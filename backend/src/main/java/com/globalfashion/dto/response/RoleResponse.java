package com.globalfashion.dto.response;

import java.time.LocalDateTime;

import com.globalfashion.entity.Role;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 角色响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "角色响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoleResponse {
    
    @Schema(description = "角色ID", example = "1")
    private Long id;
    
    @Schema(description = "角色名称", example = "系统管理员")
    private String name;
    
    @Schema(description = "角色代码", example = "admin")
    private String code;
    
    @Schema(description = "角色描述", example = "系统管理员角色，拥有所有权限")
    private String description;
    
    @Schema(description = "角色类型", example = "SYSTEM")
    private Role.RoleType roleType;
    
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;
    
    @Schema(description = "是否为默认角色", example = "false")
    private Boolean isDefault;
    
    @Schema(description = "排序权重", example = "10")
    private Integer sortOrder;
    
    @Schema(description = "用户数量", example = "25")
    private Integer userCount;
    
    @Schema(description = "创建时间", example = "2023-12-01T10:00:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "更新时间", example = "2023-12-01T10:00:00")
    private LocalDateTime updatedAt;
    
    /**
     * 从实体转换为响应DTO
     */
    public static RoleResponse fromEntity(Role role) {
        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .code(role.getCode())
                .description(role.getDescription())
                .roleType(role.getRoleType())
                .isActive(role.getIsActive())
                .isDefault(role.getIsDefault())
                .sortOrder(role.getSortOrder())
                .userCount(role.getUserCount())
                .createdAt(role.getCreatedAt())
                .updatedAt(role.getUpdatedAt())
                .build();
    }
}