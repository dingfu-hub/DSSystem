package com.globalfashion.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.globalfashion.dto.crawler.CollectedProductData;
import com.globalfashion.dto.crawler.CrawlerTaskResult;

/**
 * 数据采集爬虫服务接口
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
public interface CrawlerService {

    /**
     * 单个产品爬取
     * 
     * @param url 产品URL
     * @return 爬取结果
     */
    CompletableFuture<CollectedProductData> crawlSingleProduct(String url);

    /**
     * 批量产品爬取
     * 
     * @param urls 产品URL列表
     * @param taskName 任务名称
     * @return 任务ID
     */
    String crawlBatchProducts(List<String> urls, String taskName);

    /**
     * 获取批量任务结果
     * 
     * @param taskId 任务ID
     * @return 任务结果
     */
    CrawlerTaskResult getTaskResult(String taskId);

    /**
     * 取消任务
     * 
     * @param taskId 任务ID
     * @return 是否成功
     */
    boolean cancelTask(String taskId);

    /**
     * 获取任务列表
     * 
     * @return 任务列表
     */
    List<CrawlerTaskResult> getTaskList();

    /**
     * 获取爬虫统计信息
     * 
     * @return 统计信息
     */
    Map<String, Object> getCrawlerStatistics();

    /**
     * 检查爬虫健康状态
     * 
     * @return 健康状态
     */
    Map<String, Object> getHealthStatus();

    /**
     * 清理完成的任务
     * 
     * @param daysOld 多少天前的任务
     * @return 清理数量
     */
    int cleanupOldTasks(int daysOld);
}