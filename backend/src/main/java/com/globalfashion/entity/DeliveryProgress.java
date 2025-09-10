package com.globalfashion.entity;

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
 * 配送进度记录实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "delivery_progress", indexes = {
    @Index(name = "idx_progress_logistics_order", columnList = "logistics_order_id"),
    @Index(name = "idx_progress_status", columnList = "progress_status"),
    @Index(name = "idx_progress_time", columnList = "progress_time")
})
@Schema(description = "配送进度记录信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class DeliveryProgress extends BaseEntity {

    @NotNull(message = "物流订单ID不能为空")
    @Column(name = "logistics_order_id", nullable = false)
    @Schema(description = "物流订单ID", example = "1")
    private Long logisticsOrderId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "logistics_order_id", insertable = false, updatable = false)
    @Schema(description = "物流订单信息")
    private LogisticsOrder logisticsOrder;

    @NotNull(message = "进度状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "progress_status", nullable = false, length = 30)
    @Schema(description = "进度状态")
    private ProgressStatus progressStatus;

    @NotBlank(message = "进度描述不能为空")
    @Size(max = 500, message = "进度描述长度不能超过500个字符")
    @Column(name = "progress_description", nullable = false, length = 500)
    @Schema(description = "进度描述", example = "您的快件已到达【北京转运中心】")
    private String progressDescription;

    @NotNull(message = "进度时间不能为空")
    @Column(name = "progress_time", nullable = false)
    @Schema(description = "进度时间", example = "2024-09-09T10:30:00")
    private LocalDateTime progressTime;

    @Size(max = 200, message = "当前位置长度不能超过200个字符")
    @Column(name = "location", length = 200)
    @Schema(description = "当前位置", example = "北京转运中心")
    private String location;

    @Size(max = 50, message = "操作人员长度不能超过50个字符")
    @Column(name = "operator", length = 50)
    @Schema(description = "操作人员", example = "张三")
    private String operator;

    @NotNull(message = "是否为关键节点不能为空")
    @Column(name = "is_key_node", nullable = false, columnDefinition = "BOOLEAN DEFAULT false")
    @Schema(description = "是否为关键节点", example = "true")
    @Builder.Default
    private Boolean isKeyNode = false;

    /**
     * 进度状态枚举
     */
    public enum ProgressStatus {
        ORDER_PLACED("订单已下单"),
        PICKED_UP("已揽收"),
        IN_TRANSIT("运输途中"),
        ARRIVAL_AT_TRANSIT("到达中转站"),
        OUT_FOR_DELIVERY("派送中"),
        DELIVERED("已签收"),
        DELIVERY_FAILED("投递失败"),
        RETURNED("已退回"),
        CANCELLED("订单取消");

        private final String description;

        ProgressStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
