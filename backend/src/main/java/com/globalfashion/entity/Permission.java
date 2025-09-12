package com.globalfashion.entity;

import java.util.List;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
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
 * 权限实体类
 * RBAC权限管理中的权限
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "permissions", indexes = {
    @Index(name = "idx_permission_code", columnList = "code", unique = true),
    @Index(name = "idx_permission_parent", columnList = "parent_id"),
    @Index(name = "idx_permission_type", columnList = "permission_type"),
    @Index(name = "idx_permission_resource", columnList = "resource_type"),
    @Index(name = "idx_permission_status", columnList = "is_active")
})
@Schema(description = "权限信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Permission extends BaseEntity {
    
    @NotBlank(message = "权限名称不能为空")
    @Size(max = 100, message = "权限名称长度不能超过100个字符")
    @Column(name = "name", nullable = false, length = 100)
    @Schema(description = "权限名称", example = "用户管理", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @NotBlank(message = "权限代码不能为空")
    @Size(max = 100, message = "权限代码长度不能超过100个字符")
    @Column(name = "code", unique = true, nullable = false, length = 100)
    @Schema(description = "权限代码", example = "user:manage", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @Size(max = 200, message = "权限描述长度不能超过200个字符")
    @Column(name = "description", length = 200)
    @Schema(description = "权限描述")
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "permission_type", nullable = false, length = 20)
    @Schema(description = "权限类型")
    @Builder.Default
    private PermissionType permissionType = PermissionType.OPERATION;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "resource_type", length = 50)
    @Schema(description = "资源类型")
    private ResourceType resourceType;
    
    @Column(name = "parent_id")
    @Schema(description = "父权限ID")
    private Long parentId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", insertable = false, updatable = false)
    @Schema(description = "父权限信息")
    private Permission parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Schema(description = "子权限列表")
    private List<Permission> children;
    
    @Builder.Default
    @Column(name = "permission_level")
    @Schema(description = "权限层级", example = "1")
    private Integer permissionLevel = 1;
    
    @Size(max = 500, message = "权限路径长度不能超过500个字符")
    @Column(name = "permission_path", length = 500)
    @Schema(description = "权限路径", example = "/1/2/3")
    private String permissionPath;
    
    @Size(max = 200, message = "资源URL长度不能超过200个字符")
    @Column(name = "resource_url", length = 200)
    @Schema(description = "资源URL", example = "/api/users/**")
    private String resourceUrl;
    
    @Size(max = 50, message = "HTTP方法长度不能超过50个字符")
    @Column(name = "http_method", length = 50)
    @Schema(description = "HTTP方法", example = "GET,POST")
    private String httpMethod;
    
    @Size(max = 100, message = "菜单图标长度不能超过100个字符")
    @Column(name = "menu_icon", length = 100)
    @Schema(description = "菜单图标", example = "user")
    private String menuIcon;
    
    @Size(max = 200, message = "菜单URL长度不能超过200个字符")
    @Column(name = "menu_url", length = 200)
    @Schema(description = "菜单URL", example = "/admin/users")
    private String menuUrl;
    
    @Builder.Default
    @Column(name = "is_menu", nullable = false)
    @Schema(description = "是否为菜单项", example = "false")
    private Boolean isMenu = false;
    
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;
    
    @Builder.Default
    @Column(name = "is_system", nullable = false)
    @Schema(description = "是否为系统权限", example = "false")
    private Boolean isSystem = false;
    
    @Builder.Default
    @Column(name = "sort_order")
    @Schema(description = "排序权重", example = "100")
    private Integer sortOrder = 0;
    
    @Builder.Default
    @Column(name = "children_count")
    @Schema(description = "子权限数量", example = "0")
    private Integer childrenCount = 0;
    
    /**
     * 权限类型枚举
     */
    public enum PermissionType {
        MENU("菜单权限"),
        OPERATION("操作权限"),
        DATA("数据权限"),
        API("API权限");
        
        private final String description;
        
        PermissionType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 资源类型枚举
     */
    public enum ResourceType {
        USER("用户管理"),
        PRODUCT("产品管理"),
        ORDER("订单管理"),
        BRAND("品牌管理"),
        CATEGORY("分类管理"),
        REVIEW("评价管理"),
        COUPON("优惠券管理"),
        SYSTEM("系统管理"),
        REPORT("报表管理"),
        CONTENT("内容管理");
        
        private final String description;
        
        ResourceType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 构建权限路径
     */
    public void buildPermissionPath() {
        if (parentId == null) {
            this.permissionPath = "/" + this.getId();
        } else if (parent != null && parent.getPermissionPath() != null) {
            this.permissionPath = parent.getPermissionPath() + "/" + this.getId();
        }
    }
    
    /**
     * 计算权限层级
     */
    public void calculateLevel() {
        if (parentId == null) {
            this.permissionLevel = 1;
        } else if (parent != null) {
            this.permissionLevel = parent.getPermissionLevel() + 1;
        }
    }
    
    /**
     * 增加子权限数量
     */
    public void increaseChildrenCount() {
        this.childrenCount = (this.childrenCount == null ? 0 : this.childrenCount) + 1;
    }
    
    /**
     * 减少子权限数量
     */
    public void decreaseChildrenCount() {
        if (this.childrenCount != null && this.childrenCount > 0) {
            this.childrenCount -= 1;
        }
    }
    
    /**
     * 检查是否为根权限
     */
    public boolean isRoot() {
        return parentId == null;
    }
    
    /**
     * 检查是否有子权限
     */
    public boolean hasChildren() {
        return childrenCount != null && childrenCount > 0;
    }
    
    /**
     * 检查HTTP方法是否匹配
     */
    public boolean matchHttpMethod(String method) {
        if (httpMethod == null || httpMethod.trim().isEmpty()) {
            return true; // 如果没有指定方法，则匹配所有方法
        }
        return httpMethod.toUpperCase().contains(method.toUpperCase());
    }
    
    /**
     * 获取完整的权限名称（包含父级）
     */
    public String getFullName() {
        if (parent != null) {
            return parent.getFullName() + " > " + this.name;
        }
        return this.name;
    }
}