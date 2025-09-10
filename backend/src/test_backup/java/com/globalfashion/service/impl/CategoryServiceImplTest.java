package com.globalfashion.service.impl;

import com.globalfashion.entity.Category;
import com.globalfashion.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * CategoryServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category testRootCategory;
    private Category testChildCategory;

    @BeforeEach
    void setUp() {
        testRootCategory = Category.builder()
                .id(1L)
                .name("服装")
                .description("服装类商品")
                .parentId(null)
                .level(1)
                .sortOrder(1)
                .isActive(true)
                .productCount(100L)
                .createdAt(LocalDateTime.now())
                .build();

        testChildCategory = Category.builder()
                .id(2L)
                .name("男装")
                .description("男性服装")
                .parentId(1L)
                .level(2)
                .sortOrder(1)
                .isActive(true)
                .productCount(50L)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void testCreateCategory_RootCategory_Success() {
        // Given
        when(categoryRepository.existsByNameAndParentId("服装", null)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(testRootCategory);

        // When
        Category result = categoryService.createCategory(testRootCategory);

        // Then
        assertNotNull(result);
        assertEquals("服装", result.getName());
        assertEquals(1, result.getLevel());
        assertNull(result.getParentId());
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testCreateCategory_ChildCategory_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));
        when(categoryRepository.existsByNameAndParentId("男装", 1L)).thenReturn(false);
        when(categoryRepository.save(any(Category.class))).thenReturn(testChildCategory);

        // When
        Category result = categoryService.createCategory(testChildCategory);

        // Then
        assertNotNull(result);
        assertEquals("男装", result.getName());
        assertEquals(2, result.getLevel());
        assertEquals(1L, result.getParentId());
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testCreateCategory_DuplicateName_ThrowsException() {
        // Given
        when(categoryRepository.existsByNameAndParentId("服装", null)).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> categoryService.createCategory(testRootCategory));
        assertTrue(exception.getMessage().contains("分类名称已存在"));
        
        verify(categoryRepository, never()).save(any());
    }

    @Test
    void testGetCategoryById_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));

        // When
        Optional<Category> result = categoryService.getCategoryById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("服装", result.get().getName());
        verify(categoryRepository).findById(1L);
    }

    @Test
    void testUpdateCategory_Success() {
        // Given
        Category updatedCategory = Category.builder()
                .name("服装更新")
                .description("更新的描述")
                .build();
                
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(testRootCategory);

        // When
        Category result = categoryService.updateCategory(1L, updatedCategory);

        // Then
        assertNotNull(result);
        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testDeleteCategory_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));
        when(categoryRepository.existsByParentId(1L)).thenReturn(false);

        // When
        categoryService.deleteCategory(1L);

        // Then
        verify(categoryRepository).findById(1L);
        verify(categoryRepository).delete(testRootCategory);
    }

    @Test
    void testDeleteCategory_HasChildren_ThrowsException() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));
        when(categoryRepository.existsByParentId(1L)).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> categoryService.deleteCategory(1L));
        assertTrue(exception.getMessage().contains("存在子分类，无法删除"));
        
        verify(categoryRepository, never()).delete(any());
    }

    @Test
    void testGetRootCategories_Success() {
        // Given
        when(categoryRepository.findByParentIdIsNullAndIsActiveTrueOrderBySortOrderAsc())
                .thenReturn(Arrays.asList(testRootCategory));

        // When
        List<Category> result = categoryService.getRootCategories();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("服装", result.get(0).getName());
        verify(categoryRepository).findByParentIdIsNullAndIsActiveTrueOrderBySortOrderAsc();
    }

    @Test
    void testGetChildCategories_Success() {
        // Given
        when(categoryRepository.findByParentIdAndIsActiveTrueOrderBySortOrderAsc(1L))
                .thenReturn(Arrays.asList(testChildCategory));

        // When
        List<Category> result = categoryService.getChildCategories(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("男装", result.get(0).getName());
        verify(categoryRepository).findByParentIdAndIsActiveTrueOrderBySortOrderAsc(1L);
    }

    @Test
    void testGetCategoryTree_Success() {
        // Given
        when(categoryRepository.findByParentIdIsNullAndIsActiveTrueOrderBySortOrderAsc())
                .thenReturn(Arrays.asList(testRootCategory));
        when(categoryRepository.findByParentIdAndIsActiveTrueOrderBySortOrderAsc(1L))
                .thenReturn(Arrays.asList(testChildCategory));

        // When
        List<Category> result = categoryService.getCategoryTree();

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(categoryRepository).findByParentIdIsNullAndIsActiveTrueOrderBySortOrderAsc();
    }

    @Test
    void testSearchCategories_Success() {
        // Given
        String keyword = "服装";
        when(categoryRepository.findByNameContainingIgnoreCaseAndIsActiveTrueOrderByNameAsc(keyword))
                .thenReturn(Arrays.asList(testRootCategory));

        // When
        List<Category> result = categoryService.searchCategories(keyword);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(categoryRepository).findByNameContainingIgnoreCaseAndIsActiveTrueOrderByNameAsc(keyword);
    }

    @Test
    void testActivateCategory_Success() {
        // Given
        testRootCategory.setIsActive(false);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(testRootCategory);

        // When
        categoryService.activateCategory(1L);

        // Then
        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testDeactivateCategory_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(testRootCategory);

        // When
        categoryService.deactivateCategory(1L);

        // Then
        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testUpdateSortOrder_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(testRootCategory);

        // When
        categoryService.updateSortOrder(1L, 5);

        // Then
        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testUpdateProductCount_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));
        when(categoryRepository.save(any(Category.class))).thenReturn(testRootCategory);

        // When
        categoryService.updateProductCount(1L, 150L);

        // Then
        verify(categoryRepository).findById(1L);
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void testGetCategoryPath_Success() {
        // Given
        when(categoryRepository.findById(2L)).thenReturn(Optional.of(testChildCategory));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testRootCategory));

        // When
        List<Category> result = categoryService.getCategoryPath(2L);

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("服装", result.get(0).getName());
        assertEquals("男装", result.get(1).getName());
    }

    @Test
    void testGetAllDescendants_Success() {
        // Given
        when(categoryRepository.findByParentIdAndIsActiveTrueOrderBySortOrderAsc(1L))
                .thenReturn(Arrays.asList(testChildCategory));
        when(categoryRepository.findByParentIdAndIsActiveTrueOrderBySortOrderAsc(2L))
                .thenReturn(Arrays.asList());

        // When
        List<Category> result = categoryService.getAllDescendants(1L);

        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("男装", result.get(0).getName());
    }
}