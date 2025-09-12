package com.globalfashion.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
 * 物流订单实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "logistics_orders", indexes = {
    @Index(name = "idx_logistics_order_number", columnList = "logistics_order_number", unique = true),
    @Index(name = "idx_logistics_order_original", columnList = "order_id"),
    @Index(name = "idx_logistics_order_status", columnList = "delivery_status")
})
@Schema(description = "物流订单信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class LogisticsOrder extends BaseEntity {

    @NotBlank(message = "物流订单号不能为空")
    @Size(max = 50, message = "物流订单号长度不能超过50个字符")
    @Column(name = "logistics_order_number", unique = true, nullable = false, length = 50)
    @Schema(description = "物流订单号", example = "LO20240909001")
    private String logisticsOrderNumber;

    @NotNull(message = "原订单ID不能为空")
    @Column(name = "order_id", nullable = false)
    @Schema(description = "原订单ID", example = "1")
    private Long orderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @Schema(description = "原订单信息")
    private Order order;

    @NotNull(message = "物流公司ID不能为空")
    @Column(name = "provider_id", nullable = false)
    @Schema(description = "物流公司ID", example = "1")
    private Long providerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", insertable = false, updatable = false)
    @Schema(description = "物流公司信息")
    private LogisticsProvider provider;

    @Size(max = 100, message = "物流单号长度不能超过100个字符")
    @Column(name = "tracking_number", length = 100)
    @Schema(description = "物流单号", example = "SF1234567890")
    private String trackingNumber;

    @NotNull(message = "配送状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_status", nullable = false, length = 30)
    @Schema(description = "配送状态")
    @Builder.Default
    private DeliveryStatus deliveryStatus = DeliveryStatus.PENDING;

    @NotBlank(message = "收货人姓名不能为空")
    @Size(max = 50, message = "收货人姓名长度不能超过50个字符")
    @Column(name = "receiver_name", nullable = false, length = 50)
    @Schema(description = "收货人姓名", example = "张三")
    private String receiverName;

    @NotBlank(message = "收货人电话不能为空")
    @Size(max = 20, message = "收货人电话长度不能超过20个字符")
    @Column(name = "receiver_phone", nullable = false, length = 20)
    @Schema(description = "收货人电话", example = "13800138000")
    private String receiverPhone;

    @NotBlank(message = "收货地址不能为空")
    @Size(max = 500, message = "收货地址长度不能超过500个字符")
    @Column(name = "receiver_address", nullable = false, length = 500)
    @Schema(description = "收货地址", example = "北京市朝阳区xxx街道xxx号")
    private String receiverAddress;

    @DecimalMin(value = "0.01", message = "包裹重量必须大于0")
    @Digits(integer = 10, fraction = 3, message = "包裹重量格式不正确")
    @Column(name = "package_weight", precision = 13, scale = 3)
    @Schema(description = "包裹重量（公斤）", example = "1.500")
    private BigDecimal packageWeight;

    @NotNull(message = "运费不能为空")
    @DecimalMin(value = "0.00", message = "运费不能为负数")
    @Digits(integer = 10, fraction = 2, message = "运费格式不正确")
    @Column(name = "shipping_fee", nullable = false, precision = 12, scale = 2)
    @Schema(description = "运费", example = "15.00")
    private BigDecimal shippingFee;

    @Column(name = "estimated_delivery_time")
    @Schema(description = "预计送达时间")
    private LocalDateTime estimatedDeliveryTime;

    @Column(name = "actual_delivery_time")
    @Schema(description = "实际送达时间")
    private LocalDateTime actualDeliveryTime;

    /**
     * 配送状态枚举
     */
    public enum DeliveryStatus {
        PENDING("待发货"),
        SHIPPED("已发货"),
        IN_TRANSIT("运输中"),
        OUT_FOR_DELIVERY("派送中"),
        DELIVERED("已送达"),
        FAILED("配送失败"),
        RETURNED("已退回"),
        CANCELLED("已取消");

        private final String description;

        DeliveryStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
