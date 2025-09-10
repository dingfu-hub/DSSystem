package com.globalfashion.dto.request;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建评价请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReviewRequest {

    /**
     * 产品ID
     */
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    private Long orderId;

    /**
     * 订单项ID
     */
    private Long orderItemId;

    /**
     * 评分
     */
    @NotNull(message = "评分不能为空")
    @DecimalMin(value = "1.0", message = "评分不能低于1分")
    @DecimalMax(value = "5.0", message = "评分不能高于5分")
    private BigDecimal rating;

    /**
     * 评价标题
     */
    @Size(max = 200, message = "评价标题不能超过200个字符")
    private String title;

    /**
     * 评价内容
     */
    @NotNull(message = "评价内容不能为空")
    @Size(min = 10, max = 2000, message = "评价内容长度必须在10-2000个字符之间")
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
     * 质量评分
     */
    @DecimalMin(value = "1.0", message = "质量评分不能低于1分")
    @DecimalMax(value = "5.0", message = "质量评分不能高于5分")
    private BigDecimal qualityRating;

    /**
     * 配送评分
     */
    @DecimalMin(value = "1.0", message = "配送评分不能低于1分")
    @DecimalMax(value = "5.0", message = "配送评分不能高于5分")
    private BigDecimal shippingRating;

    /**
     * 服务评分
     */
    @DecimalMin(value = "1.0", message = "服务评分不能低于1分")
    @DecimalMax(value = "5.0", message = "服务评分不能高于5分")
    private BigDecimal serviceRating;

    /**
     * 购买规格
     */
    private String purchasedSpecs;

    /**
     * 购买价格
     */
    private BigDecimal purchasedPrice;
}