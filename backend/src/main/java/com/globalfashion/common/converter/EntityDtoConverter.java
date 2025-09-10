package com.globalfashion.common.converter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.globalfashion.dto.request.ProductCreateRequest;
import com.globalfashion.dto.request.ProductUpdateRequest;
import com.globalfashion.dto.request.UserRegisterRequest;
import com.globalfashion.dto.response.ProductResponse;
import com.globalfashion.dto.response.UserResponse;
import com.globalfashion.entity.Product;
import com.globalfashion.entity.User;

/**
 * 实体与DTO转换器
 * 临时简化版本，不依赖Lombok生成的getter方法
 * 
 * @author GlobalFashion
 */
@Component
public class EntityDtoConverter {

    /**
     * User实体转为UserResponse
     */
    public UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }
        
        UserResponse response = new UserResponse();
        // 手动设置基本属性，避免依赖Lombok生成的getter
        try {
            response.setId(user.getId());
            response.setCreatedAt(user.getCreatedAt());
            response.setUpdatedAt(user.getUpdatedAt());
            
            // 使用反射或直接访问（如果字段是公开的）
            response.setUsername(getFieldValue(user, "username", String.class));
            response.setEmail(getFieldValue(user, "email", String.class));
            response.setFullName(getFieldValue(user, "fullName", String.class));
            response.setNickname(getFieldValue(user, "nickname", String.class));
            response.setPhone(getFieldValue(user, "phone", String.class));
            response.setAvatar(getFieldValue(user, "avatar", String.class));
            
        } catch (Exception e) {
            // 如果反射失败，返回一个简化版本
            response.setUsername("N/A");
            response.setEmail("N/A");
        }
        
        return response;
    }

    /**
     * UserRegisterRequest转为User实体
     */
    public User toUserEntity(UserRegisterRequest request) {
        if (request == null) {
            return null;
        }
        
        User user = new User();
        // 手动设置属性
        try {
            setFieldValue(user, "username", getFieldValue(request, "username", String.class));
            setFieldValue(user, "email", getFieldValue(request, "email", String.class));
            setFieldValue(user, "password", getFieldValue(request, "password", String.class));
            setFieldValue(user, "fullName", getFieldValue(request, "fullName", String.class));
            setFieldValue(user, "nickname", getFieldValue(request, "nickname", String.class));
            setFieldValue(user, "phone", getFieldValue(request, "phone", String.class));
            
            // 设置默认值
            user.setStatus(User.UserStatus.ACTIVE);
            user.setUserType(User.UserType.INDIVIDUAL);
            user.setEmailVerified(false);
            user.setPhoneVerified(false);
            user.setTwoFactorEnabled(false);
            user.setLoginCount(0);
            
        } catch (Exception e) {
            throw new RuntimeException("用户实体转换失败", e);
        }
        
        return user;
    }

    /**
     * Product实体转为ProductResponse
     */
    public ProductResponse toProductResponse(Product product) {
        if (product == null) {
            return null;
        }
        
        ProductResponse response = new ProductResponse();
        try {
            response.setId(product.getId());
            response.setCreatedAt(product.getCreatedAt());
            response.setUpdatedAt(product.getUpdatedAt());
            
            response.setName(getFieldValue(product, "name", String.class));
            response.setDescription(getFieldValue(product, "description", String.class));
            response.setShortDescription(getFieldValue(product, "shortDescription", String.class));
            response.setPrice(getFieldValue(product, "price", java.math.BigDecimal.class));
            response.setSku(getFieldValue(product, "sku", String.class));
            response.setCategoryId(getFieldValue(product, "categoryId", Long.class));
            response.setBrandId(getFieldValue(product, "brandId", Long.class));
            response.setIsActive(getFieldValue(product, "isActive", Boolean.class));
            response.setMainImage(getFieldValue(product, "mainImage", String.class));
            
        } catch (Exception e) {
            // 如果反射失败，返回简化版本
            response.setName("Unknown Product");
            response.setPrice(java.math.BigDecimal.ZERO);
        }
        
        return response;
    }

    /**
     * Product列表转为ProductResponse列表
     */
    public List<ProductResponse> toProductResponseList(List<Product> products) {
        if (products == null) {
            return List.of();
        }
        return products.stream()
                .map(this::toProductResponse)
                .collect(Collectors.toList());
    }

    /**
     * User列表转为UserResponse列表
     */
    public List<UserResponse> toUserResponseList(List<User> users) {
        if (users == null) {
            return List.of();
        }
        return users.stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }

    /**
     * ProductCreateRequest转为Product实体
     */
    public Product toProductEntity(ProductCreateRequest request) {
        if (request == null) {
            return null;
        }
        
        Product product = new Product();
        try {
            setFieldValue(product, "name", getFieldValue(request, "name", String.class));
            setFieldValue(product, "description", getFieldValue(request, "description", String.class));
            setFieldValue(product, "shortDescription", getFieldValue(request, "shortDescription", String.class));
            setFieldValue(product, "price", getFieldValue(request, "price", java.math.BigDecimal.class));
            setFieldValue(product, "originalPrice", getFieldValue(request, "originalPrice", java.math.BigDecimal.class));
            setFieldValue(product, "stockQuantity", getFieldValue(request, "stockQuantity", Integer.class));
            setFieldValue(product, "sku", getFieldValue(request, "sku", String.class));
            setFieldValue(product, "categoryId", getFieldValue(request, "categoryId", Long.class));
            setFieldValue(product, "brandId", getFieldValue(request, "brandId", Long.class));
            setFieldValue(product, "mainImage", getFieldValue(request, "mainImage", String.class));
            
            // 设置默认值
            product.setIsActive(true);
            product.setSalesCount(0);
            product.setViewCount(0);
            
        } catch (Exception e) {
            throw new RuntimeException("产品实体转换失败", e);
        }
        
        return product;
    }

    /**
     * 更新Product实体（部分更新）
     */
    public void updateProductEntity(Product product, ProductUpdateRequest request) {
        if (product == null || request == null) {
            return;
        }
        
        try {
            // 只更新非空字段
            String name = getFieldValue(request, "name", String.class);
            if (name != null && !name.trim().isEmpty()) {
                setFieldValue(product, "name", name);
            }
            
            String description = getFieldValue(request, "description", String.class);
            if (description != null) {
                setFieldValue(product, "description", description);
            }
            
            java.math.BigDecimal price = getFieldValue(request, "price", java.math.BigDecimal.class);
            if (price != null) {
                setFieldValue(product, "price", price);
            }
            
            Integer stockQuantity = getFieldValue(request, "stockQuantity", Integer.class);
            if (stockQuantity != null) {
                setFieldValue(product, "stockQuantity", stockQuantity);
            }
            
            // 更新时间
            product.setUpdatedAt(LocalDateTime.now());
            
        } catch (Exception e) {
            throw new RuntimeException("产品实体更新失败", e);
        }
    }

    // 辅助方法：使用反射获取字段值
    @SuppressWarnings("unchecked")
    private <T> T getFieldValue(Object obj, String fieldName, Class<T> fieldType) {
        try {
            java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return (T) field.get(obj);
        } catch (Exception e) {
            // 尝试从父类获取
            try {
                java.lang.reflect.Field field = obj.getClass().getSuperclass().getDeclaredField(fieldName);
                field.setAccessible(true);
                return (T) field.get(obj);
            } catch (Exception ex) {
                return null;
            }
        }
    }

    // 辅助方法：使用反射设置字段值
    private void setFieldValue(Object obj, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = obj.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            field.set(obj, value);
        } catch (Exception e) {
            // 尝试在父类中设置
            try {
                java.lang.reflect.Field field = obj.getClass().getSuperclass().getDeclaredField(fieldName);
                field.setAccessible(true);
                field.set(obj, value);
            } catch (Exception ex) {
                // 静默失败
            }
        }
    }
}