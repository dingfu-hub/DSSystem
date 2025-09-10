package com.globalfashion.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 分片上传请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "分片上传请求")
public class ChunkUploadRequest {

    @NotBlank(message = "文件标识不能为空")
    @Size(max = 100, message = "文件标识长度不能超过100个字符")
    @Schema(description = "文件唯一标识", example = "file_abc123", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fileIdentifier;

    @NotBlank(message = "文件名不能为空")
    @Size(max = 255, message = "文件名长度不能超过255个字符")
    @Schema(description = "文件名", example = "large-file.zip", requiredMode = Schema.RequiredMode.REQUIRED)
    private String fileName;

    @NotNull(message = "分片序号不能为空")
    @Min(value = 0, message = "分片序号不能为负数")
    @Schema(description = "当前分片序号（从0开始）", example = "0", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer chunkNumber;

    @NotNull(message = "分片大小不能为空")
    @Min(value = 1, message = "分片大小必须大于0")
    @Schema(description = "当前分片大小", example = "1048576", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long chunkSize;

    @NotNull(message = "总分片数不能为空")
    @Min(value = 1, message = "总分片数必须大于0")
    @Schema(description = "总分片数", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer totalChunks;

    @NotNull(message = "文件总大小不能为空")
    @Min(value = 1, message = "文件总大小必须大于0")
    @Schema(description = "文件总大小", example = "10485760", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long totalSize;

    @Size(max = 64, message = "分片哈希值长度不能超过64个字符")
    @Schema(description = "当前分片MD5哈希值")
    private String chunkHash;

    @Size(max = 64, message = "文件哈希值长度不能超过64个字符")
    @Schema(description = "整个文件MD5哈希值")
    private String fileHash;
}
