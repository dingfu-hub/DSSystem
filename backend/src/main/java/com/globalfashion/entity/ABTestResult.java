package com.globalfashion.entity;

import java.time.LocalDateTime;

import com.globalfashion.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * A/B测试结果记录实体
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
@Table(name = "ab_test_results")
public class ABTestResult extends BaseEntity {

    /**
     * 实验ID
     */
    @Column(name = "test_id", nullable = false)
    private Long testId;

    /**
     * 用户ID
     */
    @Column(name = "user_id", nullable = false)
    private Long userId;

    /**
     * 行为动作
     */
    @Column(name = "action", nullable = false, length = 50)
    private String action;

    /**
     * 行为值
     */
    @Column(name = "value")
    private Double value;

    /**
     * 记录时间
     */
    @Column(name = "recorded_at", nullable = false)
    @Builder.Default
    private LocalDateTime recordedAt = LocalDateTime.now();

    /**
     * 会话ID
     */
    @Column(name = "session_id", length = 100)
    private String sessionId;

    /**
     * 产品ID（如果相关）
     */
    @Column(name = "product_id")
    private Long productId;

    /**
     * 额外属性（JSON格式）
     */
    @Column(name = "extra_properties", columnDefinition = "TEXT")
    private String extraProperties;

    /**
     * 事件属性（JSON格式）
     */
    @Column(name = "properties", columnDefinition = "TEXT")
    private String properties;

    /**
     * 用户标识符（如设备ID、会话ID等）
     */
    @Column(name = "user_identifier", length = 100)
    private String userIdentifier;

    /**
     * 页面URL
     */
    @Column(name = "page_url", length = 500)
    private String pageUrl;

    /**
     * 来源页面
     */
    @Column(name = "referrer", length = 500)
    private String referrer;

    /**
     * 用户代理
     */
    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    /**
     * IP地址
     */
    @Column(name = "ip_address", length = 45)
    private String ipAddress;
}