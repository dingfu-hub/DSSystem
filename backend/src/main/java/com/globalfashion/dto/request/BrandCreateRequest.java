package com.globalfashion.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 创建品牌请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "创建品牌请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class BrandCreateRequest {

    @NotBlank(message = "品牌名称不能为空")
    @Size(max = 100, message = "品牌名称长度不能超过100个字符")
    @Schema(description = "品牌名称", example = "Nike", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "品牌代码不能为空")
    @Size(max = 50, message = "品牌代码长度不能超过50个字符")
    @Schema(description = "品牌代码", example = "NIKE", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Size(max = 500, message = "品牌描述长度不能超过500个字符")
    @Schema(description = "品牌描述")
    private String description;

    @Size(max = 1000, message = "品牌Logo URL长度不能超过1000个字符")
    @Schema(description = "品牌Logo URL")
    private String logoUrl;

    @Size(max = 1000, message = "品牌封面图URL长度不能超过1000个字符")
    @Schema(description = "品牌封面图URL")
    private String coverImageUrl;

    @Size(max = 200, message = "品牌官网URL长度不能超过200个字符")
    @Schema(description = "品牌官网URL", example = "https://www.nike.com")
    private String websiteUrl;

    @Size(max = 100, message = "品牌国家长度不能超过100个字符")
    @Schema(description = "品牌国家", example = "美国")
    private String country;

    @Size(max = 4, message = "成立年份长度不能超过4个字符")
    @Schema(description = "成立年份", example = "1964")
    private String foundedYear;

    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;

    @Schema(description = "是否为推荐品牌", example = "false")
    private Boolean isFeatured = false;

    @Schema(description = "是否为认证品牌", example = "false")
    private Boolean isVerified = false;

    @Schema(description = "排序权重", example = "100")
    private Integer sortOrder = 0;

    // SEO相关字段
    @Size(max = 200, message = "SEO标题长度不能超过200个字符")
    @Schema(description = "SEO标题")
    private String seoTitle;

    @Size(max = 500, message = "SEO描述长度不能超过500个字符")
    @Schema(description = "SEO描述")
    private String seoDescription;

    @Size(max = 300, message = "SEO关键词长度不能超过300个字符")
    @Schema(description = "SEO关键词")
    private String seoKeywords;

    // 多语言支持字段
    @Size(max = 100, message = "英文名称长度不能超过100个字符")
    @Schema(description = "英文名称")
    private String nameEn;

    @Size(max = 500, message = "英文描述长度不能超过500个字符")
    @Schema(description = "英文描述")
    private String descriptionEn;

    // 品牌详情字段
    @Schema(description = "品牌故事")
    private String brandStory;

    @Size(max = 500, message = "品牌理念长度不能超过500个字符")
    @Schema(description = "品牌理念")
    private String brandPhilosophy;

    @Size(max = 300, message = "品牌标签长度不能超过300个字符")
    @Schema(description = "品牌标签", example = "运动,时尚,科技")
    private String brandTags;

    // 联系信息
    @Size(max = 200, message = "联系邮箱长度不能超过200个字符")
    @Schema(description = "联系邮箱")
    private String contactEmail;

    @Size(max = 50, message = "联系电话长度不能超过50个字符")
    @Schema(description = "联系电话")
    private String contactPhone;

    @Size(max = 500, message = "联系地址长度不能超过500个字符")
    @Schema(description = "联系地址")
    private String contactAddress;
}