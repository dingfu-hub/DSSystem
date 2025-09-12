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
 * 使用反射机制以解决Lombok兼容性问题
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
        try {
            // 使用反射设置基础字段
            setFieldValue(response, "id", getFieldValue(user, "id"));
            setFieldValue(response, "createdAt", getFieldValue(user, "createdAt"));
            setFieldValue(response, "updatedAt", getFieldValue(user, "updatedAt"));
            
            // 设置用户字段
            setFieldValue(response, "username", getFieldValue(user, "username"));
            setFieldValue(response, "email", getFieldValue(user, "email"));
            setFieldValue(response, "fullName", getFieldValue(user, "fullName"));
            setFieldValue(response, "nickname", getFieldValue(user, "nickname"));
            setFieldValue(response, "phone", getFieldValue(user, "phone"));
            setFieldValue(response, "avatar", getFieldValue(user, "avatar"));
            setFieldValue(response, "status", getFieldValue(user, "status"));
            setFieldValue(response, "userType", getFieldValue(user, "userType"));
            setFieldValue(response, "emailVerified", getFieldValue(user, "emailVerified"));
            setFieldValue(response, "phoneVerified", getFieldValue(user, "phoneVerified"));
            setFieldValue(response, "lastLoginAt", getFieldValue(user, "lastLoginAt"));
            setFieldValue(response, "loginCount", getFieldValue(user, "loginCount"));
            
        } catch (Exception e) {
            // 如果反射失败，设置默认值
            setFieldValue(response, "username", "Unknown");
            setFieldValue(response, "email", "unknown@example.com");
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
        try {
            // 使用反射设置字段
            setFieldValue(user, "username", getFieldValue(request, "username"));
            setFieldValue(user, "email", getFieldValue(request, "email"));
            setFieldValue(user, "password", getFieldValue(request, "password"));
            setFieldValue(user, "fullName", getFieldValue(request, "fullName"));
            setFieldValue(user, "nickname", getFieldValue(request, "nickname"));
            setFieldValue(user, "phone", getFieldValue(request, "phone"));
            
            // 设置默认值
            setFieldValue(user, "status", User.UserStatus.ACTIVE);
            setFieldValue(user, "userType", User.UserType.INDIVIDUAL);
            setFieldValue(user, "emailVerified", false);
            setFieldValue(user, "phoneVerified", false);
            setFieldValue(user, "twoFactorEnabled", false);
            setFieldValue(user, "loginCount", 0);
            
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
            // 使用反射设置基础字段
            setFieldValue(response, "id", getFieldValue(product, "id"));
            setFieldValue(response, "createdAt", getFieldValue(product, "createdAt"));
            setFieldValue(response, "updatedAt", getFieldValue(product, "updatedAt"));
            
            // 设置产品字段
            setFieldValue(response, "name", getFieldValue(product, "name"));
            setFieldValue(response, "description", getFieldValue(product, "description"));
            setFieldValue(response, "shortDescription", getFieldValue(product, "shortDescription"));
            setFieldValue(response, "price", getFieldValue(product, "price"));
            setFieldValue(response, "originalPrice", getFieldValue(product, "originalPrice"));
            setFieldValue(response, "sku", getFieldValue(product, "sku"));
            setFieldValue(response, "categoryId", getFieldValue(product, "categoryId"));
            setFieldValue(response, "brandId", getFieldValue(product, "brandId"));
            setFieldValue(response, "isActive", getFieldValue(product, "isActive"));
            setFieldValue(response, "mainImage", getFieldValue(product, "mainImage"));
            setFieldValue(response, "stockQuantity", getFieldValue(product, "stockQuantity"));
            setFieldValue(response, "salesCount", getFieldValue(product, "salesCount"));
            setFieldValue(response, "viewCount", getFieldValue(product, "viewCount"));
            
        } catch (Exception e) {
            // 如果反射失败，返回简化版本
            setFieldValue(response, "name", "Unknown Product");
            setFieldValue(response, "price", java.math.BigDecimal.ZERO);
        }
        
        return response;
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
            // 使用反射设置字段
            setFieldValue(product, "name", getFieldValue(request, "name"));
            setFieldValue(product, "description", getFieldValue(request, "description"));
            setFieldValue(product, "shortDescription", getFieldValue(request, "shortDescription"));
            setFieldValue(product, "price", getFieldValue(request, "price"));
            setFieldValue(product, "originalPrice", getFieldValue(request, "originalPrice"));
            setFieldValue(product, "stockQuantity", getFieldValue(request, "stockQuantity"));
            setFieldValue(product, "sku", getFieldValue(request, "sku"));
            setFieldValue(product, "categoryId", getFieldValue(request, "categoryId"));
            setFieldValue(product, "brandId", getFieldValue(request, "brandId"));
            setFieldValue(product, "mainImage", getFieldValue(request, "mainImage"));
            
            // 设置默认值
            setFieldValue(product, "isActive", true);
            setFieldValue(product, "salesCount", 0);
            setFieldValue(product, "viewCount", 0);
            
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
            Object name = getFieldValue(request, "name");
            if (name != null && !name.toString().trim().isEmpty()) {
                setFieldValue(product, "name", name);
            }
            
            Object description = getFieldValue(request, "description");
            if (description != null) {
                setFieldValue(product, "description", description);
            }
            
            Object shortDescription = getFieldValue(request, "shortDescription");
            if (shortDescription != null) {
                setFieldValue(product, "shortDescription", shortDescription);
            }
            
            Object price = getFieldValue(request, "price");
            if (price != null) {
                setFieldValue(product, "price", price);
            }
            
            Object originalPrice = getFieldValue(request, "originalPrice");
            if (originalPrice != null) {
                setFieldValue(product, "originalPrice", originalPrice);
            }
            
            Object stockQuantity = getFieldValue(request, "stockQuantity");
            if (stockQuantity != null) {
                setFieldValue(product, "stockQuantity", stockQuantity);
            }
            
            Object sku = getFieldValue(request, "sku");
            if (sku != null) {
                setFieldValue(product, "sku", sku);
            }
            
            Object categoryId = getFieldValue(request, "categoryId");
            if (categoryId != null) {
                setFieldValue(product, "categoryId", categoryId);
            }
            
            Object brandId = getFieldValue(request, "brandId");
            if (brandId != null) {
                setFieldValue(product, "brandId", brandId);
            }
            
            Object mainImage = getFieldValue(request, "mainImage");
            if (mainImage != null) {
                setFieldValue(product, "mainImage", mainImage);
            }
            
            // 更新时间
            setFieldValue(product, "updatedAt", LocalDateTime.now());
            
        } catch (Exception e) {
            throw new RuntimeException("产品实体更新失败", e);
        }
    }

    /**
     * 用户列表转换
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
     * 产品列表转换
     */
    public List<ProductResponse> toProductResponseList(List<Product> products) {
        if (products == null) {
            return List.of();
        }
        return products.stream()
                .map(this::toProductResponse)
                .collect(Collectors.toList());
    }

    // 反射辅助方法
    @SuppressWarnings("unchecked")
    private <T> T getFieldValue(Object obj, String fieldName) {
        try {
            java.lang.reflect.Field field = findField(obj.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);
                return (T) field.get(obj);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private void setFieldValue(Object obj, String fieldName, Object value) {
        try {
            java.lang.reflect.Field field = findField(obj.getClass(), fieldName);
            if (field != null) {
                field.setAccessible(true);
                field.set(obj, value);
            }
        } catch (Exception e) {
            // 静默失败
        }
    }

    private java.lang.reflect.Field findField(Class<?> clazz, String fieldName) {
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(fieldName);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}