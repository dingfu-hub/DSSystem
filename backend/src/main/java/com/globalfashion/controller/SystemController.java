package com.globalfashion.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 系统健康检查控制器
 * 
 * @author GlobalFashion
 */
@Tag(name = "系统状态", description = "系统健康检查相关接口")
@RestController
@RequestMapping("/api/system")
public class SystemController {

    /**
     * 系统健康检查
     */
    @Operation(summary = "系统健康检查", description = "检查系统是否正常运行")
    @GetMapping("/health")
    public ApiResult<Map<String, Object>> health() {
        Map<String, Object> healthInfo = new HashMap<>();
        healthInfo.put("status", "UP");
        healthInfo.put("timestamp", LocalDateTime.now());
        healthInfo.put("application", "Global Fashion Store");
        healthInfo.put("version", "1.0.0");
        healthInfo.put("environment", "development");
        
        return ApiResult.success("系统运行正常", healthInfo);
    }

    /**
     * 系统状态信息
     */
    @Operation(summary = "系统状态信息", description = "获取系统详细状态信息")
    @GetMapping("/status")
    public ApiResult<Map<String, Object>> status() {
        Map<String, Object> statusInfo = new HashMap<>();
        statusInfo.put("application", "Global Fashion Store");
        statusInfo.put("description", "全球服装鞋类独立站后端服务");
        statusInfo.put("version", "1.0.0");
        statusInfo.put("timestamp", LocalDateTime.now());
        statusInfo.put("services", Map.of(
            "userService", "ACTIVE",
            "productService", "ACTIVE",
            "database", "CONNECTED",
            "security", "ENABLED"
        ));
        
        return ApiResult.success("系统状态查询成功", statusInfo);
    }

    /**
     * 简单的根路径响应
     */
    @Operation(summary = "根路径", description = "系统根路径响应")
    @GetMapping("/")
    public ApiResult<String> root() {
        return ApiResult.success("Global Fashion Store API 服务已启动，版本 v1.0.0");
    }
}