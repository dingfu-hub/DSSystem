package com.globalfashion.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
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

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.OrderCreateRequest;
import com.globalfashion.dto.request.OrderUpdateRequest;
import com.globalfashion.dto.response.OrderResponse;
import com.globalfashion.dto.response.PageResponse;
import com.globalfashion.entity.Order.OrderStatus;
import com.globalfashion.entity.Order.PaymentStatus;
import com.globalfashion.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * 订单控制器
 *
 * @author GlobalFashion
 */
@Tag(name = "订单管理", description = "订单相关操作接口")
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    /**
     * 创建订单
     */
    @Operation(summary = "创建订单", description = "用户创建新订单")
    @PostMapping
    public ApiResult<OrderResponse> createOrder(
            @Valid @RequestBody OrderCreateRequest request,
            Authentication authentication) {

        // 从认证信息中获取用户ID（这里简化处理，实际应该从Security Context获取）
        Long userId = getCurrentUserId(authentication);

        OrderResponse order = orderService.createOrder(userId, request);
        return ApiResult.success("订单创建成功", order);
    }

    /**
     * 根据ID获取订单详情
     */
    @Operation(summary = "获取订单详情", description = "根据订单ID获取订单详细信息")
    @GetMapping("/{id}")
    public ApiResult<OrderResponse> getOrderById(
            @Parameter(description = "订单ID") @PathVariable Long id,
            Authentication authentication) {

        // 检查订单是否属于当前用户（普通用户只能查看自己的订单）
        Long userId = getCurrentUserId(authentication);
        if (!isAdmin(authentication) && !orderService.isOrderBelongsToUser(id, userId)) {
            return ApiResult.forbidden("无权限访问该订单");
        }

        OrderResponse order = orderService.getOrderById(id);
        return ApiResult.success(order);
    }

    /**
     * 根据订单号获取订单详情
     */
    @Operation(summary = "根据订单号获取订单", description = "根据订单号获取订单详细信息")
    @GetMapping("/number/{orderNumber}")
    public ApiResult<OrderResponse> getOrderByNumber(
            @Parameter(description = "订单号") @PathVariable String orderNumber,
            Authentication authentication) {

        OrderResponse order = orderService.getOrderByNumber(orderNumber);

        // 检查订单是否属于当前用户
        Long userId = getCurrentUserId(authentication);
        if (!isAdmin(authentication) && !order.getUserId().equals(userId)) {
            return ApiResult.forbidden("无权限访问该订单");
        }

        return ApiResult.success(order);
    }

    /**
     * 更新订单
     */
    @Operation(summary = "更新订单", description = "更新订单信息（管理员操作）")
    @PutMapping("/{id}")
    public ApiResult<OrderResponse> updateOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @Valid @RequestBody OrderUpdateRequest request,
            Authentication authentication) {

        // 只有管理员可以更新订单
        if (!isAdmin(authentication)) {
            return ApiResult.forbidden("无权限操作");
        }

        OrderResponse order = orderService.updateOrder(id, request);
        return ApiResult.success("订单更新成功", order);
    }

    /**
     * 取消订单
     */
    @Operation(summary = "取消订单", description = "取消指定订单")
    @PostMapping("/{id}/cancel")
    public ApiResult<OrderResponse> cancelOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @RequestParam(required = false) String reason,
            Authentication authentication) {

        // 检查权限：用户只能取消自己的订单
        Long userId = getCurrentUserId(authentication);
        if (!isAdmin(authentication) && !orderService.isOrderBelongsToUser(id, userId)) {
            return ApiResult.forbidden("无权限操作");
        }

        OrderResponse order = orderService.cancelOrder(id, reason);
        return ApiResult.success("订单取消成功", order);
    }

    /**
     * 支付订单
     */
    @Operation(summary = "支付订单", description = "确认订单支付状态")
    @PostMapping("/{id}/pay")
    public ApiResult<OrderResponse> payOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @RequestParam String paymentMethod,
            @RequestParam String transactionId,
            Authentication authentication) {

        // 检查权限：用户只能支付自己的订单
        Long userId = getCurrentUserId(authentication);
        if (!isAdmin(authentication) && !orderService.isOrderBelongsToUser(id, userId)) {
            return ApiResult.forbidden("无权限操作");
        }

        OrderResponse order = orderService.payOrder(id, paymentMethod, transactionId);
        return ApiResult.success("订单支付成功", order);
    }

    /**
     * 发货
     */
    @Operation(summary = "订单发货", description = "更新订单发货信息（管理员操作）")
    @PostMapping("/{id}/ship")
    public ApiResult<OrderResponse> shipOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            @RequestParam String shippingCompany,
            @RequestParam String trackingNumber,
            Authentication authentication) {

        // 只有管理员可以发货
        if (!isAdmin(authentication)) {
            return ApiResult.forbidden("无权限操作");
        }

        OrderResponse order = orderService.shipOrder(id, shippingCompany, trackingNumber);
        return ApiResult.success("订单发货成功", order);
    }

    /**
     * 确认收货
     */
    @Operation(summary = "确认收货", description = "用户确认收货")
    @PostMapping("/{id}/confirm")
    public ApiResult<OrderResponse> confirmDelivery(
            @Parameter(description = "订单ID") @PathVariable Long id,
            Authentication authentication) {

        // 检查权限：用户只能确认自己的订单
        Long userId = getCurrentUserId(authentication);
        if (!isAdmin(authentication) && !orderService.isOrderBelongsToUser(id, userId)) {
            return ApiResult.forbidden("无权限操作");
        }

        OrderResponse order = orderService.confirmDelivery(id);
        return ApiResult.success("确认收货成功", order);
    }

    /**
     * 获取我的订单列表
     */
    @Operation(summary = "获取我的订单", description = "获取当前用户的订单列表")
    @GetMapping("/my")
    public ApiResult<PageResponse<OrderResponse>> getMyOrders(
            @RequestParam(required = false) OrderStatus status,
            @ModelAttribute @Valid com.globalfashion.common.response.PageRequest pageRequest,
            Authentication authentication) {

        Long userId = getCurrentUserId(authentication);
        Pageable pageable = PageRequest.of(pageRequest.getPage(), pageRequest.getSize());

        Page<OrderResponse> orders = orderService.getUserOrders(userId, status, pageable);
        PageResponse<OrderResponse> pageResponse = convertToPageResponse(orders);

        return ApiResult.success(pageResponse);
    }

    /**
     * 获取所有订单列表（管理员）
     */
    @Operation(summary = "获取所有订单", description = "获取所有订单列表（管理员功能）")
    @GetMapping("/admin/all")
    public ApiResult<PageResponse<OrderResponse>> getAllOrders(
            @ModelAttribute @Valid com.globalfashion.common.response.PageRequest pageRequest,
            Authentication authentication) {

        // 只有管理员可以查看所有订单
        if (!isAdmin(authentication)) {
            return ApiResult.forbidden("无权限操作");
        }

        Pageable pageable = PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        Page<OrderResponse> orders = orderService.getAllOrders(pageable);
        PageResponse<OrderResponse> pageResponse = convertToPageResponse(orders);

        return ApiResult.success(pageResponse);
    }

    /**
     * 搜索订单
     */
    @Operation(summary = "搜索订单", description = "根据条件搜索订单")
    @GetMapping("/search")
    public ApiResult<PageResponse<OrderResponse>> searchOrders(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) OrderStatus orderStatus,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(required = false) String keyword,
            @ModelAttribute @Valid com.globalfashion.common.response.PageRequest pageRequest,
            Authentication authentication) {

        // 普通用户只能搜索自己的订单
        Long currentUserId = getCurrentUserId(authentication);
        if (!isAdmin(authentication)) {
            userId = currentUserId;
        }

        Pageable pageable = PageRequest.of(pageRequest.getPage(), pageRequest.getSize());
        Page<OrderResponse> orders = orderService.searchOrders(userId, orderStatus, paymentStatus,
                startTime, endTime, keyword, pageable);
        PageResponse<OrderResponse> pageResponse = convertToPageResponse(orders);

        return ApiResult.success(pageResponse);
    }

    /**
     * 删除订单
     */
    @Operation(summary = "删除订单", description = "删除指定订单（管理员操作）")
    @DeleteMapping("/{id}")
    public ApiResult<String> deleteOrder(
            @Parameter(description = "订单ID") @PathVariable Long id,
            Authentication authentication) {

        // 只有管理员可以删除订单
        if (!isAdmin(authentication)) {
            return ApiResult.forbidden("无权限操作");
        }

        orderService.deleteOrder(id);
        return ApiResult.success("订单删除成功");
    }

    /**
     * 批量删除订单
     */
    @Operation(summary = "批量删除订单", description = "批量删除订单（管理员操作）")
    @DeleteMapping("/batch")
    public ApiResult<String> deleteOrders(
            @RequestBody List<Long> ids,
            Authentication authentication) {

        // 只有管理员可以批量删除订单
        if (!isAdmin(authentication)) {
            return ApiResult.forbidden("无权限操作");
        }

        orderService.deleteOrders(ids);
        return ApiResult.success("订单批量删除成功");
    }

    /**
     * 获取订单统计信息
     */
    @Operation(summary = "订单统计", description = "获取用户订单统计信息")
    @GetMapping("/stats")
    public ApiResult<OrderStatsResponse> getOrderStats(Authentication authentication) {
        Long userId = getCurrentUserId(authentication);

        long totalOrders = orderService.countUserOrders(userId);
        java.math.BigDecimal totalSpent = orderService.getUserTotalSpent(userId);

        OrderStatsResponse stats = new OrderStatsResponse()
                .setTotalOrders(totalOrders)
                .setTotalSpent(totalSpent);

        return ApiResult.success(stats);
    }

    /**
     * 获取当前用户ID
     */
    private Long getCurrentUserId(Authentication authentication) {
        // 这里简化处理，实际应该从Spring Security的Authentication中获取
        // 临时返回固定值，正式环境需要集成用户认证系统
        return 1L;
    }

    /**
     * 检查是否为管理员
     */
    private boolean isAdmin(Authentication authentication) {
        // 这里简化处理，实际应该检查用户角色
        return false; // 临时返回false，正式环境需要检查用户权限
    }

    /**
     * 转换为分页响应
     */
    private PageResponse<OrderResponse> convertToPageResponse(Page<OrderResponse> page) {
        return PageResponse.from(page);
    }

    /**
     * 订单统计响应类
     */
    public static class OrderStatsResponse {

        private Long totalOrders;
        private java.math.BigDecimal totalSpent;

        public Long getTotalOrders() {
            return totalOrders;
        }

        public OrderStatsResponse setTotalOrders(Long totalOrders) {
            this.totalOrders = totalOrders;
            return this;
        }

        public java.math.BigDecimal getTotalSpent() {
            return totalSpent;
        }

        public OrderStatsResponse setTotalSpent(java.math.BigDecimal totalSpent) {
            this.totalSpent = totalSpent;
            return this;
        }
    }
}
