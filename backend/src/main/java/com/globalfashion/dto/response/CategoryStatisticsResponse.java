package com.globalfashion.dto.response;

import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 分类统计响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "分类统计响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryStatisticsResponse {
    
    @Schema(description = "总分类数量", example = "50")
    private Long totalCount;
    
    @Schema(description = "根分类数量", example = "10")
    private Long rootCount;
    
    @Schema(description = "叶子分类数量", example = "25")
    private Long leafCount;
    
    @Schema(description = "推荐分类数量", example = "8")
    private Long featuredCount;
    
    @Schema(description = "一级分类数量", example = "10")
    private Long level1Count;
    
    @Schema(description = "二级分类数量", example = "20")
    private Long level2Count;
    
    @Schema(description = "三级分类数量", example = "15")
    private Long level3Count;
    
    @Schema(description = "四级分类数量", example = "5")
    private Long level4Count;
    
    @Schema(description = "五级分类数量", example = "0")
    private Long level5Count;
    
    /**
     * 从Map转换为响应DTO
     */
    public static CategoryStatisticsResponse fromMap(Map<String, Object> statistics) {
        return CategoryStatisticsResponse.builder()
                .totalCount(getLongValue(statistics, "totalCount"))
                .rootCount(getLongValue(statistics, "rootCount"))
                .leafCount(getLongValue(statistics, "leafCount"))
                .featuredCount(getLongValue(statistics, "featuredCount"))
                .level1Count(getLongValue(statistics, "level1Count"))
                .level2Count(getLongValue(statistics, "level2Count"))
                .level3Count(getLongValue(statistics, "level3Count"))
                .level4Count(getLongValue(statistics, "level4Count"))
                .level5Count(getLongValue(statistics, "level5Count"))
                .build();
    }
    
    private static Long getLongValue(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) {
            return 0L;
        }
        if (value instanceof Long) {
            return (Long) value;
        }
        if (value instanceof Integer) {
            return ((Integer) value).longValue();
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        return 0L;
    }
}