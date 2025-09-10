package com.globalfashion.dto.request;

import java.util.List;

import com.globalfashion.entity.Wishlist;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量检查收藏状态请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "批量检查收藏状态请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchCheckWishlistRequest {
    
    @NotNull(message = "收藏目标类型不能为空")
    @Schema(description = "收藏目标类型", example = "PRODUCT", requiredMode = Schema.RequiredMode.REQUIRED)
    private Wishlist.TargetType targetType;
    
    @NotEmpty(message = "目标ID列表不能为空")
    @Schema(description = "目标ID列表", example = "[1, 2, 3]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> targetIds;
}