package com.globalfashion.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
import com.globalfashion.dto.request.BatchInventoryOperationRequest;
import com.globalfashion.dto.request.InventoryOperationRequest;
import com.globalfashion.dto.request.InventoryReservationRequest;
import com.globalfashion.dto.response.InventoryLogResponse;
import com.globalfashion.dto.response.InventoryReservationResponse;
import com.globalfashion.dto.response.InventoryResponse;
import com.globalfashion.entity.InventoryLog;
import com.globalfashion.service.InventoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 库存管理控制器
 *
 * @author GlobalFashion
 */
@Tag(name = "库存管理", description = "库存管理相关接口")
@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Slf4j
public class InventoryController {

    private final InventoryService inventoryService;

    @Operation(summary = "获取商品库存信息", description = "根据商品ID获取库存详情")
    @GetMapping("/products/{productId}")
    public ApiResult<InventoryResponse> getInventory(
            @Parameter(description = "商品ID", required = true) @PathVariable("productId") Long productId) {
        InventoryResponse inventory = inventoryService.getInventory(productId);
        return ApiResult.success(inventory);
    }

    @Operation(summary = "批量获取商品库存信息", description = "批量获取多个商品的库存详情")
    @GetMapping("/products/batch")
    public ApiResult<List<InventoryResponse>> getInventories(
            @Parameter(description = "商品ID列表", required = true) @RequestParam List<Long> productIds) {
        List<InventoryResponse> inventories = inventoryService.getInventories(productIds);
        return ApiResult.success(inventories);
    }

    @Operation(summary = "执行库存操作", description = "执行单个库存操作（入库、出库、调整等）")
    @PostMapping("/operations")
    public ApiResult<InventoryLogResponse> executeInventoryOperation(
            @Parameter(description = "库存操作请求", required = true) @Valid @RequestBody InventoryOperationRequest request) {
        InventoryLogResponse result = inventoryService.executeInventoryOperation(request);
        return ApiResult.success(result);
    }

    @Operation(summary = "批量执行库存操作", description = "批量执行多个库存操作")
    @PostMapping("/operations/batch")
    public ApiResult<List<InventoryLogResponse>> executeBatchInventoryOperations(
            @Parameter(description = "批量库存操作请求", required = true) @Valid @RequestBody BatchInventoryOperationRequest request) {
        List<InventoryLogResponse> results = inventoryService.executeBatchInventoryOperations(request);
        return ApiResult.success(results);
    }

    @Operation(summary = "库存预占", description = "为订单等业务预占库存")
    @PostMapping("/reservations")
    public ApiResult<InventoryReservationResponse> reserveInventory(
            @Parameter(description = "库存预占请求", required = true) @Valid @RequestBody InventoryReservationRequest request) {
        InventoryReservationResponse reservation = inventoryService.reserveInventory(request);
        return ApiResult.success(reservation);
    }

    @Operation(summary = "确认预占", description = "确认预占并实际扣减库存")
    @PutMapping("/reservations/{reservationId}/confirm")
    public ApiResult<InventoryLogResponse> confirmReservation(
            @Parameter(description = "预占ID", required = true) @PathVariable("reservationId") Long reservationId) {
        InventoryLogResponse result = inventoryService.confirmReservation(reservationId);
        return ApiResult.success(result);
    }

    @Operation(summary = "释放预占", description = "释放预占的库存")
    @DeleteMapping("/reservations/{reservationId}")
    public ApiResult<Void> releaseReservation(
            @Parameter(description = "预占ID", required = true) @PathVariable("reservationId") Long reservationId) {
        inventoryService.releaseReservation(reservationId);
        return ApiResult.success();
    }

    @Operation(summary = "根据业务单号释放预占", description = "根据业务单号释放对应的预占")
    @DeleteMapping("/reservations/business/{businessNo}")
    public ApiResult<Void> releaseReservationByBusinessNo(
            @Parameter(description = "业务单号", required = true) @PathVariable("businessNo") String businessNo) {
        inventoryService.releaseReservationByBusinessNo(businessNo);
        return ApiResult.success();
    }

    @Operation(summary = "批量释放预占", description = "批量释放多个预占记录")
    @DeleteMapping("/reservations/batch")
    public ApiResult<Void> releaseReservations(
            @Parameter(description = "预占ID列表", required = true) @RequestParam List<Long> reservationIds) {
        inventoryService.releaseReservations(reservationIds);
        return ApiResult.success();
    }

