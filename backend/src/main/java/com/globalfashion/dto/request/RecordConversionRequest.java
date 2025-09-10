package com.globalfashion.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 记录转化事件请求DTO
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Data
public class RecordConversionRequest {

    /**
     * 用户ID
     */
    @NotNull(message = "用户ID不能为空")
    private Long userId;

    /**
     * 转化行为/事件
     */
    @NotBlank(message = "转化行为不能为空")
    @Size(max = 50, message = "转化行为长度不能超过50字符")
    private String action;

    /**
     * 转化值（如订单金额、点击次数等）
     */
    private Double value;

    /**
     * 事件属性（JSON格式）
     */
    private String properties;

    /**
     * 用户标识符（如设备ID、会话ID等）
     */
    @Size(max = 100, message = "用户标识符长度不能超过100字符")
    private String userIdentifier;

    /**
     * 页面URL
     */
    @Size(max = 500, message = "页面URL长度不能超过500字符")
    private String pageUrl;

    /**
     * 来源页面
     */
    @Size(max = 500, message = "来源页面长度不能超过500字符")
    private String referrer;
}