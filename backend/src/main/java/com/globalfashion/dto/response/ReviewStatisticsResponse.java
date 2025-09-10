package com.globalfashion.dto.response;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评价统计响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewStatisticsResponse {

    /**
     * 总评价数
     */
    private Long totalReviews;

    /**
     * 平均评分
     */
    private BigDecimal averageRating;

    /**
     * 5星评价数
     */
    private Long fiveStarCount;

    /**
     * 4星评价数
     */
    private Long fourStarCount;

    /**
     * 3星评价数
     */
    private Long threeStarCount;

    /**
     * 2星评价数
     */
    private Long twoStarCount;

    /**
     * 1星评价数
     */
    private Long oneStarCount;

    /**
     * 有图评价数
     */
    private Long withImagesCount;

    /**
     * 有视频评价数
     */
    private Long withVideosCount;

    /**
     * 商家回复率
     */
    private BigDecimal merchantReplyRate;

    /**
     * 平均质量评分
     */
    private BigDecimal averageQualityRating;

    /**
     * 平均配送评分
     */
    private BigDecimal averageShippingRating;

    /**
     * 平均服务评分
     */
    private BigDecimal averageServiceRating;
}