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

import com.globalfashion.dto.request.AssignRolePermissionsRequest;
import com.globalfashion.dto.request.BatchRoleRequest;
import com.globalfashion.dto.request.CreateRoleRequest;
import com.globalfashion.dto.request.UpdateRoleRequest;
import com.globalfashion.dto.response.RolePermissionTreeResponse;
import com.globalfashion.dto.response.RoleResponse;
import com.globalfashion.entity.Role;
import com.globalfashion.service.RoleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * 角色管理控制器
 *
 * @author GlobalFashion
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/roles")
@Tag(name = "角色管理", description = "角色管理相关接口")
public class RoleController {
    
    @Autowired
    private RoleService roleService;
    
    @PostMapping
    @Operation(summary = "创建角色", description = "创建新的角色")
    public ResponseEntity<RoleResponse> createRole(@Valid @RequestBody CreateRoleRequest request) {
        log.info("创建角色: {}", request);
        
        Role role = Role.builder()
                .name(request.getName())
                .code(request.getCode())
                .description(request.getDescription())
                .roleType(request.getRoleType())
                .isActive(request.getIsActive())
                .isDefault(request.getIsDefault())
                .sortOrder(request.getSortOrder())
                .build();
        
        Role createdRole = roleService.createRole(role);
        RoleResponse response = RoleResponse.fromEntity(createdRole);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新角色", description = "更新现有角色信息")
    public ResponseEntity<RoleResponse> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateRoleRequest request) {
        log.info("更新角色: id={}, request={}", id, request);
        
        Role role = roleService.getRoleById(id);
        
        // 更新角色信息
        role.setName(request.getName());
        role.setDescription(request.getDescription());
        role.setRoleType(request.getRoleType());
        role.setIsActive(request.getIsActive());
        role.setIsDefault(request.getIsDefault());
        role.setSortOrder(request.getSortOrder());
        
        Role updatedRole = roleService.updateRole(role);
        RoleResponse response = RoleResponse.fromEntity(updatedRole);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除角色", description = "删除指定角色")
    public ResponseEntity<Void> deleteRole(@PathVariable Long id) {
        log.info("删除角色: id={}", id);
        
        roleService.deleteRole(id);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除角色", description = "批量删除多个角色")
    public ResponseEntity<Void> batchDeleteRoles(@Valid @RequestBody BatchRoleRequest request) {
        log.info("批量删除角色: count={}", request.getRoleIds().size());
        
        roleService.batchDeleteRoles(request.getRoleIds());
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取角色详情", description = "根据ID获取角色详情")
    public ResponseEntity<RoleResponse> getRoleById(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        RoleResponse response = RoleResponse.fromEntity(role);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/code/{code}")
    @Operation(summary = "根据代码获取角色", description = "根据角色代码获取角色详情")
    public ResponseEntity<RoleResponse> getRoleByCode(@PathVariable String code) {
        Role role = roleService.getRoleByCode(code);
        RoleResponse response = RoleResponse.fromEntity(role);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/name/{name}")
    @Operation(summary = "根据名称获取角色", description = "根据角色名称获取角色详情")
    public ResponseEntity<RoleResponse> getRoleByName(@PathVariable String name) {
        Role role = roleService.getRoleByName(name);
        RoleResponse response = RoleResponse.fromEntity(role);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "分页查询角色", description = "分页获取角色列表")
    public ResponseEntity<Page<RoleResponse>> getRoles(
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Role> roles = roleService.getRoles(pageable);
        Page<RoleResponse> response = roles.map(RoleResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/active")
    @Operation(summary = "获取激活角色", description = "获取所有激活的角色")
    public ResponseEntity<List<RoleResponse>> getActiveRoles() {
        List<Role> roles = roleService.getActiveRoles();
        List<RoleResponse> response = roles.stream()
                .map(RoleResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/type/{roleType}")
    @Operation(summary = "按类型查询角色", description = "根据角色类型分页查询角色")
    public ResponseEntity<Page<RoleResponse>> getRolesByType(
            @PathVariable Role.RoleType roleType,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Role> roles = roleService.getRolesByType(roleType, pageable);
        Page<RoleResponse> response = roles.map(RoleResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户角色", description = "获取指定用户的所有角色")
    public ResponseEntity<List<RoleResponse>> getUserRoles(@PathVariable Long userId) {
        List<Role> roles = roleService.getUserRoles(userId);
        List<RoleResponse> response = roles.stream()
                .map(RoleResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/assign/user/{userId}/role/{roleId}")
    @Operation(summary = "分配角色给用户", description = "为用户分配指定角色")
    public ResponseEntity<Void> assignRoleToUser(
            @PathVariable Long userId,
            @PathVariable Long roleId) {
        log.info("为用户分配角色: userId={}, roleId={}", userId, roleId);
        
        roleService.assignRoleToUser(userId, roleId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/assign/user/{userId}/roles")
    @Operation(summary = "分配多个角色给用户", description = "为用户分配多个角色")
    public ResponseEntity<Void> assignRolesToUser(
            @PathVariable Long userId,
            @Valid @RequestBody BatchRoleRequest request) {
        log.info("为用户分配多个角色: userId={}, roleCount={}", userId, request.getRoleIds().size());
        
        roleService.assignRolesToUser(userId, request.getRoleIds());
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/remove/user/{userId}/role/{roleId}")
    @Operation(summary = "移除用户角色", description = "移除用户的指定角色")
    public ResponseEntity<Void> removeRoleFromUser(
            @PathVariable Long userId,
            @PathVariable Long roleId) {
        log.info("移除用户角色: userId={}, roleId={}", userId, roleId);
        
        roleService.removeRoleFromUser(userId, roleId);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/remove/user/{userId}/all")
    @Operation(summary = "移除用户所有角色", description = "移除用户的所有角色")
    public ResponseEntity<Void> removeAllRolesFromUser(@PathVariable Long userId) {
        log.info("移除用户所有角色: userId={}", userId);
        
        roleService.removeAllRolesFromUser(userId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{roleId}/permissions/{permissionId}")
    @Operation(summary = "分配权限给角色", description = "为角色分配指定权限")
    public ResponseEntity<Void> assignPermissionToRole(
            @PathVariable Long roleId,
            @PathVariable Long permissionId) {
        log.info("为角色分配权限: roleId={}, permissionId={}", roleId, permissionId);
        
        roleService.assignPermissionToRole(roleId, permissionId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{roleId}/permissions/batch")
    @Operation(summary = "批量分配权限给角色", description = "为角色分配多个权限")
    public ResponseEntity<Void> assignPermissionsToRole(
            @PathVariable Long roleId,
            @Valid @RequestBody AssignRolePermissionsRequest request) {
        log.info("为角色批量分配权限: roleId={}, permissionCount={}", roleId, request.getPermissionIds().size());
        
        roleService.assignPermissionsToRole(roleId, request.getPermissionIds());
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{roleId}/permissions/{permissionId}")
    @Operation(summary = "移除角色权限", description = "移除角色的指定权限")
    public ResponseEntity<Void> removePermissionFromRole(
            @PathVariable Long roleId,
            @PathVariable Long permissionId) {
        log.info("移除角色权限: roleId={}, permissionId={}", roleId, permissionId);
        
        roleService.removePermissionFromRole(roleId, permissionId);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/{roleId}/permissions/all")
    @Operation(summary = "移除角色所有权限", description = "移除角色的所有权限")
    public ResponseEntity<Void> removeAllPermissionsFromRole(@PathVariable Long roleId) {
        log.info("移除角色所有权限: roleId={}", roleId);
        
        roleService.removeAllPermissionsFromRole(roleId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{roleId}/permissions/check/{permissionCode}")
    @Operation(summary = "检查角色权限", description = "检查角色是否有指定权限")
    public ResponseEntity<Boolean> roleHasPermission(
            @PathVariable Long roleId,
            @PathVariable String permissionCode) {
        
        boolean hasPermission = roleService.roleHasPermission(roleId, permissionCode);
        return ResponseEntity.ok(hasPermission);
    }
    
    @GetMapping("/check/user/{userId}/role/{roleCode}")
    @Operation(summary = "检查用户角色", description = "检查用户是否有指定角色")
    public ResponseEntity<Boolean> userHasRole(
            @PathVariable Long userId,
            @PathVariable String roleCode) {
        
        boolean hasRole = roleService.userHasRole(userId, roleCode);
        return ResponseEntity.ok(hasRole);
    }
    
    @GetMapping("/search")
    @Operation(summary = "搜索角色", description = "根据条件搜索角色")
    public ResponseEntity<Page<RoleResponse>> searchRoles(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "角色类型") @RequestParam(required = false) Role.RoleType roleType,
            @Parameter(description = "是否激活") @RequestParam(required = false) Boolean isActive,
            @Parameter(description = "是否为默认角色") @RequestParam(required = false) Boolean isDefault,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Role> roles = roleService.searchRoles(keyword, roleType, isActive, isDefault, pageable);
        Page<RoleResponse> response = roles.map(RoleResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/toggle-status")
    @Operation(summary = "切换角色状态", description = "启用或禁用角色")
    public ResponseEntity<Void> toggleRoleStatus(
            @PathVariable Long id,
            @Parameter(description = "是否激活") @RequestParam Boolean isActive) {
        log.info("切换角色状态: id={}, isActive={}", id, isActive);
        
        roleService.toggleRoleStatus(id, isActive);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/batch/status")
    @Operation(summary = "批量更新角色状态", description = "批量更新多个角色的状态")
    public ResponseEntity<Void> batchUpdateRoleStatus(
            @Valid @RequestBody BatchRoleRequest request,
            @Parameter(description = "是否激活") @RequestParam Boolean isActive) {
        log.info("批量更新角色状态: count={}, isActive={}", request.getRoleIds().size(), isActive);
        
        roleService.batchUpdateRoleStatus(request.getRoleIds(), isActive);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{id}/set-default")
    @Operation(summary = "设置默认角色", description = "将角色设置为默认角色")
    public ResponseEntity<Void> setDefaultRole(@PathVariable Long id) {
        log.info("设置默认角色: id={}", id);
        
        roleService.setDefaultRole(id);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{id}/unset-default")
    @Operation(summary = "取消默认角色", description = "取消角色的默认设置")
    public ResponseEntity<Void> unsetDefaultRole(@PathVariable Long id) {
        log.info("取消默认角色: id={}", id);
        
        roleService.unsetDefaultRole(id);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/check/code-unique")
    @Operation(summary = "检查角色代码唯一性", description = "验证角色代码是否唯一")
    public ResponseEntity<Boolean> isRoleCodeUnique(
            @Parameter(description = "角色代码") @RequestParam String code,
            @Parameter(description = "排除的角色ID") @RequestParam(required = false) Long excludeId) {
        
        boolean isUnique = roleService.isRoleCodeUnique(code, excludeId);
        return ResponseEntity.ok(isUnique);
    }
    
    @GetMapping("/check/name-unique")
    @Operation(summary = "检查角色名称唯一性", description = "验证角色名称是否唯一")
    public ResponseEntity<Boolean> isRoleNameUnique(
            @Parameter(description = "角色名称") @RequestParam String name,
            @Parameter(description = "排除的角色ID") @RequestParam(required = false) Long excludeId) {
        
        boolean isUnique = roleService.isRoleNameUnique(name, excludeId);
        return ResponseEntity.ok(isUnique);
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "获取角色统计", description = "获取角色相关统计信息")
    public ResponseEntity<Map<String, Object>> getRoleStatistics() {
        Map<String, Object> statistics = roleService.getRoleStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    @GetMapping("/permission-counts")
    @Operation(summary = "获取角色权限统计", description = "获取各角色的权限数量统计")
    public ResponseEntity<List<Object[]>> getRolePermissionCounts() {
        List<Object[]> counts = roleService.getRolePermissionCounts();
        return ResponseEntity.ok(counts);
    }
    
    @PostMapping("/{id}/copy")
    @Operation(summary = "复制角色", description = "复制角色并创建新的角色")
    public ResponseEntity<RoleResponse> copyRole(
            @PathVariable Long id,
            @Parameter(description = "新角色代码") @RequestParam String newCode,
            @Parameter(description = "新角色名称") @RequestParam String newName) {
        log.info("复制角色: roleId={}, newCode={}, newName={}", id, newCode, newName);
        
        Role copiedRole = roleService.copyRole(id, newCode, newName);
        RoleResponse response = RoleResponse.fromEntity(copiedRole);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/merge")
    @Operation(summary = "合并角色", description = "合并多个角色为一个新角色")
    public ResponseEntity<RoleResponse> mergeRoles(
            @Valid @RequestBody BatchRoleRequest request,
            @Parameter(description = "新角色代码") @RequestParam String newCode,
            @Parameter(description = "新角色名称") @RequestParam String newName) {
        log.info("合并角色: roleCount={}, newCode={}, newName={}", request.getRoleIds().size(), newCode, newName);
        
        Role mergedRole = roleService.mergeRoles(request.getRoleIds(), newCode, newName);
        RoleResponse response = RoleResponse.fromEntity(mergedRole);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/sync-user-counts")
    @Operation(summary = "同步角色用户数量", description = "同步更新各角色的用户数量")
    public ResponseEntity<Void> syncRoleUserCounts() {
        log.info("同步角色用户数量");
        
        roleService.syncRoleUserCounts();
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/popular")
    @Operation(summary = "获取热门角色", description = "获取用户数量最多的角色")
    public ResponseEntity<List<RoleResponse>> getPopularRoles(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") int limit) {
        
        List<Role> roles = roleService.getPopularRoles(limit);
        List<RoleResponse> response = roles.stream()
                .map(RoleResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/import")
    @Operation(summary = "导入角色", description = "批量导入角色")
    public ResponseEntity<Void> importRoles(@Valid @RequestBody List<Role> roles) {
        log.info("导入角色: count={}", roles.size());
        
        roleService.importRoles(roles);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/export")
    @Operation(summary = "导出角色", description = "导出指定的角色")
    public ResponseEntity<List<RoleResponse>> exportRoles(@Valid @RequestBody BatchRoleRequest request) {
        log.info("导出角色: count={}", request.getRoleIds().size());
        
        List<Role> roles = roleService.exportRoles(request.getRoleIds());
        List<RoleResponse> response = roles.stream()
                .map(RoleResponse::fromEntity)
                .toList();
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/reset-sort")
    @Operation(summary = "重置角色排序", description = "重置角色的排序顺序")
    public ResponseEntity<Void> resetRoleSort(@Valid @RequestBody BatchRoleRequest request) {
        log.info("重置角色排序: count={}", request.getRoleIds().size());
        
        roleService.resetRoleSort(request.getRoleIds());
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{roleId}/permission-tree")
    @Operation(summary = "获取角色权限树", description = "获取角色的权限树结构")
    public ResponseEntity<RolePermissionTreeResponse> getRolePermissionTree(@PathVariable Long roleId) {
        Map<String, Object> tree = roleService.getRolePermissionTree(roleId);
        RolePermissionTreeResponse response = RolePermissionTreeResponse.fromMap(tree);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{roleId}/permissions/batch-set")
    @Operation(summary = "批量设置角色权限", description = "批量设置角色的权限")
    public ResponseEntity<Void> batchSetRolePermissions(
            @PathVariable Long roleId,
            @Valid @RequestBody AssignRolePermissionsRequest request) {
        log.info("批量设置角色权限: roleId={}, permissionCount={}", roleId, request.getPermissionIds().size());
        
        roleService.batchSetRolePermissions(roleId, request.getPermissionIds());
        return ResponseEntity.ok().build();
    }
}