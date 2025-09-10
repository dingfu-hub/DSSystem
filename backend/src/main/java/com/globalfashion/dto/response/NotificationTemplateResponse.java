package com.globalfashion.dto.response;

import java.time.LocalDateTime;

import com.globalfashion.entity.Notification.NotificationType;
import com.globalfashion.entity.Notification.SendChannel;
import com.globalfashion.entity.NotificationTemplate.TemplateStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 通知模板响应DTO
 *
 * @author GlobalFashion
 */
@Data
@Schema(description = "通知模板响应")
public class NotificationTemplateResponse {

    @Schema(description = "模板ID", example = "1")
    private Long id;

    @Schema(description = "模板唯一编码", example = "ORDER_PAYMENT_SUCCESS")
    private String templateCode;

    @Schema(description = "模板名称", example = "订单支付成功通知模板")
    private String templateName;

    @Schema(description = "模板描述", example = "用户订单支付成功后发送的通知模板")
    private String description;

    @Schema(description = "通知类型")
    private NotificationType notificationType;

    @Schema(description = "通知类型描述")
    private String notificationTypeDescription;

    @Schema(description = "发送渠道")
    private SendChannel sendChannel;

    @Schema(description = "发送渠道描述")
    private String sendChannelDescription;

    @Schema(description = "标题模板", example = "订单支付成功通知")
    private String titleTemplate;

    @Schema(description = "内容模板", example = "亲爱的${userName}，您的订单${orderNumber}已支付成功，金额${amount}元。")
    private String contentTemplate;

    @Schema(description = "变量定义", example = "{\"userName\":\"用户姓名\",\"orderNumber\":\"订单号\",\"amount\":\"支付金额\"}")
    private String variableDefinition;

    @Schema(description = "模板状态")
    private TemplateStatus templateStatus;

    @Schema(description = "模板状态描述")
    private String templateStatusDescription;

    @Schema(description = "语言代码", example = "zh-CN")
    private String languageCode;

    @Schema(description = "模板版本", example = "1.0.0")
    private String version;

    @Schema(description = "是否为默认版本", example = "true")
    private Boolean isDefault;

    @Schema(description = "邮件主题", example = "【全球时尚】订单支付成功通知")
    private String emailSubject;

    @Schema(description = "短信内容", example = "您的订单${orderNumber}已支付成功，金额${amount}元。感谢您的购买！【全球时尚】")
    private String smsContent;

    @Schema(description = "推送标题", example = "订单支付成功")
    private String pushTitle;

    @Schema(description = "推送内容", example = "您的订单已支付成功，正在为您准备商品")
    private String pushContent;

    @Schema(description = "创建者ID", example = "1")
    private Long creatorId;

    @Schema(description = "最后修改者ID", example = "2")
    private Long lastModifierId;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
