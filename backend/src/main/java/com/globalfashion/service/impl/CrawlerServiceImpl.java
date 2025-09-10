package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.globalfashion.dto.crawler.CollectedProductData;
import com.globalfashion.dto.crawler.CrawlerTaskResult;
import com.globalfashion.service.CrawlerService;

import io.github.bonigarcia.wdm.WebDriverManager;
import lombok.extern.slf4j.Slf4j;

/**
 * 数据采集爬虫服务实现类
 * 基于Selenium WebDriver的真实爬虫实现
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Slf4j
@Service
@ConditionalOnProperty(name = "app.crawler.enabled", havingValue = "true", matchIfMissing = false)
public class CrawlerServiceImpl implements CrawlerService {

    @Value("${app.crawler.selenium.headless:true}")
    private boolean headless;

    @Value("${app.crawler.selenium.page-load-timeout:30}")
    private int pageLoadTimeout;

    @Value("${app.crawler.request-delay.min:1000}")
    private int minDelay;

    @Value("${app.crawler.request-delay.max:5000}")
    private int maxDelay;

    @Value("${app.crawler.concurrency.max-concurrent-crawls:3}")
    private int maxConcurrentCrawls;

    private final Map<String, CrawlerTaskResult> taskResults = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(5);
    private final Random random = new Random();

    // 用户代理池
    private static final String[] USER_AGENTS = {
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36",
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/122.0.0.0 Safari/537.36"
    };

    @Override
    @Async
    public CompletableFuture<CollectedProductData> crawlSingleProduct(String url) {
        log.info("开始爬取单个产品: {}", url);
        
        return CompletableFuture.supplyAsync(() -> {
            WebDriver driver = null;
            try {
                driver = createWebDriver();
                return crawlProductData(driver, url);
            } catch (Exception e) {
                log.error("爬取产品失败: {}", url, e);
                return CollectedProductData.builder()
                    .sourceUrl(url)
                    .success(false)
                    .errorMessage(e.getMessage())
                    .collectedAt(LocalDateTime.now())
                    .build();
            } finally {
                if (driver != null) {
                    driver.quit();
                }
            }
        });
    }

    @Override
    public String crawlBatchProducts(List<String> urls, String taskName) {
        String taskId = UUID.randomUUID().toString();
        log.info("创建批量爬取任务: {}, URL数量: {}", taskId, urls.size());

        CrawlerTaskResult taskResult = CrawlerTaskResult.builder()
            .taskId(taskId)
            .taskName(taskName)
            .status(CrawlerTaskResult.TaskStatus.PENDING)
            .totalUrls(urls.size())
            .createdAt(LocalDateTime.now())
            .results(new ArrayList<>())
            .build();

        taskResults.put(taskId, taskResult);

        // 异步执行批量爬取
        CompletableFuture.runAsync(() -> executeBatchCrawl(taskId, urls));

        return taskId;
    }

    @Override
    public CrawlerTaskResult getTaskResult(String taskId) {
        return taskResults.get(taskId);
    }

    @Override
    public boolean cancelTask(String taskId) {
        CrawlerTaskResult task = taskResults.get(taskId);
        if (task != null && task.getStatus() == CrawlerTaskResult.TaskStatus.RUNNING) {
            task.setStatus(CrawlerTaskResult.TaskStatus.CANCELLED);
            task.setCompletedAt(LocalDateTime.now());
            log.info("任务已取消: {}", taskId);
            return true;
        }
        return false;
    }

    @Override
    public List<CrawlerTaskResult> getTaskList() {
        return new ArrayList<>(taskResults.values());
    }

    @Override
    public Map<String, Object> getCrawlerStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        long totalTasks = taskResults.size();
        long runningTasks = taskResults.values().stream()
            .mapToLong(task -> task.getStatus() == CrawlerTaskResult.TaskStatus.RUNNING ? 1 : 0)
            .sum();
        long completedTasks = taskResults.values().stream()
            .mapToLong(task -> task.getStatus() == CrawlerTaskResult.TaskStatus.COMPLETED ? 1 : 0)
            .sum();
        long totalCrawled = taskResults.values().stream()
            .mapToLong(task -> task.getSuccessCount() != null ? task.getSuccessCount() : 0)
            .sum();

        stats.put("totalTasks", totalTasks);
        stats.put("runningTasks", runningTasks);
        stats.put("completedTasks", completedTasks);
        stats.put("totalProductsCrawled", totalCrawled);
        stats.put("timestamp", LocalDateTime.now());

        return stats;
    }

    @Override
    public Map<String, Object> getHealthStatus() {
        Map<String, Object> health = new HashMap<>();
        
        try {
            // 测试WebDriver是否正常
            WebDriver testDriver = createWebDriver();
            testDriver.quit();
            
            health.put("status", "UP");
            health.put("webDriverStatus", "OK");
            health.put("message", "爬虫服务运行正常");
        } catch (Exception e) {
            health.put("status", "DOWN");
            health.put("webDriverStatus", "ERROR");
            health.put("message", "WebDriver初始化失败: " + e.getMessage());
        }
        
        health.put("timestamp", LocalDateTime.now());
        return health;
    }

    @Override
    public int cleanupOldTasks(int daysOld) {
        LocalDateTime cutoffTime = LocalDateTime.now().minusDays(daysOld);
        int cleanedCount = 0;
        
        taskResults.entrySet().removeIf(entry -> {
            CrawlerTaskResult task = entry.getValue();
            if (task.getCompletedAt() != null && task.getCompletedAt().isBefore(cutoffTime)) {
                return true;
            }
            return false;
        });
        
        log.info("清理了{}个旧任务", cleanedCount);
        return cleanedCount;
    }

    /**
     * 执行批量爬取
     */
    private void executeBatchCrawl(String taskId, List<String> urls) {
        CrawlerTaskResult task = taskResults.get(taskId);
        task.setStatus(CrawlerTaskResult.TaskStatus.RUNNING);
        task.setStartedAt(LocalDateTime.now());

        long startTime = System.currentTimeMillis();
        
        try {
            WebDriver driver = createWebDriver();
            
            for (int i = 0; i < urls.size(); i++) {
                if (task.getStatus() == CrawlerTaskResult.TaskStatus.CANCELLED) {
                    break;
                }
                
                String url = urls.get(i);
                try {
                    CollectedProductData productData = crawlProductData(driver, url);
                    task.getResults().add(productData);
                    
                    if (productData.getSuccess()) {
                        task.setSuccessCount(task.getSuccessCount() + 1);
                    } else {
                        task.setFailureCount(task.getFailureCount() + 1);
                    }
                    
                } catch (Exception e) {
                    log.error("爬取URL失败: {}", url, e);
                    task.setFailureCount(task.getFailureCount() + 1);
                    
                    CollectedProductData errorData = CollectedProductData.builder()
                        .sourceUrl(url)
                        .success(false)
                        .errorMessage(e.getMessage())
                        .collectedAt(LocalDateTime.now())
                        .build();
                    task.getResults().add(errorData);
                }
                
                task.setProcessedCount(i + 1);
                task.setProgressPercentage((double) (i + 1) / urls.size() * 100);
                
                // 随机延迟防止被封
                randomDelay();
            }
            
            driver.quit();
            
            task.setStatus(CrawlerTaskResult.TaskStatus.COMPLETED);
            task.setCompletedAt(LocalDateTime.now());
            
            long totalTime = System.currentTimeMillis() - startTime;
            task.setAverageProcessingTime(totalTime / urls.size());
            
            log.info("批量爬取任务完成: {}, 成功: {}, 失败: {}", 
                taskId, task.getSuccessCount(), task.getFailureCount());
                
        } catch (Exception e) {
            log.error("批量爬取任务失败: {}", taskId, e);
            task.setStatus(CrawlerTaskResult.TaskStatus.FAILED);
            task.setErrorMessage(e.getMessage());
            task.setCompletedAt(LocalDateTime.now());
        }
    }

    /**
     * 创建WebDriver实例
     */
    private WebDriver createWebDriver() {
        ChromeOptions options = new ChromeOptions();
        
        if (headless) {
            options.addArguments("--headless");
        }
        
        // 反爬虫设置
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--disable-extensions");
        options.addArguments("--disable-plugins");
        options.addArguments("--disable-images");
        options.addArguments("--user-agent=" + getRandomUserAgent());
        
        // 设置窗口大小
        options.addArguments("--window-size=1920,1080");
        
        WebDriver driver = new ChromeDriver(options);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeout));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        
        return driver;
    }

    /**
     * 爬取产品数据
     */
    private CollectedProductData crawlProductData(WebDriver driver, String url) {
        log.debug("开始爬取产品数据: {}", url);
        
        try {
            driver.get(url);
            
            // 等待页面加载
            Thread.sleep(2000 + random.nextInt(3000));
            
            CollectedProductData.CollectedProductDataBuilder builder = CollectedProductData.builder()
                .sourceUrl(url)
                .collectedAt(LocalDateTime.now())
                .success(true);
            
            // 识别平台类型并采用相应策略
            if (url.contains("taobao.com") || url.contains("tmall.com")) {
                return crawlTaobaoData(driver, builder);
            } else if (url.contains("1688.com")) {
                return crawl1688Data(driver, builder);
            } else if (url.contains("amazon.com")) {
                return crawlAmazonData(driver, builder);
            } else {
                return crawlGenericData(driver, builder);
            }
            
        } catch (Exception e) {
            log.error("爬取数据失败: {}", url, e);
            return CollectedProductData.builder()
                .sourceUrl(url)
                .success(false)
                .errorMessage(e.getMessage())
                .collectedAt(LocalDateTime.now())
                .build();
        }
    }

    /**
     * 爬取淘宝/天猫数据
     */
    private CollectedProductData crawlTaobaoData(WebDriver driver, CollectedProductData.CollectedProductDataBuilder builder) {
        builder.sourcePlatform("淘宝/天猫");
        
        try {
            // 产品名称
            WebElement titleElement = driver.findElement(By.cssSelector("h1[data-spm='1000983'], .tb-main-title"));
            builder.name(titleElement.getText().trim());
            
            // 价格
            try {
                WebElement priceElement = driver.findElement(By.cssSelector(".tb-rmb-num, .price"));
                String priceText = priceElement.getText().replaceAll("[^0-9.]", "");
                if (StringUtils.hasText(priceText)) {
                    builder.price(new BigDecimal(priceText));
                }
            } catch (Exception e) {
                log.debug("价格提取失败: {}", e.getMessage());
            }
            
            // 主图
            try {
                WebElement imageElement = driver.findElement(By.cssSelector(".tb-booth-phone img, .J_ImgBooth img"));
                builder.mainImageUrl(imageElement.getAttribute("src"));
            } catch (Exception e) {
                log.debug("主图提取失败: {}", e.getMessage());
            }
            
            // 计算质量评分
            int qualityScore = calculateQualityScore(builder.build());
            builder.qualityScore(qualityScore);
            
        } catch (Exception e) {
            log.error("淘宝数据爬取失败", e);
            builder.success(false).errorMessage(e.getMessage());
        }
        
        return builder.build();
    }

    /**
     * 爬取1688数据
     */
    private CollectedProductData crawl1688Data(WebDriver driver, CollectedProductData.CollectedProductDataBuilder builder) {
        builder.sourcePlatform("1688");
        
        try {
            // 产品名称
            WebElement titleElement = driver.findElement(By.cssSelector(".d-title, .offer-title"));
            builder.name(titleElement.getText().trim());
            
            // 批发价格
            try {
                WebElement priceElement = driver.findElement(By.cssSelector(".offer-price .value, .price"));
                String priceText = priceElement.getText().replaceAll("[^0-9.]", "");
                if (StringUtils.hasText(priceText)) {
                    builder.price(new BigDecimal(priceText));
                }
            } catch (Exception e) {
                log.debug("价格提取失败: {}", e.getMessage());
            }
            
            // 计算质量评分
            int qualityScore = calculateQualityScore(builder.build());
            builder.qualityScore(qualityScore);
            
        } catch (Exception e) {
            log.error("1688数据爬取失败", e);
            builder.success(false).errorMessage(e.getMessage());
        }
        
        return builder.build();
    }

    /**
     * 爬取Amazon数据
     */
    private CollectedProductData crawlAmazonData(WebDriver driver, CollectedProductData.CollectedProductDataBuilder builder) {
        builder.sourcePlatform("Amazon");
        
        try {
            // 产品名称
            WebElement titleElement = driver.findElement(By.cssSelector("#productTitle"));
            builder.name(titleElement.getText().trim());
            
            // 价格
            try {
                WebElement priceElement = driver.findElement(By.cssSelector(".a-price-whole, .a-price"));
                String priceText = priceElement.getText().replaceAll("[^0-9.]", "");
                if (StringUtils.hasText(priceText)) {
                    builder.price(new BigDecimal(priceText));
                }
            } catch (Exception e) {
                log.debug("价格提取失败: {}", e.getMessage());
            }
            
            // 计算质量评分
            int qualityScore = calculateQualityScore(builder.build());
            builder.qualityScore(qualityScore);
            
        } catch (Exception e) {
            log.error("Amazon数据爬取失败", e);
            builder.success(false).errorMessage(e.getMessage());
        }
        
        return builder.build();
    }

    /**
     * 通用数据爬取
     */
    private CollectedProductData crawlGenericData(WebDriver driver, CollectedProductData.CollectedProductDataBuilder builder) {
        builder.sourcePlatform("通用");
        
        try {
            // 尝试通用选择器提取产品名称
            String[] titleSelectors = {
                "h1", ".product-title", ".title", "[class*='title']", "[class*='name']"
            };
            
            for (String selector : titleSelectors) {
                try {
                    WebElement element = driver.findElement(By.cssSelector(selector));
                    String text = element.getText().trim();
                    if (StringUtils.hasText(text) && text.length() > 5) {
                        builder.name(text);
                        break;
                    }
                } catch (Exception ignored) {}
            }
            
            // 尝试通用价格选择器
            String[] priceSelectors = {
                ".price", "[class*='price']", "[class*='cost']", "[class*='money']"
            };
            
            for (String selector : priceSelectors) {
                try {
                    WebElement element = driver.findElement(By.cssSelector(selector));
                    String priceText = element.getText().replaceAll("[^0-9.]", "");
                    if (StringUtils.hasText(priceText)) {
                        builder.price(new BigDecimal(priceText));
                        break;
                    }
                } catch (Exception ignored) {}
            }
            
            // 计算质量评分
            int qualityScore = calculateQualityScore(builder.build());
            builder.qualityScore(qualityScore);
            
        } catch (Exception e) {
            log.error("通用数据爬取失败", e);
            builder.success(false).errorMessage(e.getMessage());
        }
        
        return builder.build();
    }

    /**
     * 计算数据质量评分
     */
    private int calculateQualityScore(CollectedProductData data) {
        int score = 0;
        
        if (StringUtils.hasText(data.getName())) score += 30;
        if (data.getPrice() != null) score += 25;
        if (StringUtils.hasText(data.getMainImageUrl())) score += 20;
        if (StringUtils.hasText(data.getDescription())) score += 15;
        if (StringUtils.hasText(data.getBrandName())) score += 10;
        
        return Math.min(score, 100);
    }

    /**
     * 获取随机用户代理
     */
    private String getRandomUserAgent() {
        return USER_AGENTS[random.nextInt(USER_AGENTS.length)];
    }

    /**
     * 随机延迟
     */
    private void randomDelay() {
        try {
            int delay = minDelay + random.nextInt(maxDelay - minDelay);
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}