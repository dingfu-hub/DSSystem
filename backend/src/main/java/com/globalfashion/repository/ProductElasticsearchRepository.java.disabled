package com.globalfashion.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;
import com.globalfashion.entity.ProductDocument;

/**
 * Elasticsearch商品搜索Repository接口 提供基于Elasticsearch的商品全文搜索功能
 *
 * @author Global Fashion Team
 * @version 1.0.0
 */
@Repository
public interface ProductElasticsearchRepository extends ElasticsearchRepository<ProductDocument, Long> {

    /**
     * 全文搜索商品
     *
     * @param keyword 搜索关键词
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^2\", \"shortDescription^2\", \"brandName^2\", \"categoryName\", \"tags\", \"searchText\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}]}}")
    Page<ProductDocument> searchProducts(String keyword, Pageable pageable);

    /**
     * 按分类搜索商品
     *
     * @param keyword 搜索关键词
     * @param categoryId 分类ID
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^2\", \"shortDescription^2\", \"brandName^2\", \"tags\", \"searchText\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}, {\"term\": {\"categoryId\": \"?1\"}}]}}")
    Page<ProductDocument> searchProductsByCategory(String keyword, Long categoryId, Pageable pageable);

    /**
     * 按品牌搜索商品
     *
     * @param keyword 搜索关键词
     * @param brandId 品牌ID
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^2\", \"shortDescription^2\", \"tags\", \"searchText\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}, {\"term\": {\"brandId\": \"?1\"}}]}}")
    Page<ProductDocument> searchProductsByBrand(String keyword, Long brandId, Pageable pageable);

    /**
     * 按价格范围搜索商品
     *
     * @param keyword 搜索关键词
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^2\", \"shortDescription^2\", \"brandName^2\", \"categoryName\", \"tags\", \"searchText\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}, {\"range\": {\"retailPrice\": {\"gte\": \"?1\", \"lte\": \"?2\"}}}]}}")
    Page<ProductDocument> searchProductsByPriceRange(String keyword, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    /**
     * 按颜色搜索商品
     *
     * @param keyword 搜索关键词
     * @param color 颜色
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^2\", \"shortDescription^2\", \"brandName^2\", \"categoryName\", \"tags\", \"searchText\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}, {\"term\": {\"color\": \"?1\"}}]}}")
    Page<ProductDocument> searchProductsByColor(String keyword, String color, Pageable pageable);

    /**
     * 按尺寸搜索商品
     *
     * @param keyword 搜索关键词
     * @param size 尺寸
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^2\", \"shortDescription^2\", \"brandName^2\", \"categoryName\", \"tags\", \"searchText\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}, {\"term\": {\"size\": \"?1\"}}]}}")
    Page<ProductDocument> searchProductsBySize(String keyword, String size, Pageable pageable);

    /**
     * 复合条件搜索商品
     *
     * @param keyword 搜索关键词
     * @param categoryId 分类ID（可选）
     * @param brandId 品牌ID（可选）
     * @param minPrice 最低价格（可选）
     * @param maxPrice 最高价格（可选）
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"must\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"description^2\", \"shortDescription^2\", \"brandName^2\", \"categoryName\", \"tags\", \"searchText\"], \"type\": \"best_fields\", \"fuzziness\": \"AUTO\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}]}}")
    Page<ProductDocument> searchProductsWithFilters(String keyword, Long categoryId, Long brandId, BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    /**
     * 搜索建议（自动完成）
     *
     * @param prefix 关键词前缀
     * @param pageable 分页参数
     * @return 商品文档列表
     */
    @Query("{\"bool\": {\"should\": [{\"prefix\": {\"name\": \"?0\"}}, {\"prefix\": {\"brandName\": \"?0\"}}, {\"prefix\": {\"categoryName\": \"?0\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}], \"minimum_should_match\": 1}}")
    List<ProductDocument> findSuggestions(String prefix, Pageable pageable);

