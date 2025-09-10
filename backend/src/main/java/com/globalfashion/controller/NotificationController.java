package com.globalfashion.controller;

import java.util.List;
import java.util.Map;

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

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.BatchSendNotificationRequest;
import com.globalfashion.dto.request.CreateNotificationTemplateRequest;
import com.globalfashion.dto.request.SendNotificationRequest;
import com.globalfashion.dto.response.BatchNotificationResponse;
import com.globalfashion.dto.response.NotificationResponse;
import com.globalfashion.dto.response.NotificationTemplateResponse;
import com.globalfashion.entity.Notification.NotificationStatus;
import com.globalfashion.entity.Notification.NotificationType;
import com.globalfashion.entity.Notification.SendChannel;
import com.globalfashion.service.NotificationService;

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
 * 通知消息控制器
 *
 * @author GlobalFashion
 */
@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Validated
@Tag(name = "通知消息管理", description = "消息发送、模板管理、推送通知、消息统计等功能")
public class NotificationController {

    private final NotificationService notificationService;

    // ==================== 消息发送接口 ====================
    @PostMapping("/send")
    @Operation(summary = "发送单个通知", description = "发送单个通知消息到指定用户")
    @ApiResponse(responseCode = "200", description = "发送成功",
            content = @Content(schema = @Schema(implementation = NotificationResponse.class)))
    public ResponseEntity<ApiResult<NotificationResponse>> sendNotification(
            @Valid @RequestBody SendNotificationRequest request,
            HttpServletRequest httpRequest) {

        // 设置发送者ID（从请求中获取当前用户ID）
        Long senderId = getUserIdFromRequest(httpRequest);
        request.setSenderId(senderId);

        log.info("用户 {} 发送通知: {} -> {}", senderId, request.getTitle(), request.getRecipientId());

        NotificationResponse response = notificationService.sendNotification(request);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PostMapping("/send/batch")
    @Operation(summary = "批量发送通知", description = "批量发送通知消息到多个用户")
    @ApiResponse(responseCode = "200", description = "批量发送完成",
            content = @Content(schema = @Schema(implementation = BatchNotificationResponse.class)))
    public ResponseEntity<ApiResult<BatchNotificationResponse>> batchSendNotification(
            @Valid @RequestBody BatchSendNotificationRequest request,
            HttpServletRequest httpRequest) {

        Long senderId = getUserIdFromRequest(httpRequest);
        request.setSenderId(senderId);

        log.info("用户 {} 批量发送通知: {}, 接收者数量: {}", senderId, request.getTitle(), request.getRecipientIds().size());

        BatchNotificationResponse response = notificationService.batchSendNotification(request);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PostMapping("/send/template/{templateCode}")
    @Operation(summary = "使用模板发送通知", description = "使用指定模板发送通知消息")
    public ResponseEntity<ApiResult<NotificationResponse>> sendNotificationWithTemplate(
            @Parameter(description = "模板编码") @PathVariable String templateCode,
            @Parameter(description = "接收者用户ID") @RequestParam Long recipientId,
            @Parameter(description = "模板参数") @RequestBody Map<String, Object> params,
            HttpServletRequest httpRequest) {

        Long senderId = getUserIdFromRequest(httpRequest);

        log.info("用户 {} 使用模板 {} 发送通知: {}", senderId, templateCode, recipientId);

        NotificationResponse response = notificationService.sendNotificationWithTemplate(templateCode, recipientId, params);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PostMapping("/send/announcement")
    @Operation(summary = "发送系统公告", description = "发送系统公告给指定用户列表")
    public ResponseEntity<ApiResult<BatchNotificationResponse>> sendSystemAnnouncement(
            @Parameter(description = "公告标题") @RequestParam String title,
            @Parameter(description = "公告内容") @RequestParam String content,
            @Parameter(description = "接收者用户ID列表") @RequestParam List<Long> recipientIds) {

        log.info("发送系统公告: {}, 接收者数量: {}", title, recipientIds.size());

        BatchNotificationResponse response = notificationService.sendSystemAnnouncement(title, content, recipientIds);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    // ==================== 消息查询接口 ====================
    @GetMapping("/{notificationId}")
    @Operation(summary = "获取通知详情", description = "根据通知ID获取通知详细信息")
    public ResponseEntity<ApiResult<NotificationResponse>> getNotificationById(
            @Parameter(description = "通知ID") @PathVariable Long notificationId) {

        NotificationResponse response = notificationService.getNotificationById(notificationId);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户通知列表", description = "分页获取指定用户的通知列表")
    public ResponseEntity<ApiResult<Page<NotificationResponse>>> getUserNotifications(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<NotificationResponse> response = notificationService.getUserNotifications(userId, pageable);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/user/{userId}/unread")
    @Operation(summary = "获取用户未读通知", description = "分页获取指定用户的未读通知列表")
    public ResponseEntity<ApiResult<Page<NotificationResponse>>> getUserUnreadNotifications(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<NotificationResponse> response = notificationService.getUserUnreadNotifications(userId, pageable);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/user/{userId}/unread/count")
    @Operation(summary = "获取未读通知数量", description = "获取指定用户的未读通知数量")
    public ResponseEntity<ApiResult<Long>> getUnreadNotificationCount(
            @Parameter(description = "用户ID") @PathVariable Long userId) {

        Long count = notificationService.getUnreadNotificationCount(userId);

        return ResponseEntity.ok(ApiResult.success(count));
    }

    @GetMapping("/business/{businessType}/{businessId}")
    @Operation(summary = "获取业务相关通知", description = "根据业务类型和业务ID获取相关通知")
    public ResponseEntity<ApiResult<List<NotificationResponse>>> getNotificationsByBusiness(
            @Parameter(description = "业务类型") @PathVariable String businessType,
            @Parameter(description = "业务ID") @PathVariable Long businessId) {

        List<NotificationResponse> response = notificationService.getNotificationsByBusiness(businessType, businessId);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    // ==================== 消息状态管理接口 ====================
    @PutMapping("/{notificationId}/read")
    @Operation(summary = "标记通知为已读", description = "标记指定通知为已读状态")
    public ResponseEntity<ApiResult<Void>> markAsRead(
            @Parameter(description = "通知ID") @PathVariable Long notificationId,
            HttpServletRequest request) {

        Long userId = getUserIdFromRequest(request);

        notificationService.markAsRead(notificationId, userId);

        return ResponseEntity.ok(ApiResult.success());
    }

    @PutMapping("/batch/read")
    @Operation(summary = "批量标记通知为已读", description = "批量标记多个通知为已读状态")
    public ResponseEntity<ApiResult<Void>> batchMarkAsRead(
            @Parameter(description = "通知ID列表") @RequestParam List<Long> notificationIds,
            HttpServletRequest request) {

        Long userId = getUserIdFromRequest(request);

        notificationService.batchMarkAsRead(notificationIds, userId);

        return ResponseEntity.ok(ApiResult.success());
    }

    @PutMapping("/user/read-all")
    @Operation(summary = "标记所有通知为已读", description = "标记当前用户的所有通知为已读状态")
    public ResponseEntity<ApiResult<Void>> markAllAsRead(HttpServletRequest request) {

        Long userId = getUserIdFromRequest(request);

        notificationService.markAllAsRead(userId);

        return ResponseEntity.ok(ApiResult.success());
    }

    @PutMapping("/{notificationId}/status")
    @Operation(summary = "更新通知状态", description = "更新指定通知的状态")
    public ResponseEntity<ApiResult<Void>> updateNotificationStatus(
            @Parameter(description = "通知ID") @PathVariable Long notificationId,
            @Parameter(description = "新状态") @RequestParam NotificationStatus status) {

        notificationService.updateNotificationStatus(notificationId, status);

        return ResponseEntity.ok(ApiResult.success());
    }

    // ==================== 模板管理接口 ====================
    @PostMapping("/templates")
    @Operation(summary = "创建通知模板", description = "创建新的通知消息模板")
    public ResponseEntity<ApiResult<NotificationTemplateResponse>> createTemplate(
            @Valid @RequestBody CreateNotificationTemplateRequest request) {

        log.info("创建通知模板: {}", request.getTemplateCode());

        NotificationTemplateResponse response = notificationService.createTemplate(request);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PutMapping("/templates/{templateId}")
    @Operation(summary = "更新通知模板", description = "更新指定的通知消息模板")
    public ResponseEntity<ApiResult<NotificationTemplateResponse>> updateTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId,
            @Valid @RequestBody CreateNotificationTemplateRequest request) {

        log.info("更新通知模板: {}", templateId);

        NotificationTemplateResponse response = notificationService.updateTemplate(templateId, request);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/templates/{templateId}")
    @Operation(summary = "获取模板详情", description = "根据模板ID获取模板详细信息")
    public ResponseEntity<ApiResult<NotificationTemplateResponse>> getTemplateById(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {

        NotificationTemplateResponse response = notificationService.getTemplateById(templateId);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/templates/code/{templateCode}")
    @Operation(summary = "根据编码获取模板", description = "根据模板编码获取模板信息")
    public ResponseEntity<ApiResult<NotificationTemplateResponse>> getTemplateByCode(
            @Parameter(description = "模板编码") @PathVariable String templateCode) {

        NotificationTemplateResponse response = notificationService.getTemplateByCode(templateCode);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/templates")
    @Operation(summary = "分页获取模板列表", description = "分页获取通知模板列表")
    public ResponseEntity<ApiResult<Page<NotificationTemplateResponse>>> getTemplates(
            @PageableDefault(size = 20) Pageable pageable) {

        Page<NotificationTemplateResponse> response = notificationService.getTemplates(pageable);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/templates/search")
    @Operation(summary = "根据条件查询模板", description = "根据通知类型和发送渠道查询模板")
    public ResponseEntity<ApiResult<List<NotificationTemplateResponse>>> getTemplatesByTypeAndChannel(
            @Parameter(description = "通知类型") @RequestParam NotificationType type,
            @Parameter(description = "发送渠道") @RequestParam SendChannel channel) {

        List<NotificationTemplateResponse> response = notificationService.getTemplatesByTypeAndChannel(type, channel);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/templates/default")
    @Operation(summary = "获取默认模板", description = "根据通知类型和发送渠道获取默认模板")
    public ResponseEntity<ApiResult<NotificationTemplateResponse>> getDefaultTemplate(
            @Parameter(description = "通知类型") @RequestParam NotificationType type,
            @Parameter(description = "发送渠道") @RequestParam SendChannel channel) {

        NotificationTemplateResponse response = notificationService.getDefaultTemplate(type, channel);

        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PutMapping("/templates/{templateId}/enable")
    @Operation(summary = "启用模板", description = "启用指定的通知模板")
    public ResponseEntity<ApiResult<Void>> enableTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {

        notificationService.enableTemplate(templateId);

        return ResponseEntity.ok(ApiResult.success());
    }

    @PutMapping("/templates/{templateId}/disable")
    @Operation(summary = "禁用模板", description = "禁用指定的通知模板")
    public ResponseEntity<ApiResult<Void>> disableTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {

        notificationService.disableTemplate(templateId);

        return ResponseEntity.ok(ApiResult.success());
    }

    @PutMapping("/templates/{templateId}/default")
    @Operation(summary = "设置默认模板", description = "将指定模板设置为默认模板")
    public ResponseEntity<ApiResult<Void>> setDefaultTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {

        notificationService.setDefaultTemplate(templateId);

        return ResponseEntity.ok(ApiResult.success());
    }

    @DeleteMapping("/templates/{templateId}")
    @Operation(summary = "删除模板", description = "删除指定的通知模板")
    public ResponseEntity<ApiResult<Void>> deleteTemplate(
            @Parameter(description = "模板ID") @PathVariable Long templateId) {

        notificationService.deleteTemplate(templateId);

        return ResponseEntity.ok(ApiResult.success());
    }

    // ==================== 统计报告接口 ====================
    @GetMapping("/statistics")
    @Operation(summary = "获取通知统计", description = "获取通知发送和使用统计信息")
    public ResponseEntity<ApiResult<Map<String, Object>>> getNotificationStatistics() {

        Map<String, Object> statistics = notificationService.getNotificationStatistics();

        return ResponseEntity.ok(ApiResult.success(statistics));
    }

    @GetMapping("/statistics/success-rate")
    @Operation(summary = "获取发送成功率", description = "获取各渠道的消息发送成功率统计")
    public ResponseEntity<ApiResult<Map<SendChannel, Double>>> getSendSuccessRateByChannel() {

        Map<SendChannel, Double> successRate = notificationService.getSendSuccessRateByChannel();

        return ResponseEntity.ok(ApiResult.success(successRate));
    }

    @GetMapping("/statistics/engagement")
    @Operation(summary = "获取用户活跃度统计", description = "获取用户消息阅读和互动统计")
    public ResponseEntity<ApiResult<List<Map<String, Object>>>> getUserEngagementStatistics(
            @Parameter(description = "统计天数") @RequestParam(defaultValue = "30") int days) {

        List<Map<String, Object>> engagement = notificationService.getUserEngagementStatistics(days);

        return ResponseEntity.ok(ApiResult.success(engagement));
    }

    @GetMapping("/statistics/templates")
    @Operation(summary = "获取模板使用统计", description = "获取各模板的使用频次统计")
    public ResponseEntity<ApiResult<List<Map<String, Object>>>> getTemplateUsageStatistics() {

        List<Map<String, Object>> usage = notificationService.getTemplateUsageStatistics();

        return ResponseEntity.ok(ApiResult.success(usage));
    }

    // ==================== 系统维护接口 ====================
    @PostMapping("/maintenance/retry-failed")
    @Operation(summary = "重试失败通知", description = "重新发送失败的通知消息")
    public ResponseEntity<ApiResult<Void>> retryFailedNotifications() {

        notificationService.retryFailedNotifications();

        return ResponseEntity.ok(ApiResult.success());
    }

    @PostMapping("/maintenance/process-scheduled")
    @Operation(summary = "处理定时通知", description = "处理到时的定时发送通知")
    public ResponseEntity<ApiResult<Void>> processScheduledNotifications() {

        notificationService.processScheduledNotifications();

        return ResponseEntity.ok(ApiResult.success());
    }

    @DeleteMapping("/maintenance/clean-expired")
    @Operation(summary = "清理过期通知", description = "清理过期的通知记录")
    public ResponseEntity<ApiResult<Integer>> cleanExpiredNotifications() {

        int cleanedCount = notificationService.cleanExpiredNotifications();

        log.info("清理过期通知完成，清理数量: {}", cleanedCount);

        return ResponseEntity.ok(ApiResult.success(cleanedCount));
    }

    @DeleteMapping("/maintenance/clean-logs")
    @Operation(summary = "清理过期日志", description = "清理指定天数之前的日志记录")
    public ResponseEntity<ApiResult<Integer>> cleanExpiredLogs(
            @Parameter(description = "保留天数") @RequestParam(defaultValue = "90") int days) {

        int cleanedCount = notificationService.cleanExpiredLogs(days);

        log.info("清理过期日志完成，清理数量: {}", cleanedCount);

        return ResponseEntity.ok(ApiResult.success(cleanedCount));
    }

    @GetMapping("/health")
    @Operation(summary = "系统健康检查", description = "检查通知系统的运行状态")
    public ResponseEntity<ApiResult<Map<String, Object>>> checkSystemHealth() {

        Map<String, Object> health = notificationService.checkSystemHealth();

        return ResponseEntity.ok(ApiResult.success(health));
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
