package com.globalfashion.dto.request;

import java.math.BigDecimal;
import java.util.List;

import com.globalfashion.dto.base.BaseDTO;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 搜索请求DTO 用于接收搜索参数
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
public class SearchRequest extends BaseDTO {

    /**
     * 搜索关键词
     */
    @Size(max = 255, message = "搜索关键词不能超过255个字符")
    private String keyword;

    /**
     * 分类ID
     */
    @Min(value = 1, message = "分类ID必须大于0")
    private Long categoryId;

    /**
     * 品牌ID
     */
    @Min(value = 1, message = "品牌ID必须大于0")
    private Long brandId;

    /**
     * 最低价格
     */
    @DecimalMin(value = "0.0", inclusive = false, message = "最低价格必须大于0")
    private BigDecimal minPrice;

    /**
     * 最高价格
     */
    @DecimalMin(value = "0.0", inclusive = false, message = "最高价格必须大于0")
    private BigDecimal maxPrice;

    /**
     * 颜色列表
     */
    private List<String> colors;

    /**
     * 尺寸列表
     */
    private List<String> sizes;

    /**
     * 材质列表
     */
    private List<String> materials;

    /**
     * 标签列表
     */
    private List<String> tags;

    /**
     * 性别筛选
     */
    private String gender;

    /**
     * 年龄组筛选
     */
    private String ageGroup;

    /**
     * 季节筛选
     */
    private String season;

    /**
     * 产地筛选
     */
    private String origin;

    /**
     * 平均评分最低值
     */
    @DecimalMin(value = "0.0", message = "评分不能小于0")
    @DecimalMax(value = "5.0", message = "评分不能大于5")
    private BigDecimal minRating;

    /**
     * 是否有库存
     */
    private Boolean hasStock;

    /**
     * 是否为特色商品
     */
    private Boolean isFeatured;

    /**
     * 是否为新品
     */
    private Boolean isNew;

    /**
     * 是否为热销商品
     */
    private Boolean isHotSelling;

    /**
     * 排序方式 支持: newest, oldest, price_asc, price_desc, rating_desc, sales_desc,
     * hot_score_desc
     */
    @NotBlank(message = "排序方式不能为空")
    @Pattern(regexp = "^(newest|oldest|price_asc|price_desc|rating_desc|sales_desc|hot_score_desc|relevance)$",
            message = "排序方式不支持")
    @Builder.Default
    private String sortBy = "relevance";

    /**
     * 页码
     */
    @Min(value = 0, message = "页码不能小于0")
    @Builder.Default
    private Integer page = 0;

    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小必须大于0")
    @Max(value = 100, message = "每页大小不能超过100")
    @Builder.Default
    private Integer size = 20;

    /**
     * 搜索模式 - BASIC: 基础搜索 - ADVANCED: 高级搜索 - ELASTICSEARCH: ES全文搜索
     */
    @Builder.Default
    private SearchMode searchMode = SearchMode.ELASTICSEARCH;

    /**
     * 是否高亮关键词
     */
    @Builder.Default
    private Boolean highlight = false;

    /**
     * 搜索范围 - ALL: 全部字段 - NAME: 仅商品名称 - DESCRIPTION: 仅描述 - TAG: 仅标签
     */
    @Builder.Default
    private SearchScope searchScope = SearchScope.ALL;

    /**
     * 模糊匹配级别 - AUTO: 自动 - 0: 精确匹配 - 1: 允许1个字符差异 - 2: 允许2个字符差异
     */
    @Builder.Default
    private String fuzziness = "AUTO";

    /**
     * 最小匹配度（0.0-1.0）
     */
    @DecimalMin(value = "0.0", message = "最小匹配度不能小于0")
    @DecimalMax(value = "1.0", message = "最小匹配度不能大于1")
    @Builder.Default
    private Double minScore = 0.0;

    /**
     * 用户ID（用于个性化推荐）
     */
    private Long userId;

    /**
     * 搜索模式枚举
     */
    public enum SearchMode {
        BASIC("基础搜索"),
        ADVANCED("高级搜索"),
        ELASTICSEARCH("全文搜索");

        private final String description;

        SearchMode(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 搜索范围枚举
     */
    public enum SearchScope {
        ALL("全部字段"),
        NAME("商品名称"),
        DESCRIPTION("商品描述"),
        TAG("标签");

        private final String description;

        SearchScope(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 获取排序显示名称
     */
    public String getSortDisplay() {
        switch (sortBy) {
            case "newest":
                return "最新";
            case "oldest":
                return "最旧";
            case "price_asc":
                return "价格从低到高";
            case "price_desc":
                return "价格从高到低";
            case "rating_desc":
                return "评分从高到低";
            case "sales_desc":
                return "销量从高到低";
            case "hot_score_desc":
                return "热度从高到低";
            case "relevance":
                return "相关性";
            default:
                return sortBy;
        }
    }

    /**
     * 验证价格范围
     */
    public boolean isValidPriceRange() {
        if (minPrice == null || maxPrice == null) {
            return true;
        }
        return minPrice.compareTo(maxPrice) <= 0;
    }

    /**
     * 判断是否有筛选条件
     */
    public boolean hasFilters() {
        return categoryId != null || brandId != null
                || (minPrice != null && maxPrice != null)
                || (colors != null && !colors.isEmpty())
                || (sizes != null && !sizes.isEmpty())
                || (materials != null && !materials.isEmpty())
                || (tags != null && !tags.isEmpty())
                || gender != null || ageGroup != null || season != null
                || origin != null || minRating != null
                || hasStock != null || isFeatured != null
                || isNew != null || isHotSelling != null;
    }

    /**
     * 获取筛选条件数量
     */
    public int getFilterCount() {
        int count = 0;
        if (categoryId != null) {
            count++;
        }
        if (brandId != null) {
            count++;
        }
        if (minPrice != null && maxPrice != null) {
            count++;
        }
        if (colors != null && !colors.isEmpty()) {
            count++;
        }
        if (sizes != null && !sizes.isEmpty()) {
            count++;
        }
        if (materials != null && !materials.isEmpty()) {
            count++;
        }
        if (tags != null && !tags.isEmpty()) {
            count++;
        }
        if (gender != null) {
            count++;
        }
        if (ageGroup != null) {
            count++;
        }
        if (season != null) {
            count++;
        }
        if (origin != null) {
            count++;
        }
        if (minRating != null) {
            count++;
        }
        if (hasStock != null) {
            count++;
        }
        if (isFeatured != null) {
            count++;
        }
        if (isNew != null) {
            count++;
        }
        if (isHotSelling != null) {
            count++;
        }
        return count;
    }

    /**
     * 检查是否为空搜索
     */
    public boolean isEmpty() {
        return (keyword == null || keyword.trim().isEmpty()) && !hasFilters();
    }
}
