package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.globalfashion.entity.Product;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.service.ProductService;
import com.globalfashion.dto.response.ProductResponse;
import com.globalfashion.common.exception.DataNotFoundException;

/**
 * 产品服务实现类
 */
@Service
@Transactional
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product createProduct(Product product) {
        log.info("创建产品: {}", product.getName());

        // 验证SKU唯一性
        if (StringUtils.hasText(product.getSku()) && productRepository.findBySku(product.getSku()).isPresent()) {
            throw new IllegalArgumentException("SKU已存在: " + product.getSku());
        }

        // 设置默认值
        if (product.getIsActive() == null) {
            product.setIsActive(true);
        }
        if (product.getStockQuantity() == null) {
            product.setStockQuantity(0);
        }
        if (product.getSalesCount() == null) {
            product.setSalesCount(0);
        }
        if (product.getViewCount() == null) {
            product.setViewCount(0);
        }

        return productRepository.save(product);
    }

    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Optional<Product> findBySku(String sku) {
        return productRepository.findBySku(sku);
    }

    @Override
    public Product updateProduct(Product product) {
        log.info("更新产品: {}", product.getId());

        // 验证产品是否存在
        Optional<Product> existingProduct = productRepository.findById(product.getId());
        if (existingProduct.isEmpty()) {
            throw new IllegalArgumentException("产品不存在: " + product.getId());
        }

        // 验证SKU唯一性（排除当前产品）
        if (StringUtils.hasText(product.getSku())) {
            Optional<Product> duplicateSku = productRepository.findBySkuAndIdNot(product.getSku(), product.getId());
            if (duplicateSku.isPresent()) {
                throw new IllegalArgumentException("SKU已存在: " + product.getSku());
            }
        }

        return productRepository.save(product);
    }

    @Override
    public void deleteProduct(Long id) {
        log.info("删除产品: {}", id);
        productRepository.deleteById(id);
    }

    @Override
    public List<Product> findActiveProducts() {
        return productRepository.findActiveProducts();
    }

    @Override
    public Page<Product> findActiveProducts(Pageable pageable) {
        return productRepository.findActiveProducts(pageable);
    }

    @Override
    public List<Product> findByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    @Override
    public Page<Product> findByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    @Override
    public List<Product> findByBrand(Long brandId) {
        return productRepository.findByBrandId(brandId);
    }

    @Override
    public Page<Product> findByBrand(Long brandId, Pageable pageable) {
        return productRepository.findByBrandId(brandId, pageable);
    }

    @Override
    public List<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice) {
        return productRepository.findByPriceRange(minPrice, maxPrice);
    }

    @Override
    public Page<Product> findByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return productRepository.findByPriceRange(minPrice, maxPrice, pageable);
    }

    @Override
    public List<Product> searchByName(String name) {
        return productRepository.findByNameContaining(name);
    }

    @Override
    public Page<Product> searchByName(String name, Pageable pageable) {
        return productRepository.findByNameContaining(name, pageable);
    }

    @Override
    public List<Product> findLowStockProducts(Integer threshold) {
        return productRepository.findLowStockProducts(threshold);
    }

    @Override
    public Page<Product> findLowStockProducts(Integer threshold, Pageable pageable) {
        return productRepository.findLowStockProducts(threshold, pageable);
    }

    // 新增业务方法
    /**
     * 增加产品浏览量
     */
    @Transactional
    public void increaseViewCount(Long productId) {
        log.debug("增加产品浏览量: {}", productId);
        productRepository.increaseViewCount(productId);
    }

    /**
     * 增加产品销量
     */
    @Transactional
    public void increaseSalesCount(Long productId, Integer quantity) {
        log.info("增加产品销量: {}, 数量: {}", productId, quantity);
        if (quantity > 0) {
            productRepository.increaseSalesCount(productId, quantity);
        }
    }

    /**
     * 减少产品库存
     */
    @Transactional
    public boolean decreaseStock(Long productId, Integer quantity) {
        log.info("减少产品库存: {}, 数量: {}", productId, quantity);
        if (quantity <= 0) {
            throw new IllegalArgumentException("数量必须大于0");
        }

        int updatedRows = productRepository.decreaseStock(productId, quantity);
        if (updatedRows == 0) {
            log.warn("减少库存失败，可能库存不足: {}", productId);
            return false;
        }
        return true;
    }

    /**
     * 增加产品库存
     */
    @Transactional
    public void increaseStock(Long productId, Integer quantity) {
        log.info("增加产品库存: {}, 数量: {}", productId, quantity);
        if (quantity > 0) {
            productRepository.increaseStock(productId, quantity);
        }
    }

    /**
     * 根据分页查找活跃产品
     */
    @Transactional(readOnly = true)
    public Page<Product> findActiveProductsPage(Pageable pageable) {
        return productRepository.findActiveProducts(pageable);
    }

    /**
     * 查找热销产品
     */
    @Transactional(readOnly = true)
    public Page<Product> findHotProducts(Pageable pageable) {
        return productRepository.findHotProducts(pageable);
    }

    /**
     * 查找最新产品
     */
    @Transactional(readOnly = true)
    public Page<Product> findLatestProducts(Pageable pageable) {
        return productRepository.findLatestProducts(pageable);
    }

    /**
     * 查找折扣产品
     */
    @Transactional(readOnly = true)
    public Page<Product> findDiscountProducts(Pageable pageable) {
        return productRepository.findDiscountProducts(pageable);
    }

    /**
     * 根据分类和品牌查找产品
     */
    @Transactional(readOnly = true)
    public Page<Product> findByCategoryAndBrand(Long categoryId, Long brandId, Pageable pageable) {
        return productRepository.findByCategoryAndBrand(categoryId, brandId, pageable);
    }

    /**
     * 统计活跃产品数量
     */
    @Transactional(readOnly = true)
    public Long countActiveProducts() {
        return productRepository.countActiveProducts();
    }

    /**
     * 批量更新产品状态
     */
    @Transactional
    public int batchUpdateStatus(List<Long> productIds, Boolean isActive) {
        log.info("批量更新产品状态: {}, 状态: {}", productIds.size(), isActive);
        return productRepository.batchUpdateStatus(productIds, isActive);
    }

    @Override
    @Transactional(readOnly = true)
    public Product getProductEntityById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("产品不存在: " + id));
    }

    @Override
    public ProductResponse getProductResponseById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("产品不存在: " + id));
        return convertToProductResponse(product);
    }

    /**
     * 转换为产品响应DTO
     */
    private ProductResponse convertToProductResponse(Product product) {
        ProductResponse response = new ProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setShortDescription(product.getShortDescription());
        response.setPrice(product.getPrice());
        response.setOriginalPrice(product.getOriginalPrice());
        response.setStockQuantity(product.getStockQuantity());
        response.setSku(product.getSku());
        response.setCategoryId(product.getCategoryId());
        response.setBrandId(product.getBrandId());
        response.setIsActive(product.getIsActive());
        response.setMainImage(product.getMainImage());
        response.setWeight(product.getWeight());
        response.setDimensions(product.getDimensions());
        response.setSalesCount(product.getSalesCount());
        response.setViewCount(product.getViewCount());
        response.setCreatedAt(product.getCreatedAt());
        response.setUpdatedAt(product.getUpdatedAt());

        // 计算派生字段
        response.setHasStock(product.getStockQuantity() != null && product.getStockQuantity() > 0);
        response.setHasDiscount(product.getOriginalPrice() != null
                && product.getPrice() != null
                && product.getOriginalPrice().compareTo(product.getPrice()) > 0);

        if (response.getHasDiscount()) {
            response.setDiscountRate(product.getOriginalPrice().subtract(product.getPrice())
                    .multiply(new java.math.BigDecimal("100"))
                    .divide(product.getOriginalPrice(), 2, java.math.RoundingMode.HALF_UP));
        }

        return response;
    }

    @Override
    @Transactional
    public Product updateProductEntity(Product product) {
        return productRepository.save(product);
    }
}
