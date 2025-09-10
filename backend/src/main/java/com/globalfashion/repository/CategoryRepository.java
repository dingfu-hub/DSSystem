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

import com.globalfashion.entity.Category;

/**
 * 分类数据访问接口
 *
 * @author GlobalFashion
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long>, JpaSpecificationExecutor<Category> {
    
    /**
     * 根据分类名称查找分类
     */
    Optional<Category> findByName(String name);
    
    /**
     * 根据分类名称查找分类（排除指定ID）
     */
    Optional<Category> findByNameAndIdNot(String name, Long id);
    
    /**
     * 根据分类代码查找分类
     */
    Optional<Category> findByCode(String code);
    
    /**
     * 根据分类代码查找分类（排除指定ID）
     */
    Optional<Category> findByCodeAndIdNot(String code, Long id);
    
    /**
     * 检查分类名称是否存在
     */
    boolean existsByName(String name);
    
    /**
     * 检查分类名称是否存在（排除指定ID）
     */
    boolean existsByNameAndIdNot(String name, Long id);
    
    /**
     * 检查分类代码是否存在
     */
    boolean existsByCode(String code);
    
    /**
     * 检查分类代码是否存在（排除指定ID）
     */
    boolean existsByCodeAndIdNot(String code, Long id);
    
    /**
     * 检查同一父分类下是否存在相同名称的分类
     */
    boolean existsByNameAndParentId(String name, Long parentId);
    
    /**
     * 检查同一父分类下是否存在相同名称的分类（排除指定ID）
     */
    boolean existsByNameAndParentIdAndIdNot(String name, Long parentId, Long id);
    
    /**
     * 根据父分类ID查找子分类
     */
    List<Category> findByParentIdOrderBySortOrderAsc(Long parentId);
    
    /**
     * 根据父分类ID查找激活的子分类
     */
    List<Category> findByParentIdAndIsActiveTrueOrderBySortOrderAsc(Long parentId);
    
    /**
     * 查找根分类
     */
    List<Category> findByParentIdIsNullOrderBySortOrderAsc();
    
    /**
     * 查找激活的根分类
     */
    List<Category> findByParentIdIsNullAndIsActiveTrueOrderBySortOrderAsc();
    
    /**
     * 根据层级查找分类
     */
    List<Category> findByCategoryLevelOrderBySortOrderAsc(Integer categoryLevel);
    
    /**
     * 根据层级查找激活的分类
     */
    List<Category> findByCategoryLevelAndIsActiveTrueOrderBySortOrderAsc(Integer categoryLevel);
    
    /**
     * 查找叶子分类
     */
    List<Category> findByIsLeafTrueAndIsActiveTrueOrderBySortOrderAsc();
    
    /**
     * 查找推荐分类
     */
    List<Category> findByIsFeaturedTrueAndIsActiveTrueOrderBySortOrderAsc();
    
    /**
     * 根据分类状态查找分类
     */
    Page<Category> findByIsActiveOrderBySortOrderAsc(Boolean isActive, Pageable pageable);
    
    /**
     * 根据名称模糊查询分类
     */
    List<Category> findByNameContainingIgnoreCaseAndIsActiveTrueOrderByNameAsc(String name);
    
    /**
     * 根据描述模糊查询分类
     */
    List<Category> findByDescriptionContainingIgnoreCaseAndIsActiveTrueOrderByNameAsc(String description);
    
    /**
     * 多条件搜索分类
     */
    @Query("SELECT c FROM Category c WHERE " +
           "(:keyword IS NULL OR c.name LIKE %:keyword% OR c.description LIKE %:keyword% OR c.code LIKE %:keyword%) AND " +
           "(:parentId IS NULL OR c.parentId = :parentId) AND " +
           "(:categoryLevel IS NULL OR c.categoryLevel = :categoryLevel) AND " +
           "(:isActive IS NULL OR c.isActive = :isActive) AND " +
           "(:isFeatured IS NULL OR c.isFeatured = :isFeatured) AND " +
           "(:isLeaf IS NULL OR c.isLeaf = :isLeaf) " +
           "ORDER BY c.sortOrder ASC")
    Page<Category> searchCategories(@Param("keyword") String keyword,
                                   @Param("parentId") Long parentId,
                                   @Param("categoryLevel") Integer categoryLevel,
                                   @Param("isActive") Boolean isActive,
                                   @Param("isFeatured") Boolean isFeatured,
                                   @Param("isLeaf") Boolean isLeaf,
                                   Pageable pageable);
    
    /**
     * 统计分类总数
     */
    long countByIsActive(Boolean isActive);
    
    /**
     * 统计指定父分类下的子分类数量
     */
    long countByParentIdAndIsActive(Long parentId, Boolean isActive);
    
    /**
     * 统计指定层级的分类数量
     */
    long countByCategoryLevelAndIsActive(Integer categoryLevel, Boolean isActive);
    
    /**
     * 统计叶子分类数量
     */
    long countByIsLeafAndIsActive(Boolean isLeaf, Boolean isActive);
    
    /**
     * 统计推荐分类数量
     */
    long countByIsFeaturedAndIsActive(Boolean isFeatured, Boolean isActive);
    
    /**
     * 查找产品数量最多的分类
     */
    List<Category> findTop10ByIsActiveTrueOrderByProductCountDescSortOrderAsc();
    
    /**
     * 查找浏览量最多的分类
     */
    List<Category> findTop10ByIsActiveTrueOrderByViewCountDescSortOrderAsc();
    
    /**
     * 查找最大排序权重
     */
    @Query("SELECT COALESCE(MAX(c.sortOrder), 0) FROM Category c WHERE c.parentId = :parentId")
    Integer findMaxSortOrderByParentId(@Param("parentId") Long parentId);
    
    /**
     * 查找根分类的最大排序权重
     */
    @Query("SELECT COALESCE(MAX(c.sortOrder), 0) FROM Category c WHERE c.parentId IS NULL")
    Integer findMaxSortOrderForRootCategories();
    
    /**
     * 批量更新分类状态
     */
    @Query("UPDATE Category c SET c.isActive = :isActive WHERE c.id IN :ids")
    void batchUpdateStatus(@Param("ids") List<Long> ids, @Param("isActive") Boolean isActive);
    
    /**
     * 批量删除分类
     */
    void deleteByIdIn(List<Long> ids);
    
    /**
     * 检查是否存在子分类
     */
    boolean existsByParentId(Long parentId);
    
    /**
     * 检查是否存在激活的子分类
     */
    boolean existsByParentIdAndIsActive(Long parentId, Boolean isActive);
    
    /**
     * 获取分类树结构（递归查询）
     */
    @Query("SELECT c FROM Category c WHERE c.isActive = true ORDER BY c.categoryLevel ASC, c.sortOrder ASC")
    List<Category> findCategoryTree();
    
    /**
     * 根据分类路径查找分类
     */
    Optional<Category> findByCategoryPath(String categoryPath);
    
    /**
     * 根据分类标签查找分类
     */
    @Query("SELECT c FROM Category c WHERE c.categoryTags LIKE %:tag% AND c.isActive = true ORDER BY c.sortOrder ASC")
    List<Category> findByCategoryTagsContaining(@Param("tag") String tag);
    
    /**
     * 根据分类类型查找分类
     */
    List<Category> findByCategoryTypeAndIsActiveTrueOrderBySortOrderAsc(String categoryType);
    
    /**
     * 查找产品数量大于指定值的分类
     */
    List<Category> findByProductCountGreaterThanAndIsActiveTrueOrderByProductCountDesc(Integer productCount);
    
    /**
     * 查找浏览量大于指定值的分类
     */
    List<Category> findByViewCountGreaterThanAndIsActiveTrueOrderByViewCountDesc(Integer viewCount);
}