package com.globalfashion.entity;

import java.util.List;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 分类实体类
 * 支持层级结构的分类管理
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "categories", indexes = {
    @Index(name = "idx_category_name", columnList = "name"),
    @Index(name = "idx_category_code", columnList = "code", unique = true),
    @Index(name = "idx_category_parent", columnList = "parent_id"),
    @Index(name = "idx_category_level", columnList = "category_level"),
    @Index(name = "idx_category_status", columnList = "is_active"),
    @Index(name = "idx_category_sort", columnList = "sort_order")
})
@Schema(description = "分类信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Category extends BaseEntity {
    
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称长度不能超过100个字符")
    @Column(name = "name", nullable = false, length = 100)
    @Schema(description = "分类名称", example = "运动鞋", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @NotBlank(message = "分类代码不能为空")
    @Size(max = 50, message = "分类代码长度不能超过50个字符")
    @Column(name = "code", unique = true, nullable = false, length = 50)
    @Schema(description = "分类代码", example = "SPORTS_SHOES", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @Size(max = 500, message = "分类描述长度不能超过500个字符")
    @Column(name = "description", length = 500)
    @Schema(description = "分类描述")
    private String description;
    
    @Column(name = "parent_id")
    @Schema(description = "父分类ID", example = "1")
    private Long parentId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id", insertable = false, updatable = false)
    @Schema(description = "父分类信息")
    private Category parent;
    
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Schema(description = "子分类列表")
    private List<Category> children;
    
    @Builder.Default
    @Column(name = "category_level", nullable = false)
    @Schema(description = "分类层级", example = "1")
    private Integer categoryLevel = 1;
    
    @Size(max = 500, message = "分类路径长度不能超过500个字符")
    @Column(name = "category_path", length = 500)
    @Schema(description = "分类路径", example = "/1/2/3")
    private String categoryPath;
    
    @Size(max = 1000, message = "分类图标URL长度不能超过1000个字符")
    @Column(name = "icon_url", length = 1000)
    @Schema(description = "分类图标URL")
    private String iconUrl;
    
    @Size(max = 1000, message = "分类封面图URL长度不能超过1000个字符")
    @Column(name = "cover_image_url", length = 1000)
    @Schema(description = "分类封面图URL")
    private String coverImageUrl;
    
    @Builder.Default
    @Column(name = "is_active", nullable = false)
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;
    
    @Builder.Default
    @Column(name = "is_featured", nullable = false)
    @Schema(description = "是否为推荐分类", example = "false")
    private Boolean isFeatured = false;
    
    @Builder.Default
    @Column(name = "is_leaf", nullable = false)
    @Schema(description = "是否为叶子节点", example = "true")
    private Boolean isLeaf = true;
    
    @Builder.Default
    @Column(name = "sort_order")
    @Schema(description = "排序权重", example = "100")
    private Integer sortOrder = 0;
    
    @Builder.Default
    @Column(name = "product_count")
    @Schema(description = "产品数量", example = "0")
    private Integer productCount = 0;
    
    @Builder.Default
    @Column(name = "children_count")
    @Schema(description = "子分类数量", example = "0")
    private Integer childrenCount = 0;
    
    @Builder.Default
    @Column(name = "view_count")
    @Schema(description = "浏览量", example = "0")
    private Integer viewCount = 0;
    
    // SEO相关字段
    @Size(max = 200, message = "SEO标题长度不能超过200个字符")
    @Column(name = "seo_title", length = 200)
    @Schema(description = "SEO标题")
    private String seoTitle;
    
    @Size(max = 500, message = "SEO描述长度不能超过500个字符")
    @Column(name = "seo_description", length = 500)
    @Schema(description = "SEO描述")
    private String seoDescription;
    
    @Size(max = 300, message = "SEO关键词长度不能超过300个字符")
    @Column(name = "seo_keywords", length = 300)
    @Schema(description = "SEO关键词")
    private String seoKeywords;
    
    // 多语言支持字段
    @Size(max = 100, message = "英文名称长度不能超过100个字符")
    @Column(name = "name_en", length = 100)
    @Schema(description = "英文名称")
    private String nameEn;
    
    @Size(max = 500, message = "英文描述长度不能超过500个字符")
    @Column(name = "description_en", length = 500)
    @Schema(description = "英文描述")
    private String descriptionEn;
    
    // 业务属性字段
    @Size(max = 300, message = "分类标签长度不能超过300个字符")
    @Column(name = "category_tags", length = 300)
    @Schema(description = "分类标签", example = "运动,鞋类,时尚")
    private String categoryTags;
    
    @Builder.Default
    @Size(max = 50, message = "分类类型长度不能超过50个字符")
    @Column(name = "category_type", length = 50)
    @Schema(description = "分类类型", example = "PRODUCT")
    private String categoryType = "PRODUCT";
    
    // 关联的产品
    @OneToMany(mappedBy = "categoryId", cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
    @Schema(description = "分类下的产品列表")
    private List<Product> products;
    
    /**
     * 构建分类路径
     */
    public void buildCategoryPath() {
        if (parentId == null) {
            this.categoryPath = "/" + this.getId();
        } else if (parent != null && parent.getCategoryPath() != null) {
            this.categoryPath = parent.getCategoryPath() + "/" + this.getId();
        }
    }
    
    /**
     * 计算分类层级
     */
    public void calculateLevel() {
        if (parentId == null) {
            this.categoryLevel = 1;
        } else if (parent != null) {
            this.categoryLevel = parent.getCategoryLevel() + 1;
        }
    }
    
    /**
     * 增加产品数量
     */
    public void increaseProductCount() {
        this.productCount = (this.productCount == null ? 0 : this.productCount) + 1;
    }
    
    /**
     * 减少产品数量
     */
    public void decreaseProductCount() {
        if (this.productCount != null && this.productCount > 0) {
            this.productCount -= 1;
        }
    }
    
    /**
     * 增加子分类数量
     */
    public void increaseChildrenCount() {
        this.childrenCount = (this.childrenCount == null ? 0 : this.childrenCount) + 1;
        this.isLeaf = false;
    }
    
    /**
     * 减少子分类数量
     */
    public void decreaseChildrenCount() {
        if (this.childrenCount != null && this.childrenCount > 0) {
            this.childrenCount -= 1;
            if (this.childrenCount == 0) {
                this.isLeaf = true;
            }
        }
    }
    
    /**
     * 增加浏览量
     */
    public void increaseViewCount() {
        this.viewCount = (this.viewCount == null ? 0 : this.viewCount) + 1;
    }
    
    /**
     * 获取显示名称（优先使用本地化名称）
     */
    public String getDisplayName(String language) {
        if ("en".equalsIgnoreCase(language) && nameEn != null && !nameEn.trim().isEmpty()) {
            return nameEn;
        }
        return name;
    }
    
    /**
     * 获取显示描述（优先使用本地化描述）
     */
    public String getDisplayDescription(String language) {
        if ("en".equalsIgnoreCase(language) && descriptionEn != null && !descriptionEn.trim().isEmpty()) {
            return descriptionEn;
        }
        return description;
    }
    
    /**
     * 检查是否为根分类
     */
    public boolean isRoot() {
        return parentId == null;
    }
    
    /**
     * 检查是否有子分类
     */
    public boolean hasChildren() {
        return childrenCount != null && childrenCount > 0;
    }
    
    /**
     * 检查是否为热门分类
     */
    public boolean isPopular() {
        return productCount != null && productCount > 50;
    }
    
    /**
     * 获取完整的分类名称（包含父级）
     */
    public String getFullName() {
        if (parent != null) {
            return parent.getFullName() + " > " + this.name;
        }
        return this.name;
    }
}