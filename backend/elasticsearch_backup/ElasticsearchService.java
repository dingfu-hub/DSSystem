package com.globalfashion.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.entity.Product;
import com.globalfashion.entity.elasticsearch.ProductDocument;

/**
 * Elasticsearch服务接口 提供商品索引和全文搜索功能
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
public interface ElasticsearchService {

    /**
     * 搜索商品
     *
     * @param keyword 搜索关键词
     * @param filters 筛选条件
     * @param sortBy 排序方式
     * @param page 页码
     * @param size 每页大小
     * @param userId 用户ID
     * @param ipAddress IP地址
     * @return 搜索结果
     */
    Map<String, Object> search(String keyword, Map<String, Object> filters, String sortBy,
            Integer page, Integer size, Long userId, String ipAddress);

    /**
     * 高级搜索
     *
     * @param query 查询条件
     * @param pageable 分页参数
     * @return 搜索结果
     */
    Page<ProductDocument> advancedSearch(String query, Pageable pageable);

    /**
     * 索引商品
     *
     * @param product 商品实体
     */
    void indexProduct(Product product);

    /**
     * 批量索引商品
     *
     * @param products 商品列表
     */
    void indexProducts(List<Product> products);

    /**
     * 删除商品索引
     *
     * @param productId 商品ID
     */
    void deleteProductIndex(Long productId);

    /**
     * 批量删除商品索引
     *
     * @param productIds 商品ID列表
     */
    void deleteProductIndexes(List<Long> productIds);

    /**
     * 重建所有商品索引
     */
    void reindexAllProducts();

    /**
     * 更新商品索引
     *
     * @param product 商品实体
     */
    void updateProductIndex(Product product);

    /**
     * 获取搜索建议
     *
     * @param prefix 前缀
     * @param limit 限制数量
     * @return 建议列表
     */
    List<String> getSearchSuggestions(String prefix, Integer limit);

    /**
     * 检查索引是否存在
     *
     * @return 是否存在
     */
    boolean indexExists();

    /**
     * 创建索引
     */
    void createIndex();

    /**
     * 删除索引
     */
    void deleteIndex();

    /**
     * 获取索引统计信息
     *
     * @return 统计信息
     */
    Map<String, Object> getIndexStatistics();

    /**
     * 查找相似商品
     *
     * @param productId 商品ID
     * @param limit 限制数量
     * @return 相似商品列表
     */
    List<ProductDocument> findSimilarProducts(Long productId, Integer limit);

    /**
     * 按分类搜索
     *
     * @param categoryId 分类ID
     * @param pageable 分页参数
     * @return 搜索结果
     */
    Page<ProductDocument> searchByCategory(Long categoryId, Pageable pageable);

    /**
     * 按品牌搜索
     *
     * @param brandId 品牌ID
     * @param pageable 分页参数
     * @return 搜索结果
     */
    Page<ProductDocument> searchByBrand(Long brandId, Pageable pageable);

    /**
     * 获取热销商品
     *
     * @param pageable 分页参数
     * @return 热销商品列表
     */
    Page<ProductDocument> getHotSellingProducts(Pageable pageable);

    /**
     * 获取特色商品
     *
     * @param pageable 分页参数
     * @return 特色商品列表
     */
    Page<ProductDocument> getFeaturedProducts(Pageable pageable);

    /**
     * 获取新品
     *
     * @param pageable 分页参数
     * @return 新品列表
     */
    Page<ProductDocument> getNewProducts(Pageable pageable);

    /**
     * 聚合搜索结果
     *
     * @param keyword 搜索关键词
     * @return 聚合结果
     */
    Map<String, Object> aggregateSearchResults(String keyword);

    /**
     * 获取搜索筛选选项
     *
     * @param keyword 搜索关键词
     * @return 筛选选项
     */
    Map<String, Object> getSearchFilters(String keyword);

    /**
     * 多字段搜索
     *
     * @param fields 搜索字段
     * @param values 搜索值
     * @param pageable 分页参数
     * @return 搜索结果
     */
    Page<ProductDocument> multiFieldSearch(List<String> fields, List<String> values, Pageable pageable);

    /**
     * 范围搜索
     *
     * @param field 字段名
     * @param min 最小值
     * @param max 最大值
     * @param pageable 分页参数
     * @return 搜索结果
     */
    Page<ProductDocument> rangeSearch(String field, Object min, Object max, Pageable pageable);

    /**
     * 模糊搜索
     *
     * @param field 字段名
     * @param value 搜索值
     * @param fuzziness 模糊度
     * @param pageable 分页参数
     * @return 搜索结果
     */
    Page<ProductDocument> fuzzySearch(String field, String value, String fuzziness, Pageable pageable);

    /**
     * 检查Elasticsearch连接状态
     *
     * @return 是否连接正常
     */
    boolean isElasticsearchAvailable();

    /**
     * 获取集群健康状态
     *
     * @return 健康状态信息
     */
    Map<String, Object> getClusterHealth();

    /**
     * 刷新索引
     */
    void refreshIndex();

    /**
     * 优化索引
     */
    void optimizeIndex();

    /**
     * 备份索引
     *
     * @param backupName 备份名称
     * @return 是否成功
     */
    boolean backupIndex(String backupName);

    /**
     * 恢复索引
     *
     * @param backupName 备份名称
     * @return 是否成功
     */
    boolean restoreIndex(String backupName);
}
