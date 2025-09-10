package com.globalfashion.entity;

import java.math.BigDecimal;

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
 * 运费规则实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "shipping_fees", indexes = {
    @Index(name = "idx_fee_provider", columnList = "provider_id"),
    @Index(name = "idx_fee_region", columnList = "region_code"),
    @Index(name = "idx_fee_rule_type", columnList = "rule_type"),
    @Index(name = "idx_fee_status", columnList = "is_active")
})
@Schema(description = "运费规则信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class ShippingFee extends BaseEntity {

    @NotNull(message = "物流公司ID不能为空")
    @Column(name = "provider_id", nullable = false)
    @Schema(description = "物流公司ID", example = "1")
    private Long providerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", insertable = false, updatable = false)
    @Schema(description = "物流公司信息")
    private LogisticsProvider provider;

    @NotBlank(message = "规则名称不能为空")
    @Size(max = 100, message = "规则名称长度不能超过100个字符")
    @Column(name = "rule_name", nullable = false, length = 100)
    @Schema(description = "规则名称", example = "华北地区标准运费")
    private String ruleName;

    @NotNull(message = "规则类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false, length = 20)
    @Schema(description = "规则类型")
    private RuleType ruleType;

    @Size(max = 20, message = "地区编码长度不能超过20个字符")
    @Column(name = "region_code", length = 20)
    @Schema(description = "地区编码", example = "110000")
    private String regionCode;

    @Size(max = 100, message = "地区名称长度不能超过100个字符")
    @Column(name = "region_name", length = 100)
    @Schema(description = "地区名称", example = "北京市")
    private String regionName;

    @NotNull(message = "首重运费不能为空")
    @DecimalMin(value = "0.00", message = "首重运费不能为负数")
    @Digits(integer = 10, fraction = 2, message = "首重运费格式不正确")
    @Column(name = "first_weight_fee", nullable = false, precision = 12, scale = 2)
    @Schema(description = "首重运费", example = "8.00")
    private BigDecimal firstWeightFee;

    @DecimalMin(value = "0.00", message = "续重单价不能为负数")
    @Digits(integer = 10, fraction = 2, message = "续重单价格式不正确")
    @Column(name = "additional_weight_fee", precision = 12, scale = 2)
    @Schema(description = "续重单价（每公斤）", example = "3.00")
    private BigDecimal additionalWeightFee;

    @Min(value = 0, message = "预计时效不能为负数")
    @Column(name = "estimated_days")
    @Schema(description = "预计时效（天）", example = "2")
    private Integer estimatedDays;

    @NotNull(message = "是否启用不能为空")
    @Column(name = "is_active", nullable = false, columnDefinition = "BOOLEAN DEFAULT true")
    @Schema(description = "是否启用", example = "true")
    private Boolean isActive = true;

    /**
     * 运费规则类型枚举
     */
    public enum RuleType {
        BY_WEIGHT("按重量计费"),
        BY_REGION("按地区计费"),
        BY_DISTANCE("按距离计费"),
        FIXED("固定费用");

        private final String description;

        RuleType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
}
