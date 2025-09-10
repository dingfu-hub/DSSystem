package com.globalfashion.dto.request;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

/**
 * 运费计算请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder(toBuilder = true)
@Schema(description = "运费计算请求")
public class CalculateShippingFeeRequest {

    @NotNull(message = "物流公司ID不能为空")
    @Schema(description = "物流公司ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long providerId;

    @NotBlank(message = "目的地区编码不能为空")
    @Size(max = 20, message = "地区编码长度不能超过20个字符")
    @Schema(description = "目的地区编码", example = "110000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String destinationCode;

    @DecimalMin(value = "0.01", message = "包裹重量必须大于0")
    @Digits(integer = 10, fraction = 3, message = "包裹重量格式不正确")
    @Schema(description = "包裹重量（公斤）", example = "1.500")
    private BigDecimal packageWeight;

    @DecimalMin(value = "0.00", message = "订单金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "订单金额格式不正确")
    @Schema(description = "订单金额", example = "199.00")
    private BigDecimal orderAmount;
}
