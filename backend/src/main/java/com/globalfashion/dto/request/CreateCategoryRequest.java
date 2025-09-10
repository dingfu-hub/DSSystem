package com.globalfashion.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建分类请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "创建分类请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCategoryRequest {
    
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称长度不能超过100个字符")
    @Schema(description = "分类名称", example = "运动鞋", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @NotBlank(message = "分类代码不能为空")
    @Size(max = 50, message = "分类代码长度不能超过50个字符")
    @Schema(description = "分类代码", example = "SPORTS_SHOES", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @Size(max = 500, message = "分类描述长度不能超过500个字符")
    @Schema(description = "分类描述", example = "专业运动鞋类商品")
    private String description;
    
    @Schema(description = "父分类ID", example = "1")
    private Long parentId;
    
    @Size(max = 1000, message = "分类图标URL长度不能超过1000个字符")
    @Schema(description = "分类图标URL", example = "https://example.com/icon.png")
    private String iconUrl;
    
    @Size(max = 1000, message = "分类封面图URL长度不能超过1000个字符")
    @Schema(description = "分类封面图URL", example = "https://example.com/cover.jpg")
    private String coverImageUrl;
    
    @Builder.Default
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;
    
    @Builder.Default
    @Schema(description = "是否为推荐分类", example = "false")
    private Boolean isFeatured = false;
    
    @Schema(description = "排序权重", example = "100")
    private Integer sortOrder;
    
    @Size(max = 200, message = "SEO标题长度不能超过200个字符")
    @Schema(description = "SEO标题", example = "专业运动鞋 - 全球时尚商城")
    private String seoTitle;
    
    @Size(max = 500, message = "SEO描述长度不能超过500个字符")
    @Schema(description = "SEO描述", example = "专业运动鞋类商品，品质保证，全球配送")
    private String seoDescription;
    
    @Size(max = 300, message = "SEO关键词长度不能超过300个字符")
    @Schema(description = "SEO关键词", example = "运动鞋,跑步鞋,篮球鞋")
    private String seoKeywords;
    
    @Size(max = 100, message = "英文名称长度不能超过100个字符")
    @Schema(description = "英文名称", example = "Sports Shoes")
    private String nameEn;
    
    @Size(max = 500, message = "英文描述长度不能超过500个字符")
    @Schema(description = "英文描述", example = "Professional sports shoes")
    private String descriptionEn;
    
    @Size(max = 300, message = "分类标签长度不能超过300个字符")
    @Schema(description = "分类标签", example = "运动,鞋类,时尚")
    private String categoryTags;
    
    @Builder.Default
    @Size(max = 50, message = "分类类型长度不能超过50个字符")
    @Schema(description = "分类类型", example = "PRODUCT")
    private String categoryType = "PRODUCT";
}