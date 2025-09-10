package com.globalfashion.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import com.globalfashion.entity.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 用户实体类
 * 
 * @author GlobalFashion
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_user_email", columnList = "email", unique = true),
    @Index(name = "idx_user_username", columnList = "username", unique = true),
    @Index(name = "idx_user_phone", columnList = "phone"),
    @Index(name = "idx_user_status", columnList = "status")
})
@Schema(description = "用户信息")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class User extends BaseEntity {
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = 4, max = 20, message = "用户名长度必须在4-20个字符之间")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "用户名只能包含字母、数字和下划线")
    @Column(name = "username", unique = true, nullable = false, length = 50)
    @Schema(description = "用户名", example = "john_doe")
    private String username;
    
    @NotBlank(message = "邮箱不能为空")
    @Email(message = "邮箱格式不正确")
    @Column(name = "email", unique = true, nullable = false, length = 100)
    @Schema(description = "邮箱地址", example = "john@example.com")
    private String email;
    
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 100, message = "密码长度必须在6-100个字符之间")
    @Column(name = "password", nullable = false, length = 100)
    @Schema(description = "密码", example = "******")
    private String password;
    
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    @Column(name = "full_name", length = 50)
    @Schema(description = "真实姓名", example = "张三")
    private String fullName;
    
    @Size(max = 50, message = "昵称长度不能超过50个字符")
    @Column(name = "nickname", length = 50)
    @Schema(description = "昵称", example = "小张")
    private String nickname;
    
    @Pattern(regexp = "^[1][3-9]\\d{9}$", message = "手机号格式不正确")
    @Column(name = "phone", length = 20)
    @Schema(description = "手机号", example = "13800138000")
    private String phone;
    
    @Column(name = "avatar", length = 500)
    @Schema(description = "头像URL")
    private String avatar;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", length = 10)
    @Schema(description = "性别", example = "MALE")
    private Gender gender;
    
    @Column(name = "birth_date")
    @Schema(description = "生日")
    private LocalDate birthDate;
    
    @NotNull(message = "用户状态不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Schema(description = "用户状态", example = "ACTIVE")
    private UserStatus status = UserStatus.ACTIVE;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", length = 20)
    @Schema(description = "用户类型", example = "INDIVIDUAL")
    private UserType userType = UserType.INDIVIDUAL;
    
    @Column(name = "last_login_at")
    @Schema(description = "最后登录时间")
    private LocalDateTime lastLoginAt;
    
    @Column(name = "last_login_ip", length = 45)
    @Schema(description = "最后登录IP")
    private String lastLoginIp;
    
    @Column(name = "login_count")
    @Schema(description = "登录次数")
    private Integer loginCount = 0;
    
    @Column(name = "email_verified")
    @Schema(description = "邮箱是否已验证")
    private Boolean emailVerified = false;
    
    @Column(name = "phone_verified")
    @Schema(description = "手机号是否已验证")
    private Boolean phoneVerified = false;
    
    @Column(name = "two_factor_enabled")
    @Schema(description = "是否启用双因子认证")
    private Boolean twoFactorEnabled = false;
    
    @Size(max = 200, message = "备注长度不能超过200个字符")
    @Column(name = "remark", length = 200)
    @Schema(description = "备注")
    private String remark;
    

    
    // 枚举定义
    public enum Gender {
        MALE("男"),
        FEMALE("女"),
        UNKNOWN("未知");
        
        private final String description;
        
        Gender(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum UserStatus {
        ACTIVE("正常"),
        DISABLED("禁用"),
        PENDING("待激活"),
        LOCKED("锁定");
        
        private final String description;
        
        UserStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum UserType {
        INDIVIDUAL("个人用户"),
        ENTERPRISE("企业用户"),
        ADMIN("管理员");
        
        private final String description;
        
        UserType(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    

    
    // 业务方法
    
    /**
     * 是否为激活状态
     */
    public boolean isActive() {
        return UserStatus.ACTIVE.equals(this.status);
    }
    
    /**
     * 是否为管理员
     */
    public boolean isAdmin() {
        return UserType.ADMIN.equals(this.userType);
    }
    
    /**
     * 是否为企业用户
     */
    public boolean isEnterprise() {
        return UserType.ENTERPRISE.equals(this.userType);
    }
    
    /**
     * 是否为新用户（注册7天内）
     */
    public boolean isNewUser() {
        if (this.getCreatedAt() == null) {
            return false;
        }
        return this.getCreatedAt().isAfter(LocalDateTime.now().minusDays(7));
    }
    
    /**
     * 是否已验证邮箱
     */
    public boolean isEmailVerified() {
        return Boolean.TRUE.equals(this.emailVerified);
    }
    
    /**
     * 是否已验证手机
     */
    public boolean isPhoneVerified() {
        return Boolean.TRUE.equals(this.phoneVerified);
    }
    
    /**
     * 是否启用双因子认证
     */
    public boolean isTwoFactorEnabled() {
        return Boolean.TRUE.equals(this.twoFactorEnabled);
    }
    
    /**
     * 更新登录信息
     */
    public void updateLoginInfo(String loginIp) {
        this.lastLoginAt = LocalDateTime.now();
        this.lastLoginIp = loginIp;
        this.loginCount = (this.loginCount == null ? 0 : this.loginCount) + 1;
    }
    
    /**
     * 验证邮箱
     */
    public void verifyEmail() {
        this.emailVerified = true;
    }
    
    /**
     * 验证手机
     */
    public void verifyPhone() {
        this.phoneVerified = true;
    }
    
    /**
     * 禁用用户
     */
    public void disable() {
        this.status = UserStatus.DISABLED;
    }
    
    /**
     * 启用用户
     */
    public void enable() {
        this.status = UserStatus.ACTIVE;
    }
    
    /**
     * 锁定用户
     */
    public void lock() {
        this.status = UserStatus.LOCKED;
    }
    

}