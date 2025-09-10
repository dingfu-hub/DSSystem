package com.globalfashion.dto.request;

import com.globalfashion.entity.Wishlist;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 添加收藏请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "添加收藏请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddToWishlistRequest {
    
    @NotNull(message = "收藏目标类型不能为空")
    @Schema(description = "收藏目标类型", example = "PRODUCT", requiredMode = Schema.RequiredMode.REQUIRED)
    private Wishlist.TargetType targetType;
    
    @NotNull(message = "目标ID不能为空")
    @Schema(description = "目标ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long targetId;
    
    @Size(max = 500, message = "收藏备注长度不能超过500个字符")
    @Schema(description = "收藏备注", example = "喜欢这个商品的设计风格")
    private String notes;
}