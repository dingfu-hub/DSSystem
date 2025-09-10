package com.globalfashion.dto.crawler;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 采集的产品数据DTO
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CollectedProductData {

    /**
     * 产品名称
     */
    private String name;

    /**
     * 产品描述
     */
    private String description;

    /**
     * 简短描述
     */
    private String shortDescription;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 原价
     */
    private BigDecimal originalPrice;

    /**
     * 库存数量
     */
    private Integer stockQuantity;

    /**
     * 销售数量
     */
    private Integer salesCount;

    /**
     * 产品图片URL列表
     */
    private List<String> imageUrls;

    /**
     * 主图URL
     */
    private String mainImageUrl;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * SKU
     */
    private String sku;

    /**
     * 颜色
     */
    private String color;

    /**
     * 尺寸
     */
    private String size;

    /**
     * 材质
     */
    private String material;

    /**
     * 重量
     */
    private Double weight;

    /**
     * 来源URL
     */
    private String sourceUrl;

    /**
     * 来源平台
     */
    private String sourcePlatform;

    /**
     * 采集时间
     */
    private LocalDateTime collectedAt;

    /**
     * 是否采集成功
     */
    @Builder.Default
    private Boolean success = true;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 数据质量评分 (0-100)
     */
    @Builder.Default
    private Integer qualityScore = 0;

    /**
     * 额外属性
     */
    private String extraProperties;
}