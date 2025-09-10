package com.globalfashion.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.request.BatchInventoryOperationRequest;
import com.globalfashion.dto.request.InventoryOperationRequest;
import com.globalfashion.dto.request.InventoryReservationRequest;
import com.globalfashion.dto.response.InventoryLogResponse;
import com.globalfashion.dto.response.InventoryReservationResponse;
import com.globalfashion.dto.response.InventoryResponse;
import com.globalfashion.entity.InventoryLog;
import com.globalfashion.entity.InventoryReservation;

/**
 * 库存管理服务接口
 *
 * @author GlobalFashion
 */
public interface InventoryService {

    /**
     * 获取商品库存信息
     */
    InventoryResponse getInventory(Long productId);

    /**
     * 批量获取商品库存信息
     */
    List<InventoryResponse> getInventories(List<Long> productIds);

    /**
     * 执行库存操作
     */
    InventoryLogResponse executeInventoryOperation(InventoryOperationRequest request);

    /**
     * 批量执行库存操作
     */
    List<InventoryLogResponse> executeBatchInventoryOperations(BatchInventoryOperationRequest request);

    /**
     * 库存预占
     */
    InventoryReservationResponse reserveInventory(InventoryReservationRequest request);

    /**
     * 确认预占（转为实际扣减）
     */
    InventoryLogResponse confirmReservation(Long reservationId);

    /**
     * 释放预占
     */
    void releaseReservation(Long reservationId);

    /**
     * 根据业务单号释放预占
     */
    void releaseReservationByBusinessNo(String businessNo);

    /**
     * 批量释放预占
     */
    void releaseReservations(List<Long> reservationIds);

    /**
     * 获取商品的预占列表
     */
    List<InventoryReservationResponse> getProductReservations(Long productId);

    /**
     * 获取用户的预占列表
     */
    List<InventoryReservationResponse> getUserReservations(Long userId);

    /**
     * 获取库存操作日志（分页）
     */
    Page<InventoryLogResponse> getInventoryLogs(Long productId, Pageable pageable);

    /**
     * 根据业务单号获取库存日志
     */
    List<InventoryLogResponse> getInventoryLogsByBusinessNo(String businessNo);

    /**
     * 获取低库存商品列表
     */
    List<InventoryResponse> getLowStockProducts();

    /**
     * 获取缺货商品列表
     */
    List<InventoryResponse> getOutOfStockProducts();

    /**
     * 批量更新库存预警阈值
     */
    void updateLowStockThresholds(List<Long> productIds, Integer threshold);

    /**
     * 处理过期的预占记录
     */
    int processExpiredReservations();

    /**
     * 检查库存是否充足
     */
    boolean checkStockAvailability(Long productId, Integer requiredQuantity);

    /**
     * 检查批量库存是否充足
     */
    boolean checkBatchStockAvailability(List<Long> productIds, List<Integer> requiredQuantities);

    /**
     * 获取商品的可用库存（扣除预占）
     */
    Integer getAvailableStock(Long productId);

    /**
     * 获取商品的预占库存总量
     */
    Integer getReservedStock(Long productId);

    /**
     * 库存入库
     */
    InventoryLogResponse stockIn(Long productId, Integer quantity, String businessNo, 
                               InventoryLog.BusinessType businessType, String remark,
                               Long operatorId, String operatorName);

    /**
     * 库存出库
     */
    InventoryLogResponse stockOut(Long productId, Integer quantity, String businessNo, 
                                InventoryLog.BusinessType businessType, String remark,
                                Long operatorId, String operatorName);

    /**
     * 库存调整
     */
    InventoryLogResponse adjustStock(Long productId, Integer targetQuantity, String remark,
                                   Long operatorId, String operatorName);

    /**
     * 清理历史数据
     */
    int cleanupHistoricalData(int daysToKeep);
}