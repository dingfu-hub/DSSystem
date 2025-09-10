package com.globalfashion.dto.request;

import com.globalfashion.entity.Order.OrderStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 更新订单请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "更新订单请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class OrderUpdateRequest {

    @Schema(description = "订单状态")
    private OrderStatus orderStatus;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "订单备注")
    private String notes;

    @Size(max = 100, message = "物流公司长度不能超过100个字符")
    @Schema(description = "物流公司", example = "顺丰快递")
    private String shippingCompany;

    @Size(max = 100, message = "物流单号长度不能超过100个字符")
    @Schema(description = "物流单号", example = "SF1234567890")
    private String trackingNumber;

    @Size(max = 500, message = "取消原因长度不能超过500个字符")
    @Schema(description = "取消原因")
    private String cancelReason;
}