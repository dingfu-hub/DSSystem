package com.globalfashion.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.request.BatchSendNotificationRequest;
import com.globalfashion.dto.request.CreateNotificationTemplateRequest;
import com.globalfashion.dto.request.SendNotificationRequest;
import com.globalfashion.dto.response.BatchNotificationResponse;
import com.globalfashion.dto.response.NotificationResponse;
import com.globalfashion.dto.response.NotificationTemplateResponse;
import com.globalfashion.entity.Notification.NotificationStatus;
import com.globalfashion.entity.Notification.NotificationType;
import com.globalfashion.entity.Notification.SendChannel;

/**
 * 通知服务接口
 *
 * @author GlobalFashion
 */
public interface NotificationService {

    // ==================== 消息发送相关 ====================
    /**
     * 发送单个通知
     */
    NotificationResponse sendNotification(SendNotificationRequest request);

    /**
     * 批量发送通知
     */
    BatchNotificationResponse batchSendNotification(BatchSendNotificationRequest request);

    /**
     * 使用模板发送通知
     */
    NotificationResponse sendNotificationWithTemplate(String templateCode, Long recipientId, Map<String, Object> params);

    /**
     * 发送系统公告
     */
    BatchNotificationResponse sendSystemAnnouncement(String title, String content, List<Long> recipientIds);

    /**
     * 重新发送失败的通知
     */
    void retryFailedNotifications();

    /**
     * 处理定时发送的通知
     */
    void processScheduledNotifications();

    // ==================== 消息查询相关 ====================
    /**
     * 根据ID获取通知详情
     */
    NotificationResponse getNotificationById(Long id);

    /**
     * 分页获取用户的通知列表
     */
    Page<NotificationResponse> getUserNotifications(Long userId, Pageable pageable);

    /**
     * 分页获取用户未读通知
     */
    Page<NotificationResponse> getUserUnreadNotifications(Long userId, Pageable pageable);

    /**
     * 获取用户未读通知数量
     */
    Long getUnreadNotificationCount(Long userId);

    /**
     * 根据业务类型和业务ID获取通知
     */
    List<NotificationResponse> getNotificationsByBusiness(String businessType, Long businessId);

    // ==================== 消息状态管理 ====================
    /**
     * 标记通知为已读
     */
    void markAsRead(Long notificationId, Long userId);

    /**
     * 批量标记通知为已读
     */
    void batchMarkAsRead(List<Long> notificationIds, Long userId);

    /**
     * 标记用户所有通知为已读
     */
    void markAllAsRead(Long userId);

    /**
     * 更新通知状态
     */
    void updateNotificationStatus(Long notificationId, NotificationStatus status);

    // ==================== 模板管理相关 ====================
    /**
     * 创建通知模板
     */
    NotificationTemplateResponse createTemplate(CreateNotificationTemplateRequest request);

    /**
     * 更新通知模板
     */
    NotificationTemplateResponse updateTemplate(Long templateId, CreateNotificationTemplateRequest request);

    /**
     * 根据ID获取模板
     */
    NotificationTemplateResponse getTemplateById(Long templateId);

    /**
     * 根据模板编码获取模板
     */
    NotificationTemplateResponse getTemplateByCode(String templateCode);

    /**
     * 获取默认模板
     */
    NotificationTemplateResponse getDefaultTemplate(NotificationType type, SendChannel channel);

    /**
     * 分页获取模板列表
     */
    Page<NotificationTemplateResponse> getTemplates(Pageable pageable);

    /**
     * 根据条件查询模板
     */
    List<NotificationTemplateResponse> getTemplatesByTypeAndChannel(NotificationType type, SendChannel channel);

    /**
     * 启用模板
     */
    void enableTemplate(Long templateId);

    /**
     * 禁用模板
     */
    void disableTemplate(Long templateId);

    /**
     * 设置默认模板
     */
    void setDefaultTemplate(Long templateId);

    /**
     * 删除模板
     */
    void deleteTemplate(Long templateId);

    // ==================== 统计和报告 ====================
    /**
     * 获取通知发送统计
     */
    Map<String, Object> getNotificationStatistics();

    /**
     * 获取通知发送成功率统计
     */
    Map<SendChannel, Double> getSendSuccessRateByChannel();

    /**
     * 获取用户活跃度统计
     */
    List<Map<String, Object>> getUserEngagementStatistics(int days);

    /**
     * 获取模板使用统计
     */
    List<Map<String, Object>> getTemplateUsageStatistics();

    // ==================== 系统维护相关 ====================
    /**
     * 清理过期通知
     */
    int cleanExpiredNotifications();

    /**
     * 清理过期日志
     */
    int cleanExpiredLogs(int days);

    /**
     * 检查系统健康状态
     */
    Map<String, Object> checkSystemHealth();

    // ==================== 推送相关 ====================
    /**
     * 实时推送通知给在线用户
     */
    void pushNotificationToOnlineUser(Long userId, NotificationResponse notification);

    /**
     * 推送未读消息数量给用户
     */
    void pushUnreadCountToUser(Long userId);
}
