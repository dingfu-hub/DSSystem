package com.globalfashion.dto.response;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 批量发送通知结果响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "批量发送通知结果响应")
public class BatchNotificationResponse {

    @Schema(description = "批次号", example = "BATCH_20240909_001")
    private String batchNumber;

    @Schema(description = "总计发送数量", example = "100")
    private Integer totalCount;

    @Schema(description = "成功发送数量", example = "95")
    private Integer successCount;

    @Schema(description = "失败发送数量", example = "5")
    private Integer failureCount;

    @Schema(description = "成功发送的通知ID列表")
    private List<Long> successNotificationIds;

    @Schema(description = "失败发送的详情列表")
    private List<FailureDetail> failureDetails;

    /**
     * 失败详情内部类
     */
    @Data
    @Schema(description = "发送失败详情")
    public static class FailureDetail {

        @Schema(description = "接收者用户ID", example = "100")
        private Long recipientId;

        @Schema(description = "失败原因", example = "用户邮箱格式不正确")
        private String failureReason;

        @Schema(description = "错误代码", example = "INVALID_EMAIL")
        private String errorCode;
    }
}
