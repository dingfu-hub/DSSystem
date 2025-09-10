package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.entity.FileInfo.BusinessType;
import com.globalfashion.entity.FileInfo.FileStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 文件信息响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "文件信息响应")
public class FileInfoResponse {

    @Schema(description = "文件ID", example = "1")
    private Long id;

    @Schema(description = "原始文件名", example = "product-image.jpg")
    private String originalName;

    @Schema(description = "存储文件名", example = "20240909123456_abc123.jpg")
    private String storedName;

    @Schema(description = "文件访问URL", example = "https://cdn.example.com/uploads/images/2024/09/09/20240909123456_abc123.jpg")
    private String fileUrl;

    @Schema(description = "文件大小（字节）", example = "1048576")
    private Long fileSize;

    @Schema(description = "文件类型", example = "image/jpeg")
    private String fileType;

    @Schema(description = "文件扩展名", example = "jpg")
    private String fileExtension;

    @Schema(description = "文件哈希值", example = "d41d8cd98f00b204e9800998ecf8427e")
    private String fileHash;

    @Schema(description = "业务类型")
    private BusinessType businessType;

    @Schema(description = "业务类型描述")
    private String businessTypeDescription;

    @Schema(description = "关联业务ID", example = "1001")
    private Long businessId;

    @Schema(description = "上传者用户ID", example = "1")
    private Long uploaderId;

    @Schema(description = "文件状态")
    private FileStatus fileStatus;

    @Schema(description = "文件状态描述")
    private String fileStatusDescription;

    @Schema(description = "图片宽度（像素）", example = "1920")
    private Integer imageWidth;

    @Schema(description = "图片高度（像素）", example = "1080")
    private Integer imageHeight;

    @Schema(description = "图片质量", example = "0.85")
    private BigDecimal imageQuality;

    @Schema(description = "缩略图URL")
    private String thumbnailUrl;

    @Schema(description = "文件描述")
    private String description;

    @Schema(description = "下载次数", example = "0")
    private Integer downloadCount;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
