package com.globalfashion.dto.response;

import java.math.BigDecimal;

import com.globalfashion.dto.base.BaseDTO;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 订单项响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "订单项响应信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class OrderItemResponse extends BaseDTO {

    @Schema(description = "订单ID", example = "1")
    private Long orderId;

    @Schema(description = "产品ID", example = "1")
    private Long productId;

    @Schema(description = "产品信息")
    private ProductResponse product;

    @Schema(description = "产品名称快照", example = "时尚运动鞋")
    private String productName;

    @Schema(description = "产品SKU快照", example = "SHOE-001")
    private String productSku;

    @Schema(description = "产品图片快照")
    private String productImage;

    @Schema(description = "购买时单价", example = "199.99")
    private BigDecimal unitPrice;

    @Schema(description = "购买数量", example = "2")
    private Integer quantity;

    @Schema(description = "小计金额", example = "399.98")
    private BigDecimal subtotal;

    @Schema(description = "该项折扣金额", example = "19.99")
    private BigDecimal discountAmount;

    @Schema(description = "商品规格", example = "颜色:黑色,尺码:42")
    private String specifications;

    @Schema(description = "订单项备注")
    private String notes;

    @Schema(description = "实际支付金额")
    private BigDecimal actualAmount;
}