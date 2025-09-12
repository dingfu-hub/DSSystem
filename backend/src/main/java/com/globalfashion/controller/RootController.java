package com.globalfashion.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * 根路径控制器
 * 处理根路径和欢迎页面请求
 * 
 * @author GlobalFashion
 */
@Tag(name = "首页", description = "首页和欢迎页面相关接口")
@RestController
public class RootController {

    /**
     * 根路径欢迎页面
     */
    @Operation(summary = "欢迎页面", description = "系统根路径欢迎页面")
    @GetMapping("/")
    public ApiResult<String> welcome() {
        return ApiResult.success("欢迎访问全球服装鞋类独立站", 
            "Global Fashion Store API 服务已启动，版本 v1.0.0 🎉");
    }

    /**
     * 系统信息页面
     */
    @Operation(summary = "系统信息", description = "获取系统基本信息")
    @GetMapping("/info")
    public ApiResult<Object> info() {
        return ApiResult.success("系统信息", java.util.Map.of(
            "name", "全球服装鞋类独立站",
            "description", "企业级跨境电商平台",
            "version", "v1.0.0",
            "status", "运行中",
            "features", java.util.List.of(
                "ToB + ToC 双业务模式",
                "多语言多货币支持", 
                "AI智能推荐",
                "SEO优化",
                "企业级架构"
            )
        ));
    }
}