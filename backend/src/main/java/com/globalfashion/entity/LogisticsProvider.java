package com.globalfashion.entity;

import java.math.BigDecimal;
import com.globalfashion.entity.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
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
 * 物流公司实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "logistics_providers", indexes = {
    @Index(name = "idx_provider_code", columnList = "code", unique = true),
    @Index(name = "idx_provider_name", columnList = "name"),
    @Index(name = "idx_provider_status", columnList = "is_active")
})
@Schema(description = "物流公司信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class LogisticsProvider extends BaseEntity {

    @NotBlank(message = "物流公司名称不能为空")
    @Size(max = 100, message = "物流公司名称长度不能超过100个字符")
    @Column(name = "name", nullable = false, length = 100)
    @Schema(description = "物流公司名称", example = "顺丰速运")
    private String name;

    @NotBlank(message = "物流公司代码不能为空")
    @Size(max = 50, message = "物流公司代码长度不能超过50个字符")
    @Column(name = "code", unique = true, nullable = false, length = 50)
    @Schema(description = "物流公司代码", example = "SF")
    private String code;

    @Size(max = 500, message = "物流公司描述长度不能超过500个字符")
    @Column(name = "description", length = 500)
    @Schema(description = "物流公司描述")
    private String description;

    @Size(max = 20, message = "联系电话长度不能超过20个字符")
    @Column(name = "contact_phone", length = 20)
    @Schema(description = "联系电话", example = "4008111111")
    private String contactPhone;

    @Email(message = "联系邮箱格式不正确")
    @Size(max = 100, message = "联系邮箱长度不能超过100个字符")
    @Column(name = "contact_email", length = 100)
    @Schema(description = "联系邮箱", example = "service@sf-express.com")
    private String contactEmail;

    @DecimalMin(value = "0.00", message = "基础运费不能为负数")
    @Digits(integer = 10, fraction = 2, message = "基础运费格式不正确")
    @Column(name = "base_fee", precision = 12, scale = 2)
    @Schema(description = "基础运费", example = "10.00")
    private BigDecimal baseFee;

    @NotNull(message = "优先级不能为空")
    @Column(name = "priority", nullable = false)
    @Schema(description = "优先级", example = "1")
    private Integer priority;

    @NotNull(message = "是否启用不能为空")
    @Column(name = "is_active", nullable = false, columnDefinition = "BOOLEAN DEFAULT true")
    @Schema(description = "是否启用", example = "true")
    @Builder.Default
    private Boolean isActive = true;

    @Size(max = 200, message = "API地址长度不能超过200个字符")
    @Column(name = "api_url", length = 200)
    @Schema(description = "API接口地址")
    private String apiUrl;

    @Size(max = 100, message = "API密钥长度不能超过100个字符")
    @Column(name = "api_key", length = 100)
    @Schema(description = "API密钥")
    private String apiKey;
}