    @Operation(summary = "获取商品预占列表", description = "获取指定商品的预占记录")
    @GetMapping("/reservations/products/{productId}")
    public ApiResult<List<InventoryReservationResponse>> getProductReservations(
            @Parameter(description = "商品ID", required = true) @PathVariable("productId") Long productId) {
        List<InventoryReservationResponse> reservations = inventoryService.getProductReservations(productId);
        return ApiResult.success(reservations);
    }

    @Operation(summary = "获取用户预占列表", description = "获取指定用户的预占记录")
    @GetMapping("/reservations/users/{userId}")
    public ApiResult<List<InventoryReservationResponse>> getUserReservations(
            @Parameter(description = "用户ID", required = true) @PathVariable("userId") Long userId) {
        List<InventoryReservationResponse> reservations = inventoryService.getUserReservations(userId);
        return ApiResult.success(reservations);
    }

    @Operation(summary = "获取库存操作日志", description = "分页获取商品的库存操作历史")
    @GetMapping("/logs/products/{productId}")
    public ApiResult<Page<InventoryLogResponse>> getInventoryLogs(
            @Parameter(description = "商品ID", required = true) @PathVariable("productId") Long productId,
            Pageable pageable) {
        Page<InventoryLogResponse> logs = inventoryService.getInventoryLogs(productId, pageable);
        return ApiResult.success(logs);
    }

    @Operation(summary = "根据业务单号获取库存日志", description = "根据业务单号获取相关的库存操作记录")
    @GetMapping("/logs/business/{businessNo}")
    public ApiResult<List<InventoryLogResponse>> getInventoryLogsByBusinessNo(
            @Parameter(description = "业务单号", required = true) @PathVariable("businessNo") String businessNo) {
        List<InventoryLogResponse> logs = inventoryService.getInventoryLogsByBusinessNo(businessNo);
        return ApiResult.success(logs);
    }

    @Operation(summary = "获取低库存商品", description = "获取库存低于预警阈值的商品列表")
    @GetMapping("/alerts/low-stock")
    public ApiResult<List<InventoryResponse>> getLowStockProducts() {
        List<InventoryResponse> products = inventoryService.getLowStockProducts();
        return ApiResult.success(products);
    }

    @Operation(summary = "获取缺货商品", description = "获取库存为0或负数的商品列表")
    @GetMapping("/alerts/out-of-stock")
    public ApiResult<List<InventoryResponse>> getOutOfStockProducts() {
        List<InventoryResponse> products = inventoryService.getOutOfStockProducts();
        return ApiResult.success(products);
    }

    @Operation(summary = "更新库存预警阈值", description = "批量更新商品的库存预警阈值")
    @PutMapping("/thresholds")
    public ApiResult<Void> updateLowStockThresholds(
            @Parameter(description = "商品ID列表", required = true) @RequestParam List<Long> productIds,
            @Parameter(description = "预警阈值", required = true) @RequestParam Integer threshold) {
        inventoryService.updateLowStockThresholds(productIds, threshold);
        return ApiResult.success();
    }

    @Operation(summary = "检查库存可用性", description = "检查指定商品的库存是否充足")
    @GetMapping("/check/products/{productId}")
    public ApiResult<Boolean> checkStockAvailability(
            @Parameter(description = "商品ID", required = true) @PathVariable("productId") Long productId,
            @Parameter(description = "需要数量", required = true) @RequestParam Integer requiredQuantity) {
        boolean available = inventoryService.checkStockAvailability(productId, requiredQuantity);
        return ApiResult.success(available);
    }

    @Operation(summary = "批量检查库存可用性", description = "批量检查多个商品的库存是否充足")
    @PostMapping("/check/batch")
    public ApiResult<Boolean> checkBatchStockAvailability(
            @Parameter(description = "商品ID列表", required = true) @RequestParam List<Long> productIds,
            @Parameter(description = "需要数量列表", required = true) @RequestParam List<Integer> requiredQuantities) {
        boolean available = inventoryService.checkBatchStockAvailability(productIds, requiredQuantities);
        return ApiResult.success(available);
    }

    @Operation(summary = "获取可用库存", description = "获取商品的可用库存（扣除预占后）")
    @GetMapping("/available/{productId}")
    public ApiResult<Integer> getAvailableStock(
            @Parameter(description = "商品ID", required = true) @PathVariable("productId") Long productId) {
        Integer availableStock = inventoryService.getAvailableStock(productId);
        return ApiResult.success(availableStock);
    }

