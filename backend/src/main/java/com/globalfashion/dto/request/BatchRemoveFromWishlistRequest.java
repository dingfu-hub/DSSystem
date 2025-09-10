package com.globalfashion.dto.request;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 批量移除收藏请求DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "批量移除收藏请求")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchRemoveFromWishlistRequest {
    
    @NotEmpty(message = "收藏ID列表不能为空")
    @Schema(description = "收藏ID列表", example = "[1, 2, 3]", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> wishlistIds;
}