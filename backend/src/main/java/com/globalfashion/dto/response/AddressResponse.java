package com.globalfashion.dto.response;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 收货地址响应DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "收货地址响应")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class AddressResponse {

    @Schema(description = "地址ID", example = "1")
    private Long id;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "收货人姓名", example = "张三")
    private String receiverName;

    @Schema(description = "收货人电话", example = "13800138000")
    private String receiverPhone;

    @Schema(description = "省份编码", example = "110000")
    private String provinceCode;

    @Schema(description = "省份名称", example = "北京市")
    private String provinceName;

    @Schema(description = "城市编码", example = "110100")
    private String cityCode;

    @Schema(description = "城市名称", example = "北京市")
    private String cityName;

    @Schema(description = "区县编码", example = "110101")
    private String districtCode;

    @Schema(description = "区县名称", example = "东城区")
    private String districtName;

    @Schema(description = "详细地址", example = "天安门街道123号")
    private String detailAddress;

    @Schema(description = "邮政编码", example = "100000")
    private String postalCode;

    @Schema(description = "地址标签", example = "HOME")
    private String label;

    @Schema(description = "是否为默认地址", example = "true")
    private Boolean isDefault;

    @Schema(description = "是否激活", example = "true")
    private Boolean isActive;

    @Schema(description = "完整地址")
    private String fullAddress;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    /**
     * 设置完整地址
     */
    public void setFullAddress() {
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
        this.fullAddress = sb.toString();
    }
}
