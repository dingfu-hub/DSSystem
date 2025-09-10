package com.globalfashion.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.entity.Category;

/**
 * 分类服务接口
 *
 * @author GlobalFashion
 */
public interface CategoryService {
    
    /**
     * 创建分类
     */
    Category createCategory(Category category);
    
    /**
     * 根据ID获取分类
     */
    Category getCategoryById(Long id);
    
    /**
     * 根据代码获取分类
     */
    Category getCategoryByCode(String code);
    
    /**
     * 根据名称获取分类
     */
    Category getCategoryByName(String name);
    
    /**
     * 更新分类
     */
    Category updateCategory(Category category);
    
    /**
     * 删除分类
     */
    void deleteCategory(Long id);
    
    /**
     * 批量删除分类
     */
    void batchDeleteCategories(List<Long> ids);
    
    /**
     * 分页查询分类
     */
    Page<Category> getCategories(Pageable pageable);
    
    /**
     * 获取所有激活的分类
     */
    List<Category> getActiveCategories();
    
    /**
     * 根据父分类ID获取子分类
     */
    List<Category> getChildCategories(Long parentId);
    
    /**
     * 获取根分类列表
     */
    List<Category> getRootCategories();
    
    /**
     * 获取分类树结构
     */
    List<Category> getCategoryTree();
    
    /**
     * 根据层级获取分类
     */
    List<Category> getCategoriesByLevel(Integer categoryLevel);
    
    /**
     * 获取叶子分类
     */
    List<Category> getLeafCategories();
    
    /**
     * 获取推荐分类
     */
    List<Category> getFeaturedCategories();
    
    /**
     * 根据状态查询分类
     */
    Page<Category> getCategoriesByStatus(Boolean isActive, Pageable pageable);
    
    /**
     * 搜索分类
     */
    Page<Category> searchCategories(String keyword,
                                   Long parentId,
                                   Integer categoryLevel,
                                   Boolean isActive,
                                   Boolean isFeatured,
                                   Boolean isLeaf,
                                   Pageable pageable);
    
    /**
     * 根据名称模糊搜索分类
     */
    List<Category> searchCategoriesByName(String name);
    
    /**
     * 启用/禁用分类
     */
    void toggleCategoryStatus(Long id, Boolean isActive);
    
    /**
     * 批量更新分类状态
     */
    void batchUpdateCategoryStatus(List<Long> ids, Boolean isActive);
    
    /**
     * 设置推荐分类
     */
    void setFeaturedCategory(Long id, Boolean isFeatured);
    
    /**
     * 移动分类到新的父分类下
     */
    void moveCategory(Long categoryId, Long newParentId);
    
    /**
     * 复制分类
     */
    Category copyCategory(Long categoryId, String newCode, String newName);
    
    /**
     * 构建分类路径
     */
    void buildCategoryPath(Long categoryId);
    
    /**
     * 重新构建所有分类路径
     */
    void rebuildAllCategoryPaths();
    
    /**
     * 验证分类代码唯一性
     */
    boolean isCategoryCodeUnique(String code, Long excludeId);
    
    /**
     * 验证分类名称唯一性
     */
    boolean isCategoryNameUnique(String name, Long parentId, Long excludeId);
    
    /**
     * 获取分类统计信息
     */
    Map<String, Object> getCategoryStatistics();
    
    /**
     * 获取分类的完整路径
     */
    List<Category> getCategoryPath(Long categoryId);
    
    /**
     * 获取分类的所有后代
     */
    List<Category> getAllDescendants(Long categoryId);
    
    /**
     * 更新分类排序
     */
    void updateCategorySortOrder(Long categoryId, Integer sortOrder);
    
    /**
     * 重置分类排序
     */
    void resetCategorySort(List<Long> categoryIds);
    
    /**
     * 更新产品数量
     */
    void updateProductCount(Long categoryId, Integer productCount);
    
    /**
     * 增加产品数量
     */
    void increaseProductCount(Long categoryId);
    
    /**
     * 减少产品数量
     */
    void decreaseProductCount(Long categoryId);
    
    /**
     * 更新浏览量
     */
    void updateViewCount(Long categoryId, Integer viewCount);
    
    /**
     * 增加浏览量
     */
    void increaseViewCount(Long categoryId);
    
    /**
     * 同步子分类数量
     */
    void syncChildrenCount(Long categoryId);
    
    /**
     * 同步所有分类的子分类数量
     */
    void syncAllChildrenCounts();
    
    /**
     * 获取热门分类
     */
    List<Category> getPopularCategories(int limit);
    
    /**
     * 获取热门分类（按浏览量）
     */
    List<Category> getPopularCategoriesByViews(int limit);
    
    /**
     * 根据标签搜索分类
     */
    List<Category> getCategoriesByTag(String tag);
    
    /**
     * 根据类型获取分类
     */
    List<Category> getCategoriesByType(String categoryType);
    
    /**
     * 获取有产品的分类
     */
    List<Category> getCategoriesWithProducts(Integer minProductCount);
    
    /**
     * 获取高浏览量分类
     */
    List<Category> getHighViewCategories(Integer minViewCount);
    
    /**
     * 导入分类
     */
    void importCategories(List<Category> categories);
    
    /**
     * 导出分类
     */
    List<Category> exportCategories(List<Long> categoryIds);
    
    /**
     * 检查分类是否可以删除
     */
    boolean canDeleteCategory(Long categoryId);
    
    /**
     * 检查分类是否有子分类
     */
    boolean hasChildCategories(Long categoryId);
    
    /**
     * 检查分类是否有产品
     */
    boolean hasProducts(Long categoryId);
    
    /**
     * 获取分类的层级深度
     */
    Integer getCategoryDepth(Long categoryId);
}