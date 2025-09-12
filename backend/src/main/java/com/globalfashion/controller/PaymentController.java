package com.globalfashion.controller;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.CreatePaymentRequest;
import com.globalfashion.dto.request.RefundRequest;
import com.globalfashion.dto.response.PaymentResponse;
import com.globalfashion.dto.response.PaymentTransactionResponse;
import com.globalfashion.entity.Payment;
import com.globalfashion.entity.Payment.PaymentStatus;
import com.globalfashion.entity.PaymentTransaction;
import com.globalfashion.service.OrderService;
import com.globalfashion.service.PaymentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

/**
 * 支付控制器
 *
 * @author GlobalFashion
 */
@Tag(name = "支付管理", description = "支付相关接口")
@RestController
@RequestMapping("/api/payments")
@Slf4j
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private OrderService orderService;

    @Operation(summary = "创建支付", description = "为订单创建支付记录")
    @PostMapping
    public ResponseEntity<ApiResult<PaymentResponse>> createPayment(
            @Valid @RequestBody CreatePaymentRequest request) {

        try {
            log.info("收到支付创建请求: 订单ID={}, 支付方式={}, 金额={}",
                    request.getOrderId(), request.getPaymentMethod(), request.getAmount());

            System.out.println("DEBUG: PaymentController - 请求数据: " + request);

            // 创建支付记录
            Payment payment = paymentService.createPayment(
                    request.getOrderId(),
                    request.getPaymentMethod(),
                    request.getAmount(),
                    request.getCurrency()
            );

            PaymentResponse response = convertToPaymentResponse(payment);
            log.info("支付创建成功: ID={}", response.getId());

            return ResponseEntity.ok(ApiResult.success("支付创建成功", response));
        } catch (Exception e) {
            log.error("支付创建失败", e);
            System.out.println("DEBUG: PaymentController - 异常: " + e.getMessage());
            throw e;
        }
    }

    @Operation(summary = "处理支付", description = "处理支付网关回调")
    @PostMapping("/{paymentId}/process")
    public ResponseEntity<ApiResult<PaymentTransactionResponse>> processPayment(
            @Parameter(description = "支付ID") @PathVariable Long paymentId,
            @RequestBody Map<String, Object> gatewayResponse) {

        PaymentTransaction transaction = paymentService.processPayment(paymentId, gatewayResponse);
        PaymentTransactionResponse response = convertToTransactionResponse(transaction);

        return ResponseEntity.ok(ApiResult.success("支付处理成功", response));
    }

    @Operation(summary = "申请退款", description = "申请支付退款")
    @PostMapping("/refund")
    public ResponseEntity<ApiResult<PaymentTransactionResponse>> refundPayment(
            @Valid @RequestBody RefundRequest request) {

        PaymentTransaction transaction = paymentService.refundPayment(
                request.getPaymentId(),
                request.getRefundAmount(),
                request.getReason()
        );

        PaymentTransactionResponse response = convertToTransactionResponse(transaction);
        return ResponseEntity.ok(ApiResult.success("退款申请成功", response));
    }

    @Operation(summary = "取消支付", description = "取消待支付的支付记录")
    @PutMapping("/{paymentId}/cancel")
    public ResponseEntity<ApiResult<PaymentResponse>> cancelPayment(
            @Parameter(description = "支付ID") @PathVariable Long paymentId,
            @RequestParam(defaultValue = "用户取消") String reason) {

        Payment payment = paymentService.cancelPayment(paymentId, reason);
        PaymentResponse response = convertToPaymentResponse(payment);

        return ResponseEntity.ok(ApiResult.success("支付已取消", response));
    }

    @Operation(summary = "获取支付详情", description = "根据ID获取支付详情")
    @GetMapping("/{paymentId}")
    public ResponseEntity<ApiResult<PaymentResponse>> getPaymentDetails(
            @Parameter(description = "支付ID") @PathVariable Long paymentId) {

        Payment payment = paymentService.getPaymentDetails(paymentId);
        PaymentResponse response = convertToPaymentResponse(payment);

        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }

    @Operation(summary = "根据订单获取支付", description = "根据订单ID获取支付记录")
    @GetMapping("/order/{orderId}")
    public ResponseEntity<ApiResult<PaymentResponse>> getPaymentByOrderId(
            @Parameter(description = "订单ID") @PathVariable Long orderId) {

        Payment payment = paymentService.getPaymentByOrderId(orderId);
        PaymentResponse response = convertToPaymentResponse(payment);

        return ResponseEntity.ok(ApiResult.success("获取成功", response));
    }

    @Operation(summary = "获取用户支付列表", description = "获取指定用户的支付记录列表")
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResult<Page<PaymentResponse>>> getUserPayments(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<Payment> payments = paymentService.getPaymentsByUserId(userId, pageable);
        Page<PaymentResponse> responses = payments.map(this::convertToPaymentResponse);

        return ResponseEntity.ok(ApiResult.success("获取成功", responses));
    }

    @Operation(summary = "根据状态获取支付列表", description = "根据支付状态获取支付记录列表")
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResult<Page<PaymentResponse>>> getPaymentsByStatus(
            @Parameter(description = "支付状态") @PathVariable PaymentStatus status,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<Payment> payments = paymentService.getPaymentsByStatus(status, pageable);
        Page<PaymentResponse> responses = payments.map(this::convertToPaymentResponse);

        return ResponseEntity.ok(ApiResult.success("获取成功", responses));
    }

    @Operation(summary = "获取支付交易历史", description = "获取指定支付的交易历史记录")
    @GetMapping("/{paymentId}/transactions")
    public ResponseEntity<ApiResult<Page<PaymentTransactionResponse>>> getTransactionHistory(
            @Parameter(description = "支付ID") @PathVariable Long paymentId,
            @PageableDefault(size = 20) Pageable pageable) {

        Page<PaymentTransaction> transactions = paymentService.getTransactionHistory(paymentId, pageable);
        Page<PaymentTransactionResponse> responses = transactions.map(this::convertToTransactionResponse);

        return ResponseEntity.ok(ApiResult.success("获取成功", responses));
    }

    @Operation(summary = "更新支付状态", description = "手动更新支付状态")
    @PutMapping("/{paymentId}/status")
    public ResponseEntity<ApiResult<PaymentResponse>> updatePaymentStatus(
            @Parameter(description = "支付ID") @PathVariable Long paymentId,
            @RequestParam PaymentStatus status) {

        Payment payment = paymentService.updatePaymentStatus(paymentId, status);
        PaymentResponse response = convertToPaymentResponse(payment);

        return ResponseEntity.ok(ApiResult.success("状态更新成功", response));
    }

    @Operation(summary = "获取支付统计", description = "获取指定时间范围的支付统计信息")
    @GetMapping("/statistics")
    public ResponseEntity<ApiResult<Map<String, Object>>> getPaymentStatistics(
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {

        Map<String, Object> statistics = paymentService.getPaymentStatistics(startDate, endDate);
        return ResponseEntity.ok(ApiResult.success("获取成功", statistics));
    }

    @Operation(summary = "获取支付方式配置", description = "获取指定支付方式的配置信息")
    @GetMapping("/methods/{paymentMethod}/config")
    public ResponseEntity<ApiResult<Map<String, Object>>> getPaymentMethodConfig(
            @Parameter(description = "支付方式") @PathVariable String paymentMethod) {

        Map<String, Object> config = paymentService.getPaymentMethodConfig(paymentMethod);
        return ResponseEntity.ok(ApiResult.success("获取成功", config));
    }

    @Operation(summary = "支付回调处理", description = "处理支付网关的异步回调通知")
    @PostMapping("/webhook/{paymentMethod}")
    public ResponseEntity<String> handlePaymentWebhook(
            @Parameter(description = "支付方式") @PathVariable String paymentMethod,
            @RequestBody Map<String, Object> webhookData) {

        boolean success = paymentService.handlePaymentWebhook(webhookData, paymentMethod);
        return ResponseEntity.ok(success ? "success" : "failed");
    }

    /**
     * 转换为支付响应DTO - 临时简化版本
     */
    private PaymentResponse convertToPaymentResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setAmount(payment.getAmount());
        response.setCurrency(payment.getCurrency());
        response.setStatus(payment.getStatus());
        response.setExternalTransactionId(payment.getExternalTransactionId());
        response.setGatewayTransactionId(payment.getGatewayTransactionId());
        response.setPaidAt(payment.getPaidAt());
        response.setExpiredAt(payment.getExpiredAt());
        response.setPaymentNote(payment.getPaymentNote());
        response.setFee(payment.getFee());
        response.setIsRefundable(payment.getIsRefundable());
        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());

        // 临时跳过订单号设置以避免可能的循环依赖
        response.setOrderNumber("ORDER_" + payment.getOrderId());

        return response;
    }

    /**
     * 转换为支付交易响应DTO - 使用分步调用避免链式调用问题
     */
    private PaymentTransactionResponse convertToTransactionResponse(PaymentTransaction transaction) {
        PaymentTransactionResponse response = new PaymentTransactionResponse();
        response.setId(transaction.getId());
        response.setPaymentId(transaction.getPaymentId());
        response.setTransactionType(transaction.getTransactionType());
        response.setAmount(transaction.getAmount());
        response.setCurrency(transaction.getCurrency());
        response.setStatus(transaction.getStatus());
        response.setGatewayTransactionId(transaction.getGatewayTransactionId());
        response.setGatewayResponse(transaction.getGatewayResponse());
        response.setTransactionNote(transaction.getTransactionNote());
        response.setFailureReason(transaction.getFailureReason());
        response.setCreatedAt(transaction.getCreatedAt());
        response.setUpdatedAt(transaction.getUpdatedAt());

        return response;
    }
}
