package com.globalfashion.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文件上传进度响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "文件上传进度响应")
public class FileUploadProgressResponse {

    @Schema(description = "文件标识", example = "file_abc123")
    private String fileIdentifier;

    @Schema(description = "文件名", example = "large-file.zip")
    private String fileName;

    @Schema(description = "上传状态")
    private UploadStatus status;

    @Schema(description = "上传状态描述")
    private String statusDescription;

    @Schema(description = "上传进度百分比", example = "75.5")
    private Double progressPercentage;

    @Schema(description = "已上传大小（字节）", example = "7864320")
    private Long uploadedSize;

    @Schema(description = "文件总大小（字节）", example = "10485760")
    private Long totalSize;

    @Schema(description = "已上传分片数", example = "7")
    private Integer uploadedChunks;

    @Schema(description = "总分片数", example = "10")
    private Integer totalChunks;

    @Schema(description = "上传速度（字节/秒）", example = "1048576")
    private Long uploadSpeed;

    @Schema(description = "预计剩余时间（秒）", example = "30")
    private Long estimatedTimeRemaining;

    @Schema(description = "错误信息")
    private String errorMessage;

    /**
     * 上传状态枚举
     */
    public enum UploadStatus {
        WAITING("等待中"),
        UPLOADING("上传中"),
        PAUSED("已暂停"),
        COMPLETED("上传完成"),
        FAILED("上传失败"),
        CANCELLED("已取消");

        private final String description;

        UploadStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
