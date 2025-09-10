package com.globalfashion.common.constant;

/**
 * 业务常量类
 * 
 * @author GlobalFashion
 */
public final class BusinessConstants {

    private BusinessConstants() {
        // 私有构造函数，防止实例化
    }

    // =============== 产品相关 ===============
    
    /**
     * 产品状态 - 草稿
     */
    public static final String PRODUCT_STATUS_DRAFT = "DRAFT";

    /**
     * 产品状态 - 已发布
     */
    public static final String PRODUCT_STATUS_PUBLISHED = "PUBLISHED";

    /**
     * 产品状态 - 已下架
     */
    public static final String PRODUCT_STATUS_UNPUBLISHED = "UNPUBLISHED";

    /**
     * 产品状态 - 已删除
     */
    public static final String PRODUCT_STATUS_DELETED = "DELETED";

    /**
     * 库存预警阈值
     */
    public static final int STOCK_WARNING_THRESHOLD = 10;

    // =============== 订单相关 ===============
    
    /**
     * 订单状态 - 待支付
     */
    public static final String ORDER_STATUS_PENDING = "PENDING";

    /**
     * 订单状态 - 已支付
     */
    public static final String ORDER_STATUS_PAID = "PAID";

    /**
     * 订单状态 - 已发货
     */
    public static final String ORDER_STATUS_SHIPPED = "SHIPPED";

    /**
     * 订单状态 - 已完成
     */
    public static final String ORDER_STATUS_COMPLETED = "COMPLETED";

    /**
     * 订单状态 - 已取消
     */
    public static final String ORDER_STATUS_CANCELLED = "CANCELLED";

    /**
     * 订单状态 - 已退款
     */
    public static final String ORDER_STATUS_REFUNDED = "REFUNDED";

    /**
     * 订单超时时间（分钟）
     */
    public static final int ORDER_TIMEOUT_MINUTES = 30;

    // =============== 支付相关 ===============
    
    /**
     * 支付方式 - 支付宝
     */
    public static final String PAYMENT_METHOD_ALIPAY = "ALIPAY";

    /**
     * 支付方式 - 微信支付
     */
    public static final String PAYMENT_METHOD_WECHAT = "WECHAT";

    /**
     * 支付方式 - 银行卡
     */
    public static final String PAYMENT_METHOD_BANK_CARD = "BANK_CARD";

    /**
     * 支付方式 - PayPal
     */
    public static final String PAYMENT_METHOD_PAYPAL = "PAYPAL";

    /**
     * 支付方式 - Stripe
     */
    public static final String PAYMENT_METHOD_STRIPE = "STRIPE";

    /**
     * 支付状态 - 待支付
     */
    public static final String PAYMENT_STATUS_PENDING = "PENDING";

    /**
     * 支付状态 - 支付中
     */
    public static final String PAYMENT_STATUS_PROCESSING = "PROCESSING";

    /**
     * 支付状态 - 支付成功
     */
    public static final String PAYMENT_STATUS_SUCCESS = "SUCCESS";

    /**
     * 支付状态 - 支付失败
     */
    public static final String PAYMENT_STATUS_FAILED = "FAILED";

    /**
     * 支付状态 - 已取消
     */
    public static final String PAYMENT_STATUS_CANCELLED = "CANCELLED";

    /**
     * 支付状态 - 已退款
     */
    public static final String PAYMENT_STATUS_REFUNDED = "REFUNDED";

    // =============== 用户相关 ===============
    
    /**
     * 用户类型 - 个人用户
     */
    public static final String USER_TYPE_INDIVIDUAL = "INDIVIDUAL";

    /**
     * 用户类型 - 企业用户
     */
    public static final String USER_TYPE_ENTERPRISE = "ENTERPRISE";

    /**
     * 用户状态 - 正常
     */
    public static final String USER_STATUS_ACTIVE = "ACTIVE";

    /**
     * 用户状态 - 禁用
     */
    public static final String USER_STATUS_DISABLED = "DISABLED";

    /**
     * 用户状态 - 待激活
     */
    public static final String USER_STATUS_PENDING = "PENDING";

    /**
     * 性别 - 男
     */
    public static final String GENDER_MALE = "MALE";

    /**
     * 性别 - 女
     */
    public static final String GENDER_FEMALE = "FEMALE";

    /**
     * 性别 - 未知
     */
    public static final String GENDER_UNKNOWN = "UNKNOWN";

    // =============== 优惠券相关 ===============
    
    /**
     * 优惠券类型 - 满减券
     */
    public static final String COUPON_TYPE_AMOUNT = "AMOUNT";

    /**
     * 优惠券类型 - 折扣券
     */
    public static final String COUPON_TYPE_DISCOUNT = "DISCOUNT";

    /**
     * 优惠券状态 - 未使用
     */
    public static final String COUPON_STATUS_UNUSED = "UNUSED";

    /**
     * 优惠券状态 - 已使用
     */
    public static final String COUPON_STATUS_USED = "USED";

    /**
     * 优惠券状态 - 已过期
     */
    public static final String COUPON_STATUS_EXPIRED = "EXPIRED";

    // =============== 物流相关 ===============
    
    /**
     * 物流状态 - 未发货
     */
    public static final String SHIPPING_STATUS_PENDING = "PENDING";

    /**
     * 物流状态 - 已发货
     */
    public static final String SHIPPING_STATUS_SHIPPED = "SHIPPED";

    /**
     * 物流状态 - 运输中
     */
    public static final String SHIPPING_STATUS_IN_TRANSIT = "IN_TRANSIT";

    /**
     * 物流状态 - 已送达
     */
    public static final String SHIPPING_STATUS_DELIVERED = "DELIVERED";

    /**
     * 物流状态 - 配送失败
     */
    public static final String SHIPPING_STATUS_FAILED = "FAILED";

    // =============== 审核相关 ===============
    
    /**
     * 审核状态 - 待审核
     */
    public static final String AUDIT_STATUS_PENDING = "PENDING";

    /**
     * 审核状态 - 审核通过
     */
    public static final String AUDIT_STATUS_APPROVED = "APPROVED";

    /**
     * 审核状态 - 审核拒绝
     */
    public static final String AUDIT_STATUS_REJECTED = "REJECTED";

    // =============== 消息相关 ===============
    
    /**
     * 消息类型 - 系统消息
     */
    public static final String MESSAGE_TYPE_SYSTEM = "SYSTEM";

    /**
     * 消息类型 - 订单消息
     */
    public static final String MESSAGE_TYPE_ORDER = "ORDER";

    /**
     * 消息类型 - 促销消息
     */
    public static final String MESSAGE_TYPE_PROMOTION = "PROMOTION";

    /**
     * 消息状态 - 未读
     */
    public static final String MESSAGE_STATUS_UNREAD = "UNREAD";

    /**
     * 消息状态 - 已读
     */
    public static final String MESSAGE_STATUS_READ = "READ";
}