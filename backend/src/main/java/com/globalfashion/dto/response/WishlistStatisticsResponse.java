package com.globalfashion.dto.response;

import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收藏统计响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "收藏统计响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistStatisticsResponse {
    
    @Schema(description = "总收藏数量", example = "25")
    private Long totalCount;
    
    @Schema(description = "产品收藏数量", example = "15")
    private Long productCount;
    
    @Schema(description = "品牌收藏数量", example = "8")
    private Long brandCount;
    
    @Schema(description = "分类收藏数量", example = "2")
    private Long categoryCount;
    
    /**
     * 从Map转换为响应DTO
     */
    public static WishlistStatisticsResponse fromMap(Map<String, Object> statistics) {
        return WishlistStatisticsResponse.builder()
                .totalCount(getLongValue(statistics, "totalCount"))
                .productCount(getLongValue(statistics, "productCount"))
                .brandCount(getLongValue(statistics, "brandCount"))
                .categoryCount(getLongValue(statistics, "categoryCount"))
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