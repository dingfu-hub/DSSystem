package com.globalfashion.dto.request;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

/**
 * 创建物流公司请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@Schema(description = "创建物流公司请求")
public class CreateLogisticsProviderRequest {

    @NotBlank(message = "物流公司名称不能为空")
    @Size(max = 100, message = "物流公司名称长度不能超过100个字符")
    @Schema(description = "物流公司名称", example = "顺丰速运", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "物流公司代码不能为空")
    @Size(max = 50, message = "物流公司代码长度不能超过50个字符")
    @Schema(description = "物流公司代码", example = "SF", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Size(max = 500, message = "物流公司描述长度不能超过500个字符")
    @Schema(description = "物流公司描述")
    private String description;

    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    @Schema(description = "联系电话", example = "4008111111")
    private String contactPhone;

    @Email(message = "联系邮箱格式不正确")
    @Size(max = 100, message = "联系邮箱长度不能超过100个字符")
    @Schema(description = "联系邮箱", example = "service@sf-express.com")
    private String contactEmail;

    @DecimalMin(value = "0.00", message = "基础运费不能为负数")
    @Digits(integer = 10, fraction = 2, message = "基础运费格式不正确")
    @Schema(description = "基础运费", example = "10.00")
    private BigDecimal baseFee;

    @NotNull(message = "优先级不能为空")
    @Schema(description = "优先级（数值越小优先级越高）", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer priority;

    @Size(max = 200, message = "API地址长度不能超过200个字符")
    @Schema(description = "API接口地址")
    private String apiUrl;

    @Size(max = 100, message = "API密钥长度不能超过100个字符")
    @Schema(description = "API密钥")
    private String apiKey;
}
