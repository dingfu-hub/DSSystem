package com.globalfashion.common.result;

/**
 * 统一响应状态码枚举
 * 
 * @author GlobalFashion
 */
public enum ResultCode {

    // 成功状态码
    SUCCESS(200, "操作成功"),

    // 客户端错误状态码 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "禁止访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    CONFLICT(409, "资源冲突"),
    UNPROCESSABLE_ENTITY(422, "请求参数验证失败"),
    TOO_MANY_REQUESTS(429, "请求过于频繁"),

    // 服务端错误状态码 5xx
    INTERNAL_SERVER_ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),

    // 业务错误状态码 1xxx
    OPERATION_FAILED(1001, "操作失败"),
    DATA_NOT_EXIST(1002, "数据不存在"),
    DATA_ALREADY_EXIST(1003, "数据已存在"),
    DATA_INVALID(1004, "数据无效"),
    OPERATION_NOT_ALLOWED(1005, "操作不被允许"),

    // 用户相关错误码 2xxx
    USER_NOT_EXIST(2001, "用户不存在"),
    USER_ALREADY_EXIST(2002, "用户已存在"),
    PASSWORD_ERROR(2003, "密码错误"),
    PASSWORD_TOO_WEAK(2004, "密码强度不够"),
    USER_DISABLED(2005, "用户已被禁用"),
    USER_NOT_ACTIVATED(2006, "用户未激活"),
    LOGIN_EXPIRED(2007, "登录已过期"),
    TOKEN_INVALID(2008, "令牌无效"),
    TOKEN_EXPIRED(2009, "令牌已过期"),

    // 产品相关错误码 3xxx
    PRODUCT_NOT_EXIST(3001, "产品不存在"),
    PRODUCT_OUT_OF_STOCK(3002, "产品库存不足"),
    PRODUCT_ALREADY_EXIST(3003, "产品已存在"),
    SKU_ALREADY_EXIST(3004, "SKU已存在"),
    PRODUCT_PRICE_INVALID(3005, "产品价格无效"),

    // 订单相关错误码 4xxx
    ORDER_NOT_EXIST(4001, "订单不存在"),
    ORDER_STATUS_INVALID(4002, "订单状态无效"),
    ORDER_CANNOT_CANCEL(4003, "订单无法取消"),
    ORDER_ALREADY_PAID(4004, "订单已支付"),
    ORDER_AMOUNT_INVALID(4005, "订单金额无效"),

    // 支付相关错误码 5xxx
    PAYMENT_FAILED(5001, "支付失败"),
    PAYMENT_CANCELLED(5002, "支付已取消"),
    PAYMENT_EXPIRED(5003, "支付已过期"),
    PAYMENT_AMOUNT_INVALID(5004, "支付金额无效"),
    PAYMENT_METHOD_NOT_SUPPORTED(5005, "不支持的支付方式"),

    // 文件相关错误码 6xxx
    FILE_UPLOAD_FAILED(6001, "文件上传失败"),
    FILE_TYPE_NOT_SUPPORTED(6002, "不支持的文件类型"),
    FILE_SIZE_EXCEEDED(6003, "文件大小超限"),
    FILE_NOT_EXIST(6004, "文件不存在"),

    // 缓存相关错误码 7xxx
    CACHE_ERROR(7001, "缓存异常"),
    CACHE_KEY_NOT_EXIST(7002, "缓存键不存在"),

    // 第三方服务错误码 8xxx
    THIRD_PARTY_SERVICE_ERROR(8001, "第三方服务异常"),
    SMS_SEND_FAILED(8002, "短信发送失败"),
    EMAIL_SEND_FAILED(8003, "邮件发送失败"),
    AI_SERVICE_ERROR(8004, "AI服务异常"),

    // 系统配置错误码 9xxx
    CONFIG_ERROR(9001, "系统配置错误"),
    DATABASE_ERROR(9002, "数据库异常"),
    NETWORK_ERROR(9003, "网络异常"),
    PERMISSION_DENIED(9004, "权限不足");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    /**
     * 根据状态码获取枚举
     */
    public static ResultCode fromCode(Integer code) {
        for (ResultCode resultCode : ResultCode.values()) {
            if (resultCode.getCode().equals(code)) {
                return resultCode;
            }
        }
        return INTERNAL_SERVER_ERROR;
    }

    @Override
    public String toString() {
        return "ResultCode{" +
                "code=" + code +
                ", message='" + message + '\'' +
                '}';
    }
}