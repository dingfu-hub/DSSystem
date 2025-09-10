package com.globalfashion.dto.response;

import java.time.LocalDateTime;

import com.globalfashion.entity.DeliveryProgress.ProgressStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 配送进度响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "配送进度信息响应")
public class DeliveryProgressResponse {

    @Schema(description = "进度ID", example = "1")
    private Long id;

    @Schema(description = "物流订单ID", example = "1")
    private Long logisticsOrderId;

    @Schema(description = "进度状态")
    private ProgressStatus progressStatus;

    @Schema(description = "进度状态描述")
    private String progressStatusDescription;

    @Schema(description = "进度描述", example = "您的快件已到达【北京转运中心】")
    private String progressDescription;

    @Schema(description = "进度时间", example = "2024-09-09T10:30:00")
    private LocalDateTime progressTime;

    @Schema(description = "当前位置", example = "北京转运中心")
    private String location;

    @Schema(description = "操作人员", example = "张三")
    private String operator;

    @Schema(description = "是否为关键节点", example = "true")
    private Boolean isKeyNode;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
