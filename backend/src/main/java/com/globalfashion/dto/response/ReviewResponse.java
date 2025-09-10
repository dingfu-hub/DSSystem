package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.globalfashion.entity.Review.ReviewStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 评价响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse {

    /**
     * 评价ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 用户头像
     */
    private String userAvatar;

    /**
     * 产品ID
     */
    private Long productId;

    /**
     * 产品名称
     */
    private String productName;

    /**
     * 产品图片
     */
    private String productImage;

    /**
     * 订单ID
     */
    private Long orderId;

    /**
     * 订单项ID
     */
    private Long orderItemId;

    /**
     * 评分
     */
    private BigDecimal rating;

    /**
     * 评价标题
     */
    private String title;

    /**
     * 评价内容
     */
    private String content;

    /**
     * 评价图片
     */
    private List<String> images;

    /**
     * 评价视频
     */
    private List<String> videos;

    /**
     * 评价状态
     */
    private ReviewStatus reviewStatus;

    /**
     * 质量评分
     */
    private BigDecimal qualityRating;

    /**
     * 配送评分
     */
    private BigDecimal shippingRating;

    /**
     * 服务评分
     */
    private BigDecimal serviceRating;

    /**
     * 购买规格
     */
    private String purchasedSpecs;

    /**
     * 购买价格
     */
    private BigDecimal purchasedPrice;

    /**
     * 有用数
     */
    private Integer helpfulCount;

    /**
     * 无用数
     */
    private Integer unhelpfulCount;

    /**
     * 回复数
     */
    private Integer replyCount;

    /**
     * 父评价ID
     */
    private Long parentId;

    /**
     * 是否商家回复
     */
    private Boolean isMerchantReply;

    /**
     * 商家回复时间
     */
    private LocalDateTime merchantReplyTime;

    /**
     * 审核时间
     */
    private LocalDateTime auditTime;

    /**
     * 审核人ID
     */
    private Long auditUserId;

    /**
     * 审核备注
     */
    private String auditNotes;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    /**
     * 子回复列表
     */
    private List<ReviewResponse> replies;
}