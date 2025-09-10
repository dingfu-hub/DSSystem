package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.entity.InventoryLog;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 库存日志响应DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "库存日志响应")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class InventoryLogResponse {

    @Schema(description = "日志ID", example = "1")
    private Long id;

    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @Schema(description = "商品SKU", example = "SHOE-001")
    private String productSku;

    @Schema(description = "商品名称", example = "时尚运动鞋")
    private String productName;

    @Schema(description = "操作类型", example = "OUT")
    private InventoryLog.OperationType operationType;

    @Schema(description = "操作类型描述", example = "出库")
    private String operationTypeDescription;

    @Schema(description = "数量变化", example = "-10")
    private Integer quantityChange;

    @Schema(description = "操作前库存", example = "100")
    private Integer quantityBefore;

    @Schema(description = "操作后库存", example = "90")
    private Integer quantityAfter;

    @Schema(description = "业务单号", example = "ORDER-2024-001")
    private String businessNo;

    @Schema(description = "业务类型", example = "SALE")
    private InventoryLog.BusinessType businessType;

    @Schema(description = "业务类型描述", example = "销售")
    private String businessTypeDescription;

    @Schema(description = "单价", example = "199.99")
    private BigDecimal unitPrice;

    @Schema(description = "涉及金额", example = "1999.90")
    private BigDecimal amount;

    @Schema(description = "操作人ID", example = "1")
    private Long operatorId;

    @Schema(description = "操作人姓名", example = "管理员")
    private String operatorName;

    @Schema(description = "操作备注")
    private String remark;

    @Schema(description = "操作是否成功", example = "true")
    private Boolean isSuccessful;

    @Schema(description = "失败原因")
    private String failureReason;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    /**
     * 设置操作类型描述
     */
    public void setOperationTypeDescription() {
        if (operationType != null) {
            this.operationTypeDescription = operationType.getDescription();
        }
    }

    /**
     * 设置业务类型描述
     */
    public void setBusinessTypeDescription() {
        if (businessType != null) {
            this.businessTypeDescription = businessType.getDescription();
        }
    }
}
