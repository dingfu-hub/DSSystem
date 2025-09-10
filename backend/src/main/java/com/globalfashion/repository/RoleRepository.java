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

import com.globalfashion.entity.Role;

/**
 * 角色数据访问接口
 *
 * @author GlobalFashion
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, Long>, JpaSpecificationExecutor<Role> {
    
    /**
     * 根据角色名称查找角色
     */
    Optional<Role> findByName(String name);
    
    /**
     * 根据角色名称查找角色（排除指定ID）
     */
    Optional<Role> findByNameAndIdNot(String name, Long id);
    
    /**
     * 根据角色代码查找角色
     */
    Optional<Role> findByCode(String code);
    
    /**
     * 根据角色代码查找角色（排除指定ID）
     */
    Optional<Role> findByCodeAndIdNot(String code, Long id);
    
    /**
     * 检查角色名称是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 检查角色名称是否存在（排除指定ID）
     */
    boolean existsByNameAndIdNot(String name, Long id);
    
    /**
     * 检查角色代码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 检查角色代码是否存在（排除指定ID）
     */
    boolean existsByCodeAndIdNot(String code, Long id);
    
    /**
     * 根据角色类型查找角色
     */
    Page<Role> findByRoleTypeOrderBySortOrderAsc(Role.RoleType roleType, Pageable pageable);
    
    /**
     * 根据激活状态查找角色
     */
    Page<Role> findByIsActiveOrderBySortOrderAsc(Boolean isActive, Pageable pageable);
    
    /**
     * 根据默认角色标识查找角色
     */
    Page<Role> findByIsDefaultOrderBySortOrderAsc(Boolean isDefault, Pageable pageable);
    
    /**
     * 查找所有激活的角色
     */
    List<Role> findByIsActiveTrueOrderBySortOrderAsc();
    
    /**
     * 查找所有默认角色
     */
    List<Role> findByIsDefaultTrueOrderBySortOrderAsc();
    
    /**
     * 查找系统角色
     */
    List<Role> findByRoleTypeAndIsActiveTrueOrderBySortOrderAsc(Role.RoleType roleType);
    
    /**
     * 根据用户ID查找用户拥有的角色
     */
    @Query("SELECT r FROM Role r " +
           "JOIN UserRole ur ON r.id = ur.roleId " +
           "WHERE ur.userId = :userId AND r.isActive = true " +
           "ORDER BY r.sortOrder ASC")
    List<Role> findRolesByUserId(@Param("userId") Long userId);
    
    /**
     * 根据权限ID查找拥有该权限的角色
     */
    @Query("SELECT r FROM Role r " +
           "JOIN r.permissions p " +
           "WHERE p.id = :permissionId AND r.isActive = true " +
           "ORDER BY r.sortOrder ASC")
    List<Role> findRolesByPermissionId(@Param("permissionId") Long permissionId);
    
    /**
     * 根据权限代码查找拥有该权限的角色
     */
    @Query("SELECT r FROM Role r " +
           "JOIN r.permissions p " +
           "WHERE p.code = :permissionCode AND r.isActive = true " +
           "ORDER BY r.sortOrder ASC")
    List<Role> findRolesByPermissionCode(@Param("permissionCode") String permissionCode);
    
    /**
     * 统计角色总数
     */
    long countByIsActive(Boolean isActive);
    
    /**
     * 统计指定类型的角色数量
     */
    long countByRoleTypeAndIsActive(Role.RoleType roleType, Boolean isActive);
    
    /**
     * 统计用户数量大于指定值的角色数量
     */
    long countByUserCountGreaterThanAndIsActive(Integer userCount, Boolean isActive);
    
    /**
     * 查找用户数量最多的角色
     */
    List<Role> findTop10ByIsActiveTrueOrderByUserCountDescSortOrderAsc();
    
    /**
     * 查找最大排序权重
     */
    @Query("SELECT COALESCE(MAX(r.sortOrder), 0) FROM Role r")
    Integer findMaxSortOrder();
    
    /**
     * 批量更新角色状态
     */
    @Query("UPDATE Role r SET r.isActive = :isActive WHERE r.id IN :ids")
    void batchUpdateStatus(@Param("ids") List<Long> ids, @Param("isActive") Boolean isActive);
    
    /**
     * 批量删除角色
     */
    void deleteByIdIn(List<Long> ids);
    
    /**
     * 根据名称模糊查询角色
     */
    Page<Role> findByNameContainingIgnoreCaseOrderBySortOrderAsc(String name, Pageable pageable);
    
    /**
     * 根据代码模糊查询角色
     */
    Page<Role> findByCodeContainingIgnoreCaseOrderBySortOrderAsc(String code, Pageable pageable);
    
    /**
     * 多条件搜索角色
     */
    @Query("SELECT r FROM Role r WHERE " +
           "(:keyword IS NULL OR r.name LIKE %:keyword% OR r.code LIKE %:keyword% OR r.description LIKE %:keyword%) AND " +
           "(:roleType IS NULL OR r.roleType = :roleType) AND " +
           "(:isActive IS NULL OR r.isActive = :isActive) AND " +
           "(:isDefault IS NULL OR r.isDefault = :isDefault) " +
           "ORDER BY r.sortOrder ASC")
    Page<Role> searchRoles(@Param("keyword") String keyword,
                          @Param("roleType") Role.RoleType roleType,
                          @Param("isActive") Boolean isActive,
                          @Param("isDefault") Boolean isDefault,
                          Pageable pageable);
    
    /**
     * 查找拥有指定权限数量范围内的角色
     */
    @Query("SELECT r FROM Role r WHERE SIZE(r.permissions) BETWEEN :minPermissions AND :maxPermissions AND r.isActive = true ORDER BY r.sortOrder ASC")
    List<Role> findRolesByPermissionCountRange(@Param("minPermissions") int minPermissions, @Param("maxPermissions") int maxPermissions);
    
    /**
     * 查找没有权限的角色
     */
    @Query("SELECT r FROM Role r WHERE SIZE(r.permissions) = 0 AND r.isActive = true ORDER BY r.sortOrder ASC")
    List<Role> findRolesWithoutPermissions();
    
    /**
     * 统计角色的权限数量
     */
    @Query("SELECT r.id, r.name, SIZE(r.permissions) as permissionCount FROM Role r WHERE r.isActive = true ORDER BY permissionCount DESC")
    List<Object[]> getRolePermissionCounts();
    
    /**
     * 查找角色权限统计信息
     */
    @Query("SELECT r.roleType, COUNT(r) as roleCount, AVG(SIZE(r.permissions)) as avgPermissions " +
           "FROM Role r WHERE r.isActive = true GROUP BY r.roleType")
    List<Object[]> getRoleStatistics();
    
    /**
     * 根据创建时间范围查找角色
     */
    @Query("SELECT r FROM Role r WHERE r.createdAt BETWEEN :startDate AND :endDate AND r.isActive = true ORDER BY r.createdAt DESC")
    List<Role> findRolesByCreatedDateRange(@Param("startDate") java.time.LocalDateTime startDate, 
                                          @Param("endDate") java.time.LocalDateTime endDate);
    
    /**
     * 查找最近创建的角色
     */
    List<Role> findTop10ByIsActiveTrueOrderByCreatedAtDesc();
    
    /**
     * 查找最近更新的角色
     */
    List<Role> findTop10ByIsActiveTrueOrderByUpdatedAtDesc();
}