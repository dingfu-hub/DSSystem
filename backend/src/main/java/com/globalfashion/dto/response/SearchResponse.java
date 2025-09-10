package com.globalfashion.dto.response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.globalfashion.dto.base.BaseDTO;
import com.globalfashion.entity.Brand;
import com.globalfashion.entity.Category;
import com.globalfashion.entity.Product;
import com.globalfashion.entity.SearchSuggestion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 搜索响应DTO 返回搜索结果和相关信息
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
public class SearchResponse extends BaseDTO {

    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 商品列表
     */
    private List<Product> products;

    /**
     * 总记录数
     */
    private Long totalElements;

    /**
     * 总页数
     */
    private Integer totalPages;

    /**
     * 当前页码
     */
    private Integer currentPage;

    /**
     * 每页大小
     */
    private Integer pageSize;

    /**
     * 是否有下一页
     */
    private Boolean hasNext;

    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;

    /**
     * 搜索耗时（毫秒）
     */
    private Long searchTime;

    /**
     * 搜索建议
     */
    private List<SearchSuggestion> suggestions;

    /**
     * 相关品牌
     */
    private List<Brand> relatedBrands;

    /**
     * 相关分类
     */
    private List<Category> relatedCategories;

    /**
     * 筛选聚合信息
     */
    private FilterAggregation filters;

    /**
     * 搜索统计信息
     */
    private SearchStatistics statistics;

    /**
     * 是否使用了数据库回退
     */
    @Builder.Default
    private Boolean fallback = false;

    /**
     * 搜索来源
     */
    @Builder.Default
    private String source = "elasticsearch";

    /**
     * 高亮信息
     */
    private Map<String, List<String>> highlights;

    /**
     * 拼写检查建议
     */
    private List<String> spellingSuggestions;

    /**
     * 相关搜索词
     */
    private List<String> relatedQueries;

    /**
     * 筛选聚合信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class FilterAggregation {

        /**
         * 分类聚合
         */
        private List<CategoryAggregation> categories;

        /**
         * 品牌聚合
         */
        private List<BrandAggregation> brands;

        /**
         * 价格区间聚合
         */
        private List<PriceRangeAggregation> priceRanges;

        /**
         * 颜色聚合
         */
        private List<AttributeAggregation> colors;

        /**
         * 尺寸聚合
         */
        private List<AttributeAggregation> sizes;

        /**
         * 材质聚合
         */
        private List<AttributeAggregation> materials;

        /**
         * 评分聚合
         */
        private List<RatingAggregation> ratings;
    }

    /**
     * 分类聚合
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CategoryAggregation {

        private Long categoryId;
        private String categoryName;
        private String categoryPath;
        private Long count;
    }

    /**
     * 品牌聚合
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BrandAggregation {

        private Long brandId;
        private String brandName;
        private String brandLogo;
        private Long count;
    }

    /**
     * 价格区间聚合
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PriceRangeAggregation {

        private String range;
        private Double minPrice;
        private Double maxPrice;
        private Long count;
    }

    /**
     * 属性聚合
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AttributeAggregation {

        private String value;
        private String displayName;
        private Long count;
    }

    /**
     * 评分聚合
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RatingAggregation {

        private Integer rating;
        private String range; // "4-5星", "3-4星" 等
        private Long count;
    }

    /**
     * 搜索统计信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class SearchStatistics {

        /**
         * 搜索ID（用于追踪）
         */
        private String searchId;

        /**
         * 搜索时间戳
         */
        private LocalDateTime searchTime;

        /**
         * 搜索引擎类型
         */
        private String searchEngine;

        /**
         * 查询耗时（毫秒）
         */
        private Long queryTime;

        /**
         * 索引命中数
         */
        private Long indexHits;

        /**
         * 最大相关度分数
         */
        private Double maxScore;

        /**
         * 是否进行了拼写纠正
         */
        @Builder.Default
        private Boolean spellCorrected = false;

        /**
         * 应用的筛选条件数
         */
        @Builder.Default
        private Integer appliedFilters = 0;

        /**
         * 搜索模式
         */
        private String searchMode;
    }

    /**
     * 判断搜索是否有结果
     */
    public boolean hasResults() {
        return products != null && !products.isEmpty();
    }

    /**
     * 判断是否为第一页
     */
    public boolean isFirstPage() {
        return currentPage != null && currentPage == 0;
    }

    /**
     * 判断是否为最后一页
     */
    public boolean isLastPage() {
        return !Boolean.TRUE.equals(hasNext);
    }

    /**
     * 获取搜索结果摘要
     */
    public String getSearchSummary() {
        if (!hasResults()) {
            return "未找到匹配的商品";
        }

        String keywordPart = (keyword != null && !keyword.trim().isEmpty())
                ? "\"" + keyword + "\"" : "全部商品";

        return String.format("为%s找到%d个结果", keywordPart, totalElements);
    }

    /**
     * 获取搜索性能描述
     */
    public String getPerformanceDescription() {
        if (searchTime == null) {
            return "搜索完成";
        }

        if (searchTime < 100) {
            return "搜索速度很快";
        } else if (searchTime < 500) {
            return "搜索速度正常";
        } else if (searchTime < 1000) {
            return "搜索速度较慢";
        } else {
            return "搜索速度慢";
        }
    }

    /**
     * 判断是否有筛选聚合信息
     */
    public boolean hasFilters() {
        return filters != null && ((filters.getCategories() != null && !filters.getCategories().isEmpty())
                || (filters.getBrands() != null && !filters.getBrands().isEmpty())
                || (filters.getPriceRanges() != null && !filters.getPriceRanges().isEmpty())
                || (filters.getColors() != null && !filters.getColors().isEmpty())
                || (filters.getSizes() != null && !filters.getSizes().isEmpty())
                || (filters.getMaterials() != null && !filters.getMaterials().isEmpty())
                || (filters.getRatings() != null && !filters.getRatings().isEmpty()));
    }

    /**
     * 判断是否有搜索建议
     */
    public boolean hasSuggestions() {
        return suggestions != null && !suggestions.isEmpty();
    }

    /**
     * 判断是否有相关品牌
     */
    public boolean hasRelatedBrands() {
        return relatedBrands != null && !relatedBrands.isEmpty();
    }

    /**
     * 判断是否有相关分类
     */
    public boolean hasRelatedCategories() {
        return relatedCategories != null && !relatedCategories.isEmpty();
    }

    /**
     * 获取分页导航信息
     */
    public String getPaginationInfo() {
        if (totalElements == null || totalElements == 0) {
            return "无数据";
        }

        int start = currentPage * pageSize + 1;
        int end = Math.min((currentPage + 1) * pageSize, totalElements.intValue());

        return String.format("第%d-%d项，共%d项", start, end, totalElements);
    }
}
