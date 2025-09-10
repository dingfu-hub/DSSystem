package com.globalfashion.dto.response;

import com.globalfashion.dto.base.BaseDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 品牌响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "品牌响应信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class BrandResponse extends BaseDTO {

    @Schema(description = "品牌名称", example = "Nike")
    private String name;

    @Schema(description = "品牌代码", example = "NIKE")
    private String code;

    @Schema(description = "品牌描述")
    private String description;

    @Schema(description = "品牌Logo URL")
    private String logoUrl;

    @Schema(description = "品牌封面图URL")
    private String coverImageUrl;

    @Schema(description = "品牌官网URL", example = "https://www.nike.com")
    private String websiteUrl;

    @Schema(description = "品牌国家", example = "美国")
    private String country;

    @Schema(description = "成立年份", example = "1964")
    private String foundedYear;

    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;

    @Schema(description = "是否为推荐品牌", example = "false")
    private Boolean isFeatured;

    @Schema(description = "是否为认证品牌", example = "false")
    private Boolean isVerified;

    @Schema(description = "排序权重", example = "100")
    private Integer sortOrder;

    @Schema(description = "产品数量", example = "0")
    private Integer productCount;

    @Schema(description = "销量", example = "0")
    private Integer salesCount;

    @Schema(description = "浏览量", example = "0")
    private Integer viewCount;

    // SEO相关字段
    @Schema(description = "SEO标题")
    private String seoTitle;

    @Schema(description = "SEO描述")
    private String seoDescription;

    @Schema(description = "SEO关键词")
    private String seoKeywords;

    // 多语言支持字段
    @Schema(description = "英文名称")
    private String nameEn;

    @Schema(description = "英文描述")
    private String descriptionEn;

    // 品牌详情字段
    @Schema(description = "品牌故事")
    private String brandStory;

    @Schema(description = "品牌理念")
    private String brandPhilosophy;

    @Schema(description = "品牌标签", example = "运动,时尚,科技")
    private String brandTags;

    // 联系信息
    @Schema(description = "联系邮箱")
    private String contactEmail;

    @Schema(description = "联系电话")
    private String contactPhone;

    @Schema(description = "联系地址")
    private String contactAddress;

    // 业务状态字段
    @Schema(description = "是否为热门品牌")
    private Boolean isPopular;

    @Schema(description = "是否有联系信息")
    private Boolean hasContactInfo;

    @Schema(description = "显示名称（本地化）")
    private String displayName;

    @Schema(description = "显示描述（本地化）")
    private String displayDescription;
}