package com.globalfashion.controller.admin;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.crawler.CollectedProductData;
import com.globalfashion.dto.crawler.CrawlerTaskResult;
import com.globalfashion.dto.request.BatchCrawlRequest;
import com.globalfashion.service.CrawlerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据采集爬虫管理控制器
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/admin/crawler")
@Tag(name = "数据采集管理", description = "爬虫数据采集相关接口")
@ConditionalOnBean(CrawlerService.class)
public class CrawlerController {

    @Autowired
    private CrawlerService crawlerService;

    @PostMapping("/crawl/single")
    @Operation(summary = "单个产品爬取", description = "爬取单个产品页面数据")
    public ResponseEntity<ApiResult<CompletableFuture<CollectedProductData>>> crawlSingleProduct(
            @Parameter(description = "产品页面URL") @RequestParam String url) {
        log.info("接收单个产品爬取请求: {}", url);
        
        CompletableFuture<CollectedProductData> result = crawlerService.crawlSingleProduct(url);
        return ResponseEntity.ok(ApiResult.success(result));
    }

    @PostMapping("/crawl/batch")
    @Operation(summary = "批量产品爬取", description = "批量爬取多个产品页面数据")
    public ResponseEntity<ApiResult<String>> crawlBatchProducts(@Valid @RequestBody BatchCrawlRequest request) {
        log.info("接收批量产品爬取请求: 任务名={}, URL数量={}", request.getTaskName(), request.getUrls().size());
        
        String taskId = crawlerService.crawlBatchProducts(request.getUrls(), request.getTaskName());
        return ResponseEntity.ok(ApiResult.success(taskId, "批量爬取任务已创建"));
    }

    @GetMapping("/task/{taskId}/status")
    @Operation(summary = "查看任务状态", description = "查看指定任务的执行状态和进度")
    public ResponseEntity<ApiResult<CrawlerTaskResult>> getTaskStatus(
            @Parameter(description = "任务ID") @PathVariable String taskId) {
        
        CrawlerTaskResult result = crawlerService.getTaskResult(taskId);
        if (result == null) {
            return ResponseEntity.ok(ApiResult.error("任务不存在"));
        }
        
        return ResponseEntity.ok(ApiResult.success(result));
    }

    @GetMapping("/task/{taskId}/results")
    @Operation(summary = "获取任务结果", description = "获取指定任务的详细爬取结果")
    public ResponseEntity<ApiResult<List<CollectedProductData>>> getTaskResults(
            @Parameter(description = "任务ID") @PathVariable String taskId) {
        
        CrawlerTaskResult taskResult = crawlerService.getTaskResult(taskId);
        if (taskResult == null) {
            return ResponseEntity.ok(ApiResult.error("任务不存在"));
        }
        
        return ResponseEntity.ok(ApiResult.success(taskResult.getResults()));
    }

    @PostMapping("/task/{taskId}/cancel")
    @Operation(summary = "取消任务", description = "取消正在执行的爬取任务")
    public ResponseEntity<ApiResult<Boolean>> cancelTask(
            @Parameter(description = "任务ID") @PathVariable String taskId) {
        
        boolean success = crawlerService.cancelTask(taskId);
        if (success) {
            return ResponseEntity.ok(ApiResult.success("任务已取消", true));
        } else {
            return ResponseEntity.ok(ApiResult.error("任务取消失败，任务可能已完成或不存在"));
        }
    }

    @GetMapping("/tasks")
    @Operation(summary = "获取任务列表", description = "获取所有爬取任务的列表")
    public ResponseEntity<ApiResult<List<CrawlerTaskResult>>> getTaskList() {
        List<CrawlerTaskResult> tasks = crawlerService.getTaskList();
        return ResponseEntity.ok(ApiResult.success(tasks));
    }

    @DeleteMapping("/tasks/cleanup")
    @Operation(summary = "清理完成任务", description = "清理指定天数前的已完成任务")
    public ResponseEntity<ApiResult<Integer>> cleanupCompletedTasks(
            @Parameter(description = "清理多少天前的任务，默认7天") @RequestParam(defaultValue = "7") int daysOld) {
        
        int cleanedCount = crawlerService.cleanupOldTasks(daysOld);
        return ResponseEntity.ok(ApiResult.success("已清理" + cleanedCount + "个旧任务", cleanedCount));
    }

    @GetMapping("/statistics")
    @Operation(summary = "获取统计信息", description = "获取爬虫系统的统计信息")
    public ResponseEntity<ApiResult<Map<String, Object>>> getCrawlerStatistics() {
        Map<String, Object> statistics = crawlerService.getCrawlerStatistics();
        return ResponseEntity.ok(ApiResult.success(statistics));
    }

    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查爬虫系统的健康状态")
    public ResponseEntity<ApiResult<Map<String, Object>>> getHealthStatus() {
        Map<String, Object> health = crawlerService.getHealthStatus();
        return ResponseEntity.ok(ApiResult.success(health));
    }
}