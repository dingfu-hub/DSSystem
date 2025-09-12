package com.globalfashion.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.entity.Permission;
import com.globalfashion.entity.Role;
import com.globalfashion.repository.PermissionRepository;
import com.globalfashion.repository.RoleRepository;
import com.globalfashion.service.RoleService;

import lombok.extern.slf4j.Slf4j;

/**
 * 角色服务实现类
 *
 * @author GlobalFashion
 */
@Slf4j
@Service
@Transactional
public class RoleServiceImpl implements RoleService {
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PermissionRepository permissionRepository;
    
    @Override
    public Role createRole(Role role) {
        log.info("创建角色: name={}, code={}", role.getName(), role.getCode());
        
        // 验证角色代码唯一性
        if (!isRoleCodeUnique(role.getCode(), null)) {
            throw new BusinessException("角色代码已存在: " + role.getCode());
        }
        
        // 验证角色名称唯一性
        if (!isRoleNameUnique(role.getName(), null)) {
            throw new BusinessException("角色名称已存在: " + role.getName());
        }
        
        // 设置默认值
        if (role.getSortOrder() == null) {
            role.setSortOrder(getNextSortOrder());
        }
        
        Role savedRole = roleRepository.save(role);
        log.info("角色创建成功: id={}, name={}", savedRole.getId(), savedRole.getName());
        
        return savedRole;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Role getRoleById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new BusinessException("角色不存在: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Role getRoleByCode(String code) {
        return roleRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("角色代码不存在: " + code));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Role getRoleByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new BusinessException("角色名称不存在: " + name));
    }
    
    @Override
    public Role updateRole(Role role) {
        log.info("更新角色: id={}, name={}, code={}", role.getId(), role.getName(), role.getCode());
        
        Role existingRole = getRoleById(role.getId());
        
        // 验证角色代码唯一性
        if (!isRoleCodeUnique(role.getCode(), role.getId())) {
            throw new BusinessException("角色代码已存在: " + role.getCode());
        }
        
        // 验证角色名称唯一性
        if (!isRoleNameUnique(role.getName(), role.getId())) {
            throw new BusinessException("角色名称已存在: " + role.getName());
        }
        
        Role updatedRole = roleRepository.save(role);
        log.info("角色更新成功: id={}, name={}", updatedRole.getId(), updatedRole.getName());
        
        return updatedRole;
    }
    
    @Override
    public void deleteRole(Long id) {
        log.info("删除角色: id={}", id);
        
        Role role = getRoleById(id);
        
        // 检查是否为系统角色
        if (role.getRoleType() == Role.RoleType.SYSTEM) {
            throw new BusinessException("无法删除系统角色");
        }
        
        // 检查是否有用户使用该角色
        if (role.getUserCount() != null && role.getUserCount() > 0) {
            throw new BusinessException("无法删除有用户使用的角色");
        }
        
        roleRepository.deleteById(id);
        log.info("角色删除成功: id={}", id);
    }
    
    @Override
    public void batchDeleteRoles(List<Long> ids) {
        log.info("批量删除角色: count={}", ids.size());
        
        for (Long id : ids) {
            deleteRole(id);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Role> getRoles(Pageable pageable) {
        return roleRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Role> getActiveRoles() {
        return roleRepository.findByIsActiveTrueOrderBySortOrderAsc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Role> getRolesByType(Role.RoleType roleType, Pageable pageable) {
        return roleRepository.findByRoleTypeOrderBySortOrderAsc(roleType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Role> getUserRoles(Long userId) {
        // TODO: 临时返回空列表，等UserRole实体和RoleRepository.findRolesByUserId方法实现后再启用
        // return roleRepository.findRolesByUserId(userId);
        return List.of();
    }
    
    @Override
    public void assignRoleToUser(Long userId, Long roleId) {
        log.info("为用户分配角色: userId={}, roleId={}", userId, roleId);
        
        Role role = getRoleById(roleId);
        
        if (!role.getIsActive()) {
            throw new BusinessException("无法分配未激活的角色");
        }
        
        // TODO: 实现用户角色关联逻辑，需要UserRole实体
        // 这里暂时只做验证，实际需要在UserRole中插入记录
        
        // 更新角色的用户数量
        updateRoleUserCount(roleId);
    }
    
    @Override
    public void assignRolesToUser(Long userId, List<Long> roleIds) {
        log.info("为用户分配多个角色: userId={}, roleCount={}", userId, roleIds.size());
        
        for (Long roleId : roleIds) {
            assignRoleToUser(userId, roleId);
        }
    }
    
    @Override
    public void removeRoleFromUser(Long userId, Long roleId) {
        log.info("移除用户角色: userId={}, roleId={}", userId, roleId);
        
        // TODO: 实现用户角色移除逻辑
        
        // 更新角色的用户数量
        updateRoleUserCount(roleId);
    }
    
    @Override
    public void removeAllRolesFromUser(Long userId) {
        log.info("移除用户的所有角色: userId={}", userId);
        
        List<Role> userRoles = getUserRoles(userId);
        for (Role role : userRoles) {
            removeRoleFromUser(userId, role.getId());
        }
    }
    
    @Override
    public void assignPermissionToRole(Long roleId, Long permissionId) {
        log.info("为角色分配权限: roleId={}, permissionId={}", roleId, permissionId);
        
        Role role = getRoleById(roleId);
        Permission permission = permissionRepository.findById(permissionId)
                .orElseThrow(() -> new BusinessException("权限不存在: " + permissionId));
        
        if (!permission.getIsActive()) {
            throw new BusinessException("无法分配未激活的权限");
        }
        
        // 添加权限到角色的权限集合中
        role.getPermissions().add(permission);
        roleRepository.save(role);
    }
    
    @Override
    public void assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        log.info("为角色分配多个权限: roleId={}, permissionCount={}", roleId, permissionIds.size());
        
        Role role = getRoleById(roleId);
        List<Permission> permissions = permissionRepository.findAllById(permissionIds);
        
        // 验证权限是否都存在且激活
        if (permissions.size() != permissionIds.size()) {
            throw new BusinessException("部分权限不存在");
        }
        
        List<Permission> inactivePermissions = permissions.stream()
                .filter(p -> !p.getIsActive())
                .collect(Collectors.toList());
        
        if (!inactivePermissions.isEmpty()) {
            throw new BusinessException("无法分配未激活的权限");
        }
        
        // 添加权限到角色
        role.getPermissions().addAll(permissions);
        roleRepository.save(role);
    }
    
    @Override
    public void removePermissionFromRole(Long roleId, Long permissionId) {
        log.info("移除角色权限: roleId={}, permissionId={}", roleId, permissionId);
        
        Role role = getRoleById(roleId);
        role.getPermissions().removeIf(permission -> permission.getId().equals(permissionId));
        roleRepository.save(role);
    }
    
    @Override
    public void removeAllPermissionsFromRole(Long roleId) {
        log.info("移除角色的所有权限: roleId={}", roleId);
        
        Role role = getRoleById(roleId);
        role.getPermissions().clear();
        roleRepository.save(role);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean roleHasPermission(Long roleId, String permissionCode) {
        Role role = getRoleById(roleId);
        return role.getPermissions().stream()
                .anyMatch(permission -> permission.getCode().equals(permissionCode));
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean userHasRole(Long userId, String roleCode) {
        List<Role> userRoles = getUserRoles(userId);
        return userRoles.stream()
                .anyMatch(role -> role.getCode().equals(roleCode));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Role> searchRoles(String keyword,
                                 Role.RoleType roleType,
                                 Boolean isActive,
                                 Boolean isDefault,
                                 Pageable pageable) {
        return roleRepository.searchRoles(keyword, roleType, isActive, isDefault, pageable);
    }
    
    @Override
    public void toggleRoleStatus(Long id, Boolean isActive) {
        log.info("切换角色状态: id={}, isActive={}", id, isActive);
        
        Role role = getRoleById(id);
        role.setIsActive(isActive);
        roleRepository.save(role);
    }
    
    @Override
    public void batchUpdateRoleStatus(List<Long> ids, Boolean isActive) {
        log.info("批量更新角色状态: count={}, isActive={}", ids.size(), isActive);
        
        roleRepository.batchUpdateStatus(ids, isActive);
    }
    
    @Override
    public void setDefaultRole(Long roleId) {
        log.info("设置默认角色: roleId={}", roleId);
        
        Role role = getRoleById(roleId);
        role.setIsDefault(true);
        roleRepository.save(role);
    }
    
    @Override
    public void unsetDefaultRole(Long roleId) {
        log.info("取消默认角色: roleId={}", roleId);
        
        Role role = getRoleById(roleId);
        role.setIsDefault(false);
        roleRepository.save(role);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isRoleCodeUnique(String code, Long excludeId) {
        if (excludeId == null) {
            return !roleRepository.existsByCode(code);
        } else {
            return !roleRepository.existsByCodeAndIdNot(code, excludeId);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isRoleNameUnique(String name, Long excludeId) {
        if (excludeId == null) {
            return !roleRepository.existsByName(name);
        } else {
            return !roleRepository.existsByNameAndIdNot(name, excludeId);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getRoleStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        statistics.put("totalCount", roleRepository.countByIsActive(true));
        statistics.put("systemRoleCount", roleRepository.countByRoleTypeAndIsActive(Role.RoleType.SYSTEM, true));
        statistics.put("customRoleCount", roleRepository.countByRoleTypeAndIsActive(Role.RoleType.CUSTOM, true));
        statistics.put("activeUserRolesCount", roleRepository.countByUserCountGreaterThanAndIsActive(0, true));
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getRolePermissionCounts() {
        return roleRepository.getRolePermissionCounts();
    }
    
    @Override
    public Role copyRole(Long roleId, String newCode, String newName) {
        log.info("复制角色: roleId={}, newCode={}, newName={}", roleId, newCode, newName);
        
        Role original = getRoleById(roleId);
        
        Role copy = Role.builder()
                .name(newName)
                .code(newCode)
                .description(original.getDescription() + " (复制)")
                .roleType(Role.RoleType.CUSTOM)
                .isActive(true)
                .isDefault(false)
                .sortOrder(getNextSortOrder())
                .userCount(0)
                .build();
        
        Role savedCopy = createRole(copy);
        
        // 复制权限
        if (!original.getPermissions().isEmpty()) {
            savedCopy.getPermissions().addAll(original.getPermissions());
            roleRepository.save(savedCopy);
        }
        
        return savedCopy;
    }
    
    @Override
    public Role mergeRoles(List<Long> roleIds, String newCode, String newName) {
        log.info("合并角色: roleCount={}, newCode={}, newName={}", roleIds.size(), newCode, newName);
        
        List<Role> rolesToMerge = roleRepository.findAllById(roleIds);
        if (rolesToMerge.size() != roleIds.size()) {
            throw new BusinessException("部分角色不存在");
        }
        
        // 创建新角色
        Role mergedRole = Role.builder()
                .name(newName)
                .code(newCode)
                .description("合并角色: " + rolesToMerge.stream()
                        .map(Role::getName)
                        .collect(Collectors.joining(", ")))
                .roleType(Role.RoleType.CUSTOM)
                .isActive(true)
                .isDefault(false)
                .sortOrder(getNextSortOrder())
                .userCount(0)
                .build();
        
        Role savedMergedRole = createRole(mergedRole);
        
        // 合并权限（去重）
        List<Permission> allPermissions = rolesToMerge.stream()
                .flatMap(role -> role.getPermissions().stream())
                .distinct()
                .collect(Collectors.toList());
        
        savedMergedRole.getPermissions().addAll(allPermissions);
        roleRepository.save(savedMergedRole);
        
        return savedMergedRole;
    }
    
    @Override
    public void syncRoleUserCounts() {
        log.info("同步角色用户数量");
        
        List<Role> allRoles = roleRepository.findAll();
        for (Role role : allRoles) {
            updateRoleUserCount(role.getId());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Role> getPopularRoles(int limit) {
        return roleRepository.findTop10ByIsActiveTrueOrderByUserCountDescSortOrderAsc()
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    public void importRoles(List<Role> roles) {
        log.info("导入角色: count={}", roles.size());
        
        for (Role role : roles) {
            try {
                createRole(role);
            } catch (Exception e) {
                log.warn("导入角色失败: {}, error: {}", role.getCode(), e.getMessage());
            }
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Role> exportRoles(List<Long> roleIds) {
        return roleRepository.findAllById(roleIds);
    }
    
    @Override
    public void resetRoleSort(List<Long> roleIds) {
        log.info("重置角色排序: count={}", roleIds.size());
        
        for (int i = 0; i < roleIds.size(); i++) {
            Role role = getRoleById(roleIds.get(i));
            role.setSortOrder(i * 10);
            roleRepository.save(role);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getRolePermissionTree(Long roleId) {
        Role role = getRoleById(roleId);
        
        Map<String, Object> tree = new HashMap<>();
        tree.put("roleId", roleId);
        tree.put("roleName", role.getName());
        tree.put("permissions", role.getPermissions().stream()
                .map(permission -> {
                    Map<String, Object> permissionNode = new HashMap<>();
                    permissionNode.put("id", permission.getId());
                    permissionNode.put("name", permission.getName());
                    permissionNode.put("code", permission.getCode());
                    permissionNode.put("type", permission.getPermissionType());
                    permissionNode.put("parentId", permission.getParentId());
                    return permissionNode;
                })
                .collect(Collectors.toList()));
        
        return tree;
    }
    
    @Override
    public void batchSetRolePermissions(Long roleId, List<Long> permissionIds) {
        log.info("批量设置角色权限: roleId={}, permissionCount={}", roleId, permissionIds.size());
        
        Role role = getRoleById(roleId);
        
        // 清空现有权限
        role.getPermissions().clear();
        
        // 添加新权限
        if (!permissionIds.isEmpty()) {
            List<Permission> permissions = permissionRepository.findAllById(permissionIds);
            
            if (permissions.size() != permissionIds.size()) {
                throw new BusinessException("部分权限不存在");
            }
            
            role.getPermissions().addAll(permissions);
        }
        
        roleRepository.save(role);
    }
    
    /**
     * 获取下一个排序序号
     */
    private Integer getNextSortOrder() {
        return roleRepository.findMaxSortOrder() + 10;
    }
    
    /**
     * 更新角色的用户数量
     */
    private void updateRoleUserCount(Long roleId) {
        // TODO: 实现用户数量统计逻辑
        // 这里需要查询UserRole表来统计实际的用户数量
        Role role = getRoleById(roleId);
        // 暂时不更新，等UserRole实体实现后再补充
        log.debug("角色用户数量统计功能待实现: roleId={}", roleId);
    }
}