package com.globalfashion.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.CalculateShippingFeeRequest;
import com.globalfashion.dto.request.CreateLogisticsOrderRequest;
import com.globalfashion.dto.request.CreateLogisticsProviderRequest;
import com.globalfashion.dto.response.DeliveryProgressResponse;
import com.globalfashion.dto.response.LogisticsOrderResponse;
import com.globalfashion.dto.response.LogisticsProviderResponse;
import com.globalfashion.entity.DeliveryProgress.ProgressStatus;
import com.globalfashion.entity.LogisticsOrder.DeliveryStatus;
import com.globalfashion.service.LogisticsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * 物流配送控制器
 *
 * @author GlobalFashion
 */
@RestController
@RequestMapping("/api/logistics")
@RequiredArgsConstructor
@Validated
@Tag(name = "物流配送管理", description = "物流公司管理、运费计算、物流跟踪、配送状态更新等功能")
public class LogisticsController {

    private final LogisticsService logisticsService;

    // ==================== 物流公司管理 ====================
    @PostMapping("/providers")
    @Operation(summary = "创建物流公司", description = "添加新的物流服务商")
    public ResponseEntity<ApiResult<LogisticsProviderResponse>> createProvider(
            @Valid @RequestBody CreateLogisticsProviderRequest request) {
        LogisticsProviderResponse response = logisticsService.createProvider(request);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/providers/{id}")
    @Operation(summary = "获取物流公司详情", description = "根据ID获取物流公司信息")
    public ResponseEntity<ApiResult<LogisticsProviderResponse>> getProvider(
            @Parameter(description = "物流公司ID") @PathVariable Long id) {
        LogisticsProviderResponse response = logisticsService.getProvider(id);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/providers")
    @Operation(summary = "分页查询物流公司", description = "获取物流公司列表")
    public ResponseEntity<ApiResult<Page<LogisticsProviderResponse>>> getProviders(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<LogisticsProviderResponse> response = logisticsService.getProviders(pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/providers/active")
    @Operation(summary = "获取启用的物流公司", description = "获取所有启用状态的物流公司")
    public ResponseEntity<ApiResult<List<LogisticsProviderResponse>>> getActiveProviders() {
        List<LogisticsProviderResponse> response = logisticsService.getActiveProviders();
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PutMapping("/providers/{id}/status")
    @Operation(summary = "更新物流公司状态", description = "启用或禁用物流公司")
    public ResponseEntity<ApiResult<Void>> updateProviderStatus(
            @Parameter(description = "物流公司ID") @PathVariable Long id,
            @Parameter(description = "是否启用") @RequestParam Boolean isActive) {
        logisticsService.updateProviderStatus(id, isActive);
        return ResponseEntity.ok(ApiResult.success());
    }

    // ==================== 物流订单管理 ====================
    @PostMapping("/orders")
    @Operation(summary = "创建物流订单", description = "为订单创建物流配送单")
    public ResponseEntity<ApiResult<LogisticsOrderResponse>> createLogisticsOrder(
            @Valid @RequestBody CreateLogisticsOrderRequest request) {
        LogisticsOrderResponse response = logisticsService.createLogisticsOrder(request);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/orders/{id}")
    @Operation(summary = "获取物流订单详情", description = "根据ID获取物流订单信息")
    public ResponseEntity<ApiResult<LogisticsOrderResponse>> getLogisticsOrder(
            @Parameter(description = "物流订单ID") @PathVariable Long id) {
        LogisticsOrderResponse response = logisticsService.getLogisticsOrder(id);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/orders/by-order/{orderId}")
    @Operation(summary = "根据订单ID获取物流订单", description = "通过原订单ID查询物流信息")
    public ResponseEntity<ApiResult<LogisticsOrderResponse>> getLogisticsOrderByOrderId(
            @Parameter(description = "原订单ID") @PathVariable Long orderId) {
        LogisticsOrderResponse response = logisticsService.getLogisticsOrderByOrderId(orderId);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @GetMapping("/orders/tracking/{trackingNumber}")
    @Operation(summary = "根据物流单号查询", description = "通过物流单号查询配送信息")
    public ResponseEntity<ApiResult<LogisticsOrderResponse>> getLogisticsOrderByTrackingNumber(
            @Parameter(description = "物流单号") @PathVariable String trackingNumber) {
        LogisticsOrderResponse response = logisticsService.getLogisticsOrderByTrackingNumber(trackingNumber);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    @PutMapping("/orders/{id}/status")
    @Operation(summary = "更新配送状态", description = "更新物流订单的配送状态")
    public ResponseEntity<ApiResult<Void>> updateDeliveryStatus(
            @Parameter(description = "物流订单ID") @PathVariable Long id,
            @Parameter(description = "配送状态") @RequestParam DeliveryStatus status) {
        logisticsService.updateDeliveryStatus(id, status);
        return ResponseEntity.ok(ApiResult.success());
    }

    @GetMapping("/orders")
    @Operation(summary = "分页查询物流订单", description = "获取物流订单列表")
    public ResponseEntity<ApiResult<Page<LogisticsOrderResponse>>> getLogisticsOrders(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<LogisticsOrderResponse> response = logisticsService.getLogisticsOrders(pageable);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    // ==================== 配送进度管理 ====================
    @PostMapping("/orders/{logisticsOrderId}/progress")
    @Operation(summary = "添加配送进度", description = "为物流订单添加新的配送进度记录")
    public ResponseEntity<ApiResult<Void>> addDeliveryProgress(
            @Parameter(description = "物流订单ID") @PathVariable Long logisticsOrderId,
            @Parameter(description = "进度状态") @RequestParam ProgressStatus status,
            @Parameter(description = "进度描述") @RequestParam String description,
            @Parameter(description = "当前位置") @RequestParam(required = false) String location) {
        logisticsService.addDeliveryProgress(logisticsOrderId, status, description, location);
        return ResponseEntity.ok(ApiResult.success());
    }

    @GetMapping("/orders/{logisticsOrderId}/progress")
    @Operation(summary = "获取配送进度", description = "查询物流订单的配送进度记录")
    public ResponseEntity<ApiResult<List<DeliveryProgressResponse>>> getDeliveryProgress(
            @Parameter(description = "物流订单ID") @PathVariable Long logisticsOrderId) {
        List<DeliveryProgressResponse> response = logisticsService.getDeliveryProgress(logisticsOrderId);
        return ResponseEntity.ok(ApiResult.success(response));
    }

    // ==================== 运费计算 ====================
    @PostMapping("/calculate-fee")
    @Operation(summary = "计算运费", description = "根据目的地、重量等信息计算运费")
    public ResponseEntity<ApiResult<BigDecimal>> calculateShippingFee(
            @Valid @RequestBody CalculateShippingFeeRequest request) {
        BigDecimal fee = logisticsService.calculateShippingFee(request);
        return ResponseEntity.ok(ApiResult.success(fee));
    }

    @GetMapping("/providers/recommended")
    @Operation(summary = "获取推荐物流公司", description = "根据目的地和重量推荐合适的物流公司")
    public ResponseEntity<ApiResult<List<LogisticsProviderResponse>>> getRecommendedProviders(
            @Parameter(description = "目的地编码") @RequestParam String destinationCode,
            @Parameter(description = "包裹重量") @RequestParam BigDecimal packageWeight) {
        List<LogisticsProviderResponse> response = logisticsService.getRecommendedProviders(destinationCode, packageWeight);
        return ResponseEntity.ok(ApiResult.success(response));
    }
}
