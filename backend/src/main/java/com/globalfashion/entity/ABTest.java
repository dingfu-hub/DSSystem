package com.globalfashion.entity;

import java.time.LocalDateTime;

import com.globalfashion.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * A/B测试实验实体
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "ab_tests")
public class ABTest extends BaseEntity {

    /**
     * 实验名称
     */
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    /**
     * 实验描述
     */
    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 实验状态
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private Status status = Status.DRAFT;

    /**
     * 流量分配百分比 (0-100)
     */
    @Column(name = "traffic_percentage", nullable = false)
    @Builder.Default
    private Integer trafficPercentage = 50;

    /**
     * 实验开始时间
     */
    @Column(name = "start_time")
    private LocalDateTime startTime;

    /**
     * 实验结束时间
     */
    @Column(name = "end_time")
    private LocalDateTime endTime;

    /**
     * 创建者ID
     */
    @Column(name = "creator_id")
    private Long creatorId;

    /**
     * 创建者姓名
     */
    @Column(name = "creator_name", length = 100)
    private String creatorName;

    /**
     * 实验类型
     */
    @Column(name = "experiment_type", length = 50)
    @Builder.Default
    private String experimentType = "RECOMMENDATION";

    /**
     * 实验配置（JSON格式）
     */
    @Column(name = "config", columnDefinition = "TEXT")
    private String config;

    /**
     * 成功指标
     */
    @Column(name = "success_metric", length = 50)
    @Builder.Default
    private String successMetric = "CONVERSION_RATE";

    /**
     * 最小样本量
     */
    @Column(name = "min_sample_size")
    @Builder.Default
    private Integer minSampleSize = 1000;

    /**
     * 置信度 (0.90, 0.95, 0.99)
     */
    @Column(name = "confidence_level")
    @Builder.Default
    private Double confidenceLevel = 0.95;

    /**
     * 实验状态枚举
     */
    public enum Status {
        DRAFT("草稿"),
        ACTIVE("进行中"),
        PAUSED("暂停"),
        COMPLETED("已完成"),
        CANCELLED("已取消");

        private final String description;

        Status(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}