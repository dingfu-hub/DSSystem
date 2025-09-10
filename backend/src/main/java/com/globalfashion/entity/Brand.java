package com.globalfashion.entity;

import java.util.List;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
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
 * 品牌实体类
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "brands", indexes = {
    @Index(name = "idx_brand_name", columnList = "name"),
    @Index(name = "idx_brand_code", columnList = "code", unique = true),
    @Index(name = "idx_brand_status", columnList = "is_active"),
    @Index(name = "idx_brand_featured", columnList = "is_featured")
})
@Schema(description = "品牌信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Brand extends BaseEntity {
    
    @NotBlank(message = "品牌名称不能为空")
    @Size(max = 100, message = "品牌名称长度不能超过100个字符")
    @Column(name = "name", nullable = false, length = 100)
    @Schema(description = "品牌名称", example = "Nike", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;
    
    @NotBlank(message = "品牌代码不能为空")
    @Size(max = 50, message = "品牌代码长度不能超过50个字符")
    @Column(name = "code", unique = true, nullable = false, length = 50)
    @Schema(description = "品牌代码", example = "NIKE", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;
    
    @Size(max = 500, message = "品牌描述长度不能超过500个字符")
    @Column(name = "description", length = 500)
    @Schema(description = "品牌描述")
    private String description;
    
    @Size(max = 1000, message = "品牌Logo URL长度不能超过1000个字符")
    @Column(name = "logo_url", length = 1000)
    @Schema(description = "品牌Logo URL")
    private String logoUrl;
    
    @Size(max = 1000, message = "品牌封面图URL长度不能超过1000个字符")
    @Column(name = "cover_image_url", length = 1000)
    @Schema(description = "品牌封面图URL")
    private String coverImageUrl;
    
    @Size(max = 200, message = "品牌官网URL长度不能超过200个字符")
    @Column(name = "website_url", length = 200)
    @Schema(description = "品牌官网URL", example = "https://www.nike.com")
    private String websiteUrl;
    
    @Size(max = 100, message = "品牌国家长度不能超过100个字符")
    @Column(name = "country", length = 100)
    @Schema(description = "品牌国家", example = "美国")
    private String country;
    
    @Size(max = 4, message = "成立年份长度不能超过4个字符")
    @Column(name = "founded_year", length = 4)
    @Schema(description = "成立年份", example = "1964")
    private String foundedYear;
    
    @Column(name = "is_active", nullable = false)
    @Schema(description = "是否激活", example = "true")
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "is_featured", nullable = false)
    @Schema(description = "是否为推荐品牌", example = "false")
    @Builder.Default
    private Boolean isFeatured = false;
    
    @Column(name = "is_verified", nullable = false)
    @Schema(description = "是否为认证品牌", example = "false")
    @Builder.Default
    private Boolean isVerified = false;
    
    @Column(name = "sort_order")
    @Schema(description = "排序权重", example = "100")
    @Builder.Default
    private Integer sortOrder = 0;
    
    @Column(name = "product_count")
    @Schema(description = "产品数量", example = "0")
    @Builder.Default
    private Integer productCount = 0;
    
    @Column(name = "sales_count")
    @Schema(description = "销量", example = "0")
    @Builder.Default
    private Integer salesCount = 0;
    
    @Column(name = "view_count")
    @Schema(description = "浏览量", example = "0")
    @Builder.Default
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
    
    // 品牌详情字段
    @Column(name = "brand_story", columnDefinition = "TEXT")
    @Schema(description = "品牌故事")
    private String brandStory;
    
    @Size(max = 500, message = "品牌理念长度不能超过500个字符")
    @Column(name = "brand_philosophy", length = 500)
    @Schema(description = "品牌理念")
    private String brandPhilosophy;
    
    @Size(max = 300, message = "品牌标签长度不能超过300个字符")
    @Column(name = "brand_tags", length = 300)
    @Schema(description = "品牌标签", example = "运动,时尚,科技")
    private String brandTags;
    
    // 联系信息
    @Size(max = 200, message = "联系邮箱长度不能超过200个字符")
    @Column(name = "contact_email", length = 200)
    @Schema(description = "联系邮箱")
    private String contactEmail;
    
    @Size(max = 50, message = "联系电话长度不能超过50个字符")
    @Column(name = "contact_phone", length = 50)
    @Schema(description = "联系电话")
    private String contactPhone;
    
    @Size(max = 500, message = "联系地址长度不能超过500个字符")
    @Column(name = "contact_address", length = 500)
    @Schema(description = "联系地址")
    private String contactAddress;
    
    // 关联的产品
    @OneToMany(mappedBy = "brandId", cascade = CascadeType.REFRESH, fetch = FetchType.LAZY)
    @Schema(description = "品牌下的产品列表")
    private List<Product> products;
    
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
     * 增加销量
     */
    public void increaseSalesCount(int quantity) {
        if (quantity > 0) {
            this.salesCount = (this.salesCount == null ? 0 : this.salesCount) + quantity;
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
     * 检查是否为热门品牌
     */
    public boolean isPopular() {
        return salesCount != null && salesCount > 1000;
    }
    
    /**
     * 检查是否有联系信息
     */
    public boolean hasContactInfo() {
        return (contactEmail != null && !contactEmail.trim().isEmpty()) ||
               (contactPhone != null && !contactPhone.trim().isEmpty()) ||
               (contactAddress != null && !contactAddress.trim().isEmpty());
    }
}