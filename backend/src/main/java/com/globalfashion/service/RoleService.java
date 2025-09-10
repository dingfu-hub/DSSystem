package com.globalfashion.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.entity.Role;

/**
 * 角色服务接口
 *
 * @author GlobalFashion
 */
public interface RoleService {
    
    /**
     * 创建角色
     */
    Role createRole(Role role);
    
    /**
     * 根据ID获取角色
     */
    Role getRoleById(Long id);
    
    /**
     * 根据代码获取角色
     */
    Role getRoleByCode(String code);
    
    /**
     * 根据名称获取角色
     */
    Role getRoleByName(String name);
    
    /**
     * 更新角色
     */
    Role updateRole(Role role);
    
    /**
     * 删除角色
     */
    void deleteRole(Long id);
    
    /**
     * 批量删除角色
     */
    void batchDeleteRoles(List<Long> ids);
    
    /**
     * 分页查询角色
     */
    Page<Role> getRoles(Pageable pageable);
    
    /**
     * 获取所有激活的角色
     */
    List<Role> getActiveRoles();
    
    /**
     * 根据角色类型查询角色
     */
    Page<Role> getRolesByType(Role.RoleType roleType, Pageable pageable);
    
    /**
     * 根据用户ID获取用户角色
     */
    List<Role> getUserRoles(Long userId);
    
    /**
     * 为用户分配角色
     */
    void assignRoleToUser(Long userId, Long roleId);
    
    /**
     * 为用户分配多个角色
     */
    void assignRolesToUser(Long userId, List<Long> roleIds);
    
    /**
     * 移除用户角色
     */
    void removeRoleFromUser(Long userId, Long roleId);
    
    /**
     * 移除用户的所有角色
     */
    void removeAllRolesFromUser(Long userId);
    
    /**
     * 为角色分配权限
     */
    void assignPermissionToRole(Long roleId, Long permissionId);
    
    /**
     * 为角色分配多个权限
     */
    void assignPermissionsToRole(Long roleId, List<Long> permissionIds);
    
    /**
     * 移除角色权限
     */
    void removePermissionFromRole(Long roleId, Long permissionId);
    
    /**
     * 移除角色的所有权限
     */
    void removeAllPermissionsFromRole(Long roleId);
    
    /**
     * 检查角色是否有指定权限
     */
    boolean roleHasPermission(Long roleId, String permissionCode);
    
    /**
     * 检查用户是否有指定角色
     */
    boolean userHasRole(Long userId, String roleCode);
    
    /**
     * 搜索角色
     */
    Page<Role> searchRoles(String keyword,
                          Role.RoleType roleType,
                          Boolean isActive,
                          Boolean isDefault,
                          Pageable pageable);
    
    /**
     * 启用/禁用角色
     */
    void toggleRoleStatus(Long id, Boolean isActive);
    
    /**
     * 批量更新角色状态
     */
    void batchUpdateRoleStatus(List<Long> ids, Boolean isActive);
    
    /**
     * 设置默认角色
     */
    void setDefaultRole(Long roleId);
    
    /**
     * 取消默认角色
     */
    void unsetDefaultRole(Long roleId);
    
    /**
     * 验证角色代码唯一性
     */
    boolean isRoleCodeUnique(String code, Long excludeId);
    
    /**
     * 验证角色名称唯一性
     */
    boolean isRoleNameUnique(String name, Long excludeId);
    
    /**
     * 获取角色统计信息
     */
    Map<String, Object> getRoleStatistics();
    
    /**
     * 获取角色权限统计
     */
    List<Object[]> getRolePermissionCounts();
    
    /**
     * 复制角色
     */
    Role copyRole(Long roleId, String newCode, String newName);
    
    /**
     * 合并角色
     */
    Role mergeRoles(List<Long> roleIds, String newCode, String newName);
    
    /**
     * 同步角色用户数量
     */
    void syncRoleUserCounts();
    
    /**
     * 获取最受欢迎的角色
     */
    List<Role> getPopularRoles(int limit);
    
    /**
     * 导入角色
     */
    void importRoles(List<Role> roles);
    
    /**
     * 导出角色
     */
    List<Role> exportRoles(List<Long> roleIds);
    
    /**
     * 重置角色排序
     */
    void resetRoleSort(List<Long> roleIds);
    
    /**
     * 获取角色权限树
     */
    Map<String, Object> getRolePermissionTree(Long roleId);
    
    /**
     * 批量设置角色权限
     */
    void batchSetRolePermissions(Long roleId, List<Long> permissionIds);
}