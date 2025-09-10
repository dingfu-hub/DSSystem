package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.entity.LogisticsOrder.DeliveryStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 物流订单响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物流订单信息响应")
public class LogisticsOrderResponse {

    @Schema(description = "物流订单ID", example = "1")
    private Long id;

    @Schema(description = "物流订单号", example = "LO20240909001")
    private String logisticsOrderNumber;

    @Schema(description = "原订单ID", example = "1")
    private Long orderId;

    @Schema(description = "物流公司ID", example = "1")
    private Long providerId;

    @Schema(description = "物流公司名称", example = "顺丰速运")
    private String providerName;

    @Schema(description = "物流单号", example = "SF1234567890")
    private String trackingNumber;

    @Schema(description = "配送状态")
    private DeliveryStatus deliveryStatus;

    @Schema(description = "配送状态描述")
    private String deliveryStatusDescription;

    @Schema(description = "收货人姓名", example = "张三")
    private String receiverName;

    @Schema(description = "收货人电话", example = "13800138000")
    private String receiverPhone;

    @Schema(description = "收货地址", example = "北京市朝阳区xxx街道xxx号")
    private String receiverAddress;

    @Schema(description = "包裹重量（公斤）", example = "1.500")
    private BigDecimal packageWeight;

    @Schema(description = "运费", example = "15.00")
    private BigDecimal shippingFee;

    @Schema(description = "预计送达时间")
    private LocalDateTime estimatedDeliveryTime;

    @Schema(description = "实际送达时间")
    private LocalDateTime actualDeliveryTime;

    @Schema(description = "备注")
    private String remarks;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
