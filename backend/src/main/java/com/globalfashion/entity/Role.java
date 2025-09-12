package com.globalfashion.entity;

import java.util.List;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 角色实体类
 * RBAC权限管理中的角色
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "roles", indexes = {
    @Index(name = "idx_role_name", columnList = "name", unique = true),
    @Index(name = "idx_role_code", columnList = "code", unique = true),
    @Index(name = "idx_role_type", columnList = "role_type"),
    @Index(name = "idx_role_status", columnList = "is_active")
})
@Schema(description = "角色信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Role extends BaseEntity {
    
    @NotBlank(message = "角色名称不能为空")
    @Size(max = 50, message = "角色名称长度不能超过50个字符")
    @Column(name = "name", unique = true, nullable = false, length = 50)
    @Schema(description = "角色名称", example = "管理员", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @NotBlank(message = "角色代码不能为空")
    @Size(max = 50, message = "角色代码长度不能超过50个字符")
    @Column(name = "code", unique = true, nullable = false, length = 50)
    @Schema(description = "角色代码", example = "ROLE_ADMIN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @Size(max = 200, message = "角色描述长度不能超过200个字符")
    @Column(name = "description", length = 200)
    @Schema(description = "角色描述")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "role_type", nullable = false, length = 20)
    @Schema(description = "角色类型")
    @Builder.Default
    private RoleType roleType = RoleType.CUSTOM;
    
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;
    
    @Builder.Default
    @Column(name = "is_default", nullable = false)
    @Schema(description = "是否为默认角色", example = "false")
    private Boolean isDefault = false;
    
    @Builder.Default
    @Column(name = "sort_order")
    @Schema(description = "排序权重", example = "100")
    private Integer sortOrder = 0;
    
    @Builder.Default
    @Column(name = "user_count")
    @Schema(description = "用户数量", example = "0")
    private Integer userCount = 0;
    
    // 角色权限关联
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Schema(description = "角色权限列表")
    private List<Permission> permissions;
    
    /**
     * 角色类型枚举
     */
    public enum RoleType {
        SYSTEM("系统角色"),
        BUSINESS("业务角色"),
        CUSTOM("自定义角色");
        
        private final String description;
        
        RoleType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 增加用户数量
     */
    public void increaseUserCount() {
        this.userCount = (this.userCount == null ? 0 : this.userCount) + 1;
    }
    
    /**
     * 减少用户数量
     */
    public void decreaseUserCount() {
        if (this.userCount != null && this.userCount > 0) {
            this.userCount -= 1;
        }
    }
    
    /**
     * 检查是否为系统角色
     */
    public boolean isSystemRole() {
        return roleType == RoleType.SYSTEM;
    }
    
    /**
     * 检查是否有权限
     */
    public boolean hasPermission(String permissionCode) {
        if (permissions == null || permissions.isEmpty()) {
            return false;
        }
        return permissions.stream()
                .anyMatch(permission -> permission.getCode().equals(permissionCode));
    }
}