package com.globalfashion.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SEO统计实体
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Entity
@Table(name = "seo_statistics", indexes = {
    @Index(name = "idx_seo_stats_date", columnList = "stat_date"),
    @Index(name = "idx_seo_stats_url", columnList = "page_url"),
    @Index(name = "idx_seo_stats_type", columnList = "content_type"),
    @Index(name = "idx_seo_stats_source", columnList = "traffic_source")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SEOStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // === 实体字段 ===

    /**
     * 统计日期
     */
    @Column(name = "stat_date", nullable = false)
    private LocalDate statDate;

    /**
     * 页面URL
     */
    @Column(name = "page_url", nullable = false, length = 500)
    private String pageUrl;

    /**
     * 内容类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "content_type")
    private ContentType contentType;

    /**
     * 关联内容ID
     */
    @Column(name = "content_id")
    private Long contentId;

    /**
     * 页面标题
     */
    @Column(name = "page_title", length = 200)
    private String pageTitle;

    /**
     * 流量来源
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "traffic_source")
    private TrafficSource trafficSource;

    /**
     * 搜索引擎名称
     */
    @Column(name = "search_engine", length = 50)
    private String searchEngine;

    /**
     * 搜索关键词
     */
    @Column(name = "search_keyword", length = 200)
    private String searchKeyword;

    /**
     * 页面浏览量
     */
    @Column(name = "page_views")
    @Builder.Default
    private Long pageViews = 0L;

    /**
     * 独立访客数
     */
    @Column(name = "unique_visitors")
    @Builder.Default
    private Long uniqueVisitors = 0L;

    /**
     * 平均停留时间（秒）
     */
    @Column(name = "avg_session_duration")
    @Builder.Default
    private Double avgSessionDuration = 0.0;

    /**
     * 跳出率
     */
    @Column(name = "bounce_rate")
    @Builder.Default
    private Double bounceRate = 0.0;

    /**
     * 点击次数
     */
    @Column(name = "clicks")
    @Builder.Default
    private Long clicks = 0L;

    /**
     * 展示次数
     */
    @Column(name = "impressions")
    @Builder.Default
    private Long impressions = 0L;

    /**
     * 点击率（CTR）
     */
    @Column(name = "ctr")
    @Builder.Default
    private Double ctr = 0.0;

    /**
     * 平均排名
     */
    @Column(name = "avg_position")
    @Builder.Default
    private Double avgPosition = 0.0;

    /**
     * 转化次数
     */
    @Column(name = "conversions")
    @Builder.Default
    private Long conversions = 0L;

    /**
     * 转化率
     */
    @Column(name = "conversion_rate")
    @Builder.Default
    private Double conversionRate = 0.0;

    /**
     * 移动端访问比例
     */
    @Column(name = "mobile_ratio")
    @Builder.Default
    private Double mobileRatio = 0.0;

    /**
     * 语言代码
     */
    @Column(name = "language_code", length = 10)
    @Builder.Default
    private String languageCode = "zh-CN";

    /**
     * 地区代码
     */
    @Column(name = "region_code", length = 10)
    private String regionCode;

    /**
     * 创建时间
     */
    @Column(name = "created_at", nullable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * 更新时间
     */
    @Column(name = "updated_at", nullable = false)
    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();

    /**
     * 内容类型枚举
     */
    public enum ContentType {
        HOME("首页"),
        PRODUCT("产品页"),
        CATEGORY("分类页"),
        NEWS("新闻页"),
        NEWS_CATEGORY("新闻分类页"),
        STATIC_PAGE("静态页面"),
        SEARCH("搜索页"),
        OTHER("其他");

        private final String description;

        ContentType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 流量来源枚举
     */
    public enum TrafficSource {
        ORGANIC("自然搜索"),
        PAID("付费搜索"),
        DIRECT("直接访问"),
        REFERRAL("引荐"),
        SOCIAL("社交媒体"),
        EMAIL("邮件"),
        DISPLAY("展示广告"),
        OTHER("其他");

        private final String description;

        TrafficSource(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    // === 辅助方法 ===

    /**
     * 计算点击率
     */
    public void calculateCTR() {
        if (impressions != null && impressions > 0) {
            this.ctr = (double) clicks / impressions * 100;
        } else {
            this.ctr = 0.0;
        }
    }

    /**
     * 计算转化率
     */
    public void calculateConversionRate() {
        if (clicks != null && clicks > 0) {
            this.conversionRate = (double) conversions / clicks * 100;
        } else {
            this.conversionRate = 0.0;
        }
    }

    /**
     * 增加页面浏览量
     */
    public void incrementPageViews() {
        this.pageViews = (this.pageViews == null ? 0L : this.pageViews) + 1;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 增加独立访客数
     */
    public void incrementUniqueVisitors() {
        this.uniqueVisitors = (this.uniqueVisitors == null ? 0L : this.uniqueVisitors) + 1;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 增加点击次数
     */
    public void incrementClicks() {
        this.clicks = (this.clicks == null ? 0L : this.clicks) + 1;
        calculateCTR();
        calculateConversionRate();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 增加展示次数
     */
    public void incrementImpressions() {
        this.impressions = (this.impressions == null ? 0L : this.impressions) + 1;
        calculateCTR();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 增加转化次数
     */
    public void incrementConversions() {
        this.conversions = (this.conversions == null ? 0L : this.conversions) + 1;
        calculateConversionRate();
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 更新会话持续时间
     */
    public void updateSessionDuration(double duration) {
        if (this.avgSessionDuration == null || this.avgSessionDuration == 0.0) {
            this.avgSessionDuration = duration;
        } else {
            // 简单平均（实际应用中可能需要更复杂的计算）
            this.avgSessionDuration = (this.avgSessionDuration + duration) / 2;
        }
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 更新跳出率
     */
    public void updateBounceRate(double rate) {
        this.bounceRate = rate;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 更新移动端访问比例
     */
    public void updateMobileRatio(double ratio) {
        this.mobileRatio = ratio;
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 检查数据是否有效
     */
    public boolean isDataValid() {
        return pageViews != null && pageViews >= 0 &&
               uniqueVisitors != null && uniqueVisitors >= 0 &&
               (impressions == null || impressions >= 0) &&
               (clicks == null || clicks >= 0);
    }

    /**
     * 更新时间戳
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}