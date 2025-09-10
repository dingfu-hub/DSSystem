package com.globalfashion.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.dto.request.BatchPermissionRequest;
import com.globalfashion.dto.request.CreatePermissionRequest;
import com.globalfashion.dto.request.UpdatePermissionRequest;
import com.globalfashion.dto.response.PermissionResponse;
import com.globalfashion.dto.response.PermissionTreeResponse;
import com.globalfashion.entity.Permission;
import com.globalfashion.service.PermissionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * 权限管理控制器
 *
 * @author GlobalFashion
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/permissions")
@Tag(name = "权限管理", description = "权限管理相关接口")
public class PermissionController {
    
    @Autowired
    private PermissionService permissionService;
    
    @PostMapping
    @Operation(summary = "创建权限", description = "创建新的权限")
    public ResponseEntity<PermissionResponse> createPermission(@Valid @RequestBody CreatePermissionRequest request) {
        log.info("创建权限: {}", request);
        
        Permission permission = Permission.builder()
                .name(request.getName())
                .code(request.getCode())
                .description(request.getDescription())
                .permissionType(request.getPermissionType())
                .resourceType(request.getResourceType())
                .parentId(request.getParentId())
                .resourceUrl(request.getResourceUrl())
                .httpMethod(request.getHttpMethod())
                .menuIcon(request.getMenuIcon())
                .menuUrl(request.getMenuUrl())
                .isMenu(request.getIsMenu())
                .isActive(request.getIsActive())
                .sortOrder(request.getSortOrder())
                .build();
        
        Permission createdPermission = permissionService.createPermission(permission);
        PermissionResponse response = PermissionResponse.fromEntity(createdPermission);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新权限", description = "更新现有权限信息")
    public ResponseEntity<PermissionResponse> updatePermission(
            @PathVariable Long id,
            @Valid @RequestBody UpdatePermissionRequest request) {
        log.info("更新权限: id={}, request={}", id, request);
        
        Permission permission = permissionService.getPermissionById(id);
        
        // 更新权限信息
        permission.setName(request.getName());
        permission.setDescription(request.getDescription());
        permission.setPermissionType(request.getPermissionType());
        permission.setResourceType(request.getResourceType());
        permission.setParentId(request.getParentId());
        permission.setResourceUrl(request.getResourceUrl());
        permission.setHttpMethod(request.getHttpMethod());
        permission.setMenuIcon(request.getMenuIcon());
        permission.setMenuUrl(request.getMenuUrl());
        permission.setIsMenu(request.getIsMenu());
        permission.setIsActive(request.getIsActive());
        permission.setSortOrder(request.getSortOrder());
        
        Permission updatedPermission = permissionService.updatePermission(permission);
        PermissionResponse response = PermissionResponse.fromEntity(updatedPermission);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除权限", description = "删除指定权限")
    public ResponseEntity<Void> deletePermission(@PathVariable Long id) {
        log.info("删除权限: id={}", id);
        
        permissionService.deletePermission(id);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除权限", description = "批量删除多个权限")
    public ResponseEntity<Void> batchDeletePermissions(@Valid @RequestBody BatchPermissionRequest request) {
        log.info("批量删除权限: count={}", request.getPermissionIds().size());
        
        permissionService.batchDeletePermissions(request.getPermissionIds());
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取权限详情", description = "根据ID获取权限详情")
    public ResponseEntity<PermissionResponse> getPermissionById(@PathVariable Long id) {
        Permission permission = permissionService.getPermissionById(id);
        PermissionResponse response = PermissionResponse.fromEntity(permission);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/code/{code}")
    @Operation(summary = "根据代码获取权限", description = "根据权限代码获取权限详情")
    public ResponseEntity<PermissionResponse> getPermissionByCode(@PathVariable String code) {
        Permission permission = permissionService.getPermissionByCode(code);
        PermissionResponse response = PermissionResponse.fromEntity(permission);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "分页查询权限", description = "分页获取权限列表")
    public ResponseEntity<Page<PermissionResponse>> getPermissions(
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Permission> permissions = permissionService.getPermissions(pageable);
        Page<PermissionResponse> response = permissions.map(PermissionResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/children/{parentId}")
    @Operation(summary = "获取子权限", description = "获取指定父权限下的子权限列表")
    public ResponseEntity<List<PermissionResponse>> getChildPermissions(@PathVariable Long parentId) {
        List<Permission> permissions = permissionService.getChildPermissions(parentId);
        List<PermissionResponse> response = permissions.stream()
                .map(PermissionResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/roots")
    @Operation(summary = "获取根权限", description = "获取所有根权限列表")
    public ResponseEntity<List<PermissionResponse>> getRootPermissions() {
        List<Permission> permissions = permissionService.getRootPermissions();
        List<PermissionResponse> response = permissions.stream()
                .map(PermissionResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/tree")
    @Operation(summary = "获取权限树", description = "获取完整的权限树结构")
    public ResponseEntity<List<PermissionTreeResponse>> getPermissionTree() {
        List<Permission> permissions = permissionService.getPermissionTree();
        List<PermissionTreeResponse> response = permissions.stream()
                .map(PermissionTreeResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/type/{permissionType}")
    @Operation(summary = "按类型查询权限", description = "根据权限类型分页查询权限")
    public ResponseEntity<Page<PermissionResponse>> getPermissionsByType(
            @PathVariable Permission.PermissionType permissionType,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Permission> permissions = permissionService.getPermissionsByType(permissionType, pageable);
        Page<PermissionResponse> response = permissions.map(PermissionResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/resource-type/{resourceType}")
    @Operation(summary = "按资源类型查询权限", description = "根据资源类型分页查询权限")
    public ResponseEntity<Page<PermissionResponse>> getPermissionsByResourceType(
            @PathVariable Permission.ResourceType resourceType,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Permission> permissions = permissionService.getPermissionsByResourceType(resourceType, pageable);
        Page<PermissionResponse> response = permissions.map(PermissionResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/menus")
    @Operation(summary = "获取菜单权限", description = "获取所有菜单权限")
    public ResponseEntity<List<PermissionResponse>> getMenuPermissions() {
        List<Permission> permissions = permissionService.getMenuPermissions();
        List<PermissionResponse> response = permissions.stream()
                .map(PermissionResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户权限", description = "获取指定用户的所有权限")
    public ResponseEntity<List<PermissionResponse>> getUserPermissions(@PathVariable Long userId) {
        List<Permission> permissions = permissionService.getUserPermissions(userId);
        List<PermissionResponse> response = permissions.stream()
                .map(PermissionResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/role/{roleId}")
    @Operation(summary = "获取角色权限", description = "获取指定角色的所有权限")
    public ResponseEntity<List<PermissionResponse>> getRolePermissions(@PathVariable Long roleId) {
        List<Permission> permissions = permissionService.getRolePermissions(roleId);
        List<PermissionResponse> response = permissions.stream()
                .map(PermissionResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/check/user/{userId}")
    @Operation(summary = "检查用户权限", description = "检查用户是否有指定权限")
    public ResponseEntity<Boolean> hasPermission(
            @PathVariable Long userId,
            @Parameter(description = "权限代码") @RequestParam String permissionCode) {
        
        boolean hasPermission = permissionService.hasPermission(userId, permissionCode);
        return ResponseEntity.ok(hasPermission);
    }
    
    @GetMapping("/check/resource/user/{userId}")
    @Operation(summary = "检查资源权限", description = "检查用户是否有资源访问权限")
    public ResponseEntity<Boolean> hasResourcePermission(
            @PathVariable Long userId,
            @Parameter(description = "资源URL") @RequestParam String resourceUrl,
            @Parameter(description = "HTTP方法") @RequestParam String httpMethod) {
        
        boolean hasPermission = permissionService.hasResourcePermission(userId, resourceUrl, httpMethod);
        return ResponseEntity.ok(hasPermission);
    }
    
    @GetMapping("/search")
    @Operation(summary = "搜索权限", description = "根据条件搜索权限")
    public ResponseEntity<Page<PermissionResponse>> searchPermissions(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "权限类型") @RequestParam(required = false) Permission.PermissionType permissionType,
            @Parameter(description = "资源类型") @RequestParam(required = false) Permission.ResourceType resourceType,
            @Parameter(description = "是否激活") @RequestParam(required = false) Boolean isActive,
            @Parameter(description = "是否为菜单") @RequestParam(required = false) Boolean isMenu,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Permission> permissions = permissionService.searchPermissions(
                keyword, permissionType, resourceType, isActive, isMenu, pageable);
        Page<PermissionResponse> response = permissions.map(PermissionResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/toggle-status")
    @Operation(summary = "切换权限状态", description = "启用或禁用权限")
    public ResponseEntity<Void> togglePermissionStatus(
            @PathVariable Long id,
            @Parameter(description = "是否激活") @RequestParam Boolean isActive) {
        log.info("切换权限状态: id={}, isActive={}", id, isActive);
        
        permissionService.togglePermissionStatus(id, isActive);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/batch/status")
    @Operation(summary = "批量更新权限状态", description = "批量更新多个权限的状态")
    public ResponseEntity<Void> batchUpdatePermissionStatus(
            @Valid @RequestBody BatchPermissionRequest request,
            @Parameter(description = "是否激活") @RequestParam Boolean isActive) {
        log.info("批量更新权限状态: count={}, isActive={}", request.getPermissionIds().size(), isActive);
        
        permissionService.batchUpdatePermissionStatus(request.getPermissionIds(), isActive);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/build-path")
    @Operation(summary = "构建权限路径", description = "重新构建指定权限的路径")
    public ResponseEntity<Void> buildPermissionPath(@PathVariable Long id) {
        log.info("构建权限路径: id={}", id);
        
        permissionService.buildPermissionPath(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/rebuild-paths")
    @Operation(summary = "重建所有权限路径", description = "重新构建所有权限的路径")
    public ResponseEntity<Void> rebuildAllPermissionPaths() {
        log.info("重建所有权限路径");
        
        permissionService.rebuildAllPermissionPaths();
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/check/code-unique")
    @Operation(summary = "检查权限代码唯一性", description = "验证权限代码是否唯一")
    public ResponseEntity<Boolean> isPermissionCodeUnique(
            @Parameter(description = "权限代码") @RequestParam String code,
            @Parameter(description = "排除的权限ID") @RequestParam(required = false) Long excludeId) {
        
        boolean isUnique = permissionService.isPermissionCodeUnique(code, excludeId);
        return ResponseEntity.ok(isUnique);
    }
    
    @GetMapping("/check/name-unique")
    @Operation(summary = "检查权限名称唯一性", description = "验证权限名称是否唯一")
    public ResponseEntity<Boolean> isPermissionNameUnique(
            @Parameter(description = "权限名称") @RequestParam String name,
            @Parameter(description = "排除的权限ID") @RequestParam(required = false) Long excludeId) {
        
        boolean isUnique = permissionService.isPermissionNameUnique(name, excludeId);
        return ResponseEntity.ok(isUnique);
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "获取权限统计", description = "获取权限相关统计信息")
    public ResponseEntity<Map<String, Object>> getPermissionStatistics() {
        Map<String, Object> statistics = permissionService.getPermissionStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @GetMapping("/level/{level}")
    @Operation(summary = "按级别查询权限", description = "根据权限级别查询权限")
    public ResponseEntity<List<PermissionResponse>> getPermissionsByLevel(@PathVariable Integer level) {
        List<Permission> permissions = permissionService.getPermissionsByLevel(level);
        List<PermissionResponse> response = permissions.stream()
                .map(PermissionResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/move")
    @Operation(summary = "移动权限", description = "将权限移动到新的父权限下")
    public ResponseEntity<Void> movePermission(
            @PathVariable Long id,
            @Parameter(description = "新的父权限ID") @RequestParam(required = false) Long newParentId) {
        log.info("移动权限: permissionId={}, newParentId={}", id, newParentId);
        
        permissionService.movePermission(id, newParentId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/copy")
    @Operation(summary = "复制权限", description = "复制权限并创建新的权限")
    public ResponseEntity<PermissionResponse> copyPermission(
            @PathVariable Long id,
            @Parameter(description = "新权限代码") @RequestParam String newCode,
            @Parameter(description = "新权限名称") @RequestParam String newName) {
        log.info("复制权限: permissionId={}, newCode={}, newName={}", id, newCode, newName);
        
        Permission copiedPermission = permissionService.copyPermission(id, newCode, newName);
        PermissionResponse response = PermissionResponse.fromEntity(copiedPermission);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/full-path")
    @Operation(summary = "获取权限完整路径", description = "获取权限的完整路径")
    public ResponseEntity<String> getPermissionFullPath(@PathVariable Long id) {
        String fullPath = permissionService.getPermissionFullPath(id);
        return ResponseEntity.ok(fullPath);
    }
    
    @PostMapping("/sync-menus")
    @Operation(summary = "同步菜单权限", description = "同步菜单权限")
    public ResponseEntity<Void> syncMenuPermissions() {
        log.info("同步菜单权限");
        
        permissionService.syncMenuPermissions();
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/import")
    @Operation(summary = "导入权限", description = "批量导入权限")
    public ResponseEntity<Void> importPermissions(@Valid @RequestBody List<Permission> permissions) {
        log.info("导入权限: count={}", permissions.size());
        
        permissionService.importPermissions(permissions);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/export")
    @Operation(summary = "导出权限", description = "导出指定的权限")
    public ResponseEntity<List<PermissionResponse>> exportPermissions(@Valid @RequestBody BatchPermissionRequest request) {
        log.info("导出权限: count={}", request.getPermissionIds().size());
        
        List<Permission> permissions = permissionService.exportPermissions(request.getPermissionIds());
        List<PermissionResponse> response = permissions.stream()
                .map(PermissionResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/reset-sort")
    @Operation(summary = "重置权限排序", description = "重置权限的排序顺序")
    public ResponseEntity<Void> resetPermissionSort(@Valid @RequestBody BatchPermissionRequest request) {
        log.info("重置权限排序: count={}", request.getPermissionIds().size());
        
        permissionService.resetPermissionSort(request.getPermissionIds());
        return ResponseEntity.ok().build();
    }
}