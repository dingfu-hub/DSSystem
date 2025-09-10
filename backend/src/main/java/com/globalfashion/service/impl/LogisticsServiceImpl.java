package com.globalfashion.service.impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.globalfashion.common.exception.DataNotFoundException;
import com.globalfashion.dto.request.CalculateShippingFeeRequest;
import com.globalfashion.dto.request.CreateLogisticsOrderRequest;
import com.globalfashion.dto.request.CreateLogisticsProviderRequest;
import com.globalfashion.dto.response.DeliveryProgressResponse;
import com.globalfashion.dto.response.LogisticsOrderResponse;
import com.globalfashion.dto.response.LogisticsProviderResponse;
import com.globalfashion.entity.DeliveryProgress;
import com.globalfashion.entity.DeliveryProgress.ProgressStatus;
import com.globalfashion.entity.LogisticsOrder;
import com.globalfashion.entity.LogisticsOrder.DeliveryStatus;
import com.globalfashion.entity.LogisticsProvider;
import com.globalfashion.entity.ShippingFee;
import com.globalfashion.repository.DeliveryProgressRepository;
import com.globalfashion.repository.LogisticsOrderRepository;
import com.globalfashion.repository.LogisticsProviderRepository;
import com.globalfashion.repository.ShippingFeeRepository;
import com.globalfashion.service.LogisticsService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 物流服务实现类
 *
 * @author GlobalFashion
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LogisticsServiceImpl implements LogisticsService {

    private final LogisticsProviderRepository providerRepository;
    private final LogisticsOrderRepository orderRepository;
    private final DeliveryProgressRepository progressRepository;
    private final ShippingFeeRepository feeRepository;

    @Override
    @Transactional
    public LogisticsProviderResponse createProvider(CreateLogisticsProviderRequest request) {
        // 检查代码是否已存在
        if (providerRepository.findByCode(request.getCode()).isPresent()) {
            throw new IllegalArgumentException("物流公司代码已存在: " + request.getCode());
        }

        LogisticsProvider provider = new LogisticsProvider();
        BeanUtils.copyProperties(request, provider);
        provider.setIsActive(true);

        LogisticsProvider saved = providerRepository.save(provider);
        log.info("创建物流公司成功: {}", saved.getName());

        return convertToProviderResponse(saved);
    }

    @Override
    public LogisticsProviderResponse getProvider(Long id) {
        LogisticsProvider provider = providerRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("物流公司", id));
        return convertToProviderResponse(provider);
    }

    @Override
    public Page<LogisticsProviderResponse> getProviders(Pageable pageable) {
        return providerRepository.findAll(pageable)
                .map(this::convertToProviderResponse);
    }

    @Override
    public List<LogisticsProviderResponse> getActiveProviders() {
        return providerRepository.findByIsActiveTrueOrderByPriorityAsc()
                .stream()
                .map(this::convertToProviderResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateProviderStatus(Long id, Boolean isActive) {
        LogisticsProvider provider = providerRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("物流公司", id));

        provider.setIsActive(isActive);
        providerRepository.save(provider);

        log.info("更新物流公司状态: {} -> {}", provider.getName(), isActive);
    }

    @Override
    @Transactional
    public LogisticsOrderResponse createLogisticsOrder(CreateLogisticsOrderRequest request) {
        // 验证物流公司
        LogisticsProvider provider = providerRepository.findById(request.getProviderId())
                .orElseThrow(() -> new DataNotFoundException("物流公司", request.getProviderId()));

        if (!provider.getIsActive()) {
            throw new IllegalArgumentException("物流公司已停用: " + provider.getName());
        }

        // 生成物流订单号
        String orderNumber = generateLogisticsOrderNumber();

        LogisticsOrder order = new LogisticsOrder();
        BeanUtils.copyProperties(request, order);
        order.setLogisticsOrderNumber(orderNumber);
        order.setDeliveryStatus(DeliveryStatus.PENDING);

        LogisticsOrder saved = orderRepository.save(order);

        // 添加初始进度记录
        addDeliveryProgress(saved.getId(), ProgressStatus.ORDER_PLACED,
                "物流订单已创建，等待发货", null);

        log.info("创建物流订单成功: {}", saved.getLogisticsOrderNumber());

        return convertToOrderResponse(saved, provider);
    }

    @Override
    public LogisticsOrderResponse getLogisticsOrder(Long id) {
        LogisticsOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("物流订单", id));

        LogisticsProvider provider = providerRepository.findById(order.getProviderId())
                .orElse(null);

        return convertToOrderResponse(order, provider);
    }

    @Override
    public LogisticsOrderResponse getLogisticsOrderByOrderId(Long orderId) {
        LogisticsOrder order = orderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new DataNotFoundException("物流订单", orderId));

        LogisticsProvider provider = providerRepository.findById(order.getProviderId())
                .orElse(null);

        return convertToOrderResponse(order, provider);
    }

    @Override
    public LogisticsOrderResponse getLogisticsOrderByTrackingNumber(String trackingNumber) {
        LogisticsOrder order = orderRepository.findByTrackingNumber(trackingNumber)
                .orElseThrow(() -> new DataNotFoundException("物流订单", trackingNumber));

        LogisticsProvider provider = providerRepository.findById(order.getProviderId())
                .orElse(null);

        return convertToOrderResponse(order, provider);
    }

    @Override
    @Transactional
    public void updateDeliveryStatus(Long id, DeliveryStatus status) {
        LogisticsOrder order = orderRepository.findById(id)
                .orElseThrow(() -> new DataNotFoundException("物流订单", id));

        DeliveryStatus oldStatus = order.getDeliveryStatus();
        order.setDeliveryStatus(status);

        // 更新实际送达时间
        if (status == DeliveryStatus.DELIVERED) {
            order.setActualDeliveryTime(LocalDateTime.now());
        }

        orderRepository.save(order);

        // 添加状态变更进度记录
        String description = String.format("配送状态从 %s 更新为 %s",
                oldStatus.getDescription(), status.getDescription());
        addDeliveryProgress(id, mapDeliveryStatusToProgress(status), description, null);

        log.info("更新物流订单状态: {} -> {}", order.getLogisticsOrderNumber(), status);
    }

    @Override
    public Page<LogisticsOrderResponse> getLogisticsOrders(Pageable pageable) {
        return orderRepository.findAll(pageable)
                .map(order -> {
                    LogisticsProvider provider = providerRepository.findById(order.getProviderId())
                            .orElse(null);
                    return convertToOrderResponse(order, provider);
                });
    }

    @Override
    @Transactional
    public void addDeliveryProgress(Long logisticsOrderId, ProgressStatus status,
            String description, String location) {
        DeliveryProgress progress = new DeliveryProgress();
        progress.setLogisticsOrderId(logisticsOrderId);
        progress.setProgressStatus(status);
        progress.setProgressDescription(description);
        progress.setProgressTime(LocalDateTime.now());
        progress.setLocation(location);
        progress.setIsKeyNode(isKeyProgressStatus(status));

        progressRepository.save(progress);

        log.debug("添加配送进度: {} - {}", status, description);
    }

    @Override
    public List<DeliveryProgressResponse> getDeliveryProgress(Long logisticsOrderId) {
        return progressRepository.findByLogisticsOrderIdOrderByProgressTimeDesc(logisticsOrderId)
                .stream()
                .map(this::convertToProgressResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal calculateShippingFee(CalculateShippingFeeRequest request) {
        // 查找对应的运费规则
        ShippingFee shippingFee = feeRepository
                .findByProviderIdAndRegionCodeAndIsActiveTrue(request.getProviderId(), request.getDestinationCode())
                .orElse(feeRepository.findDefaultRuleByProviderId(request.getProviderId()).orElse(null));

        if (shippingFee == null) {
            throw new IllegalArgumentException("未找到对应的运费规则");
        }

        BigDecimal totalFee = shippingFee.getFirstWeightFee();

        // 如果包裹重量大于首重，计算续重费用
        if (request.getPackageWeight() != null && request.getPackageWeight().compareTo(BigDecimal.ONE) > 0) {
            BigDecimal additionalWeight = request.getPackageWeight().subtract(BigDecimal.ONE);
            BigDecimal additionalFee = additionalWeight.multiply(
                    shippingFee.getAdditionalWeightFee() != null
                    ? shippingFee.getAdditionalWeightFee() : BigDecimal.ZERO);
            totalFee = totalFee.add(additionalFee);
        }

        log.info("计算运费: 目标地区={}, 重量={}, 费用={}",
                request.getDestinationCode(), request.getPackageWeight(), totalFee);

        return totalFee;
    }

    @Override
    public List<LogisticsProviderResponse> getRecommendedProviders(String destinationCode, BigDecimal packageWeight) {
        // 简单实现：返回所有启用的物流公司，按优先级排序
        return getActiveProviders();
    }

    // ==================== 私有辅助方法 ====================
    private String generateLogisticsOrderNumber() {
        return "LO" + System.currentTimeMillis();
    }

    private ProgressStatus mapDeliveryStatusToProgress(DeliveryStatus deliveryStatus) {
        return switch (deliveryStatus) {
            case PENDING ->
                ProgressStatus.ORDER_PLACED;
            case SHIPPED ->
                ProgressStatus.PICKED_UP;
            case IN_TRANSIT ->
                ProgressStatus.IN_TRANSIT;
            case OUT_FOR_DELIVERY ->
                ProgressStatus.OUT_FOR_DELIVERY;
            case DELIVERED ->
                ProgressStatus.DELIVERED;
            case FAILED ->
                ProgressStatus.DELIVERY_FAILED;
            case RETURNED ->
                ProgressStatus.RETURNED;
            case CANCELLED ->
                ProgressStatus.CANCELLED;
        };
    }

    private boolean isKeyProgressStatus(ProgressStatus status) {
        return status == ProgressStatus.PICKED_UP
                || status == ProgressStatus.OUT_FOR_DELIVERY
                || status == ProgressStatus.DELIVERED;
    }

    private LogisticsProviderResponse convertToProviderResponse(LogisticsProvider provider) {
        LogisticsProviderResponse response = new LogisticsProviderResponse();
        BeanUtils.copyProperties(provider, response);
        return response;
    }

    private LogisticsOrderResponse convertToOrderResponse(LogisticsOrder order, LogisticsProvider provider) {
        LogisticsOrderResponse response = new LogisticsOrderResponse();
        BeanUtils.copyProperties(order, response);

        if (provider != null) {
            response.setProviderName(provider.getName());
        }

        response.setDeliveryStatusDescription(order.getDeliveryStatus().getDescription());
        return response;
    }

    private DeliveryProgressResponse convertToProgressResponse(DeliveryProgress progress) {
        DeliveryProgressResponse response = new DeliveryProgressResponse();
        BeanUtils.copyProperties(progress, response);
        response.setProgressStatusDescription(progress.getProgressStatus().getDescription());
        return response;
    }
}
