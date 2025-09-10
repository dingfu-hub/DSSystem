package com.globalfashion.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.entity.Permission;

/**
 * 权限服务接口
 *
 * @author GlobalFashion
 */
public interface PermissionService {
    
    /**
     * 创建权限
     */
    Permission createPermission(Permission permission);
    
    /**
     * 根据ID获取权限
     */
    Permission getPermissionById(Long id);
    
    /**
     * 根据代码获取权限
     */
    Permission getPermissionByCode(String code);
    
    /**
     * 更新权限
     */
    Permission updatePermission(Permission permission);
    
    /**
     * 删除权限
     */
    void deletePermission(Long id);
    
    /**
     * 批量删除权限
     */
    void batchDeletePermissions(List<Long> ids);
    
    /**
     * 分页查询权限
     */
    Page<Permission> getPermissions(Pageable pageable);
    
    /**
     * 根据父权限ID查询子权限
     */
    List<Permission> getChildPermissions(Long parentId);
    
    /**
     * 获取根权限列表
     */
    List<Permission> getRootPermissions();
    
    /**
     * 获取权限树结构
     */
    List<Permission> getPermissionTree();
    
    /**
     * 根据权限类型查询权限
     */
    Page<Permission> getPermissionsByType(Permission.PermissionType permissionType, Pageable pageable);
    
    /**
     * 根据资源类型查询权限
     */
    Page<Permission> getPermissionsByResourceType(Permission.ResourceType resourceType, Pageable pageable);
    
    /**
     * 获取菜单权限
     */
    List<Permission> getMenuPermissions();
    
    /**
     * 根据用户ID获取用户权限
     */
    List<Permission> getUserPermissions(Long userId);
    
    /**
     * 根据角色ID获取角色权限
     */
    List<Permission> getRolePermissions(Long roleId);
    
    /**
     * 检查用户是否有指定权限
     */
    boolean hasPermission(Long userId, String permissionCode);
    
    /**
     * 检查用户是否有资源访问权限
     */
    boolean hasResourcePermission(Long userId, String resourceUrl, String httpMethod);
    
    /**
     * 搜索权限
     */
    Page<Permission> searchPermissions(String keyword, 
                                     Permission.PermissionType permissionType,
                                     Permission.ResourceType resourceType,
                                     Boolean isActive,
                                     Boolean isMenu,
                                     Pageable pageable);
    
    /**
     * 启用/禁用权限
     */
    void togglePermissionStatus(Long id, Boolean isActive);
    
    /**
     * 批量更新权限状态
     */
    void batchUpdatePermissionStatus(List<Long> ids, Boolean isActive);
    
    /**
     * 构建权限路径
     */
    void buildPermissionPath(Long permissionId);
    
    /**
     * 重新构建所有权限路径
     */
    void rebuildAllPermissionPaths();
    
    /**
     * 验证权限代码唯一性
     */
    boolean isPermissionCodeUnique(String code, Long excludeId);
    
    /**
     * 验证权限名称唯一性
     */
    boolean isPermissionNameUnique(String name, Long excludeId);
    
    /**
     * 获取权限统计信息
     */
    Map<String, Object> getPermissionStatistics();
    
    /**
     * 根据权限级别获取权限
     */
    List<Permission> getPermissionsByLevel(Integer level);
    
    /**
     * 移动权限到新的父权限下
     */
    void movePermission(Long permissionId, Long newParentId);
    
    /**
     * 复制权限
     */
    Permission copyPermission(Long permissionId, String newCode, String newName);
    
    /**
     * 获取权限的完整路径
     */
    String getPermissionFullPath(Long permissionId);
    
    /**
     * 同步权限菜单
     */
    void syncMenuPermissions();
    
    /**
     * 导入权限
     */
    void importPermissions(List<Permission> permissions);
    
    /**
     * 导出权限
     */
    List<Permission> exportPermissions(List<Long> permissionIds);
    
    /**
     * 重置权限排序
     */
    void resetPermissionSort(List<Long> permissionIds);
}