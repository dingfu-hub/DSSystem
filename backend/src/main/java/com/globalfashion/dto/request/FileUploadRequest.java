package com.globalfashion.dto.request;

import java.math.BigDecimal;

import com.globalfashion.entity.FileInfo.BusinessType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 文件上传请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "文件上传请求")
public class FileUploadRequest {

    @NotNull(message = "业务类型不能为空")
    @Schema(description = "业务类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private BusinessType businessType;

    @Schema(description = "关联业务ID", example = "1001")
    private Long businessId;

    @Size(max = 1000, message = "文件描述长度不能超过1000个字符")
    @Schema(description = "文件描述")
    private String description;

    @Min(value = 1, message = "图片宽度必须大于0")
    @Max(value = 10000, message = "图片宽度不能超过10000")
    @Schema(description = "目标图片宽度（像素）", example = "800")
    private Integer targetWidth;

    @Min(value = 1, message = "图片高度必须大于0")
    @Max(value = 10000, message = "图片高度不能超过10000")
    @Schema(description = "目标图片高度（像素）", example = "600")
    private Integer targetHeight;

    @DecimalMin(value = "0.1", message = "图片质量必须在0.1-1.0之间")
    @DecimalMax(value = "1.0", message = "图片质量必须在0.1-1.0之间")
    @Digits(integer = 1, fraction = 2, message = "图片质量格式不正确")
    @Schema(description = "图片质量（0.1-1.0）", example = "0.85")
    private BigDecimal imageQuality;

    @Schema(description = "是否生成缩略图", example = "true")
    private Boolean generateThumbnail = true;

    @Min(value = 50, message = "缩略图尺寸必须大于50")
    @Max(value = 500, message = "缩略图尺寸不能超过500")
    @Schema(description = "缩略图尺寸（正方形）", example = "150")
    private Integer thumbnailSize = 150;

    @Schema(description = "是否覆盖同名文件", example = "false")
    private Boolean overwrite = false;
}
