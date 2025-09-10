package com.globalfashion.entity;

import org.hibernate.annotations.Where;

import com.globalfashion.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 搜索建议实体类 存储热门搜索关键词，用于搜索自动完成和热词推荐
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Entity
@Table(name = "search_suggestions",
        indexes = {
            @Index(name = "idx_search_suggestion_keyword", columnList = "keyword"),
            @Index(name = "idx_search_suggestion_count", columnList = "search_count"),
            @Index(name = "idx_search_suggestion_enabled", columnList = "enabled"),
            @Index(name = "idx_search_suggestion_weight", columnList = "weight")
        },
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_search_suggestion_keyword", columnNames = {"keyword"})
        }
)
@Where(clause = "deleted_at IS NULL")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchSuggestion extends BaseEntity {

    /**
     * 搜索关键词
     */
    @NotBlank(message = "搜索关键词不能为空")
    @Size(max = 255, message = "搜索关键词不能超过255个字符")
    @Column(name = "keyword", nullable = false, unique = true)
    private String keyword;

    /**
     * 搜索次数
     */
    @NotNull(message = "搜索次数不能为空")
    @Min(value = 0, message = "搜索次数不能小于0")
    @Column(name = "search_count", nullable = false)
    @Builder.Default
    private Long searchCount = 0L;

    /**
     * 权重（影响排序）
     */
    @NotNull(message = "权重不能为空")
    @Min(value = 0, message = "权重不能小于0")
    @Column(name = "weight", nullable = false)
    @Builder.Default
    private Integer weight = 100;

    /**
     * 是否启用
     */
    @NotNull(message = "启用状态不能为空")
    @Column(name = "enabled", nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    /**
     * 建议类型
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "suggestion_type")
    @Builder.Default
    private SuggestionType suggestionType = SuggestionType.KEYWORD;

    /**
     * 关联商品ID（如果是商品建议）
     */
    @Column(name = "product_id")
    private Long productId;

    /**
     * 关联分类ID（如果是分类建议）
     */
    @Column(name = "category_id")
    private Long categoryId;

    /**
     * 关联品牌ID（如果是品牌建议）
     */
    @Column(name = "brand_id")
    private Long brandId;

    /**
     * 显示文本（如果与关键词不同）
     */
    @Size(max = 255, message = "显示文本不能超过255个字符")
    @Column(name = "display_text")
    private String displayText;

    /**
     * 描述信息
     */
    @Size(max = 500, message = "描述信息不能超过500个字符")
    @Column(name = "description", length = 500)
    private String description;

    /**
     * 图标或图片URL
     */
    @Size(max = 255, message = "图标URL不能超过255个字符")
    @Column(name = "icon_url")
    private String iconUrl;

    /**
     * 点击次数
     */
    @NotNull(message = "点击次数不能为空")
    @Min(value = 0, message = "点击次数不能小于0")
    @Column(name = "click_count", nullable = false)
    @Builder.Default
    private Long clickCount = 0L;

    /**
     * 最后搜索时间
     */
    @Column(name = "last_searched_at")
    private java.time.LocalDateTime lastSearchedAt;

    /**
     * 搜索建议类型枚举
     */
    public enum SuggestionType {
        KEYWORD("关键词"),
        PRODUCT("商品"),
        CATEGORY("分类"),
        BRAND("品牌"),
        HOT("热门"),
        TRENDING("趋势");

        private final String description;

        SuggestionType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 获取建议类型显示名称
     */
    public String getSuggestionTypeDisplay() {
        return suggestionType != null ? suggestionType.getDescription() : "关键词";
    }

    /**
     * 获取显示文本（优先使用displayText，否则使用keyword）
     */
    public String getDisplayText() {
        return displayText != null && !displayText.trim().isEmpty() ? displayText : keyword;
    }

    /**
     * 增加搜索次数
     */
    public void incrementSearchCount() {
        this.searchCount = (this.searchCount == null ? 0L : this.searchCount) + 1;
        this.lastSearchedAt = java.time.LocalDateTime.now();
    }

    /**
     * 增加点击次数
     */
    public void incrementClickCount() {
        this.clickCount = (this.clickCount == null ? 0L : this.clickCount) + 1;
    }

    /**
     * 计算点击率
     */
    public double getClickRate() {
        if (searchCount == null || searchCount == 0) {
            return 0.0;
        }
        return (double) (clickCount == null ? 0L : clickCount) / searchCount;
    }

    /**
     * 计算热度得分（基于搜索次数、点击次数和权重）
     */
    public double getHotScore() {
        long searches = searchCount == null ? 0L : searchCount;
        long clicks = clickCount == null ? 0L : clickCount;
        int w = weight == null ? 100 : weight;

        return (searches * 0.6 + clicks * 0.4) * (w / 100.0);
    }

    /**
     * 判断是否为热门建议（搜索次数超过阈值）
     */
    public boolean isHot(long threshold) {
        return searchCount != null && searchCount >= threshold;
    }

    /**
     * 判断是否为活跃建议（最近有搜索活动）
     */
    public boolean isActive(int days) {
        if (lastSearchedAt == null) {
            return false;
        }
        return lastSearchedAt.isAfter(java.time.LocalDateTime.now().minusDays(days));
    }
}
