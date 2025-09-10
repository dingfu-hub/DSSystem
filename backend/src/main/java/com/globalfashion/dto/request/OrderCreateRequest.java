package com.globalfashion.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 创建订单请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "创建订单请求")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class OrderCreateRequest {

    @NotEmpty(message = "订单项不能为空")
    @Valid
    @Schema(description = "订单项列表", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<OrderItemRequest> orderItems;

    @Schema(description = "优惠券代码", example = "SAVE10")
    private String couponCode;

    @Size(max = 500, message = "备注长度不能超过500个字符")
    @Schema(description = "订单备注")
    private String notes;

    // 收货地址信息
    @NotBlank(message = "收货人姓名不能为空")
    @Size(max = 100, message = "收货人姓名长度不能超过100个字符")
    @Schema(description = "收货人姓名", example = "张三", requiredMode = Schema.RequiredMode.REQUIRED)
    private String shippingName;

    @NotBlank(message = "收货人手机号不能为空")
    @Size(max = 20, message = "收货人手机号长度不能超过20个字符")
    @Schema(description = "收货人手机号", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
    private String shippingPhone;

    @NotBlank(message = "收货地址不能为空")
    @Size(max = 500, message = "收货地址长度不能超过500个字符")
    @Schema(description = "收货地址", example = "北京市朝阳区xxx街道xxx号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String shippingAddress;

    @Size(max = 50, message = "邮政编码长度不能超过50个字符")
    @Schema(description = "邮政编码", example = "100000")
    private String shippingPostalCode;

    @NotBlank(message = "收货国家不能为空")
    @Size(max = 100, message = "国家长度不能超过100个字符")
    @Schema(description = "收货国家", example = "中国", requiredMode = Schema.RequiredMode.REQUIRED)
    private String shippingCountry;

    @Size(max = 100, message = "省/州长度不能超过100个字符")
    @Schema(description = "收货省/州", example = "北京市")
    private String shippingState;

    @NotBlank(message = "收货城市不能为空")
    @Size(max = 100, message = "城市长度不能超过100个字符")
    @Schema(description = "收货城市", example = "北京市", requiredMode = Schema.RequiredMode.REQUIRED)
    private String shippingCity;

    /**
     * 订单项请求DTO
     */
    @Schema(description = "订单项信息")
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Accessors(chain = true)
    public static class OrderItemRequest {

        @NotNull(message = "产品ID不能为空")
        @Schema(description = "产品ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
        private Long productId;

        @NotNull(message = "购买数量不能为空")
        @Schema(description = "购买数量", example = "2", requiredMode = Schema.RequiredMode.REQUIRED)
        private Integer quantity;

        @Size(max = 100, message = "规格信息长度不能超过100个字符")
        @Schema(description = "商品规格", example = "颜色:黑色,尺码:42")
        private String specifications;

        @Size(max = 500, message = "备注长度不能超过500个字符")
        @Schema(description = "订单项备注")
        private String notes;
    }
}