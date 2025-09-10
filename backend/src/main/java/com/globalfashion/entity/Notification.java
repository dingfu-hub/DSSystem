package com.globalfashion.entity;

import java.time.LocalDateTime;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 通知消息实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "notifications", indexes = {
    @Index(name = "idx_notification_recipient", columnList = "recipient_id"),
    @Index(name = "idx_notification_sender", columnList = "sender_id"),
    @Index(name = "idx_notification_type", columnList = "notification_type"),
    @Index(name = "idx_notification_status", columnList = "notification_status"),
    @Index(name = "idx_notification_created", columnList = "created_at")
})
@Schema(description = "通知消息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Notification extends BaseEntity {

    @NotBlank(message = "消息标题不能为空")
    @Size(max = 200, message = "消息标题长度不能超过200个字符")
    @Column(name = "title", nullable = false, length = 200)
    @Schema(description = "消息标题", example = "订单支付成功通知")
    private String title;

    @NotBlank(message = "消息内容不能为空")
    @Size(max = 2000, message = "消息内容长度不能超过2000个字符")
    @Column(name = "content", nullable = false, length = 2000)
    @Schema(description = "消息内容", example = "您的订单 #202409090001 已支付成功，我们正在为您准备商品。")
    private String content;

    @NotNull(message = "通知类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false, length = 50)
    @Schema(description = "通知类型")
    private NotificationType notificationType;

    @NotNull(message = "发送渠道不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "send_channel", nullable = false, length = 30)
    @Schema(description = "发送渠道")
    private SendChannel sendChannel;

    @Column(name = "sender_id")
    @Schema(description = "发送者用户ID（系统消息可为空）", example = "1")
    private Long senderId;

    @NotNull(message = "接收者ID不能为空")
    @Column(name = "recipient_id", nullable = false)
    @Schema(description = "接收者用户ID", example = "100")
    private Long recipientId;

    @Size(max = 100, message = "接收者邮箱长度不能超过100个字符")
    @Column(name = "recipient_email", length = 100)
    @Schema(description = "接收者邮箱地址", example = "user@example.com")
    private String recipientEmail;

    @Size(max = 20, message = "接收者手机号长度不能超过20个字符")
    @Column(name = "recipient_phone", length = 20)
    @Schema(description = "接收者手机号", example = "13800138000")
    private String recipientPhone;

    @NotNull(message = "通知状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_status", nullable = false, length = 20)
    @Schema(description = "通知状态")
    private NotificationStatus notificationStatus = NotificationStatus.PENDING;

    @Column(name = "template_id")
    @Schema(description = "使用的消息模板ID", example = "1")
    private Long templateId;

    @Size(max = 1000, message = "模板参数长度不能超过1000个字符")
    @Column(name = "template_params", length = 1000)
    @Schema(description = "模板参数（JSON格式）", example = "{\"orderNumber\":\"202409090001\",\"amount\":\"99.99\"}")
    private String templateParams;

    @Column(name = "business_id")
    @Schema(description = "关联业务ID（如订单ID、商品ID）", example = "12345")
    private Long businessId;

    @Size(max = 50, message = "业务类型长度不能超过50个字符")
    @Column(name = "business_type", length = 50)
    @Schema(description = "业务类型", example = "ORDER")
    private String businessType;

    @Column(name = "scheduled_time")
    @Schema(description = "计划发送时间（定时消息）")
    private LocalDateTime scheduledTime;

    @Column(name = "sent_time")
    @Schema(description = "实际发送时间")
    private LocalDateTime sentTime;

    @Column(name = "read_time")
    @Schema(description = "消息阅读时间")
    private LocalDateTime readTime;

    @NotNull(message = "是否已读不能为空")
    @Column(name = "is_read", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    @Schema(description = "是否已读", example = "false")
    private Boolean isRead = false;

    @NotNull(message = "重试次数不能为空")
    @Column(name = "retry_count", nullable = false, columnDefinition = "INTEGER DEFAULT 0")
    @Schema(description = "重试次数", example = "0")
    private Integer retryCount = 0;

    @Column(name = "max_retry_count", nullable = false, columnDefinition = "INTEGER DEFAULT 3")
    @Schema(description = "最大重试次数", example = "3")
    private Integer maxRetryCount = 3;

    @Size(max = 500, message = "错误信息长度不能超过500个字符")
    @Column(name = "error_message", length = 500)
    @Schema(description = "发送失败的错误信息")
    private String errorMessage;

    @NotNull(message = "优先级不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false, length = 10)
    @Schema(description = "消息优先级")
    private Priority priority = Priority.NORMAL;

    @Column(name = "expire_time")
    @Schema(description = "消息过期时间")
    private LocalDateTime expireTime;

    /**
     * 通知类型枚举
     */
    public enum NotificationType {
        SYSTEM_ANNOUNCEMENT("系统公告"),
        ORDER_NOTIFICATION("订单通知"),
        PAYMENT_NOTIFICATION("支付通知"),
        SHIPPING_NOTIFICATION("物流通知"),
        PROMOTION_NOTIFICATION("促销通知"),
        USER_MESSAGE("用户消息"),
        SECURITY_ALERT("安全提醒"),
        ACCOUNT_NOTIFICATION("账户通知"),
        REVIEW_NOTIFICATION("评价通知"),
        OTHER("其他");

        private final String description;

        NotificationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 发送渠道枚举
     */
    public enum SendChannel {
        SITE_MESSAGE("站内消息"),
        EMAIL("邮件"),
        SMS("短信"),
        PUSH_NOTIFICATION("推送通知"),
        WECHAT("微信"),
        ALL("全渠道");

        private final String description;

        SendChannel(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 通知状态枚举
     */
    public enum NotificationStatus {
        PENDING("待发送"),
        SENDING("发送中"),
        SENT("已发送"),
        DELIVERED("已送达"),
        READ("已阅读"),
        FAILED("发送失败"),
        EXPIRED("已过期"),
        CANCELLED("已取消");

        private final String description;

        NotificationStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 消息优先级枚举
     */
    public enum Priority {
        LOW("低"),
        NORMAL("普通"),
        HIGH("高"),
        URGENT("紧急");

        private final String description;

        Priority(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
