package com.globalfashion.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.globalfashion.entity.Notification.SendChannel;
import com.globalfashion.entity.NotificationLog;
import com.globalfashion.entity.NotificationLog.SendStatus;

/**
 * 通知日志仓储接口
 *
 * @author GlobalFashion
 */
@Repository
public interface NotificationLogRepository extends JpaRepository<NotificationLog, Long> {

    /**
     * 根据通知ID查询日志
     */
    List<NotificationLog> findByNotificationIdOrderByCreatedAtDesc(Long notificationId);

    /**
     * 根据接收者ID分页查询日志
     */
    Page<NotificationLog> findByRecipientIdOrderByCreatedAtDesc(Long recipientId, Pageable pageable);

    /**
     * 根据发送渠道查询日志
     */
    List<NotificationLog> findBySendChannelOrderByCreatedAtDesc(SendChannel sendChannel);

    /**
     * 根据发送状态查询日志
     */
    Page<NotificationLog> findBySendStatusOrderByCreatedAtDesc(SendStatus sendStatus, Pageable pageable);

    /**
     * 根据发送渠道和状态查询日志
     */
    List<NotificationLog> findBySendChannelAndSendStatusOrderByCreatedAtDesc(
            SendChannel sendChannel, SendStatus sendStatus);

    /**
     * 查询指定时间范围内的发送日志
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.sendTime BETWEEN :startTime AND :endTime ORDER BY l.sendTime DESC")
    List<NotificationLog> findLogsBetweenSendTime(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 根据批次号查询日志
     */
    List<NotificationLog> findByBatchNumberOrderByCreatedAtDesc(String batchNumber);

    /**
     * 根据第三方消息ID查询日志
     */
    List<NotificationLog> findByThirdPartyMessageId(String thirdPartyMessageId);

    /**
     * 根据服务提供商查询日志
     */
    List<NotificationLog> findByServiceProviderOrderByCreatedAtDesc(String serviceProvider);

    /**
     * 统计发送成功率
     */
    @Query("SELECT s.sendChannel, s.sendStatus, COUNT(*) FROM NotificationLog s GROUP BY s.sendChannel, s.sendStatus")
    List<Object[]> calculateSendSuccessRate();

    /**
     * 统计各渠道发送数量
     */
    @Query("SELECT l.sendChannel, COUNT(l) FROM NotificationLog l WHERE l.sendTime BETWEEN :startTime AND :endTime GROUP BY l.sendChannel")
    List<Object[]> countSendsByChannel(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 统计各状态发送数量
     */
    @Query("SELECT l.sendStatus, COUNT(l) FROM NotificationLog l WHERE l.sendTime BETWEEN :startTime AND :endTime GROUP BY l.sendStatus")
    List<Object[]> countSendsByStatus(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 查询发送失败的日志
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.sendStatus = :failedStatus AND l.retryCount < 3 ORDER BY l.createdAt ASC")
    List<NotificationLog> findFailedLogsForRetry(@Param("failedStatus") SendStatus failedStatus);

    /**
     * 统计平均发送耗时
     */
    @Query("SELECT AVG(l.costMilliseconds) FROM NotificationLog l WHERE l.sendChannel = :channel AND l.sendStatus = :successStatus AND l.costMilliseconds IS NOT NULL")
    Double calculateAverageCostByChannel(
            @Param("channel") SendChannel channel,
            @Param("successStatus") SendStatus successStatus);

    /**
     * 查询发送耗时最长的日志
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.costMilliseconds IS NOT NULL ORDER BY l.costMilliseconds DESC")
    List<NotificationLog> findLogsByLongestCost(Pageable pageable);

    /**
     * 统计用户接收消息数量
     */
    @Query("SELECT l.recipientId, COUNT(l) FROM NotificationLog l WHERE l.sendTime BETWEEN :startTime AND :endTime GROUP BY l.recipientId ORDER BY COUNT(l) DESC")
    List<Object[]> countRecipientMessages(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    /**
     * 查询高频发送失败的接收者
     */
    @Query("SELECT l.recipientId, COUNT(l) FROM NotificationLog l WHERE l.sendStatus IN :failedStatuses GROUP BY l.recipientId HAVING COUNT(l) >= :threshold ORDER BY COUNT(l) DESC")
    List<Object[]> findHighFailureRecipients(
            @Param("failedStatuses") List<SendStatus> failedStatuses,
            @Param("threshold") Long threshold);

    /**
     * 统计各服务提供商的发送情况
     */
    @Query("SELECT l.serviceProvider, l.sendStatus, COUNT(l) FROM NotificationLog l WHERE l.serviceProvider IS NOT NULL GROUP BY l.serviceProvider, l.sendStatus")
    List<Object[]> countByServiceProviderAndStatus();

    /**
     * 查询最近的发送日志
     */
    @Query("SELECT l FROM NotificationLog l ORDER BY l.createdAt DESC")
    List<NotificationLog> findRecentLogs(Pageable pageable);

    /**
     * 根据错误代码统计
     */
    @Query("SELECT l.errorCode, COUNT(l) FROM NotificationLog l WHERE l.errorCode IS NOT NULL GROUP BY l.errorCode ORDER BY COUNT(l) DESC")
    List<Object[]> countByErrorCode();

    /**
     * 查询发送超时的日志
     */
    @Query("SELECT l FROM NotificationLog l WHERE l.sendStatus = :timeoutStatus ORDER BY l.createdAt DESC")
    List<NotificationLog> findTimeoutLogs(@Param("timeoutStatus") SendStatus timeoutStatus);

    /**
     * 删除过期的日志记录
     */
    @Query("DELETE FROM NotificationLog l WHERE l.createdAt < :expireDate")
    int deleteExpiredLogs(@Param("expireDate") LocalDateTime expireDate);
}
