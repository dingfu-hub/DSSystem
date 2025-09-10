package com.globalfashion.entity;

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
 * 通知模板实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "notification_templates", indexes = {
    @Index(name = "idx_template_code", columnList = "template_code"),
    @Index(name = "idx_template_type", columnList = "notification_type"),
    @Index(name = "idx_template_channel", columnList = "send_channel"),
    @Index(name = "idx_template_status", columnList = "template_status")
})
@Schema(description = "通知模板")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class NotificationTemplate extends BaseEntity {

    @NotBlank(message = "模板编码不能为空")
    @Size(max = 50, message = "模板编码长度不能超过50个字符")
    @Column(name = "template_code", nullable = false, length = 50, unique = true)
    @Schema(description = "模板唯一编码", example = "ORDER_PAYMENT_SUCCESS")
    private String templateCode;

    @NotBlank(message = "模板名称不能为空")
    @Size(max = 100, message = "模板名称长度不能超过100个字符")
    @Column(name = "template_name", nullable = false, length = 100)
    @Schema(description = "模板名称", example = "订单支付成功通知模板")
    private String templateName;

    @Size(max = 500, message = "模板描述长度不能超过500个字符")
    @Column(name = "description", length = 500)
    @Schema(description = "模板描述", example = "用户订单支付成功后发送的通知模板")
    private String description;

    @NotNull(message = "通知类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", nullable = false, length = 50)
    @Schema(description = "通知类型")
    private Notification.NotificationType notificationType;

    @NotNull(message = "发送渠道不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "send_channel", nullable = false, length = 30)
    @Schema(description = "发送渠道")
    private Notification.SendChannel sendChannel;

    @NotBlank(message = "模板标题不能为空")
    @Size(max = 200, message = "模板标题长度不能超过200个字符")
    @Column(name = "title_template", nullable = false, length = 200)
    @Schema(description = "标题模板（支持变量占位符）", example = "订单支付成功通知")
    private String titleTemplate;

    @NotBlank(message = "模板内容不能为空")
    @Size(max = 5000, message = "模板内容长度不能超过5000个字符")
    @Column(name = "content_template", nullable = false, length = 5000)
    @Schema(description = "内容模板（支持变量占位符）", example = "亲爱的${userName}，您的订单${orderNumber}已支付成功，金额${amount}元。")
    private String contentTemplate;

    @Size(max = 1000, message = "变量定义长度不能超过1000个字符")
    @Column(name = "variable_definition", length = 1000)
    @Schema(description = "变量定义（JSON格式）", example = "{\"userName\":\"用户姓名\",\"orderNumber\":\"订单号\",\"amount\":\"支付金额\"}")
    private String variableDefinition;

    @NotNull(message = "模板状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "template_status", nullable = false, length = 20)
    @Schema(description = "模板状态")
    private TemplateStatus templateStatus = TemplateStatus.ACTIVE;

    @NotNull(message = "语言代码不能为空")
    @Size(max = 10, message = "语言代码长度不能超过10个字符")
    @Column(name = "language_code", nullable = false, length = 10)
    @Schema(description = "语言代码", example = "zh-CN")
    private String languageCode = "zh-CN";

    @NotNull(message = "版本号不能为空")
    @Size(max = 20, message = "版本号长度不能超过20个字符")
    @Column(name = "version", nullable = false, length = 20)
    @Schema(description = "模板版本", example = "1.0.0")
    private String version = "1.0.0";

    @NotNull(message = "是否默认版本不能为空")
    @Column(name = "is_default", nullable = false, columnDefinition = "BOOLEAN DEFAULT TRUE")
    @Schema(description = "是否为默认版本", example = "true")
    private Boolean isDefault = true;

    @Size(max = 100, message = "邮件主题长度不能超过100个字符")
    @Column(name = "email_subject", length = 100)
    @Schema(description = "邮件主题（邮件渠道专用）", example = "【全球时尚】订单支付成功通知")
    private String emailSubject;

    @Size(max = 2000, message = "短信内容长度不能超过2000个字符")
    @Column(name = "sms_content", length = 2000)
    @Schema(description = "短信内容（短信渠道专用）", example = "您的订单${orderNumber}已支付成功，金额${amount}元。感谢您的购买！【全球时尚】")
    private String smsContent;

    @Size(max = 500, message = "推送标题长度不能超过500个字符")
    @Column(name = "push_title", length = 500)
    @Schema(description = "推送标题（推送通知专用）", example = "订单支付成功")
    private String pushTitle;

    @Size(max = 1000, message = "推送内容长度不能超过1000个字符")
    @Column(name = "push_content", length = 1000)
    @Schema(description = "推送内容（推送通知专用）", example = "您的订单已支付成功，正在为您准备商品")
    private String pushContent;

    @Column(name = "creator_id")
    @Schema(description = "创建者ID", example = "1")
    private Long creatorId;

    @Column(name = "last_modifier_id")
    @Schema(description = "最后修改者ID", example = "2")
    private Long lastModifierId;

    /**
     * 模板状态枚举
     */
    public enum TemplateStatus {
        DRAFT("草稿"),
        ACTIVE("启用"),
        INACTIVE("禁用"),
        ARCHIVED("归档");

        private final String description;

        TemplateStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
