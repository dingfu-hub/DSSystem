package com.globalfashion.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 品牌统计响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BrandStatisticsResponse {

    /**
     * 品牌ID
     */
    private Long brandId;

    /**
     * 品牌名称
     */
    private String brandName;

    /**
     * 产品数量
     */
    private Integer productCount;

    /**
     * 销售数量
     */
    private Integer salesCount;

    /**
     * 浏览次数
     */
    private Integer viewCount;

    /**
     * 是否已认证
     */
    private Boolean isVerified;

    /**
     * 月度销售增长率
     */
    private Double monthlySalesGrowthRate;

    /**
     * 月度浏览增长率
     */
    private Double monthlyViewGrowthRate;

    /**
     * 热度评分
     */
    private Double popularityScore;
}