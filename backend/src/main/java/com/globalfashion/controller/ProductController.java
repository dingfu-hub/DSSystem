package com.globalfashion.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.converter.EntityDtoConverter;
import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.PageRequest;
import com.globalfashion.dto.request.ProductCreateRequest;
import com.globalfashion.dto.request.ProductUpdateRequest;
import com.globalfashion.dto.response.PageResponse;
import com.globalfashion.dto.response.ProductResponse;
import com.globalfashion.entity.Product;
import com.globalfashion.service.ProductService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * 产品控制器
 */
@Tag(name = "产品管理", description = "产品相关的API接口")
@RestController
@RequestMapping("/api/products")
public class ProductController {
    
    private static final Logger log = LoggerFactory.getLogger(ProductController.class);
    
    private final ProductService productService;
    private final EntityDtoConverter converter;
    
    public ProductController(ProductService productService, EntityDtoConverter converter) {
        this.productService = productService;
        this.converter = converter;
    }
    
    /**
     * 将Spring Data Page<Product>转换为PageResponse<ProductResponse>
     */
    private PageResponse<ProductResponse> convertToProductResponsePage(Page<Product> productPage, PageRequest pageRequest) {
        List<ProductResponse> responseList = converter.toProductResponseList(productPage.getContent());
        
        PageResponse<ProductResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(responseList)
                   .setTotalElements(productPage.getTotalElements())
                   .setTotalPages(productPage.getTotalPages())
                   .setCurrentPage(pageRequest.getPage())
                   .setPageSize(pageRequest.getSize())
                   .setFirst(productPage.isFirst())
                   .setLast(productPage.isLast())
                   .setHasNext(productPage.hasNext())
                   .setHasPrevious(productPage.hasPrevious());
                   
        return pageResponse;
    }
    
    /**
     * 获取所有活跃产品（分页）
     */
    @Operation(summary = "获取活跃产品列表", description = "分页获取所有活跃状态的产品")
    @GetMapping
    public ApiResult<PageResponse<ProductResponse>> getAllActiveProducts(
            @Parameter(description = "分页参数") @Valid @ModelAttribute PageRequest pageRequest) {
        log.info("分页获取活跃产品列表，页码: {}, 页大小: {}", pageRequest.getPage(), pageRequest.getSize());
        
        // 创建分页参数
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
            pageRequest.getPage() - 1, // Spring Data从0开始
            pageRequest.getSize(),
            Sort.Direction.fromString(pageRequest.getDirection()),
            pageRequest.getSort()
        );
        
        Page<Product> productPage = productService.findActiveProducts(pageable);
        PageResponse<ProductResponse> pageResponse = convertToProductResponsePage(productPage, pageRequest);
        
