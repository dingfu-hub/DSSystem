package com.globalfashion.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Notification.NotificationType;
import com.globalfashion.entity.Notification.SendChannel;
import com.globalfashion.entity.NotificationTemplate;
import com.globalfashion.entity.NotificationTemplate.TemplateStatus;

/**
 * 通知模板仓储接口
 *
 * @author GlobalFashion
 */
@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {

    /**
     * 根据模板编码查找模板
     */
    Optional<NotificationTemplate> findByTemplateCode(String templateCode);

    /**
     * 检查模板编码是否存在
     */
    boolean existsByTemplateCode(String templateCode);

    /**
     * 根据通知类型和发送渠道查找默认模板
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.notificationType = :type AND t.sendChannel = :channel AND t.isDefault = true AND t.templateStatus = :status")
    Optional<NotificationTemplate> findDefaultTemplate(
            @Param("type") NotificationType notificationType,
            @Param("channel") SendChannel sendChannel,
            @Param("status") TemplateStatus templateStatus);

    /**
     * 根据通知类型和发送渠道查找所有可用模板
     */
    List<NotificationTemplate> findByNotificationTypeAndSendChannelAndTemplateStatusOrderByCreatedAtDesc(
            NotificationType notificationType, SendChannel sendChannel, TemplateStatus templateStatus);

    /**
     * 根据通知类型查找模板
     */
    List<NotificationTemplate> findByNotificationTypeAndTemplateStatusOrderByCreatedAtDesc(
            NotificationType notificationType, TemplateStatus templateStatus);

    /**
     * 根据发送渠道查找模板
     */
    Page<NotificationTemplate> findBySendChannelAndTemplateStatus(
            SendChannel sendChannel, TemplateStatus templateStatus, Pageable pageable);

    /**
     * 根据模板状态分页查询
     */
    Page<NotificationTemplate> findByTemplateStatusOrderByCreatedAtDesc(TemplateStatus templateStatus, Pageable pageable);

    /**
     * 根据语言代码查找模板
     */
    List<NotificationTemplate> findByLanguageCodeAndTemplateStatusOrderByCreatedAtDesc(
            String languageCode, TemplateStatus templateStatus);

    /**
     * 根据创建者查找模板
     */
    Page<NotificationTemplate> findByCreatorIdOrderByCreatedAtDesc(Long creatorId, Pageable pageable);

    /**
     * 模糊查询模板名称
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.templateName LIKE %:keyword% AND t.templateStatus = :status ORDER BY t.createdAt DESC")
    List<NotificationTemplate> findByTemplateNameContaining(@Param("keyword") String keyword, @Param("status") TemplateStatus status);

    /**
     * 更新模板状态
     */
    @Modifying
    @Query("UPDATE NotificationTemplate t SET t.templateStatus = :status WHERE t.id = :id")
    int updateTemplateStatus(@Param("id") Long id, @Param("status") TemplateStatus status);

    /**
     * 更新模板的默认状态
     */
    @Modifying
    @Query("UPDATE NotificationTemplate t SET t.isDefault = :isDefault WHERE t.id = :id")
    int updateDefaultStatus(@Param("id") Long id, @Param("isDefault") Boolean isDefault);

    /**
     * 清除同类型同渠道的其他默认模板
     */
    @Modifying
    @Query("UPDATE NotificationTemplate t SET t.isDefault = false WHERE t.notificationType = :type AND t.sendChannel = :channel AND t.id != :excludeId")
    int clearOtherDefaultTemplates(
            @Param("type") NotificationType notificationType,
            @Param("channel") SendChannel sendChannel,
            @Param("excludeId") Long excludeId);

    /**
     * 根据模板编码和版本查找模板
     */
    Optional<NotificationTemplate> findByTemplateCodeAndVersion(String templateCode, String version);

    /**
     * 查找模板的所有版本
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.templateCode = :templateCode ORDER BY t.createdAt DESC")
    List<NotificationTemplate> findAllVersionsByTemplateCode(@Param("templateCode") String templateCode);

    /**
     * 查找最新版本的模板
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.templateCode = :templateCode ORDER BY t.createdAt DESC")
    Optional<NotificationTemplate> findLatestVersionByTemplateCode(@Param("templateCode") String templateCode);

    /**
     * 统计各状态的模板数量
     */
    @Query("SELECT t.templateStatus, COUNT(t) FROM NotificationTemplate t GROUP BY t.templateStatus")
    List<Object[]> countTemplatesByStatus();

    /**
     * 统计各通知类型的模板数量
     */
    @Query("SELECT t.notificationType, COUNT(t) FROM NotificationTemplate t WHERE t.templateStatus = :status GROUP BY t.notificationType")
    List<Object[]> countTemplatesByType(@Param("status") TemplateStatus status);

    /**
     * 统计各发送渠道的模板数量
     */
    @Query("SELECT t.sendChannel, COUNT(t) FROM NotificationTemplate t WHERE t.templateStatus = :status GROUP BY t.sendChannel")
    List<Object[]> countTemplatesByChannel(@Param("status") TemplateStatus status);

    /**
     * 查找未使用的模板
     */
    @Query("SELECT t FROM NotificationTemplate t WHERE t.id NOT IN (SELECT DISTINCT n.templateId FROM Notification n WHERE n.templateId IS NOT NULL) AND t.templateStatus = :status")
    List<NotificationTemplate> findUnusedTemplates(@Param("status") TemplateStatus status);

    /**
     * 获取模板使用统计
     */
    @Query("SELECT t.id, t.templateName, COUNT(n) as usageCount FROM NotificationTemplate t LEFT JOIN Notification n ON t.id = n.templateId WHERE t.templateStatus = :status GROUP BY t.id, t.templateName ORDER BY usageCount DESC")
    List<Object[]> getTemplateUsageStatistics(@Param("status") TemplateStatus status);

    /**
     * 批量更新模板状态
     */
    @Modifying
    @Query("UPDATE NotificationTemplate t SET t.templateStatus = :status WHERE t.id IN :ids")
    int batchUpdateTemplateStatus(@Param("ids") List<Long> ids, @Param("status") TemplateStatus status);
}
