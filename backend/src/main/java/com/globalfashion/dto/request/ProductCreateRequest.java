package com.globalfashion.dto.request;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 创建产品请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "创建产品请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class ProductCreateRequest {

    @NotBlank(message = "产品名称不能为空")
    @Size(max = 200, message = "产品名称长度不能超过200个字符")
    @Schema(description = "产品名称", example = "时尚运动鞋", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "产品详细描述")
    private String description;

    @Size(max = 500, message = "产品简介长度不能超过500个字符")
    @Schema(description = "产品简介")
    private String shortDescription;

    @NotNull(message = "产品价格不能为空")
    @DecimalMin(value = "0.01", message = "产品价格必须大于0")
    @Digits(integer = 8, fraction = 2, message = "价格格式不正确")
    @Schema(description = "产品价格", example = "199.99", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal price;

    @DecimalMin(value = "0.01", message = "原价必须大于0")
    @Digits(integer = 8, fraction = 2, message = "原价格式不正确")
    @Schema(description = "产品原价", example = "299.99")
    private BigDecimal originalPrice;

    @NotNull(message = "库存数量不能为空")
    @Min(value = 0, message = "库存数量不能为负数")
    @Schema(description = "库存数量", example = "100", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer stockQuantity;

    @NotBlank(message = "产品SKU不能为空")
    @Size(max = 50, message = "SKU长度不能超过50个字符")
    @Schema(description = "产品SKU", example = "SHOE-001", requiredMode = Schema.RequiredMode.REQUIRED)
    private String sku;

    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "品牌ID", example = "1")
    private Long brandId;

    @Schema(description = "主图片URL")
    private String mainImage;

    @Min(value = 0, message = "重量不能为负数")
    @Schema(description = "重量(kg)", example = "0.5")
    private BigDecimal weight;

    @Size(max = 100, message = "尺寸信息长度不能超过100个字符")
    @Schema(description = "尺寸信息", example = "25x15x8cm")
    private String dimensions;

    @Schema(description = "是否激活", example = "true")
    private Boolean isActive = true;


}