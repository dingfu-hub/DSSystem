package com.globalfashion.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.request.CreateBrandRequest;
import com.globalfashion.dto.request.UpdateBrandRequest;
import com.globalfashion.dto.response.BrandResponse;
import com.globalfashion.dto.response.BrandStatisticsResponse;

/**
 * 品牌服务接口
 * 提供品牌管理、认证、统计等功能
 *
 * @author GlobalFashion
 */
public interface BrandService {

    // ==================== 品牌管理 ====================
    /**
     * 创建品牌
     */
    BrandResponse createBrand(CreateBrandRequest request);

    /**
     * 更新品牌
     */
    BrandResponse updateBrand(Long brandId, UpdateBrandRequest request);

    /**
     * 删除品牌
     */
    void deleteBrand(Long brandId);

    /**
     * 获取品牌详情
     */
    BrandResponse getBrandById(Long brandId);

    /**
     * 分页获取品牌列表
     */
    Page<BrandResponse> getBrands(Pageable pageable);

    /**
     * 搜索品牌
     */
    Page<BrandResponse> searchBrands(String keyword, Pageable pageable);

    /**
     * 获取热门品牌
     */
    List<BrandResponse> getPopularBrands(int limit);

    /**
     * 获取已认证品牌
     */
    Page<BrandResponse> getVerifiedBrands(Pageable pageable);

    // ==================== 品牌认证 ====================
    /**
     * 品牌认证
     */
    BrandResponse verifyBrand(Long brandId, boolean verified);

    /**
     * 批量品牌认证
     */
    void batchVerifyBrands(List<Long> brandIds, boolean verified);

    // ==================== 品牌统计 ====================
    /**
     * 获取品牌统计信息
     */
    BrandStatisticsResponse getBrandStatistics(Long brandId);

    /**
     * 更新品牌统计数据
     */
    void updateBrandStatistics(Long brandId);

    /**
     * 增加品牌浏览量
     */
    void incrementBrandViewCount(Long brandId);

    /**
     * 增加品牌销量
     */
    void incrementBrandSalesCount(Long brandId, int quantity);

    // ==================== 验证方法 ====================
    /**
     * 检查品牌名称是否唯一
     */
    boolean isBrandNameUnique(String name, Long excludeId);

    /**
     * 检查品牌是否存在
     */
    boolean brandExists(Long brandId);
}