package com.globalfashion.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 创建收货地址请求DTO
 *
 * @author GlobalFashion
 */
@Schema(description = "创建收货地址请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class CreateAddressRequest {

    @NotBlank(message = "收货人姓名不能为空")
    @Size(max = 50, message = "收货人姓名长度不能超过50个字符")
    @Schema(description = "收货人姓名", example = "张三")
    private String receiverName;

    @NotBlank(message = "收货人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "收货人电话格式不正确")
    @Schema(description = "收货人电话", example = "13800138000")
    private String receiverPhone;

    @NotBlank(message = "省份编码不能为空")
    @Size(max = 10, message = "省份编码长度不能超过10个字符")
    @Schema(description = "省份编码", example = "110000")
    private String provinceCode;

    @NotBlank(message = "省份名称不能为空")
    @Size(max = 50, message = "省份名称长度不能超过50个字符")
    @Schema(description = "省份名称", example = "北京市")
    private String provinceName;

    @NotBlank(message = "城市编码不能为空")
    @Size(max = 10, message = "城市编码长度不能超过10个字符")
    @Schema(description = "城市编码", example = "110100")
    private String cityCode;

    @NotBlank(message = "城市名称不能为空")
    @Size(max = 50, message = "城市名称长度不能超过50个字符")
    @Schema(description = "城市名称", example = "北京市")
    private String cityName;

    @NotBlank(message = "区县编码不能为空")
    @Size(max = 10, message = "区县编码长度不能超过10个字符")
    @Schema(description = "区县编码", example = "110101")
    private String districtCode;

    @NotBlank(message = "区县名称不能为空")
    @Size(max = 50, message = "区县名称长度不能超过50个字符")
    @Schema(description = "区县名称", example = "东城区")
    private String districtName;

    @NotBlank(message = "详细地址不能为空")
    @Size(max = 200, message = "详细地址长度不能超过200个字符")
    @Schema(description = "详细地址", example = "天安门街道123号")
    private String detailAddress;

    @Pattern(regexp = "^\\d{6}$", message = "邮政编码格式不正确")
    @Schema(description = "邮政编码", example = "100000")
    private String postalCode;

    @Size(max = 20, message = "地址标签长度不能超过20个字符")
    @Schema(description = "地址标签", example = "HOME")
    private String label;

    @Schema(description = "是否为默认地址", example = "false")
    private Boolean isDefault = false;
}
