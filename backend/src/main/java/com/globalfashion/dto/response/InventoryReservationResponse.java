package com.globalfashion.dto.response;

import java.time.LocalDateTime;

import com.globalfashion.entity.InventoryReservation;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 库存预占响应DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "库存预占响应")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class InventoryReservationResponse {

    @Schema(description = "预占ID", example = "1")
    private Long id;

    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @Schema(description = "商品SKU", example = "SHOE-001")
    private String productSku;

    @Schema(description = "商品名称", example = "时尚运动鞋")
    private String productName;

    @Schema(description = "预占数量", example = "5")
    private Integer reservedQuantity;

    @Schema(description = "业务单号", example = "ORDER-2024-001")
    private String businessNo;

    @Schema(description = "业务类型", example = "ORDER")
    private InventoryReservation.BusinessType businessType;

    @Schema(description = "业务类型描述", example = "订单")
    private String businessTypeDescription;

    @Schema(description = "预占状态", example = "ACTIVE")
    private InventoryReservation.ReservationStatus status;

    @Schema(description = "状态描述", example = "生效中")
    private String statusDescription;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "用户姓名", example = "张三")
    private String userName;

    @Schema(description = "预占到期时间")
    private LocalDateTime expiredAt;

    @Schema(description = "确认时间")
    private LocalDateTime confirmedAt;

    @Schema(description = "释放时间")
    private LocalDateTime releasedAt;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    @Schema(description = "是否有效", example = "true")
    private Boolean isActive;

    @Schema(description = "是否已过期", example = "false")
    private Boolean isExpired;

    /**
     * 设置业务类型描述
     */
    public void setBusinessTypeDescription() {
        if (businessType != null) {
            this.businessTypeDescription = businessType.getDescription();
        }
    }

    /**
     * 设置状态描述
     */
    public void setStatusDescription() {
        if (status != null) {
            this.statusDescription = status.getDescription();
        }
    }

    /**
     * 计算状态
     */
    public void calculateStatus() {
        this.isActive = InventoryReservation.ReservationStatus.ACTIVE.equals(status)
                && (expiredAt == null || expiredAt.isAfter(LocalDateTime.now()));
        this.isExpired = expiredAt != null && expiredAt.isBefore(LocalDateTime.now());
    }
}
