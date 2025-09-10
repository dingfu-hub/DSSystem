package com.globalfashion.service.impl;

import java.util.ArrayList;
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
import com.globalfashion.entity.Category;
import com.globalfashion.repository.CategoryRepository;
import com.globalfashion.service.CategoryService;

import lombok.extern.slf4j.Slf4j;

/**
 * 分类服务实现类
 *
 * @author GlobalFashion
 */
@Slf4j
@Service
@Transactional
public class CategoryServiceImpl implements CategoryService {
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    @Override
    public Category createCategory(Category category) {
        log.info("创建分类: name={}, code={}", category.getName(), category.getCode());
        
        // 验证分类代码唯一性
        if (!isCategoryCodeUnique(category.getCode(), null)) {
            throw new BusinessException("分类代码已存在: " + category.getCode());
        }
        
        // 验证分类名称唯一性
        if (!isCategoryNameUnique(category.getName(), category.getParentId(), null)) {
            throw new BusinessException("同一父分类下分类名称已存在: " + category.getName());
        }
        
        // 设置默认值
        if (category.getSortOrder() == null) {
            category.setSortOrder(getNextSortOrder(category.getParentId()));
        }
        
        // 如果有父分类，需要验证父分类存在并更新相关信息
        if (category.getParentId() != null) {
            Category parent = getCategoryById(category.getParentId());
            
            // 计算分类层级
            category.setCategoryLevel(parent.getCategoryLevel() + 1);
            
            // 更新父分类的叶子状态
            if (parent.getIsLeaf()) {
                parent.setIsLeaf(false);
                categoryRepository.save(parent);
            }
        }
        
        Category savedCategory = categoryRepository.save(category);
        
        // 构建分类路径
        buildCategoryPath(savedCategory.getId());
        
        // 更新父分类的子分类数量
        if (category.getParentId() != null) {
            syncChildrenCount(category.getParentId());
        }
        
        log.info("分类创建成功: id={}, name={}", savedCategory.getId(), savedCategory.getName());
        return savedCategory;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在: " + id));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Category getCategoryByCode(String code) {
        return categoryRepository.findByCode(code)
                .orElseThrow(() -> new BusinessException("分类代码不存在: " + code));
    }
    
    @Override
    @Transactional(readOnly = true)
    public Category getCategoryByName(String name) {
        return categoryRepository.findByName(name)
                .orElseThrow(() -> new BusinessException("分类名称不存在: " + name));
    }
    
    @Override
    public Category updateCategory(Category category) {
        log.info("更新分类: id={}, name={}, code={}", category.getId(), category.getName(), category.getCode());
        
        Category existingCategory = getCategoryById(category.getId());
        
        // 验证分类名称唯一性
        if (!isCategoryNameUnique(category.getName(), category.getParentId(), category.getId())) {
            throw new BusinessException("同一父分类下分类名称已存在: " + category.getName());
        }
        
        // 检查是否修改了父分类
        Long oldParentId = existingCategory.getParentId();
        Long newParentId = category.getParentId();
        
        // 如果修改了父分类，需要验证新父分类
        if (!java.util.Objects.equals(oldParentId, newParentId)) {
            // 不能将分类移动到自己或自己的子分类下
            if (newParentId != null && isDescendantOf(newParentId, category.getId())) {
                throw new BusinessException("不能将分类移动到自己或子分类下");
            }
            
            // 重新计算层级
            if (newParentId != null) {
                Category newParent = getCategoryById(newParentId);
                category.setCategoryLevel(newParent.getCategoryLevel() + 1);
            } else {
                category.setCategoryLevel(1);
            }
        }
        
        Category updatedCategory = categoryRepository.save(category);
        
        // 如果父分类发生变化，需要更新相关信息
        if (!java.util.Objects.equals(oldParentId, newParentId)) {
            // 更新旧父分类的子分类数量和叶子状态
            if (oldParentId != null) {
                syncChildrenCount(oldParentId);
                updateParentLeafStatus(oldParentId);
            }
            
            // 更新新父分类的子分类数量和叶子状态
            if (newParentId != null) {
                syncChildrenCount(newParentId);
                updateParentLeafStatus(newParentId);
            }
            
            // 重新构建分类路径（包括所有子分类）
            buildCategoryPath(updatedCategory.getId());
            rebuildDescendantPaths(updatedCategory.getId());
        }
        
        return updatedCategory;
    }
    
