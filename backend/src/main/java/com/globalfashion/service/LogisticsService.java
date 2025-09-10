package com.globalfashion.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.globalfashion.dto.request.CalculateShippingFeeRequest;
import com.globalfashion.dto.request.CreateLogisticsOrderRequest;
import com.globalfashion.dto.request.CreateLogisticsProviderRequest;
import com.globalfashion.dto.response.DeliveryProgressResponse;
import com.globalfashion.dto.response.LogisticsOrderResponse;
import com.globalfashion.dto.response.LogisticsProviderResponse;
import com.globalfashion.entity.DeliveryProgress.ProgressStatus;
import com.globalfashion.entity.LogisticsOrder.DeliveryStatus;

/**
 * 物流服务接口
 *
 * @author GlobalFashion
 */
public interface LogisticsService {

    // ==================== 物流公司管理 ====================
    /**
     * 创建物流公司
     */
    LogisticsProviderResponse createProvider(CreateLogisticsProviderRequest request);

    /**
     * 获取物流公司详情
     */
    LogisticsProviderResponse getProvider(Long id);

    /**
     * 分页查询物流公司
     */
    Page<LogisticsProviderResponse> getProviders(Pageable pageable);

    /**
     * 获取所有启用的物流公司
     */
    List<LogisticsProviderResponse> getActiveProviders();

    /**
     * 更新物流公司状态
     */
    void updateProviderStatus(Long id, Boolean isActive);

    // ==================== 物流订单管理 ====================
    /**
     * 创建物流订单
     */
    LogisticsOrderResponse createLogisticsOrder(CreateLogisticsOrderRequest request);

    /**
     * 获取物流订单详情
     */
    LogisticsOrderResponse getLogisticsOrder(Long id);

    /**
     * 根据订单ID获取物流订单
     */
    LogisticsOrderResponse getLogisticsOrderByOrderId(Long orderId);

    /**
     * 根据物流单号查询
     */
    LogisticsOrderResponse getLogisticsOrderByTrackingNumber(String trackingNumber);

    /**
     * 更新配送状态
     */
    void updateDeliveryStatus(Long id, DeliveryStatus status);

    /**
     * 分页查询物流订单
     */
    Page<LogisticsOrderResponse> getLogisticsOrders(Pageable pageable);

    // ==================== 配送进度管理 ====================
    /**
     * 添加配送进度记录
     */
    void addDeliveryProgress(Long logisticsOrderId, ProgressStatus status, String description, String location);

    /**
     * 获取物流订单的配送进度
     */
    List<DeliveryProgressResponse> getDeliveryProgress(Long logisticsOrderId);

    // ==================== 运费计算 ====================
    /**
     * 计算运费
     */
    BigDecimal calculateShippingFee(CalculateShippingFeeRequest request);

    /**
     * 获取推荐的物流公司
     */
    List<LogisticsProviderResponse> getRecommendedProviders(String destinationCode, BigDecimal packageWeight);
}
