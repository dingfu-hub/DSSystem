package com.globalfashion.entity;

import com.globalfashion.entity.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 收藏实体类
 * 支持收藏产品、品牌、分类等多种类型
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "wishlists", indexes = {
    @Index(name = "idx_wishlist_user", columnList = "user_id"),
    @Index(name = "idx_wishlist_target", columnList = "target_type,target_id"),
    @Index(name = "idx_wishlist_user_target", columnList = "user_id,target_type,target_id", unique = true),
    @Index(name = "idx_wishlist_created", columnList = "created_at")
})
@Schema(description = "收藏信息")
@Data
@Builder
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class Wishlist extends BaseEntity {
    
    @NotNull(message = "用户ID不能为空")
    @Column(name = "user_id", nullable = false)
    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    @Schema(description = "用户信息")
    private User user;
    
    @NotNull(message = "收藏目标类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 20)
    @Schema(description = "收藏目标类型", requiredMode = Schema.RequiredMode.REQUIRED)
    private TargetType targetType;
    
    @NotNull(message = "收藏目标ID不能为空")
    @Column(name = "target_id", nullable = false)
    @Schema(description = "收藏目标ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long targetId;
    
    @Size(max = 200, message = "收藏备注长度不能超过200个字符")
    @Column(name = "notes", length = 200)
    @Schema(description = "收藏备注")
    private String notes;
    
    @Builder.Default
    @Column(name = "is_public", nullable = false)
    @Schema(description = "是否公开", example = "false")
    private Boolean isPublic = false;
    
    @Builder.Default
    @Size(max = 50, message = "收藏来源长度不能超过50个字符")
    @Column(name = "source", length = 50)
    @Schema(description = "收藏来源", example = "web")
    private String source = "web";
    
    // 冗余字段，提高查询性能
    @Size(max = 200, message = "目标名称长度不能超过200个字符")
    @Column(name = "target_name", length = 200)
    @Schema(description = "目标名称快照")
    private String targetName;
    
    @Size(max = 1000, message = "目标图片URL长度不能超过1000个字符")
    @Column(name = "target_image", length = 1000)
    @Schema(description = "目标图片快照")
    private String targetImage;
    
    @Column(name = "target_price", precision = 10, scale = 2)
    @Schema(description = "目标价格快照")
    private java.math.BigDecimal targetPrice;
    
    /**
     * 收藏目标类型枚举
     */
    public enum TargetType {
        PRODUCT("产品"),
        BRAND("品牌"),
        CATEGORY("分类"),
        STORE("店铺"),
        ARTICLE("文章");
        
        private final String description;
        
        TargetType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    /**
     * 检查是否为产品收藏
     */
    public boolean isProductWishlist() {
        return targetType == TargetType.PRODUCT;
    }
    
    /**
     * 检查是否为品牌收藏
     */
    public boolean isBrandWishlist() {
        return targetType == TargetType.BRAND;
    }
    
    /**
     * 检查是否为分类收藏
     */
    public boolean isCategoryWishlist() {
        return targetType == TargetType.CATEGORY;
    }
    
    /**
     * 更新目标信息快照
     */
    public void updateTargetSnapshot(String name, String image, java.math.BigDecimal price) {
        this.targetName = name;
        this.targetImage = image;
        this.targetPrice = price;
    }
}