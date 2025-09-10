package com.globalfashion.entity;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 收货地址实体类
 *
 * @author GlobalFashion
 */
@Entity
@Table(name = "addresses")
@Schema(description = "收货地址信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Address extends BaseEntity {

    @NotNull(message = "用户ID不能为空")
    @Column(name = "user_id", nullable = false)
    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    @Schema(description = "用户信息")
    private User user;

    @NotBlank(message = "收货人姓名不能为空")
    @Size(max = 50, message = "收货人姓名长度不能超过50个字符")
    @Column(name = "receiver_name", nullable = false, length = 50)
    @Schema(description = "收货人姓名", example = "张三")
    private String receiverName;

    @NotBlank(message = "收货人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "收货人电话格式不正确")
    @Column(name = "receiver_phone", nullable = false, length = 20)
    @Schema(description = "收货人电话", example = "13800138000")
    private String receiverPhone;

    @NotBlank(message = "省份编码不能为空")
    @Size(max = 10, message = "省份编码长度不能超过10个字符")
    @Column(name = "province_code", nullable = false, length = 10)
    @Schema(description = "省份编码", example = "110000")
    private String provinceCode;

    @NotBlank(message = "省份名称不能为空")
    @Size(max = 50, message = "省份名称长度不能超过50个字符")
    @Column(name = "province_name", nullable = false, length = 50)
    @Schema(description = "省份名称", example = "北京市")
    private String provinceName;

    @NotBlank(message = "城市编码不能为空")
    @Size(max = 10, message = "城市编码长度不能超过10个字符")
    @Column(name = "city_code", nullable = false, length = 10)
    @Schema(description = "城市编码", example = "110100")
    private String cityCode;

    @NotBlank(message = "城市名称不能为空")
    @Size(max = 50, message = "城市名称长度不能超过50个字符")
    @Column(name = "city_name", nullable = false, length = 50)
    @Schema(description = "城市名称", example = "北京市")
    private String cityName;

    @NotBlank(message = "区县编码不能为空")
    @Size(max = 10, message = "区县编码长度不能超过10个字符")
    @Column(name = "district_code", nullable = false, length = 10)
    @Schema(description = "区县编码", example = "110101")
    private String districtCode;

    @NotBlank(message = "区县名称不能为空")
    @Size(max = 50, message = "区县名称长度不能超过50个字符")
    @Column(name = "district_name", nullable = false, length = 50)
    @Schema(description = "区县名称", example = "东城区")
    private String districtName;

    @NotBlank(message = "详细地址不能为空")
    @Size(max = 200, message = "详细地址长度不能超过200个字符")
    @Column(name = "detail_address", nullable = false, length = 200)
    @Schema(description = "详细地址", example = "天安门街道123号")
    private String detailAddress;

    @Pattern(regexp = "^\\d{6}$", message = "邮政编码格式不正确")
    @Column(name = "postal_code", length = 6)
    @Schema(description = "邮政编码", example = "100000")
    private String postalCode;

    @Size(max = 20, message = "地址标签长度不能超过20个字符")
    @Column(name = "label", length = 20)
    @Schema(description = "地址标签", example = "HOME")
    private String label;

    @Column(name = "is_default")
    @Schema(description = "是否为默认地址", example = "true")
    private Boolean isDefault = false;

    @Column(name = "is_active")
    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;

    /**
     * 获取完整地址
     */
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();
        if (provinceName != null) {
            sb.append(provinceName);
        }
        if (cityName != null) {
            sb.append(cityName);
        }
        if (districtName != null) {
            sb.append(districtName);
        }
        if (detailAddress != null) {
            sb.append(detailAddress);
        }
        return sb.toString();
    }

    /**
     * 检查地址是否有效
     */
    public boolean isValid() {
        return Boolean.TRUE.equals(isActive);
    }

    /**
     * 设置为默认地址
     */
    public void setAsDefault() {
        this.isDefault = true;
    }

    /**
     * 取消默认地址
     */
    public void unsetDefault() {
        this.isDefault = false;
    }
}
