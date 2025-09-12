package com.globalfashion.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.converter.EntityDtoConverter;
import com.globalfashion.common.result.ApiResult;
import com.globalfashion.dto.request.PageRequest;
import com.globalfashion.dto.request.UserRegisterRequest;
import com.globalfashion.dto.response.PageResponse;
import com.globalfashion.dto.response.UserResponse;
import com.globalfashion.entity.User;
import com.globalfashion.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * 用户控制器
 */
@Tag(name = "用户管理", description = "用户相关的API接口")
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    
    private final UserService userService;
    private final EntityDtoConverter converter;
    
    public UserController(UserService userService, EntityDtoConverter converter) {
        this.userService = userService;
        this.converter = converter;
    }
    
    /**
     * 将Spring Data Page<User>转换为PageResponse<UserResponse>
     */
    private PageResponse<UserResponse> convertToUserResponsePage(Page<User> userPage, PageRequest pageRequest) {
        List<UserResponse> responseList = converter.toUserResponseList(userPage.getContent());
        
        PageResponse<UserResponse> pageResponse = new PageResponse<>();
        pageResponse.setContent(responseList)
                   .setTotalElements(userPage.getTotalElements())
                   .setTotalPages(userPage.getTotalPages())
                   .setCurrentPage(pageRequest.getPage())
                   .setPageSize(pageRequest.getSize())
                   .setFirst(userPage.isFirst())
                   .setLast(userPage.isLast())
                   .setHasNext(userPage.hasNext())
                   .setHasPrevious(userPage.hasPrevious());
                   
        return pageResponse;
    }
    
    /**
     * 获取所有活跃用户（分页）
     */
    @Operation(summary = "获取活跃用户列表", description = "分页获取所有活跃状态的用户")
    @GetMapping
    public ApiResult<PageResponse<UserResponse>> getAllActiveUsers(
            @Parameter(description = "分页参数") @Valid @ModelAttribute PageRequest pageRequest) {
        log.info("分页获取活跃用户列表，页码: {}, 页大小: {}", pageRequest.getPage(), pageRequest.getSize());
        
        // 创建分页参数
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
            pageRequest.getPage() - 1, // Spring Data从0开始
            pageRequest.getSize(),
            Sort.Direction.fromString(pageRequest.getDirection()),
            pageRequest.getSort()
        );
        
        Page<User> userPage = userService.findActiveUsers(pageable);
        PageResponse<UserResponse> pageResponse = convertToUserResponsePage(userPage, pageRequest);
        
        return ApiResult.success(pageResponse);
    }
    
    /**
     * 根据ID获取用户详情
     */
    @Operation(summary = "获取用户详情", description = "根据用户ID获取用户详细信息")
    @GetMapping("/{id}")
    public ApiResult<UserResponse> getUserById(
            @Parameter(description = "用户ID") @PathVariable("id") Long id) {
        log.info("根据ID获取用户: {}", id);
        
        Optional<User> user = userService.findById(id);
        if (user.isEmpty()) {
            return ApiResult.error("用户不存在");
        }
        
        UserResponse response = converter.toUserResponse(user.get());
        return ApiResult.success(response);
    }
    
    /**
     * 注册用户
     */
    @Operation(summary = "用户注册", description = "创建新的用户账户")
    @PostMapping
    public ApiResult<UserResponse> createUser(
            @Parameter(description = "用户注册请求") @Valid @RequestBody UserRegisterRequest request) {
        log.info("注册用户: {}", request.getUsername());
        
        User user = converter.toUserEntity(request);
        User createdUser = userService.createUser(user);
        UserResponse response = converter.toUserResponse(createdUser);
        
        return ApiResult.success("用户注册成功", response);
    }
    
    /**
     * 更新用户信息
     */
    @Operation(summary = "更新用户信息", description = "根据用户ID更新用户信息")
    @PutMapping("/{id}")
    public ApiResult<UserResponse> updateUser(
            @Parameter(description = "用户ID") @PathVariable("id") Long id,
            @Parameter(description = "用户注册请求") @Valid @RequestBody UserRegisterRequest request) {
        log.info("更新用户: {}", id);
        
        Optional<User> existingUserOpt = userService.findById(id);
        if (existingUserOpt.isEmpty()) {
            return ApiResult.error("用户不存在");
        }
        
        User existingUser = existingUserOpt.get();
        // 更新用户信息（保留原有ID和创建时间）
        if (request.getUsername() != null) existingUser.setUsername(request.getUsername());
        if (request.getEmail() != null) existingUser.setEmail(request.getEmail());
        if (request.getFullName() != null) existingUser.setFullName(request.getFullName());
        if (request.getNickname() != null) existingUser.setNickname(request.getNickname());
        if (request.getPhone() != null) existingUser.setPhone(request.getPhone());
        if (request.getGender() != null) existingUser.setGender(request.getGender());
        if (request.getBirthDate() != null) existingUser.setBirthDate(request.getBirthDate());
        
        User updatedUser = userService.updateUser(existingUser);
        UserResponse response = converter.toUserResponse(updatedUser);
        
        return ApiResult.success("用户信息更新成功", response);
    }
    
    /**
     * 删除用户
     */
    @Operation(summary = "删除用户", description = "根据用户ID删除用户")
    @DeleteMapping("/{id}")
    public ApiResult<String> deleteUser(
            @Parameter(description = "用户ID") @PathVariable("id") Long id) {
        log.info("删除用户: {}", id);
        
        Optional<User> existingUser = userService.findById(id);
        if (existingUser.isEmpty()) {
            return ApiResult.error("用户不存在");
        }
        
        userService.deleteUser(id);
        return ApiResult.success("用户删除成功");
    }
    
    /**
     * 根据用户名查找用户
     */
    @Operation(summary = "根据用户名查找用户", description = "根据用户名获取用户信息")
    @GetMapping("/username/{username}")
    public ApiResult<UserResponse> getUserByUsername(
            @Parameter(description = "用户名") @PathVariable("username") String username) {
        log.info("根据用户名查找用户: {}", username);
        
        Optional<User> user = userService.findByUsername(username);
        if (user.isEmpty()) {
            return ApiResult.error("用户不存在");
        }
        
        UserResponse response = converter.toUserResponse(user.get());
        return ApiResult.success(response);
    }
}
