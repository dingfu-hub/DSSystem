package com.globalfashion.dto.request;

import java.util.Map;

import com.globalfashion.entity.Notification.NotificationType;
import com.globalfashion.entity.Notification.SendChannel;
import com.globalfashion.entity.NotificationTemplate.TemplateStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建通知模板请求DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "创建通知模板请求")
public class CreateNotificationTemplateRequest {

    @NotBlank(message = "模板编码不能为空")
    @Size(max = 50, message = "模板编码长度不能超过50个字符")
    @Schema(description = "模板唯一编码", example = "ORDER_PAYMENT_SUCCESS", requiredMode = Schema.RequiredMode.REQUIRED)
    private String templateCode;

    @NotBlank(message = "模板名称不能为空")
    @Size(max = 100, message = "模板名称长度不能超过100个字符")
    @Schema(description = "模板名称", example = "订单支付成功通知模板", requiredMode = Schema.RequiredMode.REQUIRED)
    private String templateName;

    @Size(max = 500, message = "模板描述长度不能超过500个字符")
    @Schema(description = "模板描述", example = "用户订单支付成功后发送的通知模板")
    private String description;

    @NotNull(message = "通知类型不能为空")
    @Schema(description = "通知类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private NotificationType notificationType;

    @NotNull(message = "发送渠道不能为空")
    @Schema(description = "发送渠道", requiredMode = Schema.RequiredMode.REQUIRED)
    private SendChannel sendChannel;

    @NotBlank(message = "模板标题不能为空")
    @Size(max = 200, message = "模板标题长度不能超过200个字符")
    @Schema(description = "标题模板（支持变量占位符）", example = "订单支付成功通知", requiredMode = Schema.RequiredMode.REQUIRED)
    private String titleTemplate;

    @NotBlank(message = "模板内容不能为空")
    @Size(max = 5000, message = "模板内容长度不能超过5000个字符")
    @Schema(description = "内容模板（支持变量占位符）", example = "亲爱的${userName}，您的订单${orderNumber}已支付成功，金额${amount}元。", requiredMode = Schema.RequiredMode.REQUIRED)
    private String contentTemplate;

    @Schema(description = "变量定义", example = "{\"userName\":\"用户姓名\",\"orderNumber\":\"订单号\",\"amount\":\"支付金额\"}")
    private Map<String, String> variableDefinition;

    @Schema(description = "模板状态", example = "ACTIVE")
    private TemplateStatus templateStatus = TemplateStatus.ACTIVE;

    @NotBlank(message = "语言代码不能为空")
    @Size(max = 10, message = "语言代码长度不能超过10个字符")
    @Schema(description = "语言代码", example = "zh-CN", requiredMode = Schema.RequiredMode.REQUIRED)
    private String languageCode = "zh-CN";

    @NotBlank(message = "版本号不能为空")
    @Size(max = 20, message = "版本号长度不能超过20个字符")
    @Schema(description = "模板版本", example = "1.0.0", requiredMode = Schema.RequiredMode.REQUIRED)
    private String version = "1.0.0";

    @Schema(description = "是否为默认版本", example = "true")
    private Boolean isDefault = true;

    @Size(max = 100, message = "邮件主题长度不能超过100个字符")
    @Schema(description = "邮件主题（邮件渠道专用）", example = "【全球时尚】订单支付成功通知")
    private String emailSubject;

    @Size(max = 2000, message = "短信内容长度不能超过2000个字符")
    @Schema(description = "短信内容（短信渠道专用）", example = "您的订单${orderNumber}已支付成功，金额${amount}元。感谢您的购买！【全球时尚】")
    private String smsContent;

    @Size(max = 500, message = "推送标题长度不能超过500个字符")
    @Schema(description = "推送标题（推送通知专用）", example = "订单支付成功")
    private String pushTitle;

    @Size(max = 1000, message = "推送内容长度不能超过1000个字符")
    @Schema(description = "推送内容（推送通知专用）", example = "您的订单已支付成功，正在为您准备商品")
    private String pushContent;
}
