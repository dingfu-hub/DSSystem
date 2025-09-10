package com.globalfashion.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.globalfashion.dto.request.BatchSendNotificationRequest;
import com.globalfashion.dto.request.CreateNotificationTemplateRequest;
import com.globalfashion.dto.request.SendNotificationRequest;
import com.globalfashion.dto.response.BatchNotificationResponse;
import com.globalfashion.dto.response.NotificationResponse;
import com.globalfashion.dto.response.NotificationTemplateResponse;
import com.globalfashion.entity.Notification;
import com.globalfashion.entity.Notification.NotificationStatus;
import com.globalfashion.entity.Notification.NotificationType;
import com.globalfashion.entity.Notification.SendChannel;
import com.globalfashion.entity.NotificationLog;
import com.globalfashion.entity.NotificationTemplate;
import com.globalfashion.entity.NotificationTemplate.TemplateStatus;
import com.globalfashion.repository.NotificationLogRepository;
import com.globalfashion.repository.NotificationRepository;
import com.globalfashion.repository.NotificationTemplateRepository;
import com.globalfashion.service.NotificationService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 通知服务实现类
 *
 * @author GlobalFashion
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationTemplateRepository templateRepository;
    private final NotificationLogRepository logRepository;
    private final ObjectMapper objectMapper;

    // ==================== 消息发送相关 ====================
    @Override
    @Transactional
    public NotificationResponse sendNotification(SendNotificationRequest request) {
        log.info("发送通知: {}", request.getTitle());

        // 创建通知实体
        Notification notification = createNotificationFromRequest(request);

        // 保存通知
        notification = notificationRepository.save(notification);

        // 异步发送
        sendNotificationAsync(notification);

        return convertToNotificationResponse(notification);
    }

    @Override
    @Transactional
    public BatchNotificationResponse batchSendNotification(BatchSendNotificationRequest request) {
        log.info("批量发送通知: {}, 接收者数量: {}", request.getTitle(), request.getRecipientIds().size());

        BatchNotificationResponse response = new BatchNotificationResponse();
        response.setBatchNumber(request.getBatchNumber());
        response.setTotalCount(request.getRecipientIds().size());

        List<Long> successIds = new ArrayList<>();
        List<BatchNotificationResponse.FailureDetail> failures = new ArrayList<>();

        for (Long recipientId : request.getRecipientIds()) {
            try {
                SendNotificationRequest singleRequest = createSingleRequestFromBatch(request, recipientId);
                NotificationResponse notificationResponse = sendNotification(singleRequest);
                successIds.add(notificationResponse.getId());
            } catch (Exception e) {
                log.error("批量发送通知失败，接收者ID: {}", recipientId, e);

                BatchNotificationResponse.FailureDetail failure = new BatchNotificationResponse.FailureDetail();
                failure.setRecipientId(recipientId);
                failure.setFailureReason(e.getMessage());
                failure.setErrorCode("SEND_FAILED");
                failures.add(failure);
            }
        }

        response.setSuccessCount(successIds.size());
        response.setFailureCount(failures.size());
        response.setSuccessNotificationIds(successIds);
        response.setFailureDetails(failures);

        return response;
    }

    @Override
    @Transactional
    public NotificationResponse sendNotificationWithTemplate(String templateCode, Long recipientId, Map<String, Object> params) {
        log.info("使用模板发送通知: {}, 接收者: {}", templateCode, recipientId);

        // 查找模板
        Optional<NotificationTemplate> templateOpt = templateRepository.findByTemplateCode(templateCode);
        if (templateOpt.isEmpty()) {
            throw new RuntimeException("模板不存在: " + templateCode);
        }

        NotificationTemplate template = templateOpt.get();

        // 渲染模板内容
        String title = renderTemplate(template.getTitleTemplate(), params);
        String content = renderTemplate(template.getContentTemplate(), params);

        // 创建发送请求
        SendNotificationRequest request = new SendNotificationRequest();
        request.setTitle(title);
        request.setContent(content);
        request.setNotificationType(template.getNotificationType());
        request.setSendChannel(template.getSendChannel());
        request.setRecipientId(recipientId);
        request.setTemplateId(template.getId());
        request.setTemplateParams(params);

        return sendNotification(request);
    }

    @Override
    @Transactional
    public BatchNotificationResponse sendSystemAnnouncement(String title, String content, List<Long> recipientIds) {
        log.info("发送系统公告: {}, 接收者数量: {}", title, recipientIds.size());

        BatchSendNotificationRequest request = new BatchSendNotificationRequest();
        request.setTitle(title);
        request.setContent(content);
        request.setNotificationType(NotificationType.SYSTEM_ANNOUNCEMENT);
        request.setSendChannel(SendChannel.SITE_MESSAGE);
        request.setRecipientIds(recipientIds);
        request.setBatchNumber("ANNOUNCEMENT_" + System.currentTimeMillis());

        return batchSendNotification(request);
    }

    @Override
    @Transactional
    public void retryFailedNotifications() {
        log.info("开始重试失败的通知");

        List<Notification> failedNotifications = notificationRepository
                .findFailedNotificationsForRetry(NotificationStatus.FAILED);

        for (Notification notification : failedNotifications) {
            if (notification.getRetryCount() < notification.getMaxRetryCount()) {
                try {
                    sendNotificationAsync(notification);
                    log.info("重试发送通知成功: {}", notification.getId());
                } catch (Exception e) {
                    log.error("重试发送通知失败: {}", notification.getId(), e);

                    // 增加重试次数
                    notificationRepository.incrementRetryCount(notification.getId(), e.getMessage());
                }
            }
        }
    }

    @Override
    @Transactional
    public void processScheduledNotifications() {
        log.info("开始处理定时通知");

        List<Notification> scheduledNotifications = notificationRepository
                .findScheduledNotifications(NotificationStatus.PENDING, LocalDateTime.now());

        for (Notification notification : scheduledNotifications) {
            try {
                sendNotificationAsync(notification);
                log.info("发送定时通知成功: {}", notification.getId());
            } catch (Exception e) {
                log.error("发送定时通知失败: {}", notification.getId(), e);
            }
        }
    }

    // ==================== 消息查询相关 ====================
    @Override
    public NotificationResponse getNotificationById(Long id) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("通知不存在"));
        return convertToNotificationResponse(notification);
    }

    @Override
    public Page<NotificationResponse> getUserNotifications(Long userId, Pageable pageable) {
        Page<Notification> notifications = notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(userId, pageable);
        return notifications.map(this::convertToNotificationResponse);
    }

    @Override
    public Page<NotificationResponse> getUserUnreadNotifications(Long userId, Pageable pageable) {
        Page<Notification> notifications = notificationRepository
                .findByRecipientIdAndNotificationStatusOrderByCreatedAtDesc(userId, NotificationStatus.SENT, pageable);
        return notifications.map(this::convertToNotificationResponse);
    }

    @Override
    public Long getUnreadNotificationCount(Long userId) {
        return notificationRepository.countUnreadNotificationsByRecipientId(userId);
    }

    @Override
    public List<NotificationResponse> getNotificationsByBusiness(String businessType, Long businessId) {
        List<Notification> notifications = notificationRepository
                .findByBusinessTypeAndBusinessIdOrderByCreatedAtDesc(businessType, businessId);
        return notifications.stream()
                .map(this::convertToNotificationResponse)
                .collect(Collectors.toList());
    }

    // ==================== 私有辅助方法 ====================
    private Notification createNotificationFromRequest(SendNotificationRequest request) {
        Notification notification = new Notification();
        notification.setTitle(request.getTitle());
        notification.setContent(request.getContent());
        notification.setNotificationType(request.getNotificationType());
        notification.setSendChannel(request.getSendChannel());
        notification.setSenderId(request.getSenderId());
        notification.setRecipientId(request.getRecipientId());
        notification.setRecipientEmail(request.getRecipientEmail());
        notification.setRecipientPhone(request.getRecipientPhone());
        notification.setTemplateId(request.getTemplateId());
        notification.setBusinessId(request.getBusinessId());
        notification.setBusinessType(request.getBusinessType());
        notification.setScheduledTime(request.getScheduledTime());
        notification.setPriority(request.getPriority());
        notification.setExpireTime(request.getExpireTime());

        // 序列化模板参数
        if (request.getTemplateParams() != null) {
            try {
                notification.setTemplateParams(objectMapper.writeValueAsString(request.getTemplateParams()));
            } catch (JsonProcessingException e) {
                log.warn("序列化模板参数失败", e);
            }
        }

        // 如果是定时消息，设置为待发送状态
        if (request.getScheduledTime() != null && request.getScheduledTime().isAfter(LocalDateTime.now())) {
            notification.setNotificationStatus(NotificationStatus.PENDING);
        } else {
            notification.setNotificationStatus(NotificationStatus.SENDING);
        }

        return notification;
    }

    private SendNotificationRequest createSingleRequestFromBatch(BatchSendNotificationRequest batchRequest, Long recipientId) {
        SendNotificationRequest request = new SendNotificationRequest();
        request.setTitle(batchRequest.getTitle());
        request.setContent(batchRequest.getContent());
        request.setNotificationType(batchRequest.getNotificationType());
        request.setSendChannel(batchRequest.getSendChannel());
        request.setSenderId(batchRequest.getSenderId());
        request.setRecipientId(recipientId);
        request.setTemplateId(batchRequest.getTemplateId());
        request.setTemplateParams(batchRequest.getTemplateParams());
        request.setBusinessId(batchRequest.getBusinessId());
        request.setBusinessType(batchRequest.getBusinessType());
        request.setScheduledTime(batchRequest.getScheduledTime());
        request.setPriority(batchRequest.getPriority());
        request.setExpireTime(batchRequest.getExpireTime());
        return request;
    }

    private void sendNotificationAsync(Notification notification) {
        // 实际发送逻辑（这里是模拟实现）
        try {
            // 根据发送渠道选择不同的发送方式
            switch (notification.getSendChannel()) {
                case SITE_MESSAGE:
                    sendSiteMessage(notification);
                    break;
                case EMAIL:
                    sendEmail(notification);
                    break;
                case SMS:
                    sendSMS(notification);
                    break;
                case PUSH_NOTIFICATION:
                    sendPushNotification(notification);
                    break;
                default:
                    throw new RuntimeException("不支持的发送渠道: " + notification.getSendChannel());
            }

            // 更新发送状态
            notificationRepository.updateSentTime(notification.getId(), LocalDateTime.now(), NotificationStatus.SENT);

        } catch (Exception e) {
            log.error("发送通知失败: {}", notification.getId(), e);
            notificationRepository.updateNotificationStatus(notification.getId(), NotificationStatus.FAILED);
            throw e;
        }
    }

    private void sendSiteMessage(Notification notification) {
        // 站内消息发送逻辑
        log.info("发送站内消息: {} -> {}", notification.getTitle(), notification.getRecipientId());

        // 创建发送日志
        createNotificationLog(notification, NotificationLog.SendStatus.SUCCESS, null);

        // 推送给在线用户
        pushNotificationToOnlineUser(notification.getRecipientId(), convertToNotificationResponse(notification));
    }

    private void sendEmail(Notification notification) {
        // 邮件发送逻辑
        log.info("发送邮件: {} -> {}", notification.getTitle(), notification.getRecipientEmail());

        // 这里应该集成邮件服务提供商API
        // 模拟发送成功
        createNotificationLog(notification, NotificationLog.SendStatus.SUCCESS, "EMAIL_PROVIDER_001");
    }

    private void sendSMS(Notification notification) {
        // 短信发送逻辑
        log.info("发送短信: {} -> {}", notification.getTitle(), notification.getRecipientPhone());

        // 这里应该集成短信服务提供商API
        // 模拟发送成功
        createNotificationLog(notification, NotificationLog.SendStatus.SUCCESS, "SMS_PROVIDER_001");
    }

    private void sendPushNotification(Notification notification) {
        // 推送通知发送逻辑
        log.info("发送推送通知: {} -> {}", notification.getTitle(), notification.getRecipientId());

        // 这里应该集成推送服务API
        // 模拟发送成功
        createNotificationLog(notification, NotificationLog.SendStatus.SUCCESS, "PUSH_PROVIDER_001");
    }

    private void createNotificationLog(Notification notification, NotificationLog.SendStatus status, String thirdPartyId) {
        NotificationLog log = new NotificationLog();
        log.setNotificationId(notification.getId());
        log.setRecipientId(notification.getRecipientId());
        log.setRecipientEmail(notification.getRecipientEmail());
        log.setRecipientPhone(notification.getRecipientPhone());
        log.setSendChannel(notification.getSendChannel());
        log.setSendStatus(status);
        log.setSendTime(LocalDateTime.now());
        log.setThirdPartyMessageId(thirdPartyId);

        logRepository.save(log);
    }

    private String renderTemplate(String template, Map<String, Object> params) {
        if (template == null || params == null) {
            return template;
        }

        String result = template;
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String placeholder = "${" + entry.getKey() + "}";
            result = result.replace(placeholder, String.valueOf(entry.getValue()));
        }
        return result;
    }

    // ==================== 消息状态管理 ====================
    @Override
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        int updated = notificationRepository.markAsRead(notificationId, userId, LocalDateTime.now());
        if (updated > 0) {
            log.info("标记通知为已读: {}", notificationId);
            // 推送未读数量更新
            pushUnreadCountToUser(userId);
        }
    }

    @Override
    @Transactional
    public void batchMarkAsRead(List<Long> notificationIds, Long userId) {
        int updated = notificationRepository.markBatchAsRead(notificationIds, userId, LocalDateTime.now());
        if (updated > 0) {
            log.info("批量标记通知为已读，数量: {}", updated);
            pushUnreadCountToUser(userId);
        }
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        int updated = notificationRepository.markAllAsReadByRecipient(userId, LocalDateTime.now());
        if (updated > 0) {
            log.info("标记用户所有通知为已读: {}", userId);
            pushUnreadCountToUser(userId);
        }
    }

    @Override
    @Transactional
    public void updateNotificationStatus(Long notificationId, NotificationStatus status) {
        notificationRepository.updateNotificationStatus(notificationId, status);
        log.info("更新通知状态: {} -> {}", notificationId, status);
    }

    // ==================== 模板管理相关 ====================
    @Override
    @Transactional
    public NotificationTemplateResponse createTemplate(CreateNotificationTemplateRequest request) {
        log.info("创建通知模板: {}", request.getTemplateCode());

        // 检查模板编码是否已存在
        if (templateRepository.existsByTemplateCode(request.getTemplateCode())) {
            throw new RuntimeException("模板编码已存在: " + request.getTemplateCode());
        }

        NotificationTemplate template = new NotificationTemplate();
        template.setTemplateCode(request.getTemplateCode());
        template.setTemplateName(request.getTemplateName());
        template.setDescription(request.getDescription());
        template.setNotificationType(request.getNotificationType());
        template.setSendChannel(request.getSendChannel());
        template.setTitleTemplate(request.getTitleTemplate());
        template.setContentTemplate(request.getContentTemplate());
        template.setTemplateStatus(request.getTemplateStatus());
        template.setLanguageCode(request.getLanguageCode());
        template.setVersion(request.getVersion());
        template.setIsDefault(request.getIsDefault());
        template.setEmailSubject(request.getEmailSubject());
        template.setSmsContent(request.getSmsContent());
        template.setPushTitle(request.getPushTitle());
        template.setPushContent(request.getPushContent());

        // 序列化变量定义
        if (request.getVariableDefinition() != null) {
            try {
                template.setVariableDefinition(objectMapper.writeValueAsString(request.getVariableDefinition()));
            } catch (JsonProcessingException e) {
                log.warn("序列化变量定义失败", e);
            }
        }

        template = templateRepository.save(template);

        // 如果设置为默认模板，清除其他默认模板
        if (template.getIsDefault()) {
            templateRepository.clearOtherDefaultTemplates(
                    template.getNotificationType(), template.getSendChannel(), template.getId());
        }

        return convertToTemplateResponse(template);
    }

    @Override
    @Transactional
    public NotificationTemplateResponse updateTemplate(Long templateId, CreateNotificationTemplateRequest request) {
        log.info("更新通知模板: {}", templateId);

        NotificationTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("模板不存在"));

        template.setTemplateName(request.getTemplateName());
        template.setDescription(request.getDescription());
        template.setTitleTemplate(request.getTitleTemplate());
        template.setContentTemplate(request.getContentTemplate());
        template.setTemplateStatus(request.getTemplateStatus());
        template.setEmailSubject(request.getEmailSubject());
        template.setSmsContent(request.getSmsContent());
        template.setPushTitle(request.getPushTitle());
        template.setPushContent(request.getPushContent());

        // 更新变量定义
        if (request.getVariableDefinition() != null) {
            try {
                template.setVariableDefinition(objectMapper.writeValueAsString(request.getVariableDefinition()));
            } catch (JsonProcessingException e) {
                log.warn("序列化变量定义失败", e);
            }
        }

        template = templateRepository.save(template);

        return convertToTemplateResponse(template);
    }

    @Override
    public NotificationTemplateResponse getTemplateById(Long templateId) {
        NotificationTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("模板不存在"));
        return convertToTemplateResponse(template);
    }

    @Override
    public NotificationTemplateResponse getTemplateByCode(String templateCode) {
        NotificationTemplate template = templateRepository.findByTemplateCode(templateCode)
                .orElseThrow(() -> new RuntimeException("模板不存在: " + templateCode));
        return convertToTemplateResponse(template);
    }

    @Override
    public NotificationTemplateResponse getDefaultTemplate(NotificationType type, SendChannel channel) {
        Optional<NotificationTemplate> templateOpt = templateRepository
                .findDefaultTemplate(type, channel, TemplateStatus.ACTIVE);
        if (templateOpt.isPresent()) {
            return convertToTemplateResponse(templateOpt.get());
        }
        throw new RuntimeException("未找到默认模板: " + type + ", " + channel);
    }

    @Override
    public Page<NotificationTemplateResponse> getTemplates(Pageable pageable) {
        Page<NotificationTemplate> templates = templateRepository.findAll(pageable);
        return templates.map(this::convertToTemplateResponse);
    }

    @Override
    public List<NotificationTemplateResponse> getTemplatesByTypeAndChannel(NotificationType type, SendChannel channel) {
        List<NotificationTemplate> templates = templateRepository
                .findByNotificationTypeAndSendChannelAndTemplateStatusOrderByCreatedAtDesc(type, channel, TemplateStatus.ACTIVE);
        return templates.stream()
                .map(this::convertToTemplateResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void enableTemplate(Long templateId) {
        templateRepository.updateTemplateStatus(templateId, TemplateStatus.ACTIVE);
        log.info("启用模板: {}", templateId);
    }

    @Override
    @Transactional
    public void disableTemplate(Long templateId) {
        templateRepository.updateTemplateStatus(templateId, TemplateStatus.INACTIVE);
        log.info("禁用模板: {}", templateId);
    }

    @Override
    @Transactional
    public void setDefaultTemplate(Long templateId) {
        NotificationTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("模板不存在"));

        // 清除其他默认模板
        templateRepository.clearOtherDefaultTemplates(
                template.getNotificationType(), template.getSendChannel(), templateId);

        // 设置为默认模板
        templateRepository.updateDefaultStatus(templateId, true);

        log.info("设置默认模板: {}", templateId);
    }

    @Override
    @Transactional
    public void deleteTemplate(Long templateId) {
        templateRepository.deleteById(templateId);
        log.info("删除模板: {}", templateId);
    }

    // ==================== 统计和报告 ====================
    @Override
    public Map<String, Object> getNotificationStatistics() {
        Map<String, Object> stats = new HashMap<>();

        // 统计通知状态
        List<Object[]> statusStats = notificationRepository.countNotificationsByStatus();
        Map<String, Long> statusMap = new HashMap<>();
        for (Object[] stat : statusStats) {
            statusMap.put(((NotificationStatus) stat[0]).name(), (Long) stat[1]);
        }
        stats.put("statusStatistics", statusMap);

        // 统计通知类型
        List<Object[]> typeStats = notificationRepository.countNotificationsByType();
        Map<String, Long> typeMap = new HashMap<>();
        for (Object[] stat : typeStats) {
            typeMap.put(((NotificationType) stat[0]).name(), (Long) stat[1]);
        }
        stats.put("typeStatistics", typeMap);

        // 统计发送渠道
        List<Object[]> channelStats = notificationRepository.countNotificationsByChannel();
        Map<String, Long> channelMap = new HashMap<>();
        for (Object[] stat : channelStats) {
            channelMap.put(((SendChannel) stat[0]).name(), (Long) stat[1]);
        }
        stats.put("channelStatistics", channelMap);

        return stats;
    }

    @Override
    public Map<SendChannel, Double> getSendSuccessRateByChannel() {
        List<Object[]> rateData = logRepository.calculateSendSuccessRate();
        Map<SendChannel, Double> rateMap = new HashMap<>();

        // 这里需要根据实际的发送日志计算成功率
        // 简化实现，实际项目中需要更复杂的计算逻辑
        for (SendChannel channel : SendChannel.values()) {
            rateMap.put(channel, 0.95); // 模拟95%成功率
        }

        return rateMap;
    }

    @Override
    public List<Map<String, Object>> getUserEngagementStatistics(int days) {
        // 用户活跃度统计实现
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> getTemplateUsageStatistics() {
        List<Object[]> usageData = templateRepository.getTemplateUsageStatistics(TemplateStatus.ACTIVE);
        List<Map<String, Object>> result = new ArrayList<>();

        for (Object[] data : usageData) {
            Map<String, Object> stat = new HashMap<>();
            stat.put("templateId", data[0]);
            stat.put("templateName", data[1]);
            stat.put("usageCount", data[2]);
            result.add(stat);
        }

        return result;
    }

    // ==================== 系统维护相关 ====================
    @Override
    @Transactional
    public int cleanExpiredNotifications() {
        List<Notification> expiredNotifications = notificationRepository
                .findExpiredNotifications(LocalDateTime.now(), NotificationStatus.EXPIRED);

        for (Notification notification : expiredNotifications) {
            notificationRepository.updateNotificationStatus(notification.getId(), NotificationStatus.EXPIRED);
        }

        log.info("清理过期通知数量: {}", expiredNotifications.size());
        return expiredNotifications.size();
    }

    @Override
    @Transactional
    public int cleanExpiredLogs(int days) {
        LocalDateTime expireDate = LocalDateTime.now().minusDays(days);
        int deletedCount = logRepository.deleteExpiredLogs(expireDate);
        log.info("清理过期日志数量: {}", deletedCount);
        return deletedCount;
    }

    @Override
    public Map<String, Object> checkSystemHealth() {
        Map<String, Object> health = new HashMap<>();

        try {
            // 检查数据库连接
            long totalNotifications = notificationRepository.count();
            health.put("totalNotifications", totalNotifications);

            long totalTemplates = templateRepository.count();
            health.put("totalTemplates", totalTemplates);

            health.put("status", "healthy");
            health.put("timestamp", LocalDateTime.now());

        } catch (Exception e) {
            health.put("status", "unhealthy");
            health.put("error", e.getMessage());
        }

        return health;
    }

    // ==================== 推送相关 ====================
    @Override
    public void pushNotificationToOnlineUser(Long userId, NotificationResponse notification) {
        // WebSocket推送实现
        log.info("推送通知给用户: {} -> {}", userId, notification.getTitle());
        // 这里应该集成WebSocket或其他实时推送技术
    }

    @Override
    public void pushUnreadCountToUser(Long userId) {
        Long unreadCount = getUnreadNotificationCount(userId);
        log.info("推送未读数量给用户: {} -> {}", userId, unreadCount);
        // 这里应该通过WebSocket推送未读数量
    }

    private NotificationTemplateResponse convertToTemplateResponse(NotificationTemplate template) {
        NotificationTemplateResponse response = new NotificationTemplateResponse();
        response.setId(template.getId());
        response.setTemplateCode(template.getTemplateCode());
        response.setTemplateName(template.getTemplateName());
        response.setDescription(template.getDescription());
        response.setNotificationType(template.getNotificationType());
        response.setNotificationTypeDescription(template.getNotificationType().getDescription());
        response.setSendChannel(template.getSendChannel());
        response.setSendChannelDescription(template.getSendChannel().getDescription());
        response.setTitleTemplate(template.getTitleTemplate());
        response.setContentTemplate(template.getContentTemplate());
        response.setVariableDefinition(template.getVariableDefinition());
        response.setTemplateStatus(template.getTemplateStatus());
        response.setTemplateStatusDescription(template.getTemplateStatus().getDescription());
        response.setLanguageCode(template.getLanguageCode());
        response.setVersion(template.getVersion());
        response.setIsDefault(template.getIsDefault());
        response.setEmailSubject(template.getEmailSubject());
        response.setSmsContent(template.getSmsContent());
        response.setPushTitle(template.getPushTitle());
        response.setPushContent(template.getPushContent());
        response.setCreatorId(template.getCreatorId());
        response.setLastModifierId(template.getLastModifierId());
        response.setCreatedAt(template.getCreatedAt());
        response.setUpdatedAt(template.getUpdatedAt());
        return response;
    }

    private NotificationResponse convertToNotificationResponse(Notification notification) {
        NotificationResponse response = new NotificationResponse();
        response.setId(notification.getId());
        response.setTitle(notification.getTitle());
        response.setContent(notification.getContent());
        response.setNotificationType(notification.getNotificationType());
        response.setNotificationTypeDescription(notification.getNotificationType().getDescription());
        response.setSendChannel(notification.getSendChannel());
        response.setSendChannelDescription(notification.getSendChannel().getDescription());
        response.setSenderId(notification.getSenderId());
        response.setRecipientId(notification.getRecipientId());
        response.setRecipientEmail(notification.getRecipientEmail());
        response.setRecipientPhone(notification.getRecipientPhone());
        response.setNotificationStatus(notification.getNotificationStatus());
        response.setNotificationStatusDescription(notification.getNotificationStatus().getDescription());
        response.setTemplateId(notification.getTemplateId());
        response.setTemplateParams(notification.getTemplateParams());
        response.setBusinessId(notification.getBusinessId());
        response.setBusinessType(notification.getBusinessType());
        response.setScheduledTime(notification.getScheduledTime());
        response.setSentTime(notification.getSentTime());
        response.setReadTime(notification.getReadTime());
        response.setIsRead(notification.getIsRead());
        response.setRetryCount(notification.getRetryCount());
        response.setMaxRetryCount(notification.getMaxRetryCount());
        response.setErrorMessage(notification.getErrorMessage());
        response.setPriority(notification.getPriority());
        response.setPriorityDescription(notification.getPriority().getDescription());
        response.setExpireTime(notification.getExpireTime());
        response.setCreatedAt(notification.getCreatedAt());
        response.setUpdatedAt(notification.getUpdatedAt());
        return response;
    }
}
