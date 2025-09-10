package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Notification;
import com.globalfashion.entity.Notification.NotificationStatus;
import com.globalfashion.entity.Notification.NotificationType;
import com.globalfashion.entity.Notification.Priority;
import com.globalfashion.entity.Notification.SendChannel;

/**
 * 通知消息仓储接口
 *
 * @author GlobalFashion
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * 根据接收者ID分页查询通知
     */
    Page<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId, Pageable pageable);

    /**
     * 根据接收者ID和通知状态分页查询通知
     */
    Page<Notification> findByRecipientIdAndNotificationStatusOrderByCreatedAtDesc(
            Long recipientId, NotificationStatus status, Pageable pageable);

    /**
     * 根据接收者ID查询未读通知数量
     */
    @Query("SELECT COUNT(n) FROM Notification n WHERE n.recipientId = :recipientId AND n.isRead = false")
    Long countUnreadNotificationsByRecipientId(@Param("recipientId") Long recipientId);

    /**
     * 根据接收者ID和通知类型查询通知
     */
    List<Notification> findByRecipientIdAndNotificationTypeOrderByCreatedAtDesc(
            Long recipientId, NotificationType notificationType);

    /**
     * 根据发送渠道和状态查询通知
     */
    List<Notification> findBySendChannelAndNotificationStatusOrderByCreatedAtDesc(
            SendChannel sendChannel, NotificationStatus status);

    /**
     * 查询待发送的定时通知
     */
    @Query("SELECT n FROM Notification n WHERE n.notificationStatus = :status AND n.scheduledTime <= :currentTime ORDER BY n.scheduledTime ASC")
    List<Notification> findScheduledNotifications(
            @Param("status") NotificationStatus status,
            @Param("currentTime") LocalDateTime currentTime);

    /**
     * 查询需要重试的失败通知
     */
    @Query("SELECT n FROM Notification n WHERE n.notificationStatus = :status AND n.retryCount < n.maxRetryCount ORDER BY n.createdAt ASC")
    List<Notification> findFailedNotificationsForRetry(@Param("status") NotificationStatus status);

    /**
     * 根据业务类型和业务ID查询通知
     */
    List<Notification> findByBusinessTypeAndBusinessIdOrderByCreatedAtDesc(String businessType, Long businessId);

    /**
     * 根据优先级查询通知
     */
    Page<Notification> findByPriorityOrderByCreatedAtDesc(Priority priority, Pageable pageable);

    /**
     * 查询指定时间范围内的通知
     */
    @Query("SELECT n FROM Notification n WHERE n.createdAt BETWEEN :startTime AND :endTime ORDER BY n.createdAt DESC")
    List<Notification> findNotificationsBetweenDates(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 标记通知为已读
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readTime = :readTime WHERE n.id = :id AND n.recipientId = :recipientId")
    int markAsRead(@Param("id") Long id, @Param("recipientId") Long recipientId, @Param("readTime") LocalDateTime readTime);

    /**
     * 批量标记通知为已读
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readTime = :readTime WHERE n.id IN :ids AND n.recipientId = :recipientId")
    int markBatchAsRead(@Param("ids") List<Long> ids, @Param("recipientId") Long recipientId, @Param("readTime") LocalDateTime readTime);

    /**
     * 标记用户所有通知为已读
     */
    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true, n.readTime = :readTime WHERE n.recipientId = :recipientId AND n.isRead = false")
    int markAllAsReadByRecipient(@Param("recipientId") Long recipientId, @Param("readTime") LocalDateTime readTime);

    /**
     * 更新通知状态
     */
    @Modifying
    @Query("UPDATE Notification n SET n.notificationStatus = :status WHERE n.id = :id")
    int updateNotificationStatus(@Param("id") Long id, @Param("status") NotificationStatus status);

    /**
     * 增加重试次数
     */
    @Modifying
    @Query("UPDATE Notification n SET n.retryCount = n.retryCount + 1, n.errorMessage = :errorMessage WHERE n.id = :id")
    int incrementRetryCount(@Param("id") Long id, @Param("errorMessage") String errorMessage);

    /**
     * 更新发送时间
     */
    @Modifying
    @Query("UPDATE Notification n SET n.sentTime = :sentTime, n.notificationStatus = :status WHERE n.id = :id")
    int updateSentTime(@Param("id") Long id, @Param("sentTime") LocalDateTime sentTime, @Param("status") NotificationStatus status);

    /**
     * 查询过期的未读通知
     */
    @Query("SELECT n FROM Notification n WHERE n.expireTime < :currentTime AND n.notificationStatus != :expiredStatus")
    List<Notification> findExpiredNotifications(
            @Param("currentTime") LocalDateTime currentTime,
            @Param("expiredStatus") NotificationStatus expiredStatus);

    /**
     * 统计各种通知状态的数量
     */
    @Query("SELECT n.notificationStatus, COUNT(n) FROM Notification n GROUP BY n.notificationStatus")
    List<Object[]> countNotificationsByStatus();

    /**
     * 统计各种通知类型的数量
     */
    @Query("SELECT n.notificationType, COUNT(n) FROM Notification n GROUP BY n.notificationType")
    List<Object[]> countNotificationsByType();

    /**
     * 统计各种发送渠道的数量
     */
    @Query("SELECT n.sendChannel, COUNT(n) FROM Notification n GROUP BY n.sendChannel")
    List<Object[]> countNotificationsByChannel();

    /**
     * 查询用户最近的通知
     */
    @Query("SELECT n FROM Notification n WHERE n.recipientId = :recipientId ORDER BY n.createdAt DESC")
    List<Notification> findRecentNotificationsByRecipient(@Param("recipientId") Long recipientId, Pageable pageable);

    /**
     * 删除过期的通知
     */
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.expireTime < :currentTime")
    int deleteExpiredNotifications(@Param("currentTime") LocalDateTime currentTime);

    /**
     * 根据模板ID查询通知
     */
    List<Notification> findByTemplateIdOrderByCreatedAtDesc(Long templateId);

    /**
     * 检查是否存在重复的业务通知
     */
    @Query("SELECT COUNT(n) > 0 FROM Notification n WHERE n.businessType = :businessType AND n.businessId = :businessId AND n.recipientId = :recipientId AND n.notificationType = :type")
    boolean existsDuplicateBusinessNotification(
            @Param("businessType") String businessType,
            @Param("businessId") Long businessId,
            @Param("recipientId") Long recipientId,
            @Param("type") NotificationType type);
}
