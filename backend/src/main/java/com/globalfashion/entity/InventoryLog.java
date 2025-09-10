package com.globalfashion.entity;

import java.math.BigDecimal;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 库存操作记录实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "inventory_logs")
@Schema(description = "库存操作记录信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class InventoryLog extends BaseEntity {

    @NotNull(message = "商品ID不能为空")
    @Column(name = "product_id", nullable = false)
    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    @Schema(description = "商品信息")
    private Product product;

    @NotNull(message = "操作类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "operation_type", nullable = false, length = 20)
    @Schema(description = "操作类型")
    private OperationType operationType;

    @NotNull(message = "数量变化不能为空")
    @Column(name = "quantity_change", nullable = false)
    @Schema(description = "数量变化", example = "-10")
    private Integer quantityChange;

    @NotNull(message = "操作前库存不能为空")
    @Column(name = "quantity_before", nullable = false)
    @Schema(description = "操作前库存", example = "100")
    private Integer quantityBefore;

    @NotNull(message = "操作后库存不能为空")
    @Column(name = "quantity_after", nullable = false)
    @Schema(description = "操作后库存", example = "90")
    private Integer quantityAfter;

    @Size(max = 100, message = "业务单号长度不能超过100个字符")
    @Column(name = "business_no", length = 100)
    @Schema(description = "业务单号", example = "ORDER-2024-001")
    private String businessNo;

    @NotNull(message = "业务类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", nullable = false, length = 20)
    @Schema(description = "业务类型")
    private BusinessType businessType;

    @DecimalMin(value = "0.00", message = "单价不能为负数")
    @Digits(integer = 10, fraction = 2, message = "单价格式不正确")
    @Column(name = "unit_price", precision = 12, scale = 2)
    @Schema(description = "单价", example = "199.99")
    private BigDecimal unitPrice;

    @DecimalMin(value = "0.00", message = "金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "金额格式不正确")
    @Column(name = "amount", precision = 12, scale = 2)
    @Schema(description = "涉及金额", example = "1999.90")
    private BigDecimal amount;

    @Column(name = "operator_id")
    @Schema(description = "操作人ID", example = "1")
    private Long operatorId;

    @Size(max = 50, message = "操作人姓名长度不能超过50个字符")
    @Column(name = "operator_name", length = 50)
    @Schema(description = "操作人姓名", example = "管理员")
    private String operatorName;

    @Size(max = 500, message = "操作备注长度不能超过500个字符")
    @Column(name = "remark", length = 500)
    @Schema(description = "操作备注")
    private String remark;

    @Column(name = "is_successful")
    @Schema(description = "操作是否成功", example = "true")
    private Boolean isSuccessful = true;

    @Size(max = 500, message = "失败原因长度不能超过500个字符")
    @Column(name = "failure_reason", length = 500)
    @Schema(description = "失败原因")
    private String failureReason;

    /**
     * 操作类型枚举
     */
    public enum OperationType {
        IN("入库"),
        OUT("出库"),
        RESERVE("预占"),
        RELEASE("释放"),
        ADJUST("调整"),
        RETURN("退货"),
        DAMAGE("损坏"),
        TRANSFER("调拨");

        private final String description;

        OperationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 业务类型枚举
     */
    public enum BusinessType {
        PURCHASE("采购"),
        SALE("销售"),
        ORDER("订单"),
        RETURN("退货"),
        ADJUSTMENT("库存调整"),
        TRANSFER("库存调拨"),
        DAMAGE("损坏报废"),
        MANUAL("手工调整"),
        SYSTEM("系统自动"),
        INVENTORY("盘点");

        private final String description;

        BusinessType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 检查操作是否成功
     */
    public boolean isOperationSuccessful() {
        return Boolean.TRUE.equals(isSuccessful);
    }

    /**
     * 设置操作失败
     */
    public void markAsFailed(String reason) {
        this.isSuccessful = false;
        this.failureReason = reason;
    }

    /**
     * 是否为入库操作
     */
    public boolean isInboundOperation() {
        return OperationType.IN.equals(operationType)
                || OperationType.RETURN.equals(operationType)
                || OperationType.RELEASE.equals(operationType);
    }

    /**
     * 是否为出库操作
     */
    public boolean isOutboundOperation() {
        return OperationType.OUT.equals(operationType)
                || OperationType.RESERVE.equals(operationType)
                || OperationType.DAMAGE.equals(operationType);
    }
}
