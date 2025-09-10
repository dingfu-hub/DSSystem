package com.globalfashion.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.response.ProductResponse;
import com.globalfashion.entity.Product;

/**
 * 产品服务接口
 */
public interface ProductService {

    /**
     * 创建产品
     */
    Product createProduct(Product product);

    /**
     * 根据ID查找产品
     */
    Optional<Product> findById(Long id);

    /**
     * 根据SKU查找产品
     */
    Optional<Product> findBySku(String sku);

    /**
     * 更新产品
     */
    Product updateProduct(Product product);

    /**
     * 删除产品
     */
    void deleteProduct(Long id);

    /**
     * 获取所有活跃产品
     */
    List<Product> findActiveProducts();

    /**
     * 获取所有活跃产品（分页）
     */
    Page<Product> findActiveProducts(Pageable pageable);

    /**
     * 根据分类查找产品
     */
    List<Product> findByCategory(Long categoryId);

    /**
     * 根据分类查找产品（分页）
     */
    Page<Product> findByCategory(Long categoryId, Pageable pageable);

    /**
     * 根据品牌查找产品
     */
    List<Product> findByBrand(Long brandId);

    /**
     * 根据品牌查找产品（分页）
     */
    Page<Product> findByBrand(Long brandId, Pageable pageable);

    /**
     * 根据价格范围查找产品
     */
    List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice);

    /**
     * 根据价格范围查找产品（分页）
     */
    Page<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable);

    /**
     * 根据名称搜索产品
     */
    List<Product> searchByName(String name);

    /**
     * 根据名称搜索产品（分页）
     */
    Page<Product> searchByName(String name, Pageable pageable);

    /**
     * 查找库存不足的产品
     */
    List<Product> findLowStockProducts(Integer threshold);

    /**
     * 查找库存不足的产品（分页）
     */
    Page<Product> findLowStockProducts(Integer threshold, Pageable pageable);

    /**
     * 根据ID获取产品响应DTO
     */
    ProductResponse getProductResponseById(Long id);

    /**
     * 获取产品实体（内部使用）
     */
    Product getProductEntityById(Long id);

    /**
     * 更新产品实体（内部使用）
     */
    Product updateProductEntity(Product product);
}
