package com.globalfashion.common.constant;

/**
 * 系统常量类
 * 
 * @author GlobalFashion
 */
public final class CommonConstants {

    private CommonConstants() {
        // 私有构造函数，防止实例化
    }

    // =============== 系统常量 ===============
    
    /**
     * 系统名称
     */
    public static final String SYSTEM_NAME = "Global Fashion Store";

    /**
     * 系统版本
     */
    public static final String SYSTEM_VERSION = "1.0.0";

    /**
     * 默认页面大小
     */
    public static final int DEFAULT_PAGE_SIZE = 20;

    /**
     * 最大页面大小
     */
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * 默认排序字段
     */
    public static final String DEFAULT_SORT_FIELD = "id";

    /**
     * 默认排序方向
     */
    public static final String DEFAULT_SORT_DIRECTION = "ASC";

    // =============== 字符编码 ===============
    
    /**
     * UTF-8编码
     */
    public static final String UTF8 = "UTF-8";

    /**
     * GBK编码
     */
    public static final String GBK = "GBK";

    // =============== 日期时间格式 ===============
    
    /**
     * 日期格式：yyyy-MM-dd
     */
    public static final String DATE_FORMAT = "yyyy-MM-dd";

    /**
     * 时间格式：HH:mm:ss
     */
    public static final String TIME_FORMAT = "HH:mm:ss";

    /**
     * 日期时间格式：yyyy-MM-dd HH:mm:ss
     */
    public static final String DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    /**
     * 时间戳格式：yyyyMMddHHmmss
     */
    public static final String TIMESTAMP_FORMAT = "yyyyMMddHHmmss";

    // =============== 缓存相关 ===============
    
    /**
     * 缓存前缀分隔符
     */
    public static final String CACHE_SEPARATOR = ":";

    /**
     * 用户缓存前缀
     */
    public static final String USER_CACHE_PREFIX = "user";

    /**
     * 产品缓存前缀
     */
    public static final String PRODUCT_CACHE_PREFIX = "product";

    /**
     * 分类缓存前缀
     */
    public static final String CATEGORY_CACHE_PREFIX = "category";

    /**
     * 品牌缓存前缀
     */
    public static final String BRAND_CACHE_PREFIX = "brand";

    // =============== 状态码 ===============
    
    /**
     * 启用状态
     */
    public static final int STATUS_ENABLED = 1;

    /**
     * 禁用状态
     */
    public static final int STATUS_DISABLED = 0;

    /**
     * 删除状态
     */
    public static final int STATUS_DELETED = -1;

    // =============== 用户相关 ===============
    
    /**
     * 超级管理员角色
     */
    public static final String ROLE_SUPER_ADMIN = "SUPER_ADMIN";

    /**
     * 管理员角色
     */
    public static final String ROLE_ADMIN = "ADMIN";

    /**
     * 普通用户角色
     */
    public static final String ROLE_USER = "USER";

    /**
     * 默认密码
     */
    public static final String DEFAULT_PASSWORD = "123456";

    /**
     * 密码最小长度
     */
    public static final int PASSWORD_MIN_LENGTH = 6;

    /**
     * 密码最大长度
     */
    public static final int PASSWORD_MAX_LENGTH = 20;

    // =============== 文件相关 ===============
    
    /**
     * 文件上传路径
     */
    public static final String UPLOAD_PATH = "/uploads/";

    /**
     * 图片文件扩展名
     */
    public static final String[] IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"};

    /**
     * 文档文件扩展名
     */
    public static final String[] DOCUMENT_EXTENSIONS = {".pdf", ".doc", ".docx", ".xls", ".xlsx", ".ppt", ".pptx"};

    /**
     * 最大文件大小（10MB）
     */
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    // =============== 正则表达式 ===============
    
    /**
     * 邮箱正则表达式
     */
    public static final String EMAIL_REGEX = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";

    /**
     * 手机号正则表达式
     */
    public static final String PHONE_REGEX = "^[1][3-9]\\d{9}$";

    /**
     * 用户名正则表达式（4-20位字母数字下划线）
     */
    public static final String USERNAME_REGEX = "^[a-zA-Z0-9_]{4,20}$";

    /**
     * 密码正则表达式（6-20位，至少包含字母和数字）
     */
    public static final String PASSWORD_REGEX = "^(?=.*[a-zA-Z])(?=.*\\d)[a-zA-Z\\d!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]{6,20}$";
}