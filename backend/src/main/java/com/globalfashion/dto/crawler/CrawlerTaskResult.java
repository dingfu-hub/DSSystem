package com.globalfashion.dto.crawler;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 爬虫任务结果DTO
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CrawlerTaskResult {

    /**
     * 任务ID
     */
    private String taskId;

    /**
     * 任务名称
     */
    private String taskName;

    /**
     * 任务状态
     */
    private TaskStatus status;

    /**
     * 总URL数量
     */
    private Integer totalUrls;

    /**
     * 已处理数量
     */
    @Builder.Default
    private Integer processedCount = 0;

    /**
     * 成功数量
     */
    @Builder.Default
    private Integer successCount = 0;

    /**
     * 失败数量
     */
    @Builder.Default
    private Integer failureCount = 0;

    /**
     * 进度百分比
     */
    @Builder.Default
    private Double progressPercentage = 0.0;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 开始时间
     */
    private LocalDateTime startedAt;

    /**
     * 完成时间
     */
    private LocalDateTime completedAt;

    /**
     * 采集结果列表
     */
    private List<CollectedProductData> results;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 平均处理时间（毫秒）
     */
    @Builder.Default
    private Long averageProcessingTime = 0L;

    /**
     * 任务状态枚举
     */
    public enum TaskStatus {
        PENDING("待处理"),
        RUNNING("运行中"),
        COMPLETED("已完成"),
        FAILED("失败"),
        CANCELLED("已取消");

        private final String description;

        TaskStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}