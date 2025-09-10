package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.dto.request.BatchInventoryOperationRequest;
import com.globalfashion.dto.request.InventoryOperationRequest;
import com.globalfashion.dto.request.InventoryReservationRequest;
import com.globalfashion.dto.response.InventoryLogResponse;
import com.globalfashion.dto.response.InventoryReservationResponse;
import com.globalfashion.dto.response.InventoryResponse;
import com.globalfashion.entity.InventoryLog;
import com.globalfashion.entity.InventoryReservation;
import com.globalfashion.entity.Product;
import com.globalfashion.common.exception.BusinessException;
import com.globalfashion.common.exception.DataNotFoundException;
import com.globalfashion.repository.InventoryLogRepository;
import com.globalfashion.repository.InventoryReservationRepository;
import com.globalfashion.repository.ProductRepository;
import com.globalfashion.service.InventoryService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 库存管理服务实现类
 *
 * @author GlobalFashion
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryServiceImpl implements InventoryService {

    private final ProductRepository productRepository;
    private final InventoryLogRepository inventoryLogRepository;
    private final InventoryReservationRepository inventoryReservationRepository;

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventory(Long productId) {
        Product product = getProductEntity(productId);
        return convertToInventoryResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getInventories(List<Long> productIds) {
        List<Product> products = productRepository.findAllById(productIds);
        return products.stream()
                .map(this::convertToInventoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public InventoryLogResponse executeInventoryOperation(InventoryOperationRequest request) {
        Product product = getProductEntity(request.getProductId());

        // 验证操作
        validateInventoryOperation(product, request);

        // 执行库存变更
        InventoryLog log = performInventoryOperation(product, request);

        return convertToInventoryLogResponse(log);
    }

    @Override
    @Transactional
    public List<InventoryLogResponse> executeBatchInventoryOperations(BatchInventoryOperationRequest request) {
        List<InventoryLogResponse> results = new ArrayList<>();

        for (InventoryOperationRequest operation : request.getOperations()) {
            try {
                InventoryLogResponse result = executeInventoryOperation(operation);
                results.add(result);
            } catch (Exception e) {
                log.error("批量库存操作失败 - 商品ID: {}, 错误: {}", operation.getProductId(), e.getMessage());
                // 创建失败记录
                InventoryLog failedLog = createFailedLog(operation, e.getMessage());
                results.add(convertToInventoryLogResponse(failedLog));
            }
        }

        return results;
    }

    @Override
    @Transactional
    public InventoryReservationResponse reserveInventory(InventoryReservationRequest request) {
        Product product = getProductEntity(request.getProductId());

        // 检查库存可用性
        if (!checkStockAvailability(request.getProductId(), request.getReservedQuantity())) {
            throw new BusinessException("库存不足，无法预占。当前可用库存: " + getAvailableStock(request.getProductId()));
        }

        // 检查是否已存在相同业务单号的预占
        if (inventoryReservationRepository.findByBusinessNo(request.getBusinessNo()).isPresent()) {
            throw new BusinessException("业务单号已存在预占记录: " + request.getBusinessNo());
        }

        // 创建预占记录
        InventoryReservation reservation = new InventoryReservation()
                .setProductId(request.getProductId())
                .setReservedQuantity(request.getReservedQuantity())
                .setBusinessNo(request.getBusinessNo())
                .setBusinessType(request.getBusinessType())
                .setStatus(InventoryReservation.ReservationStatus.ACTIVE)
                .setUserId(request.getUserId())
                .setUserName(request.getUserName())
                .setExpiredAt(request.getExpiredAt())
                .setRemark(request.getRemark());

        reservation = inventoryReservationRepository.save(reservation);

        // 记录预占日志
        InventoryLog inventoryLogEntry = createInventoryLog(product, InventoryLog.OperationType.RESERVE,
                -request.getReservedQuantity(), request.getBusinessNo(),
                InventoryLog.BusinessType.valueOf(request.getBusinessType().name()),
                null, request.getUserId(), request.getUserName(), request.getRemark());
        inventoryLogRepository.save(inventoryLogEntry);

        log.info("库存预占成功 - 商品ID: {}, 数量: {}, 业务单号: {}",
                request.getProductId(), request.getReservedQuantity(), request.getBusinessNo());

        return convertToInventoryReservationResponse(reservation);
    }

    @Override
    @Transactional
    public InventoryLogResponse confirmReservation(Long reservationId) {
        InventoryReservation reservation = getReservationEntity(reservationId);

        if (!reservation.isActive()) {
            throw new BusinessException("预占记录状态无效: " + reservation.getStatus().getDescription());
        }

        Product product = getProductEntity(reservation.getProductId());

        // 确认预占，实际扣减库存
        Integer quantityBefore = product.getStockQuantity();
        Integer newQuantity = quantityBefore - reservation.getReservedQuantity();

        if (newQuantity < 0) {
            throw new BusinessException("库存不足，无法确认预占。当前库存: " + quantityBefore);
        }

        // 更新商品库存
        product.setStockQuantity(newQuantity);
        productRepository.save(product);

        // 更新预占状态
        reservation.confirm();
        inventoryReservationRepository.save(reservation);

        // 创建出库日志
        InventoryLog inventoryLogEntry = createInventoryLog(product, InventoryLog.OperationType.OUT,
                -reservation.getReservedQuantity(), reservation.getBusinessNo(),
                InventoryLog.BusinessType.valueOf(reservation.getBusinessType().name()),
                null, reservation.getUserId(), reservation.getUserName(),
                "确认预占，实际扣减库存");
        inventoryLogEntry.setQuantityBefore(quantityBefore);
        inventoryLogEntry.setQuantityAfter(newQuantity);
        inventoryLogEntry = inventoryLogRepository.save(inventoryLogEntry);

        log.info("预占确认成功 - 预占ID: {}, 商品ID: {}, 扣减数量: {}",
                reservationId, reservation.getProductId(), reservation.getReservedQuantity());

        return convertToInventoryLogResponse(inventoryLogEntry);
    }

    @Override
    @Transactional
    public void releaseReservation(Long reservationId) {
        InventoryReservation reservation = getReservationEntity(reservationId);

        if (!reservation.isActive()) {
            throw new BusinessException("预占记录状态无效: " + reservation.getStatus().getDescription());
        }

        // 更新预占状态
        reservation.release();
        inventoryReservationRepository.save(reservation);

        // 记录释放日志
        Product product = getProductEntity(reservation.getProductId());
        InventoryLog inventoryLogEntry = createInventoryLog(product, InventoryLog.OperationType.RELEASE,
                reservation.getReservedQuantity(), reservation.getBusinessNo(),
                InventoryLog.BusinessType.valueOf(reservation.getBusinessType().name()),
                null, reservation.getUserId(), reservation.getUserName(),
                "释放预占库存");
        inventoryLogRepository.save(inventoryLogEntry);

        log.info("预占释放成功 - 预占ID: {}, 商品ID: {}, 释放数量: {}",
                reservationId, reservation.getProductId(), reservation.getReservedQuantity());
    }

    @Override
    @Transactional
    public void releaseReservationByBusinessNo(String businessNo) {
        InventoryReservation reservation = inventoryReservationRepository.findByBusinessNo(businessNo)
                .orElseThrow(() -> new DataNotFoundException("未找到业务单号对应的预占记录: " + businessNo));

        releaseReservation(reservation.getId());
    }

    @Override
    @Transactional
    public void releaseReservations(List<Long> reservationIds) {
        for (Long reservationId : reservationIds) {
            try {
                releaseReservation(reservationId);
            } catch (Exception e) {
                log.error("释放预占失败 - 预占ID: {}, 错误: {}", reservationId, e.getMessage());
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryReservationResponse> getProductReservations(Long productId) {
        List<InventoryReservation> reservations = inventoryReservationRepository.findActiveByProductId(productId);
        return reservations.stream()
                .map(this::convertToInventoryReservationResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryReservationResponse> getUserReservations(Long userId) {
        List<InventoryReservation> reservations = inventoryReservationRepository.findActiveByUserId(userId);
        return reservations.stream()
                .map(this::convertToInventoryReservationResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventoryLogResponse> getInventoryLogs(Long productId, Pageable pageable) {
        Page<InventoryLog> logs = inventoryLogRepository.findByProductIdOrderByCreatedAtDesc(productId, pageable);
        return logs.map(this::convertToInventoryLogResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryLogResponse> getInventoryLogsByBusinessNo(String businessNo) {
        List<InventoryLog> logs = inventoryLogRepository.findByBusinessNo(businessNo);
        return logs.stream()
                .map(this::convertToInventoryLogResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStockProducts() {
        // 这里需要根据实际需求实现，可能需要在Product表中添加lowStockThreshold字段
        // 暂时返回空列表，具体实现需要根据业务需求调整
        return new ArrayList<>();
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryResponse> getOutOfStockProducts() {
        List<Product> products = productRepository.findByStockQuantityLessThanEqual(0);
        return products.stream()
                .map(this::convertToInventoryResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateLowStockThresholds(List<Long> productIds, Integer threshold) {
        // 这个方法需要Product实体支持lowStockThreshold字段
        // 暂时留空，等Product实体完善后实现
        log.info("批量更新库存预警阈值 - 商品数量: {}, 阈值: {}", productIds.size(), threshold);
    }

    @Override
    @Transactional
    public int processExpiredReservations() {
        LocalDateTime now = LocalDateTime.now();
        int count = inventoryReservationRepository.markExpiredReservations(now);

        if (count > 0) {
            log.info("处理过期预占记录 - 数量: {}", count);
        }

        return count;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkStockAvailability(Long productId, Integer requiredQuantity) {
        Integer availableStock = getAvailableStock(productId);
        return availableStock >= requiredQuantity;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkBatchStockAvailability(List<Long> productIds, List<Integer> requiredQuantities) {
        if (productIds.size() != requiredQuantities.size()) {
            throw new IllegalArgumentException("商品ID列表和需求数量列表长度不匹配");
        }

        for (int i = 0; i < productIds.size(); i++) {
            if (!checkStockAvailability(productIds.get(i), requiredQuantities.get(i))) {
                return false;
            }
        }

        return true;
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getAvailableStock(Long productId) {
        Product product = getProductEntity(productId);
        Integer reservedStock = getReservedStock(productId);
        return Math.max(0, product.getStockQuantity() - reservedStock);
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getReservedStock(Long productId) {
        return inventoryReservationRepository.sumReservedQuantityByProductId(productId);
    }

    @Override
    @Transactional
    public InventoryLogResponse stockIn(Long productId, Integer quantity, String businessNo,
            InventoryLog.BusinessType businessType, String remark,
            Long operatorId, String operatorName) {
        InventoryOperationRequest request = new InventoryOperationRequest()
                .setProductId(productId)
                .setOperationType(InventoryLog.OperationType.IN)
                .setQuantityChange(quantity)
                .setBusinessNo(businessNo)
                .setBusinessType(businessType)
                .setOperatorId(operatorId)
                .setOperatorName(operatorName)
                .setRemark(remark);

        return executeInventoryOperation(request);
    }

    @Override
    @Transactional
    public InventoryLogResponse stockOut(Long productId, Integer quantity, String businessNo,
            InventoryLog.BusinessType businessType, String remark,
            Long operatorId, String operatorName) {
        InventoryOperationRequest request = new InventoryOperationRequest()
                .setProductId(productId)
                .setOperationType(InventoryLog.OperationType.OUT)
                .setQuantityChange(-Math.abs(quantity))
                .setBusinessNo(businessNo)
                .setBusinessType(businessType)
                .setOperatorId(operatorId)
                .setOperatorName(operatorName)
                .setRemark(remark);

        return executeInventoryOperation(request);
    }

    @Override
    @Transactional
    public InventoryLogResponse adjustStock(Long productId, Integer targetQuantity, String remark,
            Long operatorId, String operatorName) {
        Product product = getProductEntity(productId);
        Integer currentQuantity = product.getStockQuantity();
        Integer quantityChange = targetQuantity - currentQuantity;

        if (quantityChange == 0) {
            throw new BusinessException("目标库存与当前库存相同，无需调整");
        }

        InventoryOperationRequest request = new InventoryOperationRequest()
                .setProductId(productId)
                .setOperationType(InventoryLog.OperationType.ADJUST)
                .setQuantityChange(quantityChange)
                .setBusinessNo("ADJ-" + System.currentTimeMillis())
                .setBusinessType(InventoryLog.BusinessType.ADJUSTMENT)
                .setOperatorId(operatorId)
                .setOperatorName(operatorName)
                .setRemark(remark);

        return executeInventoryOperation(request);
    }

    @Override
    @Transactional
    public int cleanupHistoricalData(int daysToKeep) {
        LocalDateTime thresholdTime = LocalDateTime.now().minusDays(daysToKeep);
        return inventoryReservationRepository.deleteExpiredReservations(thresholdTime);
    }

    // 私有辅助方法
    private Product getProductEntity(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new DataNotFoundException("商品不存在: " + productId));
    }

    private InventoryReservation getReservationEntity(Long reservationId) {
        return inventoryReservationRepository.findById(reservationId)
                .orElseThrow(() -> new DataNotFoundException("预占记录不存在: " + reservationId));
    }

    private void validateInventoryOperation(Product product, InventoryOperationRequest request) {
        if (!product.getIsActive()) {
            throw new BusinessException("商品已停用，无法执行库存操作");
        }

        // 对于出库操作，检查库存是否充足
        if (request.getQuantityChange() < 0) {
            Integer availableStock = getAvailableStock(request.getProductId());
            if (availableStock < Math.abs(request.getQuantityChange())) {
                throw new BusinessException("可用库存不足。当前可用库存: " + availableStock
                        + ", 需要: " + Math.abs(request.getQuantityChange()));
            }
        }
    }

    private InventoryLog performInventoryOperation(Product product, InventoryOperationRequest request) {
        Integer quantityBefore = product.getStockQuantity();
        Integer newQuantity = quantityBefore + request.getQuantityChange();

        if (newQuantity < 0) {
            throw new BusinessException("操作后库存不能为负数。当前库存: " + quantityBefore
                    + ", 变化量: " + request.getQuantityChange());
        }

        // 更新商品库存
        product.setStockQuantity(newQuantity);
        productRepository.save(product);

        // 创建库存日志
        InventoryLog inventoryLogEntry = createInventoryLog(product, request.getOperationType(),
                request.getQuantityChange(), request.getBusinessNo(),
                request.getBusinessType(), request.getUnitPrice(),
                request.getOperatorId(), request.getOperatorName(),
                request.getRemark());
        inventoryLogEntry.setQuantityBefore(quantityBefore);
        inventoryLogEntry.setQuantityAfter(newQuantity);

        return inventoryLogRepository.save(inventoryLogEntry);
    }

    private InventoryLog createInventoryLog(Product product, InventoryLog.OperationType operationType,
            Integer quantityChange, String businessNo,
            InventoryLog.BusinessType businessType, BigDecimal unitPrice,
            Long operatorId, String operatorName, String remark) {
        InventoryLog inventoryLogEntry = new InventoryLog()
                .setProductId(product.getId())
                .setOperationType(operationType)
                .setQuantityChange(quantityChange)
                .setBusinessNo(businessNo)
                .setBusinessType(businessType)
                .setUnitPrice(unitPrice)
                .setOperatorId(operatorId)
                .setOperatorName(operatorName)
                .setRemark(remark)
                .setIsSuccessful(true);

        // 计算金额
        if (unitPrice != null) {
            inventoryLogEntry.setAmount(unitPrice.multiply(BigDecimal.valueOf(Math.abs(quantityChange))));
        }

        return inventoryLogEntry;
    }

    private InventoryLog createFailedLog(InventoryOperationRequest request, String failureReason) {
        InventoryLog inventoryLogEntry = new InventoryLog()
                .setProductId(request.getProductId())
                .setOperationType(request.getOperationType())
                .setQuantityChange(request.getQuantityChange())
                .setBusinessNo(request.getBusinessNo())
                .setBusinessType(request.getBusinessType())
                .setUnitPrice(request.getUnitPrice())
                .setOperatorId(request.getOperatorId())
                .setOperatorName(request.getOperatorName())
                .setRemark(request.getRemark())
                .setIsSuccessful(false)
                .setFailureReason(failureReason);

        return inventoryLogRepository.save(inventoryLogEntry);
    }

    private InventoryResponse convertToInventoryResponse(Product product) {
        InventoryResponse response = new InventoryResponse()
                .setProductId(product.getId())
                .setProductSku(product.getSku())
                .setProductName(product.getName())
                .setCurrentStock(product.getStockQuantity())
                .setReservedStock(getReservedStock(product.getId()))
                .setLastUpdated(product.getUpdatedAt());

        response.setAvailableStock(response.getCurrentStock() - response.getReservedStock());
        response.calculateStatus();

        return response;
    }

    private InventoryLogResponse convertToInventoryLogResponse(InventoryLog inventoryLogEntry) {
        InventoryLogResponse response = new InventoryLogResponse();
        BeanUtils.copyProperties(inventoryLogEntry, response);

        if (inventoryLogEntry.getProduct() != null) {
            response.setProductSku(inventoryLogEntry.getProduct().getSku());
            response.setProductName(inventoryLogEntry.getProduct().getName());
        }

        response.setOperationTypeDescription();
        response.setBusinessTypeDescription();

        return response;
    }

    private InventoryReservationResponse convertToInventoryReservationResponse(InventoryReservation reservation) {
        InventoryReservationResponse response = new InventoryReservationResponse();
        BeanUtils.copyProperties(reservation, response);

        if (reservation.getProduct() != null) {
            response.setProductSku(reservation.getProduct().getSku());
            response.setProductName(reservation.getProduct().getName());
        }

        response.setBusinessTypeDescription();
        response.setStatusDescription();
        response.calculateStatus();

        return response;
    }
}
