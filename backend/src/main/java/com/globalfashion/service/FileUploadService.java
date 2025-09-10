package com.globalfashion.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import com.globalfashion.dto.request.ChunkUploadRequest;
import com.globalfashion.dto.request.FileUploadRequest;
import com.globalfashion.dto.response.ChunkUploadResponse;
import com.globalfashion.dto.response.FileInfoResponse;
import com.globalfashion.dto.response.FileUploadProgressResponse;
import com.globalfashion.entity.FileInfo.BusinessType;
import com.globalfashion.entity.FileInfo.FileStatus;

/**
 * 文件上传服务接口
 *
 * @author GlobalFashion
 */
public interface FileUploadService {

    // ==================== 文件上传接口 ====================
    /**
     * 单文件上传
     *
     * @param file 上传的文件
     * @param request 上传请求参数
     * @param uploaderId 上传者ID
     * @return 文件信息
     */
    FileInfoResponse uploadFile(MultipartFile file, FileUploadRequest request, Long uploaderId);

    /**
     * 多文件上传
     *
     * @param files 上传的文件列表
     * @param request 上传请求参数
     * @param uploaderId 上传者ID
     * @return 文件信息列表
     */
    List<FileInfoResponse> uploadMultipleFiles(List<MultipartFile> files, FileUploadRequest request, Long uploaderId);

    /**
     * 分片上传
     *
     * @param file 文件分片
     * @param request 分片上传请求
     * @param uploaderId 上传者ID
     * @return 分片上传响应
     */
    ChunkUploadResponse uploadChunk(MultipartFile file, ChunkUploadRequest request, Long uploaderId);

    /**
     * 获取上传进度
     *
     * @param fileIdentifier 文件标识
     * @return 上传进度信息
     */
    FileUploadProgressResponse getUploadProgress(String fileIdentifier);

    /**
     * 取消上传
     *
     * @param fileIdentifier 文件标识
     */
    void cancelUpload(String fileIdentifier);

    // ==================== 文件管理接口 ====================
    /**
     * 获取文件信息
     *
     * @param fileId 文件ID
     * @return 文件信息
     */
    FileInfoResponse getFileInfo(Long fileId);

    /**
     * 根据业务类型和业务ID获取文件列表
     *
     * @param businessType 业务类型
     * @param businessId 业务ID
     * @return 文件信息列表
     */
    List<FileInfoResponse> getFilesByBusinessTypeAndId(BusinessType businessType, Long businessId);

    /**
     * 分页查询用户上传的文件
     *
     * @param uploaderId 上传者ID
     * @param pageable 分页参数
     * @return 文件信息分页列表
     */
    Page<FileInfoResponse> getUserFiles(Long uploaderId, Pageable pageable);

    /**
     * 分页查询文件
     *
     * @param businessType 业务类型（可选）
     * @param fileType 文件类型（可选）
     * @param pageable 分页参数
     * @return 文件信息分页列表
     */
    Page<FileInfoResponse> getFiles(BusinessType businessType, String fileType, Pageable pageable);

    /**
     * 删除文件
     *
     * @param fileId 文件ID
     * @param uploaderId 删除者ID
     */
    void deleteFile(Long fileId, Long uploaderId);

    /**
     * 批量删除文件
     *
     * @param fileIds 文件ID列表
     * @param uploaderId 删除者ID
     */
    void batchDeleteFiles(List<Long> fileIds, Long uploaderId);

    /**
     * 更新文件状态
     *
     * @param fileId 文件ID
     * @param status 新状态
     */
    void updateFileStatus(Long fileId, FileStatus status);

    // ==================== 文件处理接口 ====================
    /**
     * 生成缩略图
     *
     * @param fileId 文件ID
     * @param width 缩略图宽度
     * @param height 缩略图高度
     * @return 缩略图URL
     */
    String generateThumbnail(Long fileId, Integer width, Integer height);

    /**
     * 压缩图片
     *
     * @param fileId 文件ID
     * @param quality 压缩质量（0.1-1.0）
     * @return 压缩后的文件信息
     */
    FileInfoResponse compressImage(Long fileId, Double quality);

    /**
     * 调整图片尺寸
     *
     * @param fileId 文件ID
     * @param width 目标宽度
     * @param height 目标高度
     * @return 调整后的文件信息
     */
    FileInfoResponse resizeImage(Long fileId, Integer width, Integer height);

    // ==================== 文件下载接口 ====================
    /**
     * 获取文件下载URL
     *
     * @param fileId 文件ID
     * @return 下载URL
     */
    String getDownloadUrl(Long fileId);

    /**
     * 记录文件下载
     *
     * @param fileId 文件ID
     */
    void recordDownload(Long fileId);

    // ==================== 文件验证接口 ====================
    /**
     * 验证文件类型
     *
     * @param file 文件
     * @param allowedTypes 允许的文件类型列表
     * @return 是否通过验证
     */
    boolean validateFileType(MultipartFile file, List<String> allowedTypes);

    /**
     * 验证文件大小
     *
     * @param file 文件
     * @param maxSize 最大文件大小（字节）
     * @return 是否通过验证
     */
    boolean validateFileSize(MultipartFile file, Long maxSize);

    /**
     * 计算文件哈希值
     *
     * @param file 文件
     * @return MD5哈希值
     */
    String calculateFileHash(MultipartFile file);

    /**
     * 检查重复文件
     *
     * @param fileHash 文件哈希值
     * @return 是否存在重复文件
     */
    boolean isDuplicateFile(String fileHash);

    // ==================== 文件清理接口 ====================
    /**
     * 清理孤儿文件
     *
     * @return 清理的文件数量
     */
    int cleanOrphanFiles();

    /**
     * 清理过期文件
     *
     * @param days 过期天数
     * @return 清理的文件数量
     */
    int cleanExpiredFiles(Integer days);

    /**
     * 获取文件统计信息
     *
     * @return 统计信息（各业务类型文件数量、总大小等）
     */
    java.util.Map<String, Object> getFileStatistics();
}
