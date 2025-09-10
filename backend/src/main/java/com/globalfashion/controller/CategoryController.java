package com.globalfashion.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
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
import com.globalfashion.dto.request.BatchCategoryRequest;
import com.globalfashion.dto.request.CreateCategoryRequest;
import com.globalfashion.dto.request.UpdateCategoryRequest;
import com.globalfashion.dto.response.CategoryResponse;
import com.globalfashion.dto.response.CategoryStatisticsResponse;
import com.globalfashion.dto.response.CategoryTreeResponse;
import com.globalfashion.entity.Category;
import com.globalfashion.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * 分类管理控制器
 *
 * @author GlobalFashion
 */
@Slf4j
@RestController
@RequestMapping("/api/categories")
@Tag(name = "分类管理", description = "分类管理相关接口")
public class CategoryController {
    
    @Autowired
    private CategoryService categoryService;
    
    @PostMapping
    @Operation(summary = "创建分类", description = "创建新的分类")
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CreateCategoryRequest request) {
        log.info("创建分类: {}", request);
        
        Category category = Category.builder()
                .name(request.getName())
                .code(request.getCode())
                .description(request.getDescription())
                .parentId(request.getParentId())
                .iconUrl(request.getIconUrl())
                .coverImageUrl(request.getCoverImageUrl())
                .isActive(request.getIsActive())
                .isFeatured(request.getIsFeatured())
                .sortOrder(request.getSortOrder())
                .seoTitle(request.getSeoTitle())
                .seoDescription(request.getSeoDescription())
                .seoKeywords(request.getSeoKeywords())
                .nameEn(request.getNameEn())
                .descriptionEn(request.getDescriptionEn())
                .categoryTags(request.getCategoryTags())
                .categoryType(request.getCategoryType())
                .build();
        
        Category createdCategory = categoryService.createCategory(category);
        CategoryResponse response = CategoryResponse.fromEntity(createdCategory);
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}")
    @Operation(summary = "更新分类", description = "更新现有分类信息")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCategoryRequest request) {
        log.info("更新分类: id={}, request={}", id, request);
        
        Category category = categoryService.getCategoryById(id);
        
        // 更新分类信息
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setParentId(request.getParentId());
        category.setIconUrl(request.getIconUrl());
        category.setCoverImageUrl(request.getCoverImageUrl());
        category.setIsActive(request.getIsActive());
        category.setIsFeatured(request.getIsFeatured());
        category.setSortOrder(request.getSortOrder());
        category.setSeoTitle(request.getSeoTitle());
        category.setSeoDescription(request.getSeoDescription());
        category.setSeoKeywords(request.getSeoKeywords());
        category.setNameEn(request.getNameEn());
        category.setDescriptionEn(request.getDescriptionEn());
        category.setCategoryTags(request.getCategoryTags());
        category.setCategoryType(request.getCategoryType());
        
        Category updatedCategory = categoryService.updateCategory(category);
        CategoryResponse response = CategoryResponse.fromEntity(updatedCategory);
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/{id}")
    @Operation(summary = "删除分类", description = "删除指定分类")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        log.info("删除分类: id={}", id);
        
        categoryService.deleteCategory(id);
        return ResponseEntity.ok().build();
    }
    
    @DeleteMapping("/batch")
    @Operation(summary = "批量删除分类", description = "批量删除多个分类")
    public ResponseEntity<Void> batchDeleteCategories(@Valid @RequestBody BatchCategoryRequest request) {
        log.info("批量删除分类: count={}", request.getCategoryIds().size());
        
        categoryService.batchDeleteCategories(request.getCategoryIds());
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "获取分类详情", description = "根据ID获取分类详情")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        CategoryResponse response = CategoryResponse.fromEntity(category);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/code/{code}")
    @Operation(summary = "根据代码获取分类", description = "根据分类代码获取分类详情")
    public ResponseEntity<CategoryResponse> getCategoryByCode(@PathVariable String code) {
        Category category = categoryService.getCategoryByCode(code);
        CategoryResponse response = CategoryResponse.fromEntity(category);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    @Operation(summary = "分页查询分类", description = "分页获取分类列表")
    public ResponseEntity<Page<CategoryResponse>> getCategories(
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categories = categoryService.getCategories(pageable);
        Page<CategoryResponse> response = categories.map(CategoryResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/active")
    @Operation(summary = "获取激活分类", description = "获取所有激活的分类")
    public ResponseEntity<List<CategoryResponse>> getActiveCategories() {
        List<Category> categories = categoryService.getActiveCategories();
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/children/{parentId}")
    @Operation(summary = "获取子分类", description = "获取指定父分类下的子分类列表")
    public ResponseEntity<List<CategoryResponse>> getChildCategories(@PathVariable Long parentId) {
        List<Category> categories = categoryService.getChildCategories(parentId);
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/roots")
    @Operation(summary = "获取根分类", description = "获取所有根分类列表")
    public ResponseEntity<List<CategoryResponse>> getRootCategories() {
        List<Category> categories = categoryService.getRootCategories();
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/tree")
    @Operation(summary = "获取分类树", description = "获取完整的分类树结构")
    public ResponseEntity<List<CategoryTreeResponse>> getCategoryTree() {
        List<Category> categories = categoryService.getCategoryTree();
        List<CategoryTreeResponse> response = categories.stream()
                .map(CategoryTreeResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/level/{categoryLevel}")
    @Operation(summary = "按层级查询分类", description = "根据分类层级查询分类")
    public ResponseEntity<List<CategoryResponse>> getCategoriesByLevel(@PathVariable Integer categoryLevel) {
        List<Category> categories = categoryService.getCategoriesByLevel(categoryLevel);
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/leaf")
    @Operation(summary = "获取叶子分类", description = "获取所有叶子分类")
    public ResponseEntity<List<CategoryResponse>> getLeafCategories() {
        List<Category> categories = categoryService.getLeafCategories();
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/featured")
    @Operation(summary = "获取推荐分类", description = "获取所有推荐分类")
    public ResponseEntity<List<CategoryResponse>> getFeaturedCategories() {
        List<Category> categories = categoryService.getFeaturedCategories();
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/status/{isActive}")
    @Operation(summary = "按状态查询分类", description = "根据状态分页查询分类")
    public ResponseEntity<Page<CategoryResponse>> getCategoriesByStatus(
            @PathVariable Boolean isActive,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categories = categoryService.getCategoriesByStatus(isActive, pageable);
        Page<CategoryResponse> response = categories.map(CategoryResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search")
    @Operation(summary = "搜索分类", description = "根据条件搜索分类")
    public ResponseEntity<Page<CategoryResponse>> searchCategories(
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "父分类ID") @RequestParam(required = false) Long parentId,
            @Parameter(description = "分类层级") @RequestParam(required = false) Integer categoryLevel,
            @Parameter(description = "是否激活") @RequestParam(required = false) Boolean isActive,
            @Parameter(description = "是否为推荐分类") @RequestParam(required = false) Boolean isFeatured,
            @Parameter(description = "是否为叶子节点") @RequestParam(required = false) Boolean isLeaf,
            @Parameter(description = "页码，从0开始") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Category> categories = categoryService.searchCategories(
                keyword, parentId, categoryLevel, isActive, isFeatured, isLeaf, pageable);
        Page<CategoryResponse> response = categories.map(CategoryResponse::fromEntity);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/search/name")
    @Operation(summary = "按名称搜索分类", description = "根据名称模糊搜索分类")
    public ResponseEntity<List<CategoryResponse>> searchCategoriesByName(
            @Parameter(description = "搜索关键词") @RequestParam String name) {
        
        List<Category> categories = categoryService.searchCategoriesByName(name);
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/toggle-status")
    @Operation(summary = "切换分类状态", description = "启用或禁用分类")
    public ResponseEntity<Void> toggleCategoryStatus(
            @PathVariable Long id,
            @Parameter(description = "是否激活") @RequestParam Boolean isActive) {
        log.info("切换分类状态: id={}, isActive={}", id, isActive);
        
        categoryService.toggleCategoryStatus(id, isActive);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/batch/status")
    @Operation(summary = "批量更新分类状态", description = "批量更新多个分类的状态")
    public ResponseEntity<Void> batchUpdateCategoryStatus(
            @Valid @RequestBody BatchCategoryRequest request,
            @Parameter(description = "是否激活") @RequestParam Boolean isActive) {
        log.info("批量更新分类状态: count={}, isActive={}", request.getCategoryIds().size(), isActive);
        
        categoryService.batchUpdateCategoryStatus(request.getCategoryIds(), isActive);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{id}/featured")
    @Operation(summary = "设置推荐分类", description = "设置或取消推荐分类")
    public ResponseEntity<Void> setFeaturedCategory(
            @PathVariable Long id,
            @Parameter(description = "是否为推荐分类") @RequestParam Boolean isFeatured) {
        log.info("设置推荐分类: id={}, isFeatured={}", id, isFeatured);
        
        categoryService.setFeaturedCategory(id, isFeatured);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{id}/move")
    @Operation(summary = "移动分类", description = "将分类移动到新的父分类下")
    public ResponseEntity<Void> moveCategory(
            @PathVariable Long id,
            @Parameter(description = "新的父分类ID") @RequestParam(required = false) Long newParentId) {
        log.info("移动分类: categoryId={}, newParentId={}", id, newParentId);
        
        categoryService.moveCategory(id, newParentId);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/copy")
    @Operation(summary = "复制分类", description = "复制分类并创建新的分类")
    public ResponseEntity<CategoryResponse> copyCategory(
            @PathVariable Long id,
            @Parameter(description = "新分类代码") @RequestParam String newCode,
            @Parameter(description = "新分类名称") @RequestParam String newName) {
        log.info("复制分类: categoryId={}, newCode={}, newName={}", id, newCode, newName);
        
        Category copiedCategory = categoryService.copyCategory(id, newCode, newName);
        CategoryResponse response = CategoryResponse.fromEntity(copiedCategory);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{id}/build-path")
    @Operation(summary = "构建分类路径", description = "重新构建指定分类的路径")
    public ResponseEntity<Void> buildCategoryPath(@PathVariable Long id) {
        log.info("构建分类路径: id={}", id);
        
        categoryService.buildCategoryPath(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/rebuild-paths")
    @Operation(summary = "重建所有分类路径", description = "重新构建所有分类的路径")
    public ResponseEntity<Void> rebuildAllCategoryPaths() {
        log.info("重建所有分类路径");
        
        categoryService.rebuildAllCategoryPaths();
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/check/code-unique")
    @Operation(summary = "检查分类代码唯一性", description = "验证分类代码是否唯一")
    public ResponseEntity<Boolean> isCategoryCodeUnique(
            @Parameter(description = "分类代码") @RequestParam String code,
            @Parameter(description = "排除的分类ID") @RequestParam(required = false) Long excludeId) {
        
        boolean isUnique = categoryService.isCategoryCodeUnique(code, excludeId);
        return ResponseEntity.ok(isUnique);
    }
    
    @GetMapping("/check/name-unique")
    @Operation(summary = "检查分类名称唯一性", description = "验证分类名称是否唯一")
    public ResponseEntity<Boolean> isCategoryNameUnique(
            @Parameter(description = "分类名称") @RequestParam String name,
            @Parameter(description = "父分类ID") @RequestParam(required = false) Long parentId,
            @Parameter(description = "排除的分类ID") @RequestParam(required = false) Long excludeId) {
        
        boolean isUnique = categoryService.isCategoryNameUnique(name, parentId, excludeId);
        return ResponseEntity.ok(isUnique);
    }
    
    @GetMapping("/statistics")
    @Operation(summary = "获取分类统计", description = "获取分类相关统计信息")
    public ResponseEntity<CategoryStatisticsResponse> getCategoryStatistics() {
        Map<String, Object> statistics = categoryService.getCategoryStatistics();
        CategoryStatisticsResponse response = CategoryStatisticsResponse.fromMap(statistics);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/path")
    @Operation(summary = "获取分类路径", description = "获取分类的完整路径")
    public ResponseEntity<List<CategoryResponse>> getCategoryPath(@PathVariable Long id) {
        List<Category> path = categoryService.getCategoryPath(id);
        List<CategoryResponse> response = path.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/descendants")
    @Operation(summary = "获取分类后代", description = "获取分类的所有后代分类")
    public ResponseEntity<List<CategoryResponse>> getAllDescendants(@PathVariable Long id) {
        List<Category> descendants = categoryService.getAllDescendants(id);
        List<CategoryResponse> response = descendants.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{id}/sort-order")
    @Operation(summary = "更新分类排序", description = "更新分类的排序权重")
    public ResponseEntity<Void> updateCategorySortOrder(
            @PathVariable Long id,
            @Parameter(description = "排序权重") @RequestParam Integer sortOrder) {
        log.info("更新分类排序: categoryId={}, sortOrder={}", id, sortOrder);
        
        categoryService.updateCategorySortOrder(id, sortOrder);
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/reset-sort")
    @Operation(summary = "重置分类排序", description = "重置分类的排序顺序")
    public ResponseEntity<Void> resetCategorySort(@Valid @RequestBody BatchCategoryRequest request) {
        log.info("重置分类排序: count={}", request.getCategoryIds().size());
        
        categoryService.resetCategorySort(request.getCategoryIds());
        return ResponseEntity.ok().build();
    }
    
    @PutMapping("/{id}/product-count")
    @Operation(summary = "更新产品数量", description = "更新分类的产品数量")
    public ResponseEntity<Void> updateProductCount(
            @PathVariable Long id,
            @Parameter(description = "产品数量") @RequestParam Integer productCount) {
        log.info("更新产品数量: categoryId={}, productCount={}", id, productCount);
        
        categoryService.updateProductCount(id, productCount);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/increase-product-count")
    @Operation(summary = "增加产品数量", description = "增加分类的产品数量")
    public ResponseEntity<Void> increaseProductCount(@PathVariable Long id) {
        log.info("增加产品数量: categoryId={}", id);
        
        categoryService.increaseProductCount(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/decrease-product-count")
    @Operation(summary = "减少产品数量", description = "减少分类的产品数量")
    public ResponseEntity<Void> decreaseProductCount(@PathVariable Long id) {
        log.info("减少产品数量: categoryId={}", id);
        
        categoryService.decreaseProductCount(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/increase-view-count")
    @Operation(summary = "增加浏览量", description = "增加分类的浏览量")
    public ResponseEntity<Void> increaseViewCount(@PathVariable Long id) {
        log.info("增加浏览量: categoryId={}", id);
        
        categoryService.increaseViewCount(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{id}/sync-children-count")
    @Operation(summary = "同步子分类数量", description = "同步指定分类的子分类数量")
    public ResponseEntity<Void> syncChildrenCount(@PathVariable Long id) {
        log.info("同步子分类数量: categoryId={}", id);
        
        categoryService.syncChildrenCount(id);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/sync-all-children-counts")
    @Operation(summary = "同步所有子分类数量", description = "同步所有分类的子分类数量")
    public ResponseEntity<Void> syncAllChildrenCounts() {
        log.info("同步所有子分类数量");
        
        categoryService.syncAllChildrenCounts();
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/popular")
    @Operation(summary = "获取热门分类", description = "获取产品数量最多的分类")
    public ResponseEntity<List<CategoryResponse>> getPopularCategories(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") int limit) {
        
        List<Category> categories = categoryService.getPopularCategories(limit);
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/popular/views")
    @Operation(summary = "获取热门分类（按浏览量）", description = "获取浏览量最多的分类")
    public ResponseEntity<List<CategoryResponse>> getPopularCategoriesByViews(
            @Parameter(description = "限制数量") @RequestParam(defaultValue = "10") int limit) {
        
        List<Category> categories = categoryService.getPopularCategoriesByViews(limit);
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/tag/{tag}")
    @Operation(summary = "按标签搜索分类", description = "根据标签搜索分类")
    public ResponseEntity<List<CategoryResponse>> getCategoriesByTag(@PathVariable String tag) {
        List<Category> categories = categoryService.getCategoriesByTag(tag);
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/type/{categoryType}")
    @Operation(summary = "按类型获取分类", description = "根据分类类型获取分类")
    public ResponseEntity<List<CategoryResponse>> getCategoriesByType(@PathVariable String categoryType) {
        List<Category> categories = categoryService.getCategoriesByType(categoryType);
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/with-products")
    @Operation(summary = "获取有产品的分类", description = "获取产品数量大于指定值的分类")
    public ResponseEntity<List<CategoryResponse>> getCategoriesWithProducts(
            @Parameter(description = "最小产品数量") @RequestParam(defaultValue = "0") Integer minProductCount) {
        
        List<Category> categories = categoryService.getCategoriesWithProducts(minProductCount);
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/high-views")
    @Operation(summary = "获取高浏览量分类", description = "获取浏览量大于指定值的分类")
    public ResponseEntity<List<CategoryResponse>> getHighViewCategories(
            @Parameter(description = "最小浏览量") @RequestParam(defaultValue = "0") Integer minViewCount) {
        
        List<Category> categories = categoryService.getHighViewCategories(minViewCount);
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/import")
    @Operation(summary = "导入分类", description = "批量导入分类")
    public ResponseEntity<Void> importCategories(@Valid @RequestBody List<Category> categories) {
        log.info("导入分类: count={}", categories.size());
        
        categoryService.importCategories(categories);
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/export")
    @Operation(summary = "导出分类", description = "导出指定的分类")
    public ResponseEntity<List<CategoryResponse>> exportCategories(@Valid @RequestBody BatchCategoryRequest request) {
        log.info("导出分类: count={}", request.getCategoryIds().size());
        
        List<Category> categories = categoryService.exportCategories(request.getCategoryIds());
        List<CategoryResponse> response = categories.stream()
                .map(CategoryResponse::fromEntity)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{id}/can-delete")
    @Operation(summary = "检查是否可删除", description = "检查分类是否可以删除")
    public ResponseEntity<Boolean> canDeleteCategory(@PathVariable Long id) {
        boolean canDelete = categoryService.canDeleteCategory(id);
        return ResponseEntity.ok(canDelete);
    }
    
    @GetMapping("/{id}/has-children")
    @Operation(summary = "检查是否有子分类", description = "检查分类是否有子分类")
    public ResponseEntity<Boolean> hasChildCategories(@PathVariable Long id) {
        boolean hasChildren = categoryService.hasChildCategories(id);
        return ResponseEntity.ok(hasChildren);
    }
    
    @GetMapping("/{id}/has-products")
    @Operation(summary = "检查是否有产品", description = "检查分类是否有关联产品")
    public ResponseEntity<Boolean> hasProducts(@PathVariable Long id) {
        boolean hasProducts = categoryService.hasProducts(id);
        return ResponseEntity.ok(hasProducts);
    }
    
    @GetMapping("/{id}/depth")
    @Operation(summary = "获取分类深度", description = "获取分类的层级深度")
    public ResponseEntity<Integer> getCategoryDepth(@PathVariable Long id) {
        Integer depth = categoryService.getCategoryDepth(id);
        return ResponseEntity.ok(depth);
    }
}