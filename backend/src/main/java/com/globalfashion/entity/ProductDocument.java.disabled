package com.globalfashion.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Elasticsearch商品文档实体 用于全文搜索和商品索引
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Document(indexName = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductDocument {

    /**
     * 商品ID
     */
    @Id
    @Field(type = FieldType.Long)
    private Long id;

    /**
     * 商品名称（支持中文分词搜索）
     */
    @NotNull(message = "商品名称不能为空")
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String name;

    /**
     * 商品描述（支持全文搜索）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String description;

    /**
     * 商品简短描述
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String shortDescription;

    /**
     * 商品SKU（精确匹配）
     */
    @Field(type = FieldType.Keyword)
    private String sku;

    /**
     * 零售价格
     */
    @Field(type = FieldType.Double)
    private BigDecimal retailPrice;

    /**
     * 批发价格
     */
    @Field(type = FieldType.Double)
    private BigDecimal wholesalePrice;

    /**
     * 商品状态
     */
    @Field(type = FieldType.Keyword)
    private String status;

    /**
     * 库存数量
     */
    @Field(type = FieldType.Integer)
    private Integer stockQuantity;

    /**
     * 销量
     */
    @Field(type = FieldType.Integer)
    private Integer salesCount;

    /**
     * 平均评分
     */
    @Field(type = FieldType.Double)
    private Double averageRating;

    /**
     * 评价数量
     */
    @Field(type = FieldType.Integer)
    private Integer reviewCount;

    /**
     * 商品图片列表
     */
    @Field(type = FieldType.Keyword)
    private List<String> images;

    /**
     * 商品标签列表（支持搜索）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private List<String> tags;

    /**
     * 创建时间
     */
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @Field(type = FieldType.Date, format = DateFormat.date_hour_minute_second)
    private LocalDateTime updatedAt;

    /**
     * 是否激活
     */
    @Field(type = FieldType.Boolean)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 是否为特色商品
     */
    @Field(type = FieldType.Boolean)
    @Builder.Default
    private Boolean isFeatured = false;

    /**
     * 商品分类ID
     */
    @Field(type = FieldType.Long)
    private Long categoryId;

    /**
     * 商品分类名称
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String categoryName;

    /**
     * 商品分类路径（用于层级搜索）
     */
    @Field(type = FieldType.Keyword)
    private String categoryPath;

    /**
     * 品牌ID
     */
    @Field(type = FieldType.Long)
    private Long brandId;

    /**
     * 品牌名称
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String brandName;

    /**
     * 商品颜色
     */
    @Field(type = FieldType.Keyword)
    private String color;

    /**
     * 商品尺寸
     */
    @Field(type = FieldType.Keyword)
    private String size;

    /**
     * 商品材质
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String material;

    /**
     * 商品重量（kg）
     */
    @Field(type = FieldType.Double)
    private Double weight;

    /**
     * 商品产地
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String origin;

    /**
     * 商品季节性
     */
    @Field(type = FieldType.Keyword)
    private String season;

    /**
     * 目标性别
     */
    @Field(type = FieldType.Keyword)
    private String gender;

    /**
     * 目标年龄组
     */
    @Field(type = FieldType.Keyword)
    private String ageGroup;

    /**
     * 商品热度得分（用于排序）
     */
    @Field(type = FieldType.Double)
    private Double hotScore;

    /**
     * 搜索权重（影响搜索排名）
     */
    @Field(type = FieldType.Integer)
    @Builder.Default
    private Integer searchWeight = 100;

    /**
     * 关键词（用于精确匹配）
     */
    @Field(type = FieldType.Keyword)
    private List<String> keywords;

    /**
     * 搜索文本（综合所有可搜索字段）
     */
    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String searchText;

    /**
     * 计算商品热度得分
     */
    public Double calculateHotScore() {
        double score = 0.0;

        // 销量权重 40%
        if (salesCount != null && salesCount > 0) {
            score += salesCount * 0.4;
        }

        // 评分权重 30%
        if (averageRating != null && reviewCount != null && reviewCount > 0) {
            score += averageRating * reviewCount * 0.3;
        }

        // 库存权重 20%（有库存加分）
        if (stockQuantity != null && stockQuantity > 0) {
            score += Math.min(stockQuantity, 100) * 0.2;
        }

        // 特色商品权重 10%
        if (Boolean.TRUE.equals(isFeatured)) {
            score += 100 * 0.1;
        }

        this.hotScore = score;
        return score;
    }

    /**
     * 生成搜索文本
     */
    public String generateSearchText() {
        StringBuilder sb = new StringBuilder();

        if (name != null) {
            sb.append(name).append(" ");
        }
        if (description != null) {
            sb.append(description).append(" ");
        }
        if (shortDescription != null) {
            sb.append(shortDescription).append(" ");
        }
        if (sku != null) {
            sb.append(sku).append(" ");
        }
        if (brandName != null) {
            sb.append(brandName).append(" ");
        }
        if (categoryName != null) {
            sb.append(categoryName).append(" ");
        }
        if (color != null) {
            sb.append(color).append(" ");
        }
        if (material != null) {
            sb.append(material).append(" ");
        }
        if (origin != null) {
            sb.append(origin).append(" ");
        }

        if (tags != null && !tags.isEmpty()) {
            sb.append(String.join(" ", tags)).append(" ");
        }

        if (keywords != null && !keywords.isEmpty()) {
            sb.append(String.join(" ", keywords)).append(" ");
        }

        this.searchText = sb.toString().trim();
        return this.searchText;
    }

    /**
     * 判断商品是否可搜索
     */
    public boolean isSearchable() {
        return Boolean.TRUE.equals(isActive)
                && "PUBLISHED".equals(status)
                && stockQuantity != null && stockQuantity > 0;
    }

    /**
     * 判断商品是否有库存
     */
    public boolean hasStock() {
        return stockQuantity != null && stockQuantity > 0;
    }

    /**
     * 判断是否为新品（创建时间在30天内）
     */
    public boolean isNew() {
        if (createdAt == null) {
            return false;
        }
        return createdAt.isAfter(LocalDateTime.now().minusDays(30));
    }

    /**
     * 判断是否为热销商品（销量超过100）
     */
    public boolean isHotSelling() {
        return salesCount != null && salesCount >= 100;
    }

    /**
     * 获取价格区间标签
     */
    public String getPriceRange() {
        if (retailPrice == null) {
            return "未定价";
        }

        double price = retailPrice.doubleValue();
        if (price < 100) {
            return "100以下";
        }
        if (price < 300) {
            return "100-300";
        }
        if (price < 500) {
            return "300-500";
        }
        if (price < 1000) {
            return "500-1000";
        }
        if (price < 2000) {
            return "1000-2000";
        }
        return "2000以上";
    }

    /**
     * 获取评分等级
     */
    public String getRatingLevel() {
        if (averageRating == null || reviewCount == null || reviewCount == 0) {
            return "暂无评价";
        }

        double rating = averageRating.doubleValue();
        if (rating >= 4.5) {
            return "优秀";
        }
        if (rating >= 4.0) {
            return "良好";
        }
        if (rating >= 3.5) {
            return "一般";
        }
        return "较差";
    }
}
