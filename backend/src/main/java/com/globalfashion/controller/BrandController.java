package com.globalfashion.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.CreateBrandRequest;
import com.globalfashion.dto.request.UpdateBrandRequest;
import com.globalfashion.dto.response.BrandResponse;
import com.globalfashion.dto.response.BrandStatisticsResponse;
import com.globalfashion.service.BrandService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 品牌控制器
 * 提供品牌管理、认证、统计等功能的API接口
 *
 * @author GlobalFashion
 */
@Tag(name = "品牌管理", description = "品牌创建、更新、删除、认证、统计API")
@RestController
@RequestMapping("/api/brands")
@RequiredArgsConstructor
@Slf4j
@Validated
public class BrandController {

    private final BrandService brandService;

    // ==================== 品牌管理 ====================

    @PostMapping
    @Operation(summary = "创建品牌", description = "创建新的品牌")
    public ResponseEntity<ApiResult<BrandResponse>> createBrand(
            @Valid @RequestBody CreateBrandRequest request) {

        BrandResponse response = brandService.createBrand(request);
        return ResponseEntity.ok(ApiResult.success("品牌创建成功", response));
    }

    @PutMapping("/{brandId}")
    @Operation(summary = "更新品牌", description = "更新指定品牌的信息")
    public ResponseEntity<ApiResult<BrandResponse>> updateBrand(
            @Parameter(description = "品牌ID") @PathVariable Long brandId,
            @Valid @RequestBody UpdateBrandRequest request) {

        BrandResponse response = brandService.updateBrand(brandId, request);
        return ResponseEntity.ok(ApiResult.success("品牌更新成功", response));
    }

    @DeleteMapping("/{brandId}")
    @Operation(summary = "删除品牌", description = "删除指定的品牌")
    public ResponseEntity<ApiResult<Void>> deleteBrand(
            @Parameter(description = "品牌ID") @PathVariable Long brandId) {

        brandService.deleteBrand(brandId);
        return ResponseEntity.ok(ApiResult.success("品牌删除成功", null));
    }

    @GetMapping("/{brandId}")
    @Operation(summary = "获取品牌详情", description = "根据ID获取品牌的详细信息")
    public ResponseEntity<ApiResult<BrandResponse>> getBrandById(
            @Parameter(description = "品牌ID") @PathVariable Long brandId) {

        // 增加浏览量
        brandService.incrementBrandViewCount(brandId);
        
        BrandResponse response = brandService.getBrandById(brandId);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping
    @Operation(summary = "获取品牌列表", description = "分页获取品牌列表")
    public ResponseEntity<ApiResult<Page<BrandResponse>>> getBrands(
            @PageableDefault(size = 20) Pageable pageable) {

        Page<BrandResponse> response = brandService.getBrands(pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/search")
    @Operation(summary = "搜索品牌", description = "根据关键词搜索品牌")
    public ResponseEntity<ApiResult<Page<BrandResponse>>> searchBrands(
            @Parameter(description = "搜索关键词") @RequestParam String keyword,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<BrandResponse> response = brandService.searchBrands(keyword, pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/popular")
    @Operation(summary = "获取热门品牌", description = "获取热门品牌列表")
    public ResponseEntity<ApiResult<List<BrandResponse>>> getPopularBrands(
            @Parameter(description = "返回数量") @RequestParam(defaultValue = "10") int limit) {

        List<BrandResponse> response = brandService.getPopularBrands(limit);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/verified")
    @Operation(summary = "获取已认证品牌", description = "分页获取已认证的品牌列表")
    public ResponseEntity<ApiResult<Page<BrandResponse>>> getVerifiedBrands(
            @PageableDefault(size = 20) Pageable pageable) {

        Page<BrandResponse> response = brandService.getVerifiedBrands(pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    // ==================== 品牌认证 ====================

    @PutMapping("/{brandId}/verify")
    @Operation(summary = "品牌认证", description = "设置品牌的认证状态")
    public ResponseEntity<ApiResult<BrandResponse>> verifyBrand(
            @Parameter(description = "品牌ID") @PathVariable Long brandId,
            @Parameter(description = "认证状态") @RequestParam boolean verified) {

        BrandResponse response = brandService.verifyBrand(brandId, verified);
        return ResponseEntity.ok(ApiResult.success("品牌认证状态更新成功", response));
    }

    @PutMapping("/batch-verify")
    @Operation(summary = "批量品牌认证", description = "批量设置品牌的认证状态")
    public ResponseEntity<ApiResult<Void>> batchVerifyBrands(
            @Parameter(description = "品牌ID列表") @RequestParam List<Long> brandIds,
            @Parameter(description = "认证状态") @RequestParam boolean verified) {

        brandService.batchVerifyBrands(brandIds, verified);
        return ResponseEntity.ok(ApiResult.success("批量品牌认证完成", null));
    }

    // ==================== 品牌统计 ====================

    @GetMapping("/{brandId}/statistics")
    @Operation(summary = "获取品牌统计", description = "获取指定品牌的统计信息")
    public ResponseEntity<ApiResult<BrandStatisticsResponse>> getBrandStatistics(
            @Parameter(description = "品牌ID") @PathVariable Long brandId) {

        BrandStatisticsResponse response = brandService.getBrandStatistics(brandId);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PostMapping("/{brandId}/update-statistics")
    @Operation(summary = "更新品牌统计", description = "重新计算并更新品牌的统计数据")
    public ResponseEntity<ApiResult<Void>> updateBrandStatistics(
            @Parameter(description = "品牌ID") @PathVariable Long brandId) {

        brandService.updateBrandStatistics(brandId);
        return ResponseEntity.ok(ApiResult.success("品牌统计更新成功", null));
    }

    @PostMapping("/{brandId}/increment-view")
    @Operation(summary = "增加浏览量", description = "增加品牌的浏览量")
    public ResponseEntity<ApiResult<Void>> incrementBrandViewCount(
            @Parameter(description = "品牌ID") @PathVariable Long brandId) {

        brandService.incrementBrandViewCount(brandId);
        return ResponseEntity.ok(ApiResult.success("浏览量更新成功", null));
    }

    @PostMapping("/{brandId}/increment-sales")
    @Operation(summary = "增加销量", description = "增加品牌的销量")
    public ResponseEntity<ApiResult<Void>> incrementBrandSalesCount(
            @Parameter(description = "品牌ID") @PathVariable Long brandId,
            @Parameter(description = "增加数量") @RequestParam int quantity) {

        brandService.incrementBrandSalesCount(brandId, quantity);
        return ResponseEntity.ok(ApiResult.success("销量更新成功", null));
    }

    // ==================== 验证接口 ====================

    @GetMapping("/check-name")
    @Operation(summary = "检查品牌名称", description = "检查品牌名称是否可用")
    public ResponseEntity<ApiResult<Boolean>> checkBrandName(
            @Parameter(description = "品牌名称") @RequestParam String name,
            @Parameter(description = "排除的品牌ID") @RequestParam(required = false) Long excludeId) {

        boolean isUnique = brandService.isBrandNameUnique(name, excludeId);
        return ResponseEntity.ok(ApiResult.success("品牌名称" + (isUnique ? "可用" : "已存在"), isUnique));
    }

    @GetMapping("/{brandId}/exists")
    @Operation(summary = "检查品牌存在", description = "检查品牌是否存在")
    public ResponseEntity<ApiResult<Boolean>> checkBrandExists(
            @Parameter(description = "品牌ID") @PathVariable Long brandId) {

        boolean exists = brandService.brandExists(brandId);
        return ResponseEntity.ok(ApiResult.success(exists));
    }
}