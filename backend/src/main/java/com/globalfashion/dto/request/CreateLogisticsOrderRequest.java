package com.globalfashion.dto.request;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

/**
 * 创建物流订单请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@Schema(description = "创建物流订单请求")
public class CreateLogisticsOrderRequest {

    @NotNull(message = "原订单ID不能为空")
    @Schema(description = "原订单ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long orderId;

    @NotNull(message = "物流公司ID不能为空")
    @Schema(description = "物流公司ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long providerId;

    @NotBlank(message = "收货人姓名不能为空")
    @Size(max = 50, message = "收货人姓名长度不能超过50个字符")
    @Schema(description = "收货人姓名", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
    private String receiverName;

    @NotBlank(message = "收货人电话不能为空")
    @Size(max = 20, message = "收货人电话长度不能超过20个字符")
    @Schema(description = "收货人电话", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String receiverPhone;

    @NotBlank(message = "收货地址不能为空")
    @Size(max = 500, message = "收货地址长度不能超过500个字符")
    @Schema(description = "收货地址", example = "北京市朝阳区xxx街道xxx号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String receiverAddress;

    @DecimalMin(value = "0.01", message = "包裹重量必须大于0")
    @Digits(integer = 10, fraction = 3, message = "包裹重量格式不正确")
    @Schema(description = "包裹重量（公斤）", example = "1.500")
    private BigDecimal packageWeight;

    @NotNull(message = "运费不能为空")
    @DecimalMin(value = "0.00", message = "运费不能为负数")
    @Digits(integer = 10, fraction = 2, message = "运费格式不正确")
    @Schema(description = "运费", example = "15.00", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal shippingFee;

    @Schema(description = "预计送达时间")
    private LocalDateTime estimatedDeliveryTime;

    @Schema(description = "备注")
    private String remarks;
}
