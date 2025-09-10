package com.globalfashion.dto.request;

import java.math.BigDecimal;

import com.globalfashion.entity.InventoryLog;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 库存操作请求DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "库存操作请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class InventoryOperationRequest {

    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @NotNull(message = "操作类型不能为空")
    @Schema(description = "操作类型", example = "IN")
    private InventoryLog.OperationType operationType;

    @NotNull(message = "数量变化不能为空")
    @Schema(description = "数量变化", example = "10")
    private Integer quantityChange;

    @Size(max = 100, message = "业务单号长度不能超过100个字符")
    @Schema(description = "业务单号", example = "ORDER-2024-001")
    private String businessNo;

    @NotNull(message = "业务类型不能为空")
    @Schema(description = "业务类型", example = "SALE")
    private InventoryLog.BusinessType businessType;

    @DecimalMin(value = "0.00", message = "单价不能为负数")
    @Digits(integer = 10, fraction = 2, message = "单价格式不正确")
    @Schema(description = "单价", example = "199.99")
    private BigDecimal unitPrice;

    @Schema(description = "操作人ID", example = "1")
    private Long operatorId;

    @Size(max = 50, message = "操作人姓名长度不能超过50个字符")
    @Schema(description = "操作人姓名", example = "管理员")
    private String operatorName;

    @Size(max = 500, message = "操作备注长度不能超过500个字符")
    @Schema(description = "操作备注")
    private String remark;
}
