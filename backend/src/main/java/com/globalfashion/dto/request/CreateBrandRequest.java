package com.globalfashion.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建品牌请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateBrandRequest {

    /**
     * 品牌名称（中文）
     */
    @NotNull(message = "品牌名称不能为空")
    @Size(min = 1, max = 100, message = "品牌名称长度必须在1-100个字符之间")
    private String name;

    /**
     * 品牌名称（英文）
     */
    @Size(max = 100, message = "英文品牌名称不能超过100个字符")
    private String nameEn;

    /**
     * 品牌描述（中文）
     */
    @Size(max = 1000, message = "品牌描述不能超过1000个字符")
    private String description;

    /**
     * 品牌描述（英文）
     */
    @Size(max = 1000, message = "英文品牌描述不能超过1000个字符")
    private String descriptionEn;

    /**
     * 品牌Logo URL
     */
    @Size(max = 500, message = "Logo URL不能超过500个字符")
    private String logoUrl;

    /**
     * 品牌官网
     */
    @Size(max = 500, message = "官网URL不能超过500个字符")
    private String website;

    /**
     * 品牌所属国家
     */
    @Size(max = 100, message = "国家名称不能超过100个字符")
    private String country;

    /**
     * 成立年份
     */
    private Integer foundedYear;

    /**
     * 排序权重
     */
    private Integer sortOrder;

    /**
     * SEO标题
     */
    @Size(max = 200, message = "SEO标题不能超过200个字符")
    private String seoTitle;

    /**
     * SEO描述
     */
    @Size(max = 500, message = "SEO描述不能超过500个字符")
    private String seoDescription;

    /**
     * SEO关键词
     */
    @Size(max = 500, message = "SEO关键词不能超过500个字符")
    private String seoKeywords;
}