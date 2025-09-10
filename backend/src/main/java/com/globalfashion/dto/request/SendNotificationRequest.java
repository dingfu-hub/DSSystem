package com.globalfashion.dto.request;

import java.time.LocalDateTime;
import java.util.Map;

import com.globalfashion.entity.Notification.NotificationType;
import com.globalfashion.entity.Notification.Priority;
import com.globalfashion.entity.Notification.SendChannel;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 发送通知请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "发送通知请求")
public class SendNotificationRequest {

    @NotBlank(message = "消息标题不能为空")
    @Size(max = 200, message = "消息标题长度不能超过200个字符")
    @Schema(description = "消息标题", example = "订单支付成功通知", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @NotBlank(message = "消息内容不能为空")
    @Size(max = 2000, message = "消息内容长度不能超过2000个字符")
    @Schema(description = "消息内容", example = "您的订单 #202409090001 已支付成功，我们正在为您准备商品。", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @NotNull(message = "通知类型不能为空")
    @Schema(description = "通知类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private NotificationType notificationType;

    @NotNull(message = "发送渠道不能为空")
    @Schema(description = "发送渠道", requiredMode = Schema.RequiredMode.REQUIRED)
    private SendChannel sendChannel;

    @Schema(description = "发送者用户ID", example = "1")
    private Long senderId;

    @NotNull(message = "接收者ID不能为空")
    @Schema(description = "接收者用户ID", example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long recipientId;

    @Size(max = 100, message = "接收者邮箱长度不能超过100个字符")
    @Schema(description = "接收者邮箱地址", example = "user@example.com")
    private String recipientEmail;

    @Size(max = 20, message = "接收者手机号长度不能超过20个字符")
    @Schema(description = "接收者手机号", example = "13800138000")
    private String recipientPhone;

    @Schema(description = "使用的消息模板ID", example = "1")
    private Long templateId;

    @Schema(description = "模板参数", example = "{\"orderNumber\":\"202409090001\",\"amount\":\"99.99\"}")
    private Map<String, Object> templateParams;

    @Schema(description = "关联业务ID", example = "12345")
    private Long businessId;

    @Size(max = 50, message = "业务类型长度不能超过50个字符")
    @Schema(description = "业务类型", example = "ORDER")
    private String businessType;

    @Schema(description = "计划发送时间（定时消息）")
    private LocalDateTime scheduledTime;

    @Schema(description = "消息优先级", example = "NORMAL")
    private Priority priority = Priority.NORMAL;

    @Schema(description = "消息过期时间")
    private LocalDateTime expireTime;
}
