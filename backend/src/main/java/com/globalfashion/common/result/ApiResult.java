package com.globalfashion.common.result;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 统一API响应结果类
 *
 * @param <T> 数据类型
 * @author GlobalFashion
 */
@Schema(description = "统一API响应结果")
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@Accessors(chain = true)
public class ApiResult<T> {

    @Schema(description = "响应状态码", example = "200")
    private Integer code;

    @Schema(description = "响应消息", example = "操作成功")
    private String message;

    @Schema(description = "响应数据")
    private T data;

    @Schema(description = "响应时间", example = "2024-01-01 12:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timestamp;

    @Schema(description = "请求追踪ID", example = "req-12345")
    private String traceId;

    // 私有构造函数
    private ApiResult() {
        this.timestamp = LocalDateTime.now();
    }

    private ApiResult(Integer code, String message, T data) {
        this();
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 成功响应（无数据）
     */
    public static <T> ApiResult<T> success() {
        return new ApiResult<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), null);
    }

    /**
     * 成功响应（带数据）
     */
    public static <T> ApiResult<T> success(T data) {
        return new ApiResult<>(ResultCode.SUCCESS.getCode(), ResultCode.SUCCESS.getMessage(), data);
    }

    /**
     * 成功响应（自定义消息）
     */
    public static <T> ApiResult<T> success(String message, T data) {
        return new ApiResult<>(ResultCode.SUCCESS.getCode(), message, data);
    }

    /**
     * 失败响应（使用错误码）
     */
    public static <T> ApiResult<T> error(ResultCode resultCode) {
        return new ApiResult<>(resultCode.getCode(), resultCode.getMessage(), null);
    }

    /**
     * 失败响应（自定义消息）
     */
    public static <T> ApiResult<T> error(String message) {
        return new ApiResult<>(ResultCode.INTERNAL_SERVER_ERROR.getCode(), message, null);
    }

    /**
     * 失败响应（自定义错误码和消息）
     */
    public static <T> ApiResult<T> error(Integer code, String message) {
        return new ApiResult<>(code, message, null);
    }

    /**
     * 根据布尔值返回成功或失败
     */
    public static <T> ApiResult<T> result(boolean success) {
        return success ? success() : error(ResultCode.OPERATION_FAILED);
    }

    /**
     * 根据布尔值返回成功或失败（带数据）
     */
    public static <T> ApiResult<T> result(boolean success, T data) {
        return success ? success(data) : error(ResultCode.OPERATION_FAILED);
    }

    /**
     * 未授权响应
     */
    public static <T> ApiResult<T> unauthorized() {
        return new ApiResult<>(ResultCode.UNAUTHORIZED.getCode(), ResultCode.UNAUTHORIZED.getMessage(), null);
    }

    /**
     * 未授权响应（自定义消息）
     */
    public static <T> ApiResult<T> unauthorized(String message) {
        return new ApiResult<>(ResultCode.UNAUTHORIZED.getCode(), message, null);
    }

    /**
     * 禁止访问响应
     */
    public static <T> ApiResult<T> forbidden() {
        return new ApiResult<>(ResultCode.FORBIDDEN.getCode(), ResultCode.FORBIDDEN.getMessage(), null);
    }

    /**
     * 禁止访问响应（自定义消息）
     */
    public static <T> ApiResult<T> forbidden(String message) {
        return new ApiResult<>(ResultCode.FORBIDDEN.getCode(), message, null);
    }

    /**
     * 资源不存在响应
     */
    public static <T> ApiResult<T> notFound() {
        return new ApiResult<>(ResultCode.NOT_FOUND.getCode(), ResultCode.NOT_FOUND.getMessage(), null);
    }

    /**
     * 资源不存在响应（自定义消息）
     */
    public static <T> ApiResult<T> notFound(String message) {
        return new ApiResult<>(ResultCode.NOT_FOUND.getCode(), message, null);
    }

    /**
     * 判断是否成功
     */
    public boolean isSuccess() {
        return ResultCode.SUCCESS.getCode().equals(this.code);
    }

}
