package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.globalfashion.dto.base.BaseDTO;
import com.globalfashion.entity.Order.OrderStatus;
import com.globalfashion.entity.Order.PaymentStatus;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 订单响应DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "订单响应信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class OrderResponse extends BaseDTO {

    @Schema(description = "订单号", example = "ORD20240909001")
    private String orderNumber;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "用户信息")
    private UserResponse user;

    @Schema(description = "订单项列表")
    private List<OrderItemResponse> orderItems;

    @Schema(description = "订单状态")
    private OrderStatus orderStatus;

    @Schema(description = "订单状态描述")
    private String orderStatusDescription;

    @Schema(description = "支付状态")
    private PaymentStatus paymentStatus;

    @Schema(description = "支付状态描述")
    private String paymentStatusDescription;

    @Schema(description = "订单总金额", example = "299.99")
    private BigDecimal totalAmount;

    @Schema(description = "优惠金额", example = "29.99")
    private BigDecimal discountAmount;

    @Schema(description = "运费", example = "15.00")
    private BigDecimal shippingFee;

    @Schema(description = "实付金额", example = "285.00")
    private BigDecimal paidAmount;

    @Schema(description = "优惠券代码", example = "SAVE10")
    private String couponCode;

    @Schema(description = "支付方式", example = "credit_card")
    private String paymentMethod;

    @Schema(description = "支付交易号")
    private String paymentTransactionId;

    @Schema(description = "支付时间")
    private LocalDateTime paymentTime;

    @Schema(description = "订单备注")
    private String notes;

    // 收货地址信息
    @Schema(description = "收货人姓名")
    private String shippingName;

    @Schema(description = "收货人手机号")
    private String shippingPhone;

    @Schema(description = "收货地址")
    private String shippingAddress;

    @Schema(description = "邮政编码")
    private String shippingPostalCode;

    @Schema(description = "收货国家")
    private String shippingCountry;

    @Schema(description = "收货省/州")
    private String shippingState;

    @Schema(description = "收货城市")
    private String shippingCity;

    // 物流信息
    @Schema(description = "物流公司")
    private String shippingCompany;

    @Schema(description = "物流单号")
    private String trackingNumber;

    @Schema(description = "发货时间")
    private LocalDateTime shippedTime;

    @Schema(description = "签收时间")
    private LocalDateTime deliveredTime;

    @Schema(description = "取消时间")
    private LocalDateTime cancelledTime;

    @Schema(description = "取消原因")
    private String cancelReason;

    // 业务状态字段
    @Schema(description = "是否可以取消")
    private Boolean canCancel;

    @Schema(description = "是否可以发货")
    private Boolean canShip;

    @Schema(description = "是否已完成")
    private Boolean isCompleted;

    @Schema(description = "是否已取消")
    private Boolean isCancelled;
}
