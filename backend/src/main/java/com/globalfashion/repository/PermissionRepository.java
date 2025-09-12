package com.globalfashion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Permission;

/**
 * 权限数据访问接口
 *
 * @author GlobalFashion
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long>, JpaSpecificationExecutor<Permission> {
    
    /**
     * 根据权限代码查找权限
     */
    Optional<Permission> findByCode(String code);
    
    /**
     * 根据权限代码查找权限（排除指定ID）
     */
    Optional<Permission> findByCodeAndIdNot(String code, Long id);
    
    /**
     * 检查权限代码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 检查权限代码是否存在（排除指定ID）
     */
    boolean existsByCodeAndIdNot(String code, Long id);
    
    /**
     * 根据权限名称查找权限
     */
    Optional<Permission> findByName(String name);
    
    /**
     * 根据权限类型查找权限
     */
    Page<Permission> findByPermissionTypeOrderBySortOrderAsc(Permission.PermissionType permissionType, Pageable pageable);
    
    /**
     * 根据资源类型查找权限
     */
    Page<Permission> findByResourceTypeOrderBySortOrderAsc(Permission.ResourceType resourceType, Pageable pageable);
    
    /**
     * 根据父权限ID查找子权限
     */
    List<Permission> findByParentIdOrderBySortOrderAsc(Long parentId);
    
    /**
     * 查找根权限（没有父权限的权限）
     */
    List<Permission> findByParentIdIsNullOrderBySortOrderAsc();
    
    /**
     * 根据激活状态查找权限
     */
    Page<Permission> findByIsActiveOrderBySortOrderAsc(Boolean isActive, Pageable pageable);
    
    /**
     * 根据系统权限标识查找权限
     */
    Page<Permission> findByIsSystemOrderBySortOrderAsc(Boolean isSystem, Pageable pageable);
    
    /**
     * 根据菜单标识查找权限
     */
    Page<Permission> findByIsMenuOrderBySortOrderAsc(Boolean isMenu, Pageable pageable);
    
    /**
     * 根据权限级别查找权限
     */
    List<Permission> findByPermissionLevelOrderBySortOrderAsc(Integer permissionLevel);
    
    /**
     * 查找指定父权限下的所有激活子权限
     */
    @Query("SELECT p FROM Permission p WHERE p.parentId = :parentId AND p.isActive = true ORDER BY p.sortOrder ASC")
    List<Permission> findActiveChildrenByParentId(@Param("parentId") Long parentId);
    
    /**
     * 查找所有激活的根权限
     */
    @Query("SELECT p FROM Permission p WHERE p.parentId IS NULL AND p.isActive = true ORDER BY p.sortOrder ASC")
    List<Permission> findActiveRootPermissions();
    
    /**
     * 查找所有激活的菜单权限
     */
    @Query("SELECT p FROM Permission p WHERE p.isMenu = true AND p.isActive = true ORDER BY p.sortOrder ASC")
    List<Permission> findActiveMenuPermissions();
    
    /**
     * 根据资源URL和HTTP方法查找权限
     */
    @Query("SELECT p FROM Permission p WHERE p.resourceUrl = :resourceUrl AND (p.httpMethod IS NULL OR p.httpMethod LIKE %:httpMethod%) AND p.isActive = true")
    List<Permission> findByResourceUrlAndHttpMethod(@Param("resourceUrl") String resourceUrl, @Param("httpMethod") String httpMethod);
    
    /**
     * 查找权限树结构（递归查询）
     */
    @Query("SELECT p FROM Permission p WHERE p.isActive = true ORDER BY p.permissionLevel ASC, p.sortOrder ASC")
    List<Permission> findPermissionTree();
    
    /**
     * 根据用户ID查找用户拥有的权限
     */
    @Query(value = "SELECT DISTINCT p.* FROM permissions p " +
           "JOIN role_permissions rp ON p.id = rp.permission_id " +
           "JOIN roles r ON rp.role_id = r.id " +
           "JOIN user_roles ur ON r.id = ur.role_id " +
           "WHERE ur.user_id = :userId AND p.is_active = true AND r.is_active = true " +
           "ORDER BY p.sort_order ASC", nativeQuery = true)
    List<Permission> findPermissionsByUserId(@Param("userId") Long userId);
    
    /**
     * 根据角色ID查找角色拥有的权限
     * TODO: 伴时注释，等应用启动后再添加回来
     */
    // @Query(value = "SELECT p.* FROM permissions p " +
    //        "JOIN role_permissions rp ON p.id = rp.permission_id " +
    //        "WHERE rp.role_id = :roleId AND p.is_active = true " +
    //        "ORDER BY p.sort_order ASC", nativeQuery = true)
    // List<Permission> findPermissionsByRoleId(@Param("roleId") Long roleId);
    
    /**
     * 统计权限总数
     */
    long countByIsActive(Boolean isActive);
    
    /**
     * 统计指定类型的权限数量
     */
    long countByPermissionTypeAndIsActive(Permission.PermissionType permissionType, Boolean isActive);
    
    /**
     * 统计指定资源类型的权限数量
     */
    long countByResourceTypeAndIsActive(Permission.ResourceType resourceType, Boolean isActive);
    
    /**
     * 统计子权限数量
     */
    long countByParentIdAndIsActive(Long parentId, Boolean isActive);
    
    /**
     * 统计菜单权限数量
     */
    long countByIsMenuAndIsActive(Boolean isMenu, Boolean isActive);
    
    /**
     * 根据权限路径查找权限
     */
    Optional<Permission> findByPermissionPath(String permissionPath);
    
    /**
     * 根据权限路径前缀查找权限
     */
    List<Permission> findByPermissionPathStartingWithOrderBySortOrderAsc(String permissionPathPrefix);
    
    /**
     * 查找最大排序权重
     */
    @Query("SELECT COALESCE(MAX(p.sortOrder), 0) FROM Permission p WHERE p.parentId = :parentId")
    Integer findMaxSortOrderByParentId(@Param("parentId") Long parentId);
    
    /**
     * 查找根权限的最大排序权重
     */
    @Query("SELECT COALESCE(MAX(p.sortOrder), 0) FROM Permission p WHERE p.parentId IS NULL")
    Integer findMaxSortOrderForRootPermissions();
    
    /**
     * 批量更新权限状态
     */
    @Query("UPDATE Permission p SET p.isActive = :isActive WHERE p.id IN :ids")
    void batchUpdateStatus(@Param("ids") List<Long> ids, @Param("isActive") Boolean isActive);
    
    /**
     * 批量删除权限
     */
    void deleteByIdIn(List<Long> ids);
    
    /**
     * 根据代码模糊查询权限
     */
    Page<Permission> findByCodeContainingIgnoreCaseOrderBySortOrderAsc(String code, Pageable pageable);
    
    /**
     * 根据名称模糊查询权限
     */
    Page<Permission> findByNameContainingIgnoreCaseOrderBySortOrderAsc(String name, Pageable pageable);
    
    /**
     * 多条件搜索权限
     */
    @Query("SELECT p FROM Permission p WHERE " +
           "(:keyword IS NULL OR p.name LIKE %:keyword% OR p.code LIKE %:keyword% OR p.description LIKE %:keyword%) AND " +
           "(:permissionType IS NULL OR p.permissionType = :permissionType) AND " +
           "(:resourceType IS NULL OR p.resourceType = :resourceType) AND " +
           "(:isActive IS NULL OR p.isActive = :isActive) AND " +
           "(:isMenu IS NULL OR p.isMenu = :isMenu) " +
           "ORDER BY p.sortOrder ASC")
    Page<Permission> searchPermissions(@Param("keyword") String keyword,
                                     @Param("permissionType") Permission.PermissionType permissionType,
                                     @Param("resourceType") Permission.ResourceType resourceType,
                                     @Param("isActive") Boolean isActive,
                                     @Param("isMenu") Boolean isMenu,
                                     Pageable pageable);
}