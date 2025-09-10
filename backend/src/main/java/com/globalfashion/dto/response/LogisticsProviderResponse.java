package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 物流公司响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "物流公司信息响应")
public class LogisticsProviderResponse {

    @Schema(description = "物流公司ID", example = "1")
    private Long id;

    @Schema(description = "物流公司名称", example = "顺丰速运")
    private String name;

    @Schema(description = "物流公司代码", example = "SF")
    private String code;

    @Schema(description = "物流公司描述")
    private String description;

    @Schema(description = "联系电话", example = "4008111111")
    private String contactPhone;

    @Schema(description = "联系邮箱", example = "service@sf-express.com")
    private String contactEmail;

    @Schema(description = "基础运费", example = "10.00")
    private BigDecimal baseFee;

    @Schema(description = "优先级", example = "1")
    private Integer priority;

    @Schema(description = "是否启用", example = "true")
    private Boolean isActive;

    @Schema(description = "API接口地址")
    private String apiUrl;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
