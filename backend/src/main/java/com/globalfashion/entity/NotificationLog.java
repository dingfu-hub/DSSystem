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
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 通知日志实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "notification_logs", indexes = {
    @Index(name = "idx_log_notification", columnList = "notification_id"),
    @Index(name = "idx_log_recipient", columnList = "recipient_id"),
    @Index(name = "idx_log_channel", columnList = "send_channel"),
    @Index(name = "idx_log_status", columnList = "send_status"),
    @Index(name = "idx_log_created", columnList = "created_at")
})
@Schema(description = "通知日志")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NotificationLog extends BaseEntity {

    @NotNull(message = "通知ID不能为空")
    @Column(name = "notification_id", nullable = false)
    @Schema(description = "关联的通知ID", example = "1")
    private Long notificationId;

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

    @NotNull(message = "发送渠道不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "send_channel", nullable = false, length = 30)
    @Schema(description = "发送渠道")
    private Notification.SendChannel sendChannel;

    @NotNull(message = "发送状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "send_status", nullable = false, length = 20)
    @Schema(description = "发送状态")
    private SendStatus sendStatus;

    @Column(name = "send_time")
    @Schema(description = "发送时间")
    private LocalDateTime sendTime;

    @Column(name = "delivery_time")
    @Schema(description = "送达时间")
    private LocalDateTime deliveryTime;

    @Column(name = "read_time")
    @Schema(description = "阅读时间")
    private LocalDateTime readTime;

    @Size(max = 100, message = "第三方消息ID长度不能超过100个字符")
    @Column(name = "third_party_message_id", length = 100)
    @Schema(description = "第三方服务消息ID（如短信或邮件服务商返回的ID）")
    private String thirdPartyMessageId;

    @Size(max = 1000, message = "发送请求数据长度不能超过1000个字符")
    @Column(name = "request_data", length = 1000)
    @Schema(description = "发送请求数据（JSON格式）")
    private String requestData;

    @Size(max = 1000, message = "发送响应数据长度不能超过1000个字符")
    @Column(name = "response_data", length = 1000)
    @Schema(description = "发送响应数据（JSON格式）")
    private String responseData;

    @Size(max = 500, message = "错误信息长度不能超过500个字符")
    @Column(name = "error_message", length = 500)
    @Schema(description = "错误信息")
    private String errorMessage;

    @Size(max = 100, message = "错误代码长度不能超过100个字符")
    @Column(name = "error_code", length = 100)
    @Schema(description = "错误代码")
    private String errorCode;

    @NotNull(message = "重试次数不能为空")
    @Column(name = "retry_count", nullable = false, columnDefinition = "INTEGER DEFAULT 0")
    @Schema(description = "重试次数", example = "0")
    private Integer retryCount = 0;

    @Column(name = "cost_milliseconds")
    @Schema(description = "发送耗时（毫秒）", example = "1500")
    private Long costMilliseconds;

    @Size(max = 100, message = "服务提供商长度不能超过100个字符")
    @Column(name = "service_provider", length = 100)
    @Schema(description = "服务提供商", example = "阿里云短信")
    private String serviceProvider;

    @Size(max = 50, message = "发送批次号长度不能超过50个字符")
    @Column(name = "batch_number", length = 50)
    @Schema(description = "批次发送号", example = "BATCH_20240909_001")
    private String batchNumber;

    @Size(max = 50, message = "客户端IP长度不能超过50个字符")
    @Column(name = "client_ip", length = 50)
    @Schema(description = "发送请求的客户端IP", example = "192.168.1.100")
    private String clientIp;

    @Size(max = 200, message = "用户代理长度不能超过200个字符")
    @Column(name = "user_agent", length = 200)
    @Schema(description = "用户代理信息")
    private String userAgent;

    /**
     * 发送状态枚举
     */
    public enum SendStatus {
        PENDING("待发送"),
        SENDING("发送中"),
        SUCCESS("发送成功"),
        DELIVERED("已送达"),
        READ("已阅读"),
        FAILED("发送失败"),
        TIMEOUT("发送超时"),
        CANCELLED("已取消"),
        REJECTED("被拒绝");

        private final String description;

        SendStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
