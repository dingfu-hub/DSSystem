package com.globalfashion.dto.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量爬取请求DTO
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchCrawlRequest {

    /**
     * 任务名称
     */
    @NotBlank(message = "任务名称不能为空")
    @Size(max = 100, message = "任务名称长度不能超过100字符")
    private String taskName;

    /**
     * 要爬取的URL列表
     */
    @NotEmpty(message = "URL列表不能为空")
    @Size(max = 100, message = "一次最多支持100个URL")
    private List<String> urls;

    /**
     * 任务描述
     */
    @Size(max = 500, message = "任务描述长度不能超过500字符")
    private String description;

    /**
     * 是否立即执行
     */
    @Builder.Default
    private Boolean executeImmediately = true;
}