    /**
     * 查找热销商品
     *
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}, {\"range\": {\"salesCount\": {\"gte\": 10}}}]}}")
    Page<ProductDocument> findHotSellingProducts(Pageable pageable);

    /**
     * 查找特色商品
     *
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}, {\"term\": {\"isFeatured\": true}}]}}")
    Page<ProductDocument> findFeaturedProducts(Pageable pageable);

    /**
     * 查找新品（创建时间在30天内）
     *
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}, {\"range\": {\"createdAt\": {\"gte\": \"now-30d\"}}}]}}")
    Page<ProductDocument> findNewProducts(Pageable pageable);

    /**
     * 按分类查找商品
     *
     * @param categoryId 分类ID
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    Page<ProductDocument> findByCategoryIdAndIsActiveTrueAndStatus(Long categoryId, String status, Pageable pageable);

    /**
     * 按品牌查找商品
     *
     * @param brandId 品牌ID
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    Page<ProductDocument> findByBrandIdAndIsActiveTrueAndStatus(Long brandId, String status, Pageable pageable);

    /**
     * 按价格范围查找商品
     *
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    Page<ProductDocument> findByRetailPriceBetweenAndIsActiveTrueAndStatus(BigDecimal minPrice, BigDecimal maxPrice, String status, Pageable pageable);

    /**
     * 相似商品推荐
     *
     * @param categoryId 分类ID
     * @param brandId 品牌ID
     * @param excludeId 排除的商品ID
     * @param pageable 分页参数
     * @return 商品文档列表
     */
    @Query("{\"bool\": {\"should\": [{\"term\": {\"categoryId\": \"?0\"}}, {\"term\": {\"brandId\": \"?1\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}], \"must_not\": [{\"term\": {\"id\": \"?2\"}}], \"minimum_should_match\": 1}}")
    List<ProductDocument> findSimilarProducts(Long categoryId, Long brandId, Long excludeId, Pageable pageable);

    /**
     * 按热度排序查找商品
     *
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}]}}")
    Page<ProductDocument> findByIsActiveTrueAndStatusOrderByHotScoreDesc(String status, Pageable pageable);

    /**
     * 多字段聚合搜索
     *
     * @param query 查询字符串
     * @param pageable 分页参数
     * @return 商品文档分页结果
     */
    @Query("{\"bool\": {\"should\": [{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^5\", \"brandName^4\", \"categoryName^3\", \"description^2\", \"shortDescription^2\", \"tags\", \"searchText\"], \"type\": \"cross_fields\", \"operator\": \"and\"}}, {\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name^3\", \"brandName^2\", \"categoryName\", \"description\", \"tags\"], \"type\": \"phrase_prefix\"}}, {\"wildcard\": {\"name\": \"*?0*\"}}, {\"wildcard\": {\"sku\": \"*?0*\"}}], \"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}], \"minimum_should_match\": 1}}")
    Page<ProductDocument> advancedSearch(String query, Pageable pageable);

    /**
     * 检查商品是否存在于索引中
     *
     * @param productId 商品ID
     * @return 是否存在
     */
    boolean existsByIdAndIsActiveTrue(Long productId);

    /**
     * 按SKU查找商品
     *
     * @param sku 商品SKU
     * @return 商品文档
     */
    ProductDocument findBySkuAndIsActiveTrueAndStatus(String sku, String status);

    /**
     * 统计商品数量
     *
     * @return 商品数量
     */
    @Query("{\"bool\": {\"filter\": [{\"term\": {\"isActive\": true}}, {\"term\": {\"status\": \"PUBLISHED\"}}]}}")
    long countByIsActiveTrueAndStatus(String status);

    /**
     * 按分类统计商品数量
     *
     * @param categoryId 分类ID
     * @return 商品数量
     */
    long countByCategoryIdAndIsActiveTrueAndStatus(Long categoryId, String status);

    /**
     * 按品牌统计商品数量
     *
     * @param brandId 品牌ID
     * @return 商品数量
     */
    long countByBrandIdAndIsActiveTrueAndStatus(Long brandId, String status);
}
