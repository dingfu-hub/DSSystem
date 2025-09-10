package com.globalfashion.dto.response;

import java.time.LocalDateTime;

import com.globalfashion.entity.Category;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分类响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "分类响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {
    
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
    
    @Schema(description = "分类路径", example = "/1/2")
    private String categoryPath;
    
    @Schema(description = "分类图标URL", example = "https://example.com/icon.png")
    private String iconUrl;
    
    @Schema(description = "分类封面图URL", example = "https://example.com/cover.jpg")
    private String coverImageUrl;
    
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
    
    @Schema(description = "浏览量", example = "1000")
    private Integer viewCount;
    
    @Schema(description = "SEO标题", example = "专业运动鞋 - 全球时尚商城")
    private String seoTitle;
    
    @Schema(description = "SEO描述", example = "专业运动鞋类商品，品质保证，全球配送")
    private String seoDescription;
    
    @Schema(description = "SEO关键词", example = "运动鞋,跑步鞋,篮球鞋")
    private String seoKeywords;
    
    @Schema(description = "英文名称", example = "Sports Shoes")
    private String nameEn;
    
    @Schema(description = "英文描述", example = "Professional sports shoes")
    private String descriptionEn;
    
    @Schema(description = "分类标签", example = "运动,鞋类,时尚")
    private String categoryTags;
    
    @Schema(description = "分类类型", example = "PRODUCT")
    private String categoryType;
    
    @Schema(description = "完整名称", example = "服装 > 鞋类 > 运动鞋")
    private String fullName;
    
    @Schema(description = "创建时间", example = "2023-12-01T10:00:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "更新时间", example = "2023-12-01T10:00:00")
    private LocalDateTime updatedAt;
    
    /**
     * 从实体转换为响应DTO
     */
    public static CategoryResponse fromEntity(Category category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .code(category.getCode())
                .description(category.getDescription())
                .parentId(category.getParentId())
                .categoryLevel(category.getCategoryLevel())
                .categoryPath(category.getCategoryPath())
                .iconUrl(category.getIconUrl())
                .coverImageUrl(category.getCoverImageUrl())
                .isActive(category.getIsActive())
                .isFeatured(category.getIsFeatured())
                .isLeaf(category.getIsLeaf())
                .sortOrder(category.getSortOrder())
                .productCount(category.getProductCount())
                .childrenCount(category.getChildrenCount())
                .viewCount(category.getViewCount())
                .seoTitle(category.getSeoTitle())
                .seoDescription(category.getSeoDescription())
                .seoKeywords(category.getSeoKeywords())
                .nameEn(category.getNameEn())
                .descriptionEn(category.getDescriptionEn())
                .categoryTags(category.getCategoryTags())
                .categoryType(category.getCategoryType())
                .fullName(category.getFullName())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}