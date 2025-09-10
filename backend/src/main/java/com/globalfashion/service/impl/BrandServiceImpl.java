package com.globalfashion.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.common.exception.DataNotFoundException;
import com.globalfashion.dto.request.CreateBrandRequest;
import com.globalfashion.dto.request.UpdateBrandRequest;
import com.globalfashion.dto.response.BrandResponse;
import com.globalfashion.dto.response.BrandStatisticsResponse;
import com.globalfashion.entity.Brand;
import com.globalfashion.repository.BrandRepository;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.service.BrandService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 品牌服务实现类
 *
 * @author GlobalFashion
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BrandServiceImpl implements BrandService {

    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;

    @Override
    public BrandResponse createBrand(CreateBrandRequest request) {
        log.info("创建品牌: {}", request.getName());

        // 检查品牌名称唯一性
        if (!isBrandNameUnique(request.getName(), null)) {
            throw new BusinessException("品牌名称已存在: " + request.getName());
        }

        Brand brand = Brand.builder()
                .name(request.getName())
                .nameEn(request.getNameEn())
                .description(request.getDescription())
                .descriptionEn(request.getDescriptionEn())
                .logoUrl(request.getLogoUrl())
                .websiteUrl(request.getWebsite())
                .country(request.getCountry())
                .foundedYear(request.getFoundedYear() != null ? request.getFoundedYear().toString() : null)
                .isVerified(false)
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .productCount(0)
                .salesCount(0)
                .viewCount(0)
                .seoTitle(request.getSeoTitle())
                .seoDescription(request.getSeoDescription())
                .seoKeywords(request.getSeoKeywords())
                .build();

        brand = brandRepository.save(brand);
        log.info("品牌创建成功: ID={}, 名称={}", brand.getId(), brand.getName());
        return convertToResponse(brand);
    }

    @Override
    public BrandResponse updateBrand(Long brandId, UpdateBrandRequest request) {
        log.info("更新品牌: ID={}", brandId);

        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new DataNotFoundException("品牌不存在: " + brandId));

        // 检查品牌名称唯一性（排除当前品牌）
        if (request.getName() != null && !isBrandNameUnique(request.getName(), brandId)) {
            throw new BusinessException("品牌名称已存在: " + request.getName());
        }

        // 更新品牌信息
        if (request.getName() != null) {
            brand.setName(request.getName());
        }
        if (request.getNameEn() != null) {
            brand.setNameEn(request.getNameEn());
        }
        if (request.getDescription() != null) {
            brand.setDescription(request.getDescription());
        }
        if (request.getDescriptionEn() != null) {
            brand.setDescriptionEn(request.getDescriptionEn());
        }
        if (request.getLogoUrl() != null) {
            brand.setLogoUrl(request.getLogoUrl());
        }
        if (request.getWebsite() != null) {
            brand.setWebsiteUrl(request.getWebsite());
        }
        if (request.getCountry() != null) {
            brand.setCountry(request.getCountry());
        }
        if (request.getFoundedYear() != null) {
            brand.setFoundedYear(request.getFoundedYear().toString());
        }
        if (request.getSortOrder() != null) {
            brand.setSortOrder(request.getSortOrder());
        }
        if (request.getSeoTitle() != null) {
            brand.setSeoTitle(request.getSeoTitle());
        }
        if (request.getSeoDescription() != null) {
            brand.setSeoDescription(request.getSeoDescription());
        }
        if (request.getSeoKeywords() != null) {
            brand.setSeoKeywords(request.getSeoKeywords());
        }

        brand.setUpdatedAt(LocalDateTime.now());
        brand = brandRepository.save(brand);

        log.info("品牌更新成功: ID={}", brandId);
        return convertToResponse(brand);
    }

    @Override
    public void deleteBrand(Long brandId) {
        log.info("删除品牌: ID={}", brandId);

        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new DataNotFoundException("品牌不存在: " + brandId));

        // 检查是否有关联产品
        long productCount = productRepository.countByBrandId(brandId);
        if (productCount > 0) {
            throw new BusinessException("该品牌下还有 " + productCount + " 个产品，无法删除");
        }

        brandRepository.delete(brand);
        log.info("品牌删除成功: ID={}", brandId);
    }

    @Override
    @Transactional(readOnly = true)
    public BrandResponse getBrandById(Long brandId) {
        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new DataNotFoundException("品牌不存在: " + brandId));
        return convertToResponse(brand);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BrandResponse> getBrands(Pageable pageable) {
        Page<Brand> brands = brandRepository.findAll(pageable);
        return brands.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BrandResponse> searchBrands(String keyword, Pageable pageable) {
        log.info("搜索品牌: 关键词={}", keyword);
        Page<Brand> brands = brandRepository.findByNameContainingOrDescriptionContaining(keyword, keyword, pageable);
        return brands.map(this::convertToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BrandResponse> getPopularBrands(int limit) {
        log.info("获取热门品牌: 数量={}", limit);
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "viewCount", "salesCount"));
        Page<Brand> brands = brandRepository.findAll(pageable);
        return brands.getContent().stream().map(this::convertToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BrandResponse> getVerifiedBrands(Pageable pageable) {
        Page<Brand> brands = brandRepository.findByIsVerified(true, pageable);
        return brands.map(this::convertToResponse);
    }

    @Override
    public BrandResponse verifyBrand(Long brandId, boolean verified) {
        log.info("品牌认证: ID={}, 认证状态={}", brandId, verified);

        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new DataNotFoundException("品牌不存在: " + brandId));

        brand.setIsVerified(verified);
        brand.setUpdatedAt(LocalDateTime.now());
        brand = brandRepository.save(brand);

        log.info("品牌认证完成: ID={}, 认证状态={}", brandId, verified);
        return convertToResponse(brand);
    }

    @Override
    public void batchVerifyBrands(List<Long> brandIds, boolean verified) {
        log.info("批量品牌认证: 数量={}, 认证状态={}", brandIds.size(), verified);

        List<Brand> brands = brandRepository.findAllById(brandIds);
        LocalDateTime now = LocalDateTime.now();

        for (Brand brand : brands) {
            brand.setIsVerified(verified);
            brand.setUpdatedAt(now);
        }

        brandRepository.saveAll(brands);
        log.info("批量品牌认证完成: 成功数量={}", brands.size());
    }

    @Override
    @Transactional(readOnly = true)
    public BrandStatisticsResponse getBrandStatistics(Long brandId) {
        log.info("获取品牌统计: ID={}", brandId);

        Brand brand = brandRepository.findById(brandId)
                .orElseThrow(() -> new DataNotFoundException("品牌不存在: " + brandId));

        return BrandStatisticsResponse.builder()
                .brandId(brandId)
                .brandName(brand.getName())
                .productCount(brand.getProductCount())
                .salesCount(brand.getSalesCount())
                .viewCount(brand.getViewCount())
                .isVerified(brand.getIsVerified())
                .build();
    }

    @Override
    public void updateBrandStatistics(Long brandId) {
        log.info("更新品牌统计: ID={}", brandId);

        Brand brand = brandRepository.findById(brandId).orElse(null);
        if (brand != null) {
            // 重新计算产品数量
            long productCount = productRepository.countByBrandId(brandId);
            brand.setProductCount((int) productCount);

            // TODO: 计算销量统计
            // Integer salesCount = productRepository.sumSalesCountByBrandId(brandId);
            // brand.setSalesCount(salesCount != null ? salesCount : 0);

            brandRepository.save(brand);
            log.info("品牌统计更新完成: ID={}", brandId);
        }
    }

    @Override
    public void incrementBrandViewCount(Long brandId) {
        Brand brand = brandRepository.findById(brandId).orElse(null);
        if (brand != null) {
            brand.setViewCount(brand.getViewCount() + 1);
            brandRepository.save(brand);
        }
    }

    @Override
    public void incrementBrandSalesCount(Long brandId, int quantity) {
        Brand brand = brandRepository.findById(brandId).orElse(null);
        if (brand != null) {
            brand.setSalesCount(brand.getSalesCount() + quantity);
            brandRepository.save(brand);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isBrandNameUnique(String name, Long excludeId) {
        if (excludeId != null) {
            return !brandRepository.existsByNameAndIdNot(name, excludeId);
        } else {
            return !brandRepository.existsByName(name);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean brandExists(Long brandId) {
        return brandRepository.existsById(brandId);
    }

    // ==================== 私有辅助方法 ====================

    private BrandResponse convertToResponse(Brand brand) {
        BrandResponse response = BrandResponse.builder()
                .name(brand.getName())
                .nameEn(brand.getNameEn())
                .description(brand.getDescription())
                .descriptionEn(brand.getDescriptionEn())
                .logoUrl(brand.getLogoUrl())
                .websiteUrl(brand.getWebsiteUrl())
                .country(brand.getCountry())
                .foundedYear(brand.getFoundedYear())
                .isVerified(brand.getIsVerified())
                .sortOrder(brand.getSortOrder())
                .productCount(brand.getProductCount())
                .salesCount(brand.getSalesCount())
                .viewCount(brand.getViewCount())
                .seoTitle(brand.getSeoTitle())
                .seoDescription(brand.getSeoDescription())
                .seoKeywords(brand.getSeoKeywords())
                .build();
        
        // 设置继承自 BaseDTO 的字段
        response.setId(brand.getId());
        response.setCreatedAt(brand.getCreatedAt());
        response.setUpdatedAt(brand.getUpdatedAt());
        
        return response;
    }
}