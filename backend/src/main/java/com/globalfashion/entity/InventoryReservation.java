package com.globalfashion.entity;

import java.time.LocalDateTime;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 库存预占记录实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "inventory_reservations")
@Schema(description = "库存预占记录信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class InventoryReservation extends BaseEntity {

    @NotNull(message = "商品ID不能为空")
    @Column(name = "product_id", nullable = false)
    @Schema(description = "商品ID", example = "1")
    private Long productId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", insertable = false, updatable = false)
    @Schema(description = "商品信息")
    private Product product;

    @NotNull(message = "预占数量不能为空")
    @Min(value = 1, message = "预占数量必须大于0")
    @Column(name = "reserved_quantity", nullable = false)
    @Schema(description = "预占数量", example = "5")
    private Integer reservedQuantity;

    @NotBlank(message = "业务单号不能为空")
    @Size(max = 100, message = "业务单号长度不能超过100个字符")
    @Column(name = "business_no", nullable = false, length = 100)
    @Schema(description = "业务单号", example = "ORDER-2024-001")
    private String businessNo;

    @NotNull(message = "业务类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "business_type", nullable = false, length = 20)
    @Schema(description = "业务类型")
    private BusinessType businessType;

    @NotNull(message = "预占状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Schema(description = "预占状态")
    private ReservationStatus status;

    @Column(name = "user_id")
    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Size(max = 50, message = "用户姓名长度不能超过50个字符")
    @Column(name = "user_name", length = 50)
    @Schema(description = "用户姓名", example = "张三")
    private String userName;

    @Column(name = "expired_at")
    @Schema(description = "预占到期时间")
    private LocalDateTime expiredAt;

    @Column(name = "confirmed_at")
    @Schema(description = "确认时间")
    private LocalDateTime confirmedAt;

    @Column(name = "released_at")
    @Schema(description = "释放时间")
    private LocalDateTime releasedAt;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Column(name = "remark", length = 500)
    @Schema(description = "备注")
    private String remark;

    /**
     * 业务类型枚举
     */
    public enum BusinessType {
        ORDER("订单"),
        CART("购物车"),
        PROMOTION("促销活动"),
        MANUAL("手动预占");

        private final String description;

        BusinessType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 预占状态枚举
     */
    public enum ReservationStatus {
        ACTIVE("生效中"),
        CONFIRMED("已确认"),
        RELEASED("已释放"),
        EXPIRED("已过期"),
        CANCELLED("已取消");

        private final String description;

        ReservationStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 检查预占是否有效
     */
    public boolean isActive() {
        return ReservationStatus.ACTIVE.equals(status)
                && (expiredAt == null || expiredAt.isAfter(LocalDateTime.now()));
    }

    /**
     * 检查是否已过期
     */
    public boolean isExpired() {
        return expiredAt != null && expiredAt.isBefore(LocalDateTime.now());
    }

    /**
     * 确认预占
     */
    public void confirm() {
        this.status = ReservationStatus.CONFIRMED;
        this.confirmedAt = LocalDateTime.now();
    }

    /**
     * 释放预占
     */
    public void release() {
        this.status = ReservationStatus.RELEASED;
        this.releasedAt = LocalDateTime.now();
    }

    /**
     * 取消预占
     */
    public void cancel() {
        this.status = ReservationStatus.CANCELLED;
        this.releasedAt = LocalDateTime.now();
    }

    /**
     * 设置为过期
     */
    public void markAsExpired() {
        this.status = ReservationStatus.EXPIRED;
        this.releasedAt = LocalDateTime.now();
    }
}