        return ApiResult.success(pageResponse);
    }
    
    /**
     * 根据ID获取产品详情
     */
    @Operation(summary = "获取产品详情", description = "根据产品ID获取产品详细信息")
    @GetMapping("/{id}")
    public ApiResult<ProductResponse> getProductById(
            @Parameter(description = "产品ID") @PathVariable("id") Long id) {
        log.info("根据ID获取产品: {}", id);
        
        Optional<Product> product = productService.findById(id);
        if (product.isEmpty()) {
            return ApiResult.error("产品不存在");
        }
        
        ProductResponse response = converter.toProductResponse(product.get());
        return ApiResult.success(response);
    }
    
    /**
     * 创建产品
     */
    @Operation(summary = "创建产品", description = "创建新的产品")
    @PostMapping
    public ApiResult<ProductResponse> createProduct(
            @Parameter(description = "产品创建请求") @Valid @RequestBody ProductCreateRequest request) {
        log.info("创建产品: {}", request.getName());
        
        Product product = converter.toProductEntity(request);
        Product createdProduct = productService.createProduct(product);
        ProductResponse response = converter.toProductResponse(createdProduct);
        
        return ApiResult.success("产品创建成功", response);
    }
    
    /**
     * 更新产品
     */
    @Operation(summary = "更新产品", description = "根据产品ID更新产品信息")
    @PutMapping("/{id}")
    public ApiResult<ProductResponse> updateProduct(
            @Parameter(description = "产品ID") @PathVariable("id") Long id,
            @Parameter(description = "产品更新请求") @Valid @RequestBody ProductUpdateRequest request) {
        log.info("更新产品: {}", id);
        
        Optional<Product> existingProductOpt = productService.findById(id);
        if (existingProductOpt.isEmpty()) {
            return ApiResult.error("产品不存在");
        }
        
        Product existingProduct = existingProductOpt.get();
        converter.updateProductEntity(existingProduct, request);
        Product updatedProduct = productService.updateProduct(existingProduct);
        ProductResponse response = converter.toProductResponse(updatedProduct);
        
        return ApiResult.success("产品更新成功", response);
    }
    
    /**
     * 删除产品
     */
    @Operation(summary = "删除产品", description = "根据产品ID删除产品")
    @DeleteMapping("/{id}")
    public ApiResult<String> deleteProduct(
            @Parameter(description = "产品ID") @PathVariable("id") Long id) {
        log.info("删除产品: {}", id);
        
        Optional<Product> existingProduct = productService.findById(id);
        if (existingProduct.isEmpty()) {
            return ApiResult.error("产品不存在");
        }
        
        productService.deleteProduct(id);
        return ApiResult.success("产品删除成功");
    }
    
    /**
     * 根据SKU查找产品
     */
    @Operation(summary = "根据SKU查找产品", description = "根据产品SKU获取产品信息")
    @GetMapping("/sku/{sku}")
    public ApiResult<ProductResponse> getProductBySku(
            @Parameter(description = "产品SKU") @PathVariable("sku") String sku) {
        log.info("根据SKU查找产品: {}", sku);
        
        Optional<Product> product = productService.findBySku(sku);
        if (product.isEmpty()) {
            return ApiResult.error("产品不存在");
        }
        
        ProductResponse response = converter.toProductResponse(product.get());
        return ApiResult.success(response);
    }
    
    /**
     * 根据分类查找产品（分页）
     */
    @Operation(summary = "根据分类查找产品", description = "分页获取指定分类的产品列表")
    @GetMapping("/category/{categoryId}")
    public ApiResult<PageResponse<ProductResponse>> getProductsByCategory(
            @Parameter(description = "分类ID") @PathVariable("categoryId") Long categoryId,
            @Parameter(description = "分页参数") @Valid @ModelAttribute PageRequest pageRequest) {
        log.info("根据分类查找产品: {}, 页码: {}", categoryId, pageRequest.getPage());
        
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
            pageRequest.getPage() - 1,
            pageRequest.getSize(),
            Sort.Direction.fromString(pageRequest.getDirection()),
            pageRequest.getSort()
        );
        
        Page<Product> productPage = productService.findByCategory(categoryId, pageable);
        PageResponse<ProductResponse> pageResponse = convertToProductResponsePage(productPage, pageRequest);
        
        return ApiResult.success(pageResponse);
    }
    
    /**
     * 根据价格范围查找产品（分页）
     */
    @Operation(summary = "根据价格范围查找产品", description = "分页获取指定价格范围内的产品列表")
    @GetMapping("/price-range")
    public ApiResult<PageResponse<ProductResponse>> getProductsByPriceRange(
            @Parameter(description = "最低价格") @RequestParam BigDecimal minPrice,
            @Parameter(description = "最高价格") @RequestParam BigDecimal maxPrice,
            @Parameter(description = "分页参数") @Valid @ModelAttribute PageRequest pageRequest) {
        log.info("根据价格范围查找产品: {} - {}, 页码: {}", minPrice, maxPrice, pageRequest.getPage());
        
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
            pageRequest.getPage() - 1,
            pageRequest.getSize(),
            Sort.Direction.fromString(pageRequest.getDirection()),
            pageRequest.getSort()
        );
        
        Page<Product> productPage = productService.findByPriceRange(minPrice, maxPrice, pageable);
        PageResponse<ProductResponse> pageResponse = convertToProductResponsePage(productPage, pageRequest);
        
        return ApiResult.success(pageResponse);
    }
    
    /**
     * 搜索产品（分页）
     */
    @Operation(summary = "搜索产品", description = "根据产品名称搜索产品，支持分页")
    @GetMapping("/search")
    public ApiResult<PageResponse<ProductResponse>> searchProducts(
            @Parameter(description = "搜索关键字") @RequestParam String name,
            @Parameter(description = "分页参数") @Valid @ModelAttribute PageRequest pageRequest) {
        log.info("搜索产品: {}, 页码: {}", name, pageRequest.getPage());
        
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
            pageRequest.getPage() - 1,
            pageRequest.getSize(),
            Sort.Direction.fromString(pageRequest.getDirection()),
            pageRequest.getSort()
        );
        
        Page<Product> productPage = productService.searchByName(name, pageable);
        PageResponse<ProductResponse> pageResponse = convertToProductResponsePage(productPage, pageRequest);
        
        return ApiResult.success(pageResponse);
    }
    
    /**
     * 查找库存不足的产品（分页）
     */
    @Operation(summary = "查找库存不足的产品", description = "分页获取库存低于阈值的产品列表")
    @GetMapping("/low-stock")
    public ApiResult<PageResponse<ProductResponse>> getLowStockProducts(
            @Parameter(description = "库存阈值") @RequestParam(defaultValue = "10") Integer threshold,
            @Parameter(description = "分页参数") @Valid @ModelAttribute PageRequest pageRequest) {
        log.info("查找库存不足的产品，阈值: {}, 页码: {}", threshold, pageRequest.getPage());
        
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
            pageRequest.getPage() - 1,
            pageRequest.getSize(),
            Sort.Direction.fromString(pageRequest.getDirection()),
            pageRequest.getSort()
        );
        
        Page<Product> productPage = productService.findLowStockProducts(threshold, pageable);
        PageResponse<ProductResponse> pageResponse = convertToProductResponsePage(productPage, pageRequest);
        
        return ApiResult.success(pageResponse);
    }
}