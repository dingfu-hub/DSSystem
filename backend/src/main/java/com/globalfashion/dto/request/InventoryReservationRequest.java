package com.globalfashion.dto.request;

import java.time.LocalDateTime;

import com.globalfashion.entity.InventoryReservation;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 库存预占请求DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "库存预占请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class InventoryReservationRequest {

    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @NotNull(message = "预占数量不能为空")
    @Min(value = 1, message = "预占数量必须大于0")
    @Schema(description = "预占数量", example = "5")
    private Integer reservedQuantity;

    @NotBlank(message = "业务单号不能为空")
    @Size(max = 100, message = "业务单号长度不能超过100个字符")
    @Schema(description = "业务单号", example = "ORDER-2024-001")
    private String businessNo;

    @NotNull(message = "业务类型不能为空")
    @Schema(description = "业务类型", example = "ORDER")
    private InventoryReservation.BusinessType businessType;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Size(max = 50, message = "用户姓名长度不能超过50个字符")
    @Schema(description = "用户姓名", example = "张三")
    private String userName;

    @Schema(description = "预占到期时间")
    private LocalDateTime expiredAt;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "备注")
    private String remark;
}
