package com.globalfashion.dto.response;

import java.time.LocalDateTime;

import com.globalfashion.dto.base.BaseDTO;
import com.globalfashion.entity.SearchSuggestion;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 搜索建议响应DTO 返回搜索建议信息
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchSuggestionResponse extends BaseDTO {



    /**
     * 搜索关键词
     */
    private String keyword;

    /**
     * 搜索次数
     */
    private Long searchCount;

    /**
     * 权重
     */
    private Integer weight;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 建议类型
     */
    private SearchSuggestion.SuggestionType suggestionType;

    /**
     * 建议类型显示名称
     */
    private String suggestionTypeDisplay;

    /**
     * 关联商品ID
     */
    private Long productId;

    /**
     * 关联分类ID
     */
    private Long categoryId;

    /**
     * 关联品牌ID
     */
    private Long brandId;

    /**
     * 显示文本
     */
    private String displayText;

    /**
     * 描述信息
     */
    private String description;

    /**
     * 图标或图片URL
     */
    private String iconUrl;

    /**
     * 点击次数
     */
    private Long clickCount;

    /**
     * 最后搜索时间
     */
    private LocalDateTime lastSearchedAt;



    /**
     * 点击率
     */
    private Double clickRate;

    /**
     * 热度得分
     */
    private Double hotScore;

    /**
     * 是否为热门建议
     */
    private Boolean isHot;

    /**
     * 是否为活跃建议
     */
    private Boolean isActive;

    /**
     * 关联实体信息
     */
    private AssociatedEntity associatedEntity;

    /**
     * 关联实体信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AssociatedEntity {

        private Long id;
        private String type;
        private String name;
        private String description;
        private String imageUrl;
        private String url;
    }

    /**
     * 从SearchSuggestion实体创建响应DTO
     */
    public static SearchSuggestionResponse fromEntity(SearchSuggestion entity) {
        if (entity == null) {
            return null;
        }

        SearchSuggestionResponse response = SearchSuggestionResponse.builder()
                .keyword(entity.getKeyword())
                .searchCount(entity.getSearchCount())
                .weight(entity.getWeight())
                .enabled(entity.getEnabled())
                .suggestionType(entity.getSuggestionType())
                .suggestionTypeDisplay(entity.getSuggestionTypeDisplay())
                .productId(entity.getProductId())
                .categoryId(entity.getCategoryId())
                .brandId(entity.getBrandId())
                .displayText(entity.getDisplayText())
                .description(entity.getDescription())
                .iconUrl(entity.getIconUrl())
                .clickCount(entity.getClickCount())
                .lastSearchedAt(entity.getLastSearchedAt())
                .clickRate(entity.getClickRate())
                .hotScore(entity.getHotScore())
                .isHot(entity.isHot(100L)) // 默认阈值100
                .isActive(entity.isActive(30)) // 默认30天内活跃
                .build();
                
        // 设置继承自BaseDTO的字段
        response.setId(entity.getId());
        response.setCreatedAt(entity.getCreatedAt());
        response.setUpdatedAt(entity.getUpdatedAt());
        
        return response;
    }

    /**
     * 获取关联实体类型
     */
    public String getAssociatedType() {
        if (productId != null) {
            return "product";
        }
        if (categoryId != null) {
            return "category";
        }
        if (brandId != null) {
            return "brand";
        }
        return "none";
    }

    /**
     * 获取关联实体ID
     */
    public Long getAssociatedId() {
        if (productId != null) {
            return productId;
        }
        if (categoryId != null) {
            return categoryId;
        }
        if (brandId != null) {
            return brandId;
        }
        return null;
    }

    /**
     * 获取状态描述
     */
    public String getStatusDescription() {
        if (!Boolean.TRUE.equals(enabled)) {
            return "已禁用";
        }

        if (Boolean.TRUE.equals(isHot)) {
            return "热门";
        }

        if (Boolean.TRUE.equals(isActive)) {
            return "活跃";
        }

        return "普通";
    }

    /**
     * 获取性能描述
     */
    public String getPerformanceDescription() {
        if (searchCount == null || searchCount == 0) {
            return "未使用";
        }

        double rate = clickRate != null ? clickRate : 0.0;

        if (rate >= 0.8) {
            return "表现优秀";
        } else if (rate >= 0.5) {
            return "表现良好";
        } else if (rate >= 0.2) {
            return "表现一般";
        } else {
            return "表现较差";
        }
    }

    /**
     * 获取活跃度描述
     */
    public String getActivityDescription() {
        if (lastSearchedAt == null) {
            return "从未使用";
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime oneDayAgo = now.minusDays(1);
        LocalDateTime oneWeekAgo = now.minusWeeks(1);
        LocalDateTime oneMonthAgo = now.minusMonths(1);

        if (lastSearchedAt.isAfter(oneDayAgo)) {
            return "今天使用";
        } else if (lastSearchedAt.isAfter(oneWeekAgo)) {
            return "本周使用";
        } else if (lastSearchedAt.isAfter(oneMonthAgo)) {
            return "本月使用";
        } else {
            return "很久未使用";
        }
    }
}
