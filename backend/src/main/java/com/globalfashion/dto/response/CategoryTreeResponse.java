package com.globalfashion.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import com.globalfashion.entity.Category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分类树响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "分类树响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryTreeResponse {
    
    @Schema(description = "分类ID", example = "1")
    private Long id;
    
    @Schema(description = "分类名称", example = "运动鞋")
    private String name;
    
    @Schema(description = "分类代码", example = "SPORTS_SHOES")
    private String code;
    
    @Schema(description = "分类描述", example = "专业运动鞋类商品")
    private String description;
    
    @Schema(description = "父分类ID", example = "1")
    private Long parentId;
    
    @Schema(description = "分类层级", example = "1")
    private Integer categoryLevel;
    
    @Schema(description = "分类图标URL", example = "https://example.com/icon.png")
    private String iconUrl;
    
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;
    
    @Schema(description = "是否为推荐分类", example = "false")
    private Boolean isFeatured;
    
    @Schema(description = "是否为叶子节点", example = "true")
    private Boolean isLeaf;
    
    @Schema(description = "排序权重", example = "100")
    private Integer sortOrder;
    
    @Schema(description = "产品数量", example = "25")
    private Integer productCount;
    
    @Schema(description = "子分类数量", example = "5")
    private Integer childrenCount;
    
    @Schema(description = "子分类列表")
    private List<CategoryTreeResponse> children;
    
    @Schema(description = "创建时间", example = "2023-12-01T10:00:00")
    private LocalDateTime createdAt;
    
    /**
     * 从实体转换为树形响应DTO
     */
    public static CategoryTreeResponse fromEntity(Category category) {
        CategoryTreeResponse response = CategoryTreeResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .code(category.getCode())
                .description(category.getDescription())
                .parentId(category.getParentId())
                .categoryLevel(category.getCategoryLevel())
                .iconUrl(category.getIconUrl())
                .isActive(category.getIsActive())
                .isFeatured(category.getIsFeatured())
                .isLeaf(category.getIsLeaf())
                .sortOrder(category.getSortOrder())
                .productCount(category.getProductCount())
                .childrenCount(category.getChildrenCount())
                .createdAt(category.getCreatedAt())
                .build();
        
        // 递归转换子分类
        if (category.getChildren() != null && !category.getChildren().isEmpty()) {
            response.setChildren(category.getChildren().stream()
                    .map(CategoryTreeResponse::fromEntity)
                    .collect(Collectors.toList()));
        }
        
        return response;
    }
}