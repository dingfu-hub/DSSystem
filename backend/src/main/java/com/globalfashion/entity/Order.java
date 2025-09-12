package com.globalfashion.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 订单实体类
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "orders", indexes = {
    @Index(name = "idx_order_number", columnList = "order_number", unique = true),
    @Index(name = "idx_order_user", columnList = "user_id"),
    @Index(name = "idx_order_status", columnList = "order_status"),
    @Index(name = "idx_order_created", columnList = "created_at"),
    @Index(name = "idx_order_payment", columnList = "payment_status")
})
@Schema(description = "订单信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Order extends BaseEntity {
    
    @NotBlank(message = "订单号不能为空")
    @Size(max = 50, message = "订单号长度不能超过50个字符")
    @Column(name = "order_number", unique = true, nullable = false, length = 50)
    @Schema(description = "订单号", example = "ORD20240909001")
    private String orderNumber;
    
    @NotNull(message = "用户ID不能为空")
    @Column(name = "user_id", nullable = false)
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    @Schema(description = "用户信息")
    private User user;
    
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Schema(description = "订单项列表")
    private List<OrderItem> orderItems;
    
    @NotNull(message = "订单状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "order_status", nullable = false, length = 20)
    @Schema(description = "订单状态")
    @Builder.Default
    private OrderStatus orderStatus = OrderStatus.PENDING;
    
    @NotNull(message = "支付状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    @Schema(description = "支付状态")
    @Builder.Default
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;
    
    @NotNull(message = "订单总金额不能为空")
    @DecimalMin(value = "0.01", message = "订单总金额必须大于0")
    @Digits(integer = 10, fraction = 2, message = "订单总金额格式不正确")
    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    @Schema(description = "订单总金额", example = "299.99")
    private BigDecimal totalAmount;
    
    @DecimalMin(value = "0.00", message = "优惠金额不能为负数")
    @Digits(integer = 10, fraction = 2, message = "优惠金额格式不正确")
    @Column(name = "discount_amount", precision = 12, scale = 2)
    @Schema(description = "优惠金额", example = "29.99")
    @Builder.Default
    private BigDecimal discountAmount = BigDecimal.ZERO;
    
    @DecimalMin(value = "0.00", message = "运费不能为负数")
    @Digits(integer = 8, fraction = 2, message = "运费格式不正确")
    @Column(name = "shipping_fee", precision = 10, scale = 2)
    @Schema(description = "运费", example = "15.00")
    @Builder.Default
    private BigDecimal shippingFee = BigDecimal.ZERO;
    
    @DecimalMin(value = "0.01", message = "实付金额必须大于0")
    @Digits(integer = 10, fraction = 2, message = "实付金额格式不正确")
    @Column(name = "paid_amount", precision = 12, scale = 2)
    @Schema(description = "实付金额", example = "285.00")
    private BigDecimal paidAmount;
    
    @Size(max = 100, message = "优惠券代码长度不能超过100个字符")
    @Column(name = "coupon_code", length = 100)
    @Schema(description = "优惠券代码", example = "SAVE10")
    private String couponCode;
    
    @Size(max = 20, message = "支付方式长度不能超过20个字符")
    @Column(name = "payment_method", length = 20)
    @Schema(description = "支付方式", example = "credit_card")
    private String paymentMethod;
    
    @Size(max = 100, message = "支付交易号长度不能超过100个字符")
    @Column(name = "payment_transaction_id", length = 100)
    @Schema(description = "支付交易号")
    private String paymentTransactionId;
    
    @Column(name = "payment_time")
    @Schema(description = "支付时间")
    private LocalDateTime paymentTime;
    
    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Column(name = "notes", length = 500)
    @Schema(description = "订单备注")
    private String notes;
    
    // 收货地址信息
    @Size(max = 100, message = "收货人姓名长度不能超过100个字符")
    @Column(name = "shipping_name", length = 100)
    @Schema(description = "收货人姓名")
    private String shippingName;
    
    @Size(max = 20, message = "收货人手机号长度不能超过20个字符")
    @Column(name = "shipping_phone", length = 20)
    @Schema(description = "收货人手机号")
    private String shippingPhone;
    
    @Size(max = 500, message = "收货地址长度不能超过500个字符")
    @Column(name = "shipping_address", length = 500)
    @Schema(description = "收货地址")
    private String shippingAddress;
    
    @Size(max = 50, message = "邮政编码长度不能超过50个字符")
    @Column(name = "shipping_postal_code", length = 50)
    @Schema(description = "邮政编码")
    private String shippingPostalCode;
    
    @Size(max = 100, message = "国家长度不能超过100个字符")
    @Column(name = "shipping_country", length = 100)
    @Schema(description = "收货国家")
    private String shippingCountry;
    
    @Size(max = 100, message = "省/州长度不能超过100个字符")
    @Column(name = "shipping_state", length = 100)
    @Schema(description = "收货省/州")
    private String shippingState;
    
    @Size(max = 100, message = "城市长度不能超过100个字符")
    @Column(name = "shipping_city", length = 100)
    @Schema(description = "收货城市")
    private String shippingCity;
    
    // 物流信息
    @Size(max = 100, message = "物流公司长度不能超过100个字符")
    @Column(name = "shipping_company", length = 100)
    @Schema(description = "物流公司")
    private String shippingCompany;
    
    @Size(max = 100, message = "物流单号长度不能超过100个字符")
    @Column(name = "tracking_number", length = 100)
    @Schema(description = "物流单号")
    private String trackingNumber;
    
    @Column(name = "delivered_time")
    @Schema(description = "签收时间")
    private LocalDateTime deliveredAt;
    
    @Column(name = "cancelled_time")
    @Schema(description = "取消时间")
    private LocalDateTime cancelledAt;
    
    @Column(name = "shipped_time")
    @Schema(description = "发货时间")
    private LocalDateTime shippedAt;
    
    @Column(name = "completed_time")
    @Schema(description = "完成时间")
    private LocalDateTime completedAt;
    
    @Size(max = 500, message = "取消原因长度不能超过500个字符")
    @Column(name = "cancel_reason", length = 500)
    @Schema(description = "取消原因")
    private String cancelReason;
    
    /**
     * 手动添加setter方法以确保编译通过
     */
    public void setCancelledAt(LocalDateTime cancelledAt) {
        this.cancelledAt = cancelledAt;
    }
    
    public void setShippedAt(LocalDateTime shippedAt) {
        this.shippedAt = shippedAt;
    }
    
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    
    public void setDeliveredAt(LocalDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
    
    /**
     * 订单状态枚举
     */
    public enum OrderStatus {
        PENDING("待付款"),
        CONFIRMED("已确认"),
        PAID("已付款"),
        PROCESSING("处理中"),
        SHIPPED("已发货"),
        DELIVERED("已签收"),
        COMPLETED("已完成"),
        CANCELLED("已取消"),
        REFUNDED("已退款");
        
        private final String description;
        
        OrderStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 支付状态枚举
     */
    public enum PaymentStatus {
        PENDING("待支付"),
        PAID("已支付"),
        FAILED("支付失败"),
        REFUNDED("已退款"),
        PARTIAL_REFUNDED("部分退款");
        
        private final String description;
        
        PaymentStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 计算实付金额
     */
    public void calculatePaidAmount() {
        if (totalAmount != null) {
            BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
            BigDecimal shipping = shippingFee != null ? shippingFee : BigDecimal.ZERO;
            this.paidAmount = totalAmount.subtract(discount).add(shipping);
        }
    }
    
    /**
     * 检查是否可以取消订单
     */
    public boolean canCancel() {
        return orderStatus == OrderStatus.PENDING || orderStatus == OrderStatus.PAID;
    }
    
    /**
     * 检查是否可以发货
     */
    public boolean canShip() {
        return orderStatus == OrderStatus.PAID || orderStatus == OrderStatus.PROCESSING;
    }
    
    /**
     * 检查是否已完成
     */
    public boolean isCompleted() {
        return orderStatus == OrderStatus.DELIVERED || orderStatus == OrderStatus.COMPLETED;
    }
    
    /**
     * 检查是否已取消
     */
    public boolean isCancelled() {
        return orderStatus == OrderStatus.CANCELLED;
    }
}