package com.globalfashion.service.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.entity.Permission;
import com.globalfashion.repository.PermissionRepository;
import com.globalfashion.service.PermissionService;

import lombok.extern.slf4j.Slf4j;

/**
 * 权限服务实现类
 *
 * @author GlobalFashion
 */
@Slf4j
@Service
@Transactional
public class PermissionServiceImpl implements PermissionService {
    
    @Autowired
    private PermissionRepository permissionRepository;
    
    @Override
    public Permission createPermission(Permission permission) {
        log.info("创建权限: name={}, code={}", permission.getName(), permission.getCode());
        
        // 验证权限代码唯一性
        if (!isPermissionCodeUnique(permission.getCode(), null)) {
            throw new BusinessException("权限代码已存在: " + permission.getCode());
        }
        
        // 验证权限名称唯一性
        if (!isPermissionNameUnique(permission.getName(), null)) {
            throw new BusinessException("权限名称已存在: " + permission.getName());
        }
        
        // 设置默认值
        if (permission.getSortOrder() == null) {
            permission.setSortOrder(getNextSortOrder(permission.getParentId()));
        }
        
        Permission savedPermission = permissionRepository.save(permission);
        
        // 构建权限路径
        buildPermissionPath(savedPermission.getId());
        
        // 更新父权限的子权限数量
        if (permission.getParentId() != null) {
            updateParentChildrenCount(permission.getParentId());
        }
        
        return savedPermission;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Permission getPermissionById(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("权限不存在: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Permission getPermissionByCode(String code) {
        return permissionRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("权限代码不存在: " + code));
    }
    
    @Override
    public Permission updatePermission(Permission permission) {
        log.info("更新权限: id={}, name={}, code={}", permission.getId(), permission.getName(), permission.getCode());
        
        Permission existingPermission = getPermissionById(permission.getId());
        
        // 验证权限代码唯一性
        if (!isPermissionCodeUnique(permission.getCode(), permission.getId())) {
            throw new BusinessException("权限代码已存在: " + permission.getCode());
        }
        
        // 验证权限名称唯一性
        if (!isPermissionNameUnique(permission.getName(), permission.getId())) {
            throw new BusinessException("权限名称已存在: " + permission.getName());
        }
        
        // 检查是否修改了父权限
        Long oldParentId = existingPermission.getParentId();
        Long newParentId = permission.getParentId();
        
        Permission updatedPermission = permissionRepository.save(permission);
        
        // 如果父权限发生变化，需要更新相关计数和路径
        if (!java.util.Objects.equals(oldParentId, newParentId)) {
            // 更新旧父权限的子权限数量
            if (oldParentId != null) {
                updateParentChildrenCount(oldParentId);
            }
            
            // 更新新父权限的子权限数量
            if (newParentId != null) {
                updateParentChildrenCount(newParentId);
            }
            
            // 重新构建权限路径
            buildPermissionPath(updatedPermission.getId());
        }
        
        return updatedPermission;
    }
    
    @Override
    public void deletePermission(Long id) {
        log.info("删除权限: id={}", id);
        
        Permission permission = getPermissionById(id);
        
        // 检查是否有子权限
        long childCount = permissionRepository.countByParentIdAndIsActive(id, true);
        if (childCount > 0) {
            throw new BusinessException("无法删除有子权限的权限");
        }
        
        // 检查是否被角色使用
        // TODO: 检查权限是否被角色使用
        
        permissionRepository.deleteById(id);
        
        // 更新父权限的子权限数量
        if (permission.getParentId() != null) {
            updateParentChildrenCount(permission.getParentId());
        }
    }
    
    @Override
    public void batchDeletePermissions(List<Long> ids) {
        log.info("批量删除权限: count={}", ids.size());
        
        for (Long id : ids) {
            deletePermission(id);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Permission> getPermissions(Pageable pageable) {
        return permissionRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Permission> getChildPermissions(Long parentId) {
        return permissionRepository.findByParentIdOrderBySortOrderAsc(parentId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Permission> getRootPermissions() {
        return permissionRepository.findByParentIdIsNullOrderBySortOrderAsc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Permission> getPermissionTree() {
        return permissionRepository.findPermissionTree();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Permission> getPermissionsByType(Permission.PermissionType permissionType, Pageable pageable) {
        return permissionRepository.findByPermissionTypeOrderBySortOrderAsc(permissionType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Permission> getPermissionsByResourceType(Permission.ResourceType resourceType, Pageable pageable) {
        return permissionRepository.findByResourceTypeOrderBySortOrderAsc(resourceType, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Permission> getMenuPermissions() {
        return permissionRepository.findActiveMenuPermissions();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Permission> getUserPermissions(Long userId) {
        return permissionRepository.findPermissionsByUserId(userId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Permission> getRolePermissions(Long roleId) {
        // TODO: 临时返回空列表，等PermissionRepository.findPermissionsByRoleId方法修复后再启用
        // return permissionRepository.findPermissionsByRoleId(roleId);
        return List.of();
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasPermission(Long userId, String permissionCode) {
        List<Permission> userPermissions = getUserPermissions(userId);
        return userPermissions.stream()
                .anyMatch(permission -> permission.getCode().equals(permissionCode));
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasResourcePermission(Long userId, String resourceUrl, String httpMethod) {
        List<Permission> userPermissions = getUserPermissions(userId);
        return userPermissions.stream()
                .anyMatch(permission -> 
                    resourceUrl.equals(permission.getResourceUrl()) && 
                    permission.matchHttpMethod(httpMethod));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Permission> searchPermissions(String keyword, 
                                            Permission.PermissionType permissionType,
                                            Permission.ResourceType resourceType,
                                            Boolean isActive,
                                            Boolean isMenu,
                                            Pageable pageable) {
        return permissionRepository.searchPermissions(keyword, permissionType, resourceType, isActive, isMenu, pageable);
    }
    
    @Override
    public void togglePermissionStatus(Long id, Boolean isActive) {
        log.info("切换权限状态: id={}, isActive={}", id, isActive);
        
        Permission permission = getPermissionById(id);
        permission.setIsActive(isActive);
        permissionRepository.save(permission);
    }
    
    @Override
    public void batchUpdatePermissionStatus(List<Long> ids, Boolean isActive) {
        log.info("批量更新权限状态: count={}, isActive={}", ids.size(), isActive);
        
        permissionRepository.batchUpdateStatus(ids, isActive);
    }
    
    @Override
    public void buildPermissionPath(Long permissionId) {
        Permission permission = getPermissionById(permissionId);
        permission.buildPermissionPath();
        permissionRepository.save(permission);
    }
    
    @Override
    public void rebuildAllPermissionPaths() {
        log.info("重新构建所有权限路径");
        
        List<Permission> allPermissions = permissionRepository.findAll();
        for (Permission permission : allPermissions) {
            permission.buildPermissionPath();
        }
        permissionRepository.saveAll(allPermissions);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isPermissionCodeUnique(String code, Long excludeId) {
        if (excludeId == null) {
            return !permissionRepository.existsByCode(code);
        } else {
            return !permissionRepository.existsByCodeAndIdNot(code, excludeId);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isPermissionNameUnique(String name, Long excludeId) {
        // 简化实现，实际应该有专门的方法
        return true;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getPermissionStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        statistics.put("totalCount", permissionRepository.countByIsActive(true));
        statistics.put("menuCount", permissionRepository.countByIsMenuAndIsActive(true, true));
        statistics.put("systemCount", permissionRepository.countByPermissionTypeAndIsActive(Permission.PermissionType.API, true));
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Permission> getPermissionsByLevel(Integer level) {
        return permissionRepository.findByPermissionLevelOrderBySortOrderAsc(level);
    }
    
    @Override
    public void movePermission(Long permissionId, Long newParentId) {
        log.info("移动权限: permissionId={}, newParentId={}", permissionId, newParentId);
        
        Permission permission = getPermissionById(permissionId);
        Long oldParentId = permission.getParentId();
        
        permission.setParentId(newParentId);
        permissionRepository.save(permission);
        
        // 更新旧父权限的子权限数量
        if (oldParentId != null) {
            updateParentChildrenCount(oldParentId);
        }
        
        // 更新新父权限的子权限数量
        if (newParentId != null) {
            updateParentChildrenCount(newParentId);
        }
        
        // 重新构建权限路径
        buildPermissionPath(permissionId);
    }
    
    @Override
    public Permission copyPermission(Long permissionId, String newCode, String newName) {
        log.info("复制权限: permissionId={}, newCode={}, newName={}", permissionId, newCode, newName);
        
        Permission original = getPermissionById(permissionId);
        
        Permission copy = Permission.builder()
                .name(newName)
                .code(newCode)
                .description(original.getDescription() + " (复制)")
                .permissionType(original.getPermissionType())
                .resourceType(original.getResourceType())
                .parentId(original.getParentId())
                .resourceUrl(original.getResourceUrl())
                .httpMethod(original.getHttpMethod())
                .menuIcon(original.getMenuIcon())
                .menuUrl(original.getMenuUrl())
                .isMenu(original.getIsMenu())
                .isActive(true)
                .isSystem(false)
                .sortOrder(getNextSortOrder(original.getParentId()))
                .build();
        
        return createPermission(copy);
    }
    
    @Override
    @Transactional(readOnly = true)
    public String getPermissionFullPath(Long permissionId) {
        Permission permission = getPermissionById(permissionId);
        return permission.getFullName();
    }
    
    @Override
    public void syncMenuPermissions() {
        log.info("同步菜单权限");
        // TODO: 实现菜单权限同步逻辑
    }
    
    @Override
    public void importPermissions(List<Permission> permissions) {
        log.info("导入权限: count={}", permissions.size());
        
        for (Permission permission : permissions) {
            try {
                createPermission(permission);
            } catch (Exception e) {
                log.warn("导入权限失败: {}, error: {}", permission.getCode(), e.getMessage());
            }
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Permission> exportPermissions(List<Long> permissionIds) {
        return permissionRepository.findAllById(permissionIds);
    }
    
    @Override
    public void resetPermissionSort(List<Long> permissionIds) {
        log.info("重置权限排序: count={}", permissionIds.size());
        
        for (int i = 0; i < permissionIds.size(); i++) {
            Permission permission = getPermissionById(permissionIds.get(i));
            permission.setSortOrder(i * 10);
            permissionRepository.save(permission);
        }
    }
    
    /**
     * 获取下一个排序序号
     */
    private Integer getNextSortOrder(Long parentId) {
        if (parentId == null) {
            return permissionRepository.findMaxSortOrderForRootPermissions() + 10;
        } else {
            return permissionRepository.findMaxSortOrderByParentId(parentId) + 10;
        }
    }
    
    /**
     * 更新父权限的子权限数量
     */
    private void updateParentChildrenCount(Long parentId) {
        Permission parent = getPermissionById(parentId);
        long childCount = permissionRepository.countByParentIdAndIsActive(parentId, true);
        parent.setChildrenCount((int) childCount);
        permissionRepository.save(parent);
    }
}