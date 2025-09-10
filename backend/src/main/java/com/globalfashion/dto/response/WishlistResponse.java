package com.globalfashion.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.globalfashion.entity.Wishlist;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 收藏响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "收藏响应")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WishlistResponse {
    
    @Schema(description = "收藏ID", example = "1")
    private Long id;
    
    @Schema(description = "用户ID", example = "1")
    private Long userId;
    
    @Schema(description = "收藏目标类型", example = "PRODUCT")
    private Wishlist.TargetType targetType;
    
    @Schema(description = "目标ID", example = "1")
    private Long targetId;
    
    @Schema(description = "收藏备注", example = "喜欢这个商品的设计风格")
    private String notes;
    
    @Schema(description = "目标名称快照", example = "时尚休闲鞋")
    private String targetName;
    
    @Schema(description = "目标图片快照", example = "https://example.com/image.jpg")
    private String targetImage;
    
    @Schema(description = "目标价格快照", example = "299.99")
    private BigDecimal targetPrice;
    
    @Schema(description = "创建时间", example = "2024-01-01T10:00:00")
    private LocalDateTime createdAt;
    
    @Schema(description = "更新时间", example = "2024-01-01T10:00:00")
    private LocalDateTime updatedAt;
    
    /**
     * 从实体类转换为响应DTO
     */
    public static WishlistResponse fromEntity(Wishlist wishlist) {
        return WishlistResponse.builder()
                .id(wishlist.getId())
                .userId(wishlist.getUserId())
                .targetType(wishlist.getTargetType())
                .targetId(wishlist.getTargetId())
                .notes(wishlist.getNotes())
                .targetName(wishlist.getTargetName())
                .targetImage(wishlist.getTargetImage())
                .targetPrice(wishlist.getTargetPrice())
                .createdAt(wishlist.getCreatedAt())
                .updatedAt(wishlist.getUpdatedAt())
                .build();
    }
}