    @Operation(summary = "获取预占库存", description = "获取商品的预占库存总量")
    @GetMapping("/reserved/{productId}")
    public ApiResult<Integer> getReservedStock(
            @Parameter(description = "商品ID", required = true) @PathVariable("productId") Long productId) {
        Integer reservedStock = inventoryService.getReservedStock(productId);
        return ApiResult.success(reservedStock);
    }

    @Operation(summary = "库存入库", description = "商品入库操作")
    @PostMapping("/stock-in/{productId}")
    public ApiResult<InventoryLogResponse> stockIn(
            @Parameter(description = "商品ID", required = true) @PathVariable("productId") Long productId,
            @Parameter(description = "入库数量", required = true) @RequestParam Integer quantity,
            @Parameter(description = "业务单号") @RequestParam(required = false) String businessNo,
            @Parameter(description = "业务类型") @RequestParam(defaultValue = "PURCHASE") InventoryLog.BusinessType businessType,
            @Parameter(description = "操作备注") @RequestParam(required = false) String remark,
            @Parameter(description = "操作人ID") @RequestParam(required = false) Long operatorId,
            @Parameter(description = "操作人姓名") @RequestParam(required = false) String operatorName) {
        
        if (businessNo == null) {
            businessNo = "IN-" + System.currentTimeMillis();
        }
        
        InventoryLogResponse result = inventoryService.stockIn(productId, quantity, businessNo, 
                                                             businessType, remark, operatorId, operatorName);
        return ApiResult.success(result);
    }

    @Operation(summary = "库存出库", description = "商品出库操作")
    @PostMapping("/stock-out/{productId}")
    public ApiResult<InventoryLogResponse> stockOut(
            @Parameter(description = "商品ID", required = true) @PathVariable("productId") Long productId,
            @Parameter(description = "出库数量", required = true) @RequestParam Integer quantity,
            @Parameter(description = "业务单号") @RequestParam(required = false) String businessNo,
            @Parameter(description = "业务类型") @RequestParam(defaultValue = "SALE") InventoryLog.BusinessType businessType,
            @Parameter(description = "操作备注") @RequestParam(required = false) String remark,
            @Parameter(description = "操作人ID") @RequestParam(required = false) Long operatorId,
            @Parameter(description = "操作人姓名") @RequestParam(required = false) String operatorName) {
        
        if (businessNo == null) {
            businessNo = "OUT-" + System.currentTimeMillis();
        }
        
        InventoryLogResponse result = inventoryService.stockOut(productId, quantity, businessNo, 
                                                              businessType, remark, operatorId, operatorName);
        return ApiResult.success(result);
    }

    @Operation(summary = "库存调整", description = "调整商品库存到指定数量")
    @PostMapping("/adjust/{productId}")
    public ApiResult<InventoryLogResponse> adjustStock(
            @Parameter(description = "商品ID", required = true) @PathVariable("productId") Long productId,
            @Parameter(description = "目标库存数量", required = true) @RequestParam Integer targetQuantity,
            @Parameter(description = "调整备注") @RequestParam(required = false) String remark,
            @Parameter(description = "操作人ID") @RequestParam(required = false) Long operatorId,
            @Parameter(description = "操作人姓名") @RequestParam(required = false) String operatorName) {
        
        InventoryLogResponse result = inventoryService.adjustStock(productId, targetQuantity, remark, 
                                                                 operatorId, operatorName);
        return ApiResult.success(result);
    }

    @Operation(summary = "处理过期预占", description = "处理所有过期的预占记录")
    @PostMapping("/maintenance/expired-reservations")
    public ApiResult<Integer> processExpiredReservations() {
        int processedCount = inventoryService.processExpiredReservations();
        return ApiResult.success(processedCount);
    }

    @Operation(summary = "清理历史数据", description = "清理指定天数之前的历史数据")
    @DeleteMapping("/maintenance/cleanup")
    public ApiResult<Integer> cleanupHistoricalData(
            @Parameter(description = "保留天数", required = true) @RequestParam Integer daysToKeep) {
        int cleanedCount = inventoryService.cleanupHistoricalData(daysToKeep);
        return ApiResult.success(cleanedCount);
    }
}