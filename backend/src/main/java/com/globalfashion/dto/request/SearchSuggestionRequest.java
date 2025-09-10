package com.globalfashion.dto.request;

import com.globalfashion.dto.base.BaseDTO;
import com.globalfashion.entity.SearchSuggestion;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 搜索建议请求DTO 用于创建和更新搜索建议
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchSuggestionRequest extends BaseDTO {

    /**
     * 搜索关键词
     */
    @NotBlank(message = "搜索关键词不能为空")
    @Size(max = 255, message = "搜索关键词不能超过255个字符")
    private String keyword;

    /**
     * 权重（影响排序）
     */
    @Min(value = 0, message = "权重不能小于0")
    @Max(value = 1000, message = "权重不能超过1000")
    @Builder.Default
    private Integer weight = 100;

    /**
     * 是否启用
     */
    @NotNull(message = "启用状态不能为空")
    @Builder.Default
    private Boolean enabled = true;

    /**
     * 建议类型
     */
    @NotNull(message = "建议类型不能为空")
    @Builder.Default
    private SearchSuggestion.SuggestionType suggestionType = SearchSuggestion.SuggestionType.KEYWORD;

    /**
     * 关联商品ID（如果是商品建议）
     */
    @Min(value = 1, message = "商品ID必须大于0")
    private Long productId;

    /**
     * 关联分类ID（如果是分类建议）
     */
    @Min(value = 1, message = "分类ID必须大于0")
    private Long categoryId;

    /**
     * 关联品牌ID（如果是品牌建议）
     */
    @Min(value = 1, message = "品牌ID必须大于0")
    private Long brandId;

    /**
     * 显示文本（如果与关键词不同）
     */
    @Size(max = 255, message = "显示文本不能超过255个字符")
    private String displayText;

    /**
     * 描述信息
     */
    @Size(max = 500, message = "描述信息不能超过500个字符")
    private String description;

    /**
     * 图标或图片URL
     */
    @Size(max = 255, message = "图标URL不能超过255个字符")
    private String iconUrl;

    /**
     * 验证关联ID的一致性
     */
    @AssertTrue(message = "关联ID与建议类型不匹配")
    public boolean isValidAssociation() {
        if (suggestionType == null) {
            return true;
        }

        switch (suggestionType) {
            case PRODUCT:
                return productId != null && categoryId == null && brandId == null;
            case CATEGORY:
                return categoryId != null && productId == null && brandId == null;
            case BRAND:
                return brandId != null && productId == null && categoryId == null;
            case KEYWORD:
            case HOT:
            case TRENDING:
                return productId == null && categoryId == null && brandId == null;
            default:
                return true;
        }
    }

    /**
     * 获取关联实体ID
     */
    public Long getAssociatedId() {
        if (productId != null) {
            return productId;
        }
        if (categoryId != null) {
            return categoryId;
        }
        if (brandId != null) {
            return brandId;
        }
        return null;
    }

    /**
     * 获取关联实体类型
     */
    public String getAssociatedType() {
        if (productId != null) {
            return "product";
        }
        if (categoryId != null) {
            return "category";
        }
        if (brandId != null) {
            return "brand";
        }
        return "none";
    }
}
