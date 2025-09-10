package com.globalfashion.dto.request;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建A/B测试请求DTO
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Data
public class CreateABTestRequest {

    /**
     * 实验名称
     */
    @NotBlank(message = "实验名称不能为空")
    @Size(max = 200, message = "实验名称长度不能超过200字符")
    private String name;

    /**
     * 实验描述
     */
    @Size(max = 1000, message = "实验描述长度不能超过1000字符")
    private String description;

    /**
     * 流量分配百分比 (0-100)
     */
    @NotNull(message = "流量分配百分比不能为空")
    @Min(value = 1, message = "流量分配百分比不能小于1")
    @Max(value = 100, message = "流量分配百分比不能大于100")
    private Integer trafficPercentage;

    /**
     * 实验开始时间
     */
    private LocalDateTime startTime;

    /**
     * 实验结束时间
     */
    private LocalDateTime endTime;

    /**
     * 实验类型
     */
    @Size(max = 50, message = "实验类型长度不能超过50字符")
    private String experimentType = "RECOMMENDATION";

    /**
     * 实验配置（JSON格式）
     */
    private String config;

    /**
     * 成功指标
     */
    @Size(max = 50, message = "成功指标长度不能超过50字符")
    private String successMetric = "CONVERSION_RATE";

    /**
     * 最小样本量
     */
    @Min(value = 100, message = "最小样本量不能小于100")
    private Integer minSampleSize = 1000;

    /**
     * 置信度 (0.90, 0.95, 0.99)
     */
    @Min(value = 0, message = "置信度不能小于0")
    @Max(value = 1, message = "置信度不能大于1")
    private Double confidenceLevel = 0.95;

    /**
     * 创建者ID
     */
    private Long creatorId;

    /**
     * 创建者姓名
     */
    @Size(max = 100, message = "创建者姓名长度不能超过100字符")
    private String creatorName;
}