package com.globalfashion.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.service.ElasticsearchService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

/**
 * 搜索控制器
 * 提供商品搜索、建议和自动完成功能
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Tag(name = "搜索管理", description = "商品搜索、建议和自动完成API")
@RestController
@RequestMapping("/api/search")
@Slf4j
public class SearchController {

    @Autowired
    private ElasticsearchService elasticsearchService;

    /**
     * 商品搜索
     */
    @Operation(summary = "商品搜索", description = "根据关键词搜索商品，支持分页、排序和筛选")
    @GetMapping
    public ResponseEntity<ApiResult<Map<String, Object>>> search(
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "品牌ID") @RequestParam(required = false) Long brandId,
            @Parameter(description = "最低价格") @RequestParam(required = false) Double minPrice,
            @Parameter(description = "最高价格") @RequestParam(required = false) Double maxPrice,
            @Parameter(description = "排序方式") @RequestParam(defaultValue = "relevance") String sortBy,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "用户ID") @RequestParam(required = false) Long userId,
            HttpServletRequest request) {

        try {
            log.info("执行商品搜索: 关键词={}, 分类={}, 品牌={}, 页码={}", keyword, categoryId, brandId, page);

            // 构建筛选条件
            Map<String, Object> filters = buildFilters(categoryId, brandId, minPrice, maxPrice);

            // 获取客户端IP
            String ipAddress = getClientIpAddress(request);

            // 执行搜索
            Map<String, Object> result = elasticsearchService.search(
                keyword, filters, sortBy, page, size, userId, ipAddress);

            return ResponseEntity.ok(ApiResult.success(result));

        } catch (Exception e) {
            log.error("搜索过程发生错误: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResult.error("搜索失败: " + e.getMessage()));
        }
    }

    /**
     * 搜索建议（自动完成）
     */
    @Operation(summary = "搜索建议", description = "根据输入前缀获取搜索建议，用于自动完成功能")
    @GetMapping("/suggestions")
    public ResponseEntity<ApiResult<List<String>>> getSearchSuggestions(
            @Parameter(description = "搜索前缀", required = true) @RequestParam String prefix,
            @Parameter(description = "建议数量限制") @RequestParam(defaultValue = "10") Integer limit) {

        try {
            log.debug("获取搜索建议: 前缀={}, 限制={}", prefix, limit);

            List<String> suggestions = elasticsearchService.getSearchSuggestions(prefix, limit);

            return ResponseEntity.ok(ApiResult.success(suggestions));

        } catch (Exception e) {
            log.error("获取搜索建议失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResult.error("获取建议失败: " + e.getMessage()));
        }
    }

    /**
     * 高级搜索
     */
    @Operation(summary = "高级搜索", description = "提供更复杂的搜索选项")
    @GetMapping("/advanced")
    public ResponseEntity<ApiResult<Map<String, Object>>> advancedSearch(
            @Parameter(description = "搜索查询") @RequestParam String query,
            @Parameter(description = "页码") @RequestParam(defaultValue = "0") Integer page,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "20") Integer size,
            @Parameter(description = "排序方式") @RequestParam(defaultValue = "relevance") String sortBy) {

        try {
            log.info("执行高级搜索: 查询={}, 页码={}", query, page);

            // TODO: 实现高级搜索逻辑
            Map<String, Object> result = Map.of(
                "message", "高级搜索功能开发中",
                "query", query,
                "page", page,
                "size", size
            );

            return ResponseEntity.ok(ApiResult.success(result));

        } catch (Exception e) {
            log.error("高级搜索失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResult.error("高级搜索失败: " + e.getMessage()));
        }
    }

    /**
     * 获取搜索统计信息
     */
    @Operation(summary = "搜索统计", description = "获取搜索相关的统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<ApiResult<Map<String, Object>>> getSearchStatistics() {
        try {
            Map<String, Object> statistics = elasticsearchService.getIndexStatistics();
            return ResponseEntity.ok(ApiResult.success(statistics));
        } catch (Exception e) {
            log.error("获取搜索统计失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResult.error("获取统计失败: " + e.getMessage()));
        }
    }

    /**
     * 检查搜索服务健康状态
     */
    @Operation(summary = "搜索服务健康检查", description = "检查Elasticsearch服务是否正常")
    @GetMapping("/health")
    public ResponseEntity<ApiResult<Map<String, Object>>> checkSearchHealth() {
        try {
            boolean available = elasticsearchService.isElasticsearchAvailable();
            Map<String, Object> health = Map.of(
                "available", available,
                "status", available ? "UP" : "DOWN",
                "timestamp", System.currentTimeMillis()
            );
            return ResponseEntity.ok(ApiResult.success(health));
        } catch (Exception e) {
            log.error("检查搜索服务健康状态失败: {}", e.getMessage(), e);
            return ResponseEntity.ok(ApiResult.error("健康检查失败: " + e.getMessage()));
        }
    }

    /**
     * 构建搜索过滤器
     */
    private Map<String, Object> buildFilters(Long categoryId, Long brandId, Double minPrice, Double maxPrice) {
        Map<String, Object> filters = new HashMap<>();
        
        if (categoryId != null) {
            filters.put("categoryId", categoryId);
        }
        
        if (brandId != null) {
            filters.put("brandId", brandId);
        }
        
        if (minPrice != null && maxPrice != null && minPrice <= maxPrice) {
            filters.put("minPrice", minPrice);
            filters.put("maxPrice", maxPrice);
        }
        
        return filters.isEmpty() ? null : filters;
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }
}