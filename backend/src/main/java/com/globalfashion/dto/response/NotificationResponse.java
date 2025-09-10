package com.globalfashion.dto.response;

import java.time.LocalDateTime;

import com.globalfashion.entity.Notification.NotificationStatus;
import com.globalfashion.entity.Notification.NotificationType;
import com.globalfashion.entity.Notification.Priority;
import com.globalfashion.entity.Notification.SendChannel;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 通知消息响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "通知消息响应")
public class NotificationResponse {

    @Schema(description = "通知ID", example = "1")
    private Long id;

    @Schema(description = "消息标题", example = "订单支付成功通知")
    private String title;

    @Schema(description = "消息内容", example = "您的订单 #202409090001 已支付成功，我们正在为您准备商品。")
    private String content;

    @Schema(description = "通知类型")
    private NotificationType notificationType;

    @Schema(description = "通知类型描述")
    private String notificationTypeDescription;

    @Schema(description = "发送渠道")
    private SendChannel sendChannel;

    @Schema(description = "发送渠道描述")
    private String sendChannelDescription;

    @Schema(description = "发送者用户ID", example = "1")
    private Long senderId;

    @Schema(description = "接收者用户ID", example = "100")
    private Long recipientId;

    @Schema(description = "接收者邮箱地址", example = "user@example.com")
    private String recipientEmail;

    @Schema(description = "接收者手机号", example = "13800138000")
    private String recipientPhone;

    @Schema(description = "通知状态")
    private NotificationStatus notificationStatus;

    @Schema(description = "通知状态描述")
    private String notificationStatusDescription;

    @Schema(description = "使用的消息模板ID", example = "1")
    private Long templateId;

    @Schema(description = "模板参数", example = "{\"orderNumber\":\"202409090001\",\"amount\":\"99.99\"}")
    private String templateParams;

    @Schema(description = "关联业务ID", example = "12345")
    private Long businessId;

    @Schema(description = "业务类型", example = "ORDER")
    private String businessType;

    @Schema(description = "计划发送时间")
    private LocalDateTime scheduledTime;

    @Schema(description = "实际发送时间")
    private LocalDateTime sentTime;

    @Schema(description = "消息阅读时间")
    private LocalDateTime readTime;

    @Schema(description = "是否已读", example = "false")
    private Boolean isRead;

    @Schema(description = "重试次数", example = "0")
    private Integer retryCount;

    @Schema(description = "最大重试次数", example = "3")
    private Integer maxRetryCount;

    @Schema(description = "错误信息")
    private String errorMessage;

    @Schema(description = "消息优先级")
    private Priority priority;

    @Schema(description = "消息优先级描述")
    private String priorityDescription;

    @Schema(description = "消息过期时间")
    private LocalDateTime expireTime;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
