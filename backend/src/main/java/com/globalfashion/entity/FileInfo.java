package com.globalfashion.entity;

import java.math.BigDecimal;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 文件信息实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "file_infos", indexes = {
    @Index(name = "idx_file_hash", columnList = "file_hash"),
    @Index(name = "idx_file_type", columnList = "file_type"),
    @Index(name = "idx_business_type", columnList = "business_type"),
    @Index(name = "idx_uploader", columnList = "uploader_id"),
    @Index(name = "idx_file_status", columnList = "file_status")
})
@Schema(description = "文件信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class FileInfo extends BaseEntity {

    @NotBlank(message = "原始文件名不能为空")
    @Size(max = 255, message = "原始文件名长度不能超过255个字符")
    @Column(name = "original_name", nullable = false, length = 255)
    @Schema(description = "原始文件名", example = "product-image.jpg")
    private String originalName;

    @NotBlank(message = "存储文件名不能为空")
    @Size(max = 255, message = "存储文件名长度不能超过255个字符")
    @Column(name = "stored_name", nullable = false, length = 255, unique = true)
    @Schema(description = "存储文件名", example = "20240909123456_abc123.jpg")
    private String storedName;

    @NotBlank(message = "文件路径不能为空")
    @Size(max = 500, message = "文件路径长度不能超过500个字符")
    @Column(name = "file_path", nullable = false, length = 500)
    @Schema(description = "文件存储路径", example = "/uploads/images/2024/09/09/")
    private String filePath;

    @NotBlank(message = "文件URL不能为空")
    @Size(max = 1000, message = "文件URL长度不能超过1000个字符")
    @Column(name = "file_url", nullable = false, length = 1000)
    @Schema(description = "文件访问URL", example = "https://cdn.example.com/uploads/images/2024/09/09/20240909123456_abc123.jpg")
    private String fileUrl;

    @NotNull(message = "文件大小不能为空")
    @Min(value = 0, message = "文件大小不能为负数")
    @Column(name = "file_size", nullable = false)
    @Schema(description = "文件大小（字节）", example = "1048576")
    private Long fileSize;

    @NotBlank(message = "文件类型不能为空")
    @Size(max = 100, message = "文件类型长度不能超过100个字符")
    @Column(name = "file_type", nullable = false, length = 100)
    @Schema(description = "文件MIME类型", example = "image/jpeg")
    private String fileType;

    @Size(max = 20, message = "文件扩展名长度不能超过20个字符")
    @Column(name = "file_extension", length = 20)
    @Schema(description = "文件扩展名", example = "jpg")
    private String fileExtension;

    @Size(max = 64, message = "文件哈希值长度不能超过64个字符")
    @Column(name = "file_hash", length = 64)
    @Schema(description = "文件MD5哈希值", example = "d41d8cd98f00b204e9800998ecf8427e")
    private String fileHash;

    @NotNull(message = "业务类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", nullable = false, length = 50)
    @Schema(description = "业务类型")
    private BusinessType businessType;

    @Column(name = "business_id")
    @Schema(description = "关联业务ID", example = "1001")
    private Long businessId;

    @Column(name = "uploader_id")
    @Schema(description = "上传者用户ID", example = "1")
    private Long uploaderId;

    @NotNull(message = "文件状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "file_status", nullable = false, length = 20)
    @Schema(description = "文件状态")
    private FileStatus fileStatus = FileStatus.ACTIVE;

    @Min(value = 0, message = "图片宽度不能为负数")
    @Column(name = "image_width")
    @Schema(description = "图片宽度（像素）", example = "1920")
    private Integer imageWidth;

    @Min(value = 0, message = "图片高度不能为负数")
    @Column(name = "image_height")
    @Schema(description = "图片高度（像素）", example = "1080")
    private Integer imageHeight;

    @DecimalMin(value = "0.0", message = "图片质量不能为负数")
    @Digits(integer = 1, fraction = 2, message = "图片质量格式不正确")
    @Column(name = "image_quality", precision = 3, scale = 2)
    @Schema(description = "图片质量（0.0-1.0）", example = "0.85")
    private BigDecimal imageQuality;

    @Size(max = 500, message = "缩略图URL长度不能超过500个字符")
    @Column(name = "thumbnail_url", length = 500)
    @Schema(description = "缩略图URL")
    private String thumbnailUrl;

    @Size(max = 1000, message = "文件描述长度不能超过1000个字符")
    @Column(name = "description", length = 1000)
    @Schema(description = "文件描述")
    private String description;

    @Min(value = 0, message = "下载次数不能为负数")
    @Column(name = "download_count", nullable = false, columnDefinition = "INTEGER DEFAULT 0")
    @Schema(description = "下载次数", example = "0")
    private Integer downloadCount = 0;

    /**
     * 业务类型枚举
     */
    public enum BusinessType {
        PRODUCT_IMAGE("商品图片"),
        USER_AVATAR("用户头像"),
        BRAND_LOGO("品牌标志"),
        CATEGORY_ICON("分类图标"),
        REVIEW_IMAGE("评价图片"),
        ADVERTISEMENT("广告图片"),
        SYSTEM_CONFIG("系统配置"),
        OTHER("其他");

        private final String description;

        BusinessType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 文件状态枚举
     */
    public enum FileStatus {
        UPLOADING("上传中"),
        ACTIVE("正常"),
        DELETED("已删除"),
        EXPIRED("已过期"),
        BLOCKED("已屏蔽");

        private final String description;

        FileStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