    @Override
    public void deleteCategory(Long id) {
        log.info("删除分类: id={}", id);
        
        Category category = getCategoryById(id);
        
        // 检查是否可以删除
        if (!canDeleteCategory(id)) {
            throw new BusinessException("分类有子分类或关联产品，无法删除");
        }
        
        categoryRepository.deleteById(id);
        
        // 更新父分类的子分类数量和叶子状态
        if (category.getParentId() != null) {
            syncChildrenCount(category.getParentId());
            updateParentLeafStatus(category.getParentId());
        }
        
        log.info("分类删除成功: id={}", id);
    }
    
    @Override
    public void batchDeleteCategories(List<Long> ids) {
        log.info("批量删除分类: count={}", ids.size());
        
        for (Long id : ids) {
            deleteCategory(id);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Category> getCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getActiveCategories() {
        return categoryRepository.findByParentIdIsNullAndIsActiveTrueOrderBySortOrderAsc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getChildCategories(Long parentId) {
        return categoryRepository.findByParentIdAndIsActiveTrueOrderBySortOrderAsc(parentId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getRootCategories() {
        return categoryRepository.findByParentIdIsNullAndIsActiveTrueOrderBySortOrderAsc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getCategoryTree() {
        List<Category> allCategories = categoryRepository.findCategoryTree();
        return buildTree(allCategories);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getCategoriesByLevel(Integer categoryLevel) {
        return categoryRepository.findByCategoryLevelAndIsActiveTrueOrderBySortOrderAsc(categoryLevel);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getLeafCategories() {
        return categoryRepository.findByIsLeafTrueAndIsActiveTrueOrderBySortOrderAsc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getFeaturedCategories() {
        return categoryRepository.findByIsFeaturedTrueAndIsActiveTrueOrderBySortOrderAsc();
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Category> getCategoriesByStatus(Boolean isActive, Pageable pageable) {
        return categoryRepository.findByIsActiveOrderBySortOrderAsc(isActive, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<Category> searchCategories(String keyword,
                                          Long parentId,
                                          Integer categoryLevel,
                                          Boolean isActive,
                                          Boolean isFeatured,
                                          Boolean isLeaf,
                                          Pageable pageable) {
        return categoryRepository.searchCategories(keyword, parentId, categoryLevel, isActive, isFeatured, isLeaf, pageable);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> searchCategoriesByName(String name) {
        return categoryRepository.findByNameContainingIgnoreCaseAndIsActiveTrueOrderByNameAsc(name);
    }
    
    @Override
    public void toggleCategoryStatus(Long id, Boolean isActive) {
        log.info("切换分类状态: id={}, isActive={}", id, isActive);
        
        Category category = getCategoryById(id);
        category.setIsActive(isActive);
        categoryRepository.save(category);
        
        // 如果禁用分类，同时禁用所有子分类
        if (!isActive) {
            disableAllDescendants(id);
        }
    }
    
    @Override
    public void batchUpdateCategoryStatus(List<Long> ids, Boolean isActive) {
        log.info("批量更新分类状态: count={}, isActive={}", ids.size(), isActive);
        
        categoryRepository.batchUpdateStatus(ids, isActive);
        
        // 如果禁用分类，同时禁用所有子分类
        if (!isActive) {
            for (Long id : ids) {
                disableAllDescendants(id);
            }
        }
    }
    
    @Override
    public void setFeaturedCategory(Long id, Boolean isFeatured) {
        log.info("设置推荐分类: id={}, isFeatured={}", id, isFeatured);
        
        Category category = getCategoryById(id);
        category.setIsFeatured(isFeatured);
        categoryRepository.save(category);
    }
    
    @Override
    public void moveCategory(Long categoryId, Long newParentId) {
        log.info("移动分类: categoryId={}, newParentId={}", categoryId, newParentId);
        
        Category category = getCategoryById(categoryId);
        Long oldParentId = category.getParentId();
        
        // 验证新父分类
        if (newParentId != null) {
            if (isDescendantOf(newParentId, categoryId)) {
                throw new BusinessException("不能将分类移动到自己或子分类下");
            }
            
            Category newParent = getCategoryById(newParentId);
            category.setCategoryLevel(newParent.getCategoryLevel() + 1);
        } else {
            category.setCategoryLevel(1);
        }
        
        category.setParentId(newParentId);
        categoryRepository.save(category);
        
        // 更新旧父分类的子分类数量和叶子状态
        if (oldParentId != null) {
            syncChildrenCount(oldParentId);
            updateParentLeafStatus(oldParentId);
        }
        
        // 更新新父分类的子分类数量和叶子状态
        if (newParentId != null) {
            syncChildrenCount(newParentId);
            updateParentLeafStatus(newParentId);
        }
        
        // 重新构建分类路径（包括所有子分类）
        buildCategoryPath(categoryId);
        rebuildDescendantPaths(categoryId);
    }
    
    @Override
    public Category copyCategory(Long categoryId, String newCode, String newName) {
        log.info("复制分类: categoryId={}, newCode={}, newName={}", categoryId, newCode, newName);
        
        Category original = getCategoryById(categoryId);
        
        Category copy = Category.builder()
                .name(newName)
                .code(newCode)
                .description(original.getDescription() + " (复制)")
                .parentId(original.getParentId())
                .categoryLevel(original.getCategoryLevel())
                .iconUrl(original.getIconUrl())
                .coverImageUrl(original.getCoverImageUrl())
                .isActive(true)
                .isFeatured(false)
                .isLeaf(true)
                .sortOrder(getNextSortOrder(original.getParentId()))
                .productCount(0)
                .childrenCount(0)
                .viewCount(0)
                .seoTitle(original.getSeoTitle())
                .seoDescription(original.getSeoDescription())
                .seoKeywords(original.getSeoKeywords())
                .nameEn(original.getNameEn())
                .descriptionEn(original.getDescriptionEn())
                .categoryTags(original.getCategoryTags())
                .categoryType(original.getCategoryType())
                .build();
        
        return createCategory(copy);
    }
    
    @Override
    public void buildCategoryPath(Long categoryId) {
        Category category = getCategoryById(categoryId);
        category.buildCategoryPath();
        categoryRepository.save(category);
    }
    
    @Override
    public void rebuildAllCategoryPaths() {
        log.info("重新构建所有分类路径");
        
        List<Category> allCategories = categoryRepository.findAll();
        for (Category category : allCategories) {
            category.buildCategoryPath();
        }
        categoryRepository.saveAll(allCategories);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isCategoryCodeUnique(String code, Long excludeId) {
        if (excludeId == null) {
            return !categoryRepository.existsByCode(code);
        } else {
            return !categoryRepository.existsByCodeAndIdNot(code, excludeId);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean isCategoryNameUnique(String name, Long parentId, Long excludeId) {
        if (excludeId == null) {
            return !categoryRepository.existsByNameAndParentId(name, parentId);
        } else {
            return !categoryRepository.existsByNameAndParentIdAndIdNot(name, parentId, excludeId);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getCategoryStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        statistics.put("totalCount", categoryRepository.countByIsActive(true));
        statistics.put("rootCount", categoryRepository.countByParentIdAndIsActive(null, true));
        statistics.put("leafCount", categoryRepository.countByIsLeafAndIsActive(true, true));
        statistics.put("featuredCount", categoryRepository.countByIsFeaturedAndIsActive(true, true));
        
        // 按层级统计
        for (int level = 1; level <= 5; level++) {
            long count = categoryRepository.countByCategoryLevelAndIsActive(level, true);
            statistics.put("level" + level + "Count", count);
        }
        
        return statistics;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getCategoryPath(Long categoryId) {
        List<Category> path = new ArrayList<>();
        Category current = getCategoryById(categoryId);
        
        while (current != null) {
            path.add(0, current);
            if (current.getParentId() != null) {
                current = getCategoryById(current.getParentId());
            } else {
                break;
            }
        }
        
        return path;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getAllDescendants(Long categoryId) {
        List<Category> descendants = new ArrayList<>();
        collectDescendants(categoryId, descendants);
        return descendants;
    }
    
    @Override
    public void updateCategorySortOrder(Long categoryId, Integer sortOrder) {
        log.info("更新分类排序: categoryId={}, sortOrder={}", categoryId, sortOrder);
        
        Category category = getCategoryById(categoryId);
        category.setSortOrder(sortOrder);
        categoryRepository.save(category);
    }
    
    @Override
    public void resetCategorySort(List<Long> categoryIds) {
        log.info("重置分类排序: count={}", categoryIds.size());
        
        for (int i = 0; i < categoryIds.size(); i++) {
            updateCategorySortOrder(categoryIds.get(i), i * 10);
        }
    }
    
    @Override
    public void updateProductCount(Long categoryId, Integer productCount) {
        Category category = getCategoryById(categoryId);
        category.setProductCount(productCount);
        categoryRepository.save(category);
    }
    
    @Override
    public void increaseProductCount(Long categoryId) {
        Category category = getCategoryById(categoryId);
        category.increaseProductCount();
        categoryRepository.save(category);
    }
    
    @Override
    public void decreaseProductCount(Long categoryId) {
        Category category = getCategoryById(categoryId);
        category.decreaseProductCount();
        categoryRepository.save(category);
    }
    
    @Override
    public void updateViewCount(Long categoryId, Integer viewCount) {
        Category category = getCategoryById(categoryId);
        category.setViewCount(viewCount);
        categoryRepository.save(category);
    }
    
    @Override
    public void increaseViewCount(Long categoryId) {
        Category category = getCategoryById(categoryId);
        Integer currentCount = category.getViewCount() == null ? 0 : category.getViewCount();
        category.setViewCount(currentCount + 1);
        categoryRepository.save(category);
    }
    
    @Override
    public void syncChildrenCount(Long categoryId) {
        Category category = getCategoryById(categoryId);
        long childCount = categoryRepository.countByParentIdAndIsActive(categoryId, true);
        category.setChildrenCount((int) childCount);
        categoryRepository.save(category);
    }
    
    @Override
    public void syncAllChildrenCounts() {
        log.info("同步所有分类的子分类数量");
        
        List<Category> allCategories = categoryRepository.findAll();
        for (Category category : allCategories) {
            syncChildrenCount(category.getId());
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getPopularCategories(int limit) {
        return categoryRepository.findTop10ByIsActiveTrueOrderByProductCountDescSortOrderAsc()
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getPopularCategoriesByViews(int limit) {
        return categoryRepository.findTop10ByIsActiveTrueOrderByViewCountDescSortOrderAsc()
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getCategoriesByTag(String tag) {
        return categoryRepository.findByCategoryTagsContaining(tag);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getCategoriesByType(String categoryType) {
        return categoryRepository.findByCategoryTypeAndIsActiveTrueOrderBySortOrderAsc(categoryType);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getCategoriesWithProducts(Integer minProductCount) {
        return categoryRepository.findByProductCountGreaterThanAndIsActiveTrueOrderByProductCountDesc(minProductCount);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> getHighViewCategories(Integer minViewCount) {
        return categoryRepository.findByViewCountGreaterThanAndIsActiveTrueOrderByViewCountDesc(minViewCount);
    }
    
    @Override
    public void importCategories(List<Category> categories) {
        log.info("导入分类: count={}", categories.size());
        
        for (Category category : categories) {
            try {
                createCategory(category);
            } catch (Exception e) {
                log.warn("导入分类失败: {}, error: {}", category.getCode(), e.getMessage());
            }
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<Category> exportCategories(List<Long> categoryIds) {
        return categoryRepository.findAllById(categoryIds);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean canDeleteCategory(Long categoryId) {
        return !hasChildCategories(categoryId) && !hasProducts(categoryId);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasChildCategories(Long categoryId) {
        return categoryRepository.existsByParentIdAndIsActive(categoryId, true);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean hasProducts(Long categoryId) {
        Category category = getCategoryById(categoryId);
        return category.getProductCount() != null && category.getProductCount() > 0;
    }
    
    @Override
    @Transactional(readOnly = true)
    public Integer getCategoryDepth(Long categoryId) {
        List<Category> path = getCategoryPath(categoryId);
        return path.size();
    }
    
    /**
     * 获取下一个排序序号
     */
    private Integer getNextSortOrder(Long parentId) {
        if (parentId == null) {
            return categoryRepository.findMaxSortOrderForRootCategories() + 10;
        } else {
            return categoryRepository.findMaxSortOrderByParentId(parentId) + 10;
        }
    }
    
    /**
     * 检查是否为后代分类
     */
    private boolean isDescendantOf(Long descendantId, Long ancestorId) {
        if (descendantId.equals(ancestorId)) {
            return true;
        }
        
        Category descendant = getCategoryById(descendantId);
        if (descendant.getParentId() == null) {
            return false;
        }
        
        return isDescendantOf(descendant.getParentId(), ancestorId);
    }
    
    /**
     * 更新父分类的叶子状态
     */
    private void updateParentLeafStatus(Long parentId) {
        Category parent = getCategoryById(parentId);
        boolean hasChildren = categoryRepository.existsByParentIdAndIsActive(parentId, true);
        parent.setIsLeaf(!hasChildren);
        categoryRepository.save(parent);
    }
    
    /**
     * 重新构建后代分类的路径
     */
    private void rebuildDescendantPaths(Long categoryId) {
        List<Category> children = categoryRepository.findByParentIdAndIsActiveTrueOrderBySortOrderAsc(categoryId);
        for (Category child : children) {
            buildCategoryPath(child.getId());
            rebuildDescendantPaths(child.getId());
        }
    }
    
    /**
     * 禁用所有后代分类
     */
    private void disableAllDescendants(Long categoryId) {
        List<Category> children = categoryRepository.findByParentIdOrderBySortOrderAsc(categoryId);
        for (Category child : children) {
            child.setIsActive(false);
            categoryRepository.save(child);
            disableAllDescendants(child.getId());
        }
    }
    
    /**
     * 收集所有后代分类
     */
    private void collectDescendants(Long categoryId, List<Category> descendants) {
        List<Category> children = categoryRepository.findByParentIdAndIsActiveTrueOrderBySortOrderAsc(categoryId);
        for (Category child : children) {
            descendants.add(child);
            collectDescendants(child.getId(), descendants);
        }
    }
    
    /**
     * 构建分类树
     */
    private List<Category> buildTree(List<Category> allCategories) {
        Map<Long, Category> categoryMap = allCategories.stream()
                .collect(Collectors.toMap(Category::getId, category -> category));
        
        List<Category> rootCategories = new ArrayList<>();
        
        for (Category category : allCategories) {
            if (category.getParentId() == null) {
                rootCategories.add(category);
            } else {
                Category parent = categoryMap.get(category.getParentId());
                if (parent != null) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(category);
                }
            }
        }
        
        return rootCategories;
    }
}