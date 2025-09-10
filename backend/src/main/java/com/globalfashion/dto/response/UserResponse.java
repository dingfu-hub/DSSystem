package com.globalfashion.dto.response;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.globalfashion.dto.base.BaseDTO;
import com.globalfashion.entity.User;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 用户响应DTO
 * 
 * @author GlobalFashion
 */
@Schema(description = "用户响应")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
public class UserResponse extends BaseDTO {

    @Schema(description = "用户名", example = "john_doe")
    private String username;

    @Schema(description = "邮箱地址", example = "john@example.com")
    private String email;

    @Schema(description = "真实姓名", example = "张三")
    private String fullName;

    @Schema(description = "昵称", example = "小张")
    private String nickname;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "性别", example = "MALE")
    private User.Gender gender;

    @Schema(description = "生日", example = "1990-01-01")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthDate;

    @Schema(description = "用户状态", example = "ACTIVE")
    private User.UserStatus status;

    @Schema(description = "用户类型", example = "INDIVIDUAL")
    private User.UserType userType;

    @Schema(description = "最后登录时间", example = "2024-01-01 12:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lastLoginAt;

    @Schema(description = "最后登录IP", example = "192.168.1.1")
    private String lastLoginIp;

    @Schema(description = "登录次数", example = "10")
    private Integer loginCount;

    @Schema(description = "邮箱是否已验证", example = "true")
    private Boolean emailVerified;

    @Schema(description = "手机号是否已验证", example = "true")
    private Boolean phoneVerified;

    @Schema(description = "是否启用双因子认证", example = "false")
    private Boolean twoFactorEnabled;

    @Schema(description = "备注")
    private String remark;


}