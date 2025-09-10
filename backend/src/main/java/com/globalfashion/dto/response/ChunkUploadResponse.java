package com.globalfashion.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分片上传响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "分片上传响应")
public class ChunkUploadResponse {

    @Schema(description = "文件标识", example = "file_abc123")
    private String fileIdentifier;

    @Schema(description = "当前分片序号", example = "0")
    private Integer chunkNumber;

    @Schema(description = "分片上传状态")
    private ChunkStatus chunkStatus;

    @Schema(description = "分片上传状态描述")
    private String chunkStatusDescription;

    @Schema(description = "上传是否完成", example = "false")
    private Boolean uploadCompleted;

    @Schema(description = "已上传分片列表", example = "[0, 1, 2, 3]")
    private java.util.List<Integer> uploadedChunks;

    @Schema(description = "丢失分片列表", example = "[4, 5]")
    private java.util.List<Integer> missingChunks;

    @Schema(description = "文件信息（上传完成后返回）")
    private FileInfoResponse fileInfo;

    @Schema(description = "错误信息")
    private String errorMessage;

    /**
     * 分片状态枚举
     */
    public enum ChunkStatus {
        SUCCESS("成功"),
        FAILED("失败"),
        DUPLICATE("重复"),
        INVALID("无效");

        private final String description;

        ChunkStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
