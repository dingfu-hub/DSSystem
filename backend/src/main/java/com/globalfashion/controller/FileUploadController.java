package com.globalfashion.controller;

import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.ChunkUploadRequest;
import com.globalfashion.dto.request.FileUploadRequest;
import com.globalfashion.dto.response.ChunkUploadResponse;
import com.globalfashion.dto.response.FileInfoResponse;
import com.globalfashion.dto.response.FileUploadProgressResponse;
import com.globalfashion.entity.FileInfo.BusinessType;
import com.globalfashion.entity.FileInfo.FileStatus;
import com.globalfashion.service.FileUploadService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 文件上传控制器
 *
 * @author GlobalFashion
 */
@Slf4j
@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Validated
@ConditionalOnBean(FileUploadService.class)
@Tag(name = "文件上传管理", description = "文件上传、下载、处理、验证、存储管理等功能")
public class FileUploadController {

    private final FileUploadService fileUploadService;

    // ==================== 文件上传接口 ====================
    @PostMapping("/upload")
    @Operation(summary = "单文件上传", description = "支持图片、文档等文件类型的上传")
    @ApiResponse(responseCode = "200", description = "上传成功",
            content = @Content(schema = @Schema(implementation = FileInfoResponse.class)))
    public ResponseEntity<ApiResult<FileInfoResponse>> uploadFile(
            @Parameter(description = "上传的文件", required = true) @RequestParam("file") MultipartFile file,
            @Valid @RequestBody FileUploadRequest request,
            HttpServletRequest httpRequest) {

        // 从请求中获取用户ID（实际项目中应该从JWT token或session中获取）
        Long uploaderId = getUserIdFromRequest(httpRequest);

        log.info("用户 {} 上传文件: {}, 大小: {} bytes", uploaderId, file.getOriginalFilename(), file.getSize());

        FileInfoResponse response = fileUploadService.uploadFile(file, request, uploaderId);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PostMapping("/upload/multiple")
    @Operation(summary = "多文件上传", description = "批量上传多个文件")
    @ApiResponse(responseCode = "200", description = "上传成功",
            content = @Content(schema = @Schema(implementation = List.class)))
    public ResponseEntity<ApiResult<List<FileInfoResponse>>> uploadMultipleFiles(
            @Parameter(description = "上传的文件列表", required = true) @RequestParam("files") List<MultipartFile> files,
            @Valid @RequestBody FileUploadRequest request,
            HttpServletRequest httpRequest) {

        Long uploaderId = getUserIdFromRequest(httpRequest);

        log.info("用户 {} 批量上传 {} 个文件", uploaderId, files.size());

        List<FileInfoResponse> responses = fileUploadService.uploadMultipleFiles(files, request, uploaderId);

        return ResponseEntity.ok(ApiResult.success(responses));
    }

    @PostMapping("/upload/chunk")
    @Operation(summary = "分片上传", description = "支持大文件分片上传")
    @ApiResponse(responseCode = "200", description = "分片上传成功",
            content = @Content(schema = @Schema(implementation = ChunkUploadResponse.class)))
    public ResponseEntity<ApiResult<ChunkUploadResponse>> uploadChunk(
            @Parameter(description = "文件分片", required = true) @RequestParam("chunk") MultipartFile chunk,
            @Valid @RequestBody ChunkUploadRequest request,
            HttpServletRequest httpRequest) {

        Long uploaderId = getUserIdFromRequest(httpRequest);

        log.debug("用户 {} 上传分片 {}/{}: {}", uploaderId,
                request.getChunkNumber() + 1, request.getTotalChunks(), request.getFileName());

        ChunkUploadResponse response = fileUploadService.uploadChunk(chunk, request, uploaderId);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/upload/progress/{fileIdentifier}")
    @Operation(summary = "获取上传进度", description = "查询分片上传的进度信息")
    public ResponseEntity<ApiResult<FileUploadProgressResponse>> getUploadProgress(
            @Parameter(description = "文件标识") @PathVariable String fileIdentifier) {

        FileUploadProgressResponse response = fileUploadService.getUploadProgress(fileIdentifier);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @DeleteMapping("/upload/cancel/{fileIdentifier}")
    @Operation(summary = "取消上传", description = "取消分片上传并清理临时文件")
    public ResponseEntity<ApiResult<Void>> cancelUpload(
            @Parameter(description = "文件标识") @PathVariable String fileIdentifier) {

        fileUploadService.cancelUpload(fileIdentifier);

        return ResponseEntity.ok(ApiResult.success());
    }

    // ==================== 文件管理接口 ====================
    @GetMapping("/{fileId}")
    @Operation(summary = "获取文件信息", description = "根据文件ID获取文件详细信息")
    public ResponseEntity<ApiResult<FileInfoResponse>> getFileInfo(
            @Parameter(description = "文件ID") @PathVariable Long fileId) {

        FileInfoResponse response = fileUploadService.getFileInfo(fileId);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/business/{businessType}/{businessId}")
    @Operation(summary = "获取业务相关文件", description = "根据业务类型和业务ID获取关联的文件列表")
    public ResponseEntity<ApiResult<List<FileInfoResponse>>> getBusinessFiles(
            @Parameter(description = "业务类型") @PathVariable BusinessType businessType,
            @Parameter(description = "业务ID") @PathVariable Long businessId) {

        List<FileInfoResponse> responses = fileUploadService.getFilesByBusinessTypeAndId(businessType, businessId);

        return ResponseEntity.ok(ApiResult.success(responses));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户上传的文件", description = "分页查询指定用户上传的文件列表")
    public ResponseEntity<ApiResult<Page<FileInfoResponse>>> getUserFiles(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<FileInfoResponse> response = fileUploadService.getUserFiles(userId, pageable);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping
    @Operation(summary = "分页查询文件", description = "根据条件分页查询文件列表")
    public ResponseEntity<ApiResult<Page<FileInfoResponse>>> getFiles(
            @Parameter(description = "业务类型") @RequestParam(required = false) BusinessType businessType,
            @Parameter(description = "文件类型") @RequestParam(required = false) String fileType,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<FileInfoResponse> response = fileUploadService.getFiles(businessType, fileType, pageable);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @DeleteMapping("/{fileId}")
    @Operation(summary = "删除文件", description = "删除指定的文件")
    public ResponseEntity<ApiResult<Void>> deleteFile(
            @Parameter(description = "文件ID") @PathVariable Long fileId,
            HttpServletRequest request) {

        Long userId = getUserIdFromRequest(request);

        fileUploadService.deleteFile(fileId, userId);

        return ResponseEntity.ok(ApiResult.success());
    }

    @DeleteMapping("/batch")
    @Operation(summary = "批量删除文件", description = "批量删除多个文件")
    public ResponseEntity<ApiResult<Void>> batchDeleteFiles(
            @Parameter(description = "文件ID列表") @RequestParam List<Long> fileIds,
            HttpServletRequest request) {

        Long userId = getUserIdFromRequest(request);

        fileUploadService.batchDeleteFiles(fileIds, userId);

        return ResponseEntity.ok(ApiResult.success());
    }

    @PutMapping("/{fileId}/status")
    @Operation(summary = "更新文件状态", description = "更新文件的状态")
    public ResponseEntity<ApiResult<Void>> updateFileStatus(
            @Parameter(description = "文件ID") @PathVariable Long fileId,
            @Parameter(description = "新状态") @RequestParam FileStatus status) {

        fileUploadService.updateFileStatus(fileId, status);

        return ResponseEntity.ok(ApiResult.success());
    }

    // ==================== 文件处理接口 ====================
    @PostMapping("/{fileId}/thumbnail")
    @Operation(summary = "生成缩略图", description = "为图片文件生成缩略图")
    public ResponseEntity<ApiResult<String>> generateThumbnail(
            @Parameter(description = "文件ID") @PathVariable Long fileId,
            @Parameter(description = "缩略图宽度") @RequestParam(defaultValue = "150") Integer width,
            @Parameter(description = "缩略图高度") @RequestParam(defaultValue = "150") Integer height) {

        String thumbnailUrl = fileUploadService.generateThumbnail(fileId, width, height);

        return ResponseEntity.ok(ApiResult.success(thumbnailUrl));
    }

    @PostMapping("/{fileId}/compress")
    @Operation(summary = "压缩图片", description = "压缩图片文件以减少存储空间")
    public ResponseEntity<ApiResult<FileInfoResponse>> compressImage(
            @Parameter(description = "文件ID") @PathVariable Long fileId,
            @Parameter(description = "压缩质量") @RequestParam(defaultValue = "0.8") Double quality) {

        FileInfoResponse response = fileUploadService.compressImage(fileId, quality);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PostMapping("/{fileId}/resize")
    @Operation(summary = "调整图片尺寸", description = "调整图片的宽度和高度")
    public ResponseEntity<ApiResult<FileInfoResponse>> resizeImage(
            @Parameter(description = "文件ID") @PathVariable Long fileId,
            @Parameter(description = "目标宽度") @RequestParam Integer width,
            @Parameter(description = "目标高度") @RequestParam Integer height) {

        FileInfoResponse response = fileUploadService.resizeImage(fileId, width, height);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    // ==================== 文件下载接口 ====================
    @GetMapping("/{fileId}/download-url")
    @Operation(summary = "获取下载链接", description = "获取文件的下载URL")
    public ResponseEntity<ApiResult<String>> getDownloadUrl(
            @Parameter(description = "文件ID") @PathVariable Long fileId) {

        String downloadUrl = fileUploadService.getDownloadUrl(fileId);

        return ResponseEntity.ok(ApiResult.success(downloadUrl));
    }

    @PostMapping("/{fileId}/download")
    @Operation(summary = "记录下载", description = "记录文件下载次数")
    public ResponseEntity<ApiResult<Void>> recordDownload(
            @Parameter(description = "文件ID") @PathVariable Long fileId) {

        fileUploadService.recordDownload(fileId);

        return ResponseEntity.ok(ApiResult.success());
    }

    // ==================== 文件统计接口 ====================
    @GetMapping("/statistics")
    @Operation(summary = "获取文件统计", description = "获取文件上传统计信息")
    public ResponseEntity<ApiResult<java.util.Map<String, Object>>> getFileStatistics() {

        java.util.Map<String, Object> statistics = fileUploadService.getFileStatistics();

        return ResponseEntity.ok(ApiResult.success(statistics));
    }

    // ==================== 文件清理接口 ====================
    @DeleteMapping("/cleanup/orphans")
    @Operation(summary = "清理孤儿文件", description = "清理没有业务关联的孤儿文件")
    public ResponseEntity<ApiResult<Integer>> cleanOrphanFiles() {

        int cleanedCount = fileUploadService.cleanOrphanFiles();

        log.info("清理孤儿文件完成，清理数量: {}", cleanedCount);

        return ResponseEntity.ok(ApiResult.success(cleanedCount));
    }

    @DeleteMapping("/cleanup/expired")
    @Operation(summary = "清理过期文件", description = "清理过期的临时文件")
    public ResponseEntity<ApiResult<Integer>> cleanExpiredFiles(
            @Parameter(description = "过期天数") @RequestParam(defaultValue = "30") Integer days) {

        int cleanedCount = fileUploadService.cleanExpiredFiles(days);

        log.info("清理过期文件完成，清理数量: {}", cleanedCount);

        return ResponseEntity.ok(ApiResult.success(cleanedCount));
    }

    // ==================== 私有辅助方法 ====================
    /**
     * 从请求中获取用户ID 实际项目中应该从JWT token或session中获取
     */
    private Long getUserIdFromRequest(HttpServletRequest request) {
        // 临时实现：从请求头获取用户ID
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader != null) {
            try {
                return Long.parseLong(userIdHeader);
            } catch (NumberFormatException e) {
                log.warn("无效的用户ID格式: {}", userIdHeader);
            }
        }

        // 默认返回1（实际项目中应该抛出认证异常）
        return 1L;
    }
}
