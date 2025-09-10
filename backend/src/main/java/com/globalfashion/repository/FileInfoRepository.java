package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.FileInfo;
import com.globalfashion.entity.FileInfo.BusinessType;
import com.globalfashion.entity.FileInfo.FileStatus;

/**
 * 文件信息仓储接口
 *
 * @author GlobalFashion
 */
@Repository
public interface FileInfoRepository extends JpaRepository<FileInfo, Long> {

    /**
     * 根据存储文件名查找文件
     */
    Optional<FileInfo> findByStoredName(String storedName);

    /**
     * 根据文件哈希值查找文件
     */
    Optional<FileInfo> findByFileHash(String fileHash);

    /**
     * 根据业务类型和业务ID查找文件列表
     */
    List<FileInfo> findByBusinessTypeAndBusinessIdAndFileStatusOrderByCreatedAtDesc(
            BusinessType businessType, Long businessId, FileStatus fileStatus);

    /**
     * 根据上传者查找文件列表
     */
    Page<FileInfo> findByUploaderIdAndFileStatus(Long uploaderId, FileStatus fileStatus, Pageable pageable);

    /**
     * 根据文件类型查找文件列表
     */
    Page<FileInfo> findByFileTypeContainingAndFileStatus(String fileType, FileStatus fileStatus, Pageable pageable);

    /**
     * 根据业务类型分页查询文件
     */
    Page<FileInfo> findByBusinessTypeAndFileStatus(BusinessType businessType, FileStatus fileStatus, Pageable pageable);

    /**
     * 查找指定时间范围内上传的文件
     */
    @Query("SELECT f FROM FileInfo f WHERE f.createdAt BETWEEN :startTime AND :endTime AND f.fileStatus = :status ORDER BY f.createdAt DESC")
    List<FileInfo> findByCreatedAtBetweenAndFileStatus(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("status") FileStatus status);

    /**
     * 查找大文件列表
     */
    @Query("SELECT f FROM FileInfo f WHERE f.fileSize > :minSize AND f.fileStatus = :status ORDER BY f.fileSize DESC")
    List<FileInfo> findLargeFiles(@Param("minSize") Long minSize, @Param("status") FileStatus status);

    /**
     * 统计各业务类型文件数量
     */
    @Query("SELECT f.businessType, COUNT(f) FROM FileInfo f WHERE f.fileStatus = :status GROUP BY f.businessType")
    List<Object[]> countByBusinessTypeAndFileStatus(@Param("status") FileStatus status);

    /**
     * 统计文件总大小
     */
    @Query("SELECT SUM(f.fileSize) FROM FileInfo f WHERE f.fileStatus = :status")
    Long sumFileSizeByFileStatus(@Param("status") FileStatus status);

    /**
     * 查找孤儿文件（没有关联业务的文件）
     */
    @Query("SELECT f FROM FileInfo f WHERE f.businessId IS NULL AND f.fileStatus = :status AND f.createdAt < :beforeTime")
    List<FileInfo> findOrphanFiles(@Param("status") FileStatus status, @Param("beforeTime") LocalDateTime beforeTime);

    /**
     * 批量更新文件状态
     */
    @Modifying
    @Query("UPDATE FileInfo f SET f.fileStatus = :newStatus WHERE f.id IN :ids")
    int batchUpdateFileStatus(@Param("ids") List<Long> ids, @Param("newStatus") FileStatus newStatus);

    /**
     * 增加文件下载次数
     */
    @Modifying
    @Query("UPDATE FileInfo f SET f.downloadCount = f.downloadCount + 1 WHERE f.id = :id")
    int incrementDownloadCount(@Param("id") Long id);

    /**
     * 查找重复文件（相同哈希值）
     */
    @Query("SELECT f FROM FileInfo f WHERE f.fileHash = :fileHash AND f.fileStatus = :status")
    List<FileInfo> findDuplicateFiles(@Param("fileHash") String fileHash, @Param("status") FileStatus status);

    /**
     * 检查文件名是否存在
     */
    boolean existsByStoredNameAndFileStatus(String storedName, FileStatus fileStatus);

    /**
     * 统计用户上传文件总大小
     */
    @Query("SELECT SUM(f.fileSize) FROM FileInfo f WHERE f.uploaderId = :uploaderId AND f.fileStatus = :status")
    Long sumFileSizeByUploaderIdAndFileStatus(@Param("uploaderId") Long uploaderId, @Param("status") FileStatus status);

    /**
     * 查找需要清理的过期文件
     */
    @Query("SELECT f FROM FileInfo f WHERE f.fileStatus = :status AND f.createdAt < :expireTime")
    List<FileInfo> findExpiredFiles(@Param("status") FileStatus status, @Param("expireTime") LocalDateTime expireTime);
}
