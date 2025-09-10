package com.globalfashion.dto.response;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 库存响应DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "库存响应")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class InventoryResponse {

    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @Schema(description = "商品SKU", example = "SHOE-001")
    private String productSku;

    @Schema(description = "商品名称", example = "时尚运动鞋")
    private String productName;

    @Schema(description = "当前库存", example = "100")
    private Integer currentStock;

    @Schema(description = "可用库存", example = "95")
    private Integer availableStock;

    @Schema(description = "预占库存", example = "5")
    private Integer reservedStock;

    @Schema(description = "销售中库存", example = "10")
    private Integer soldStock;

    @Schema(description = "低库存阈值", example = "10")
    private Integer lowStockThreshold;

    @Schema(description = "是否低库存", example = "false")
    private Boolean isLowStock;

    @Schema(description = "是否缺货", example = "false")
    private Boolean isOutOfStock;

    @Schema(description = "库存状态", example = "NORMAL")
    private StockStatus status;

    @Schema(description = "最后更新时间")
    private LocalDateTime lastUpdated;

    /**
     * 库存状态枚举
     */
    public enum StockStatus {
        NORMAL("正常"),
        LOW_STOCK("低库存"),
        OUT_OF_STOCK("缺货"),
        DISCONTINUED("停产");

        private final String description;

        StockStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 计算库存状态
     */
    public void calculateStatus() {
        if (currentStock == null || currentStock <= 0) {
            this.status = StockStatus.OUT_OF_STOCK;
            this.isOutOfStock = true;
            this.isLowStock = false;
        } else if (lowStockThreshold != null && currentStock <= lowStockThreshold) {
            this.status = StockStatus.LOW_STOCK;
            this.isLowStock = true;
            this.isOutOfStock = false;
        } else {
            this.status = StockStatus.NORMAL;
            this.isLowStock = false;
            this.isOutOfStock = false;
        }
    }
}
