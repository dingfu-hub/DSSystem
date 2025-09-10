package com.globalfashion.entity;

import org.hibernate.annotations.Where;

import com.globalfashion.entity.base.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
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
 * 搜索记录实体类 记录用户搜索行为，用于搜索分析和优化
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Entity
@Table(name = "search_records", indexes = {
    @Index(name = "idx_search_record_keyword", columnList = "keyword"),
    @Index(name = "idx_search_record_user", columnList = "user_id"),
    @Index(name = "idx_search_record_created", columnList = "created_at"),
    @Index(name = "idx_search_record_ip", columnList = "ip_address")
})
@Where(clause = "deleted_at IS NULL")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchRecord extends BaseEntity {

    /**
     * 搜索关键词
     */
    @NotBlank(message = "搜索关键词不能为空")
    @Size(max = 255, message = "搜索关键词不能超过255个字符")
    @Column(name = "keyword", nullable = false)
    private String keyword;

    /**
     * 搜索用户ID（可选，匿名搜索时为null）
     */
    @Column(name = "user_id")
    private Long userId;

    /**
     * 搜索来源IP地址
     */
    @Size(max = 45, message = "IP地址格式不正确")
    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    /**
     * 搜索结果数量
     */
    @NotNull(message = "搜索结果数量不能为空")
    @Column(name = "result_count", nullable = false)
    private Long resultCount;

    /**
     * 搜索筛选条件（JSON格式）
     */
    @Lob
    @Column(name = "filters", columnDefinition = "TEXT")
    private String filters;

    /**
     * 搜索排序方式
     */
    @Size(max = 50, message = "搜索排序方式不能超过50个字符")
    @Column(name = "sort_type", length = 50)
    private String sortType;

    /**
     * 用户代理信息
     */
    @Size(max = 500, message = "用户代理信息不能超过500个字符")
    @Column(name = "user_agent", length = 500)
    private String userAgent;

    /**
     * 搜索来源页面
     */
    @Size(max = 255, message = "搜索来源页面不能超过255个字符")
    @Column(name = "referrer")
    private String referrer;

    /**
     * 搜索会话ID
     */
    @Size(max = 64, message = "搜索会话ID不能超过64个字符")
    @Column(name = "session_id", length = 64)
    private String sessionId;

    /**
     * 搜索平台（WEB/MOBILE/APP）
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "platform")
    private SearchPlatform platform;

    /**
     * 搜索是否找到结果
     */
    @NotNull(message = "搜索结果标识不能为空")
    @Column(name = "has_results", nullable = false)
    @Builder.Default
    private Boolean hasResults = false;

    /**
     * 搜索是否点击了结果
     */
    @Column(name = "clicked_result")
    @Builder.Default
    private Boolean clickedResult = false;

    /**
     * 点击的商品ID（如果点击了商品）
     */
    @Column(name = "clicked_product_id")
    private Long clickedProductId;

    /**
     * 搜索平台枚举
     */
    public enum SearchPlatform {
        WEB("网页端"),
        MOBILE("移动端"),
        APP("手机应用"),
        API("API调用");

        private final String description;

        SearchPlatform(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 获取搜索平台显示名称
     */
    public String getPlatformDisplay() {
        return platform != null ? platform.getDescription() : "未知";
    }

    /**
     * 判断是否为有效搜索（有关键词且有结果）
     */
    public boolean isValidSearch() {
        return keyword != null && !keyword.trim().isEmpty()
                && resultCount != null && resultCount > 0;
    }

    /**
     * 判断是否为成功搜索（有结果且用户点击了）
     */
    public boolean isSuccessfulSearch() {
        return isValidSearch() && Boolean.TRUE.equals(clickedResult);
    }
}
