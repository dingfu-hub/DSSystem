package com.globalfashion.common.util;

import org.apache.commons.lang3.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * ID生成器工具类
 * 
 * @author GlobalFashion
 */
public class IdGenerator {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    /**
     * 生成UUID（无连字符）
     */
    public static String generateUuid() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 生成带前缀的UUID
     */
    public static String generateUuid(String prefix) {
        return prefix + generateUuid();
    }

    /**
     * 生成时间戳ID
     */
    public static String generateTimestampId() {
        return LocalDateTime.now().format(DATE_TIME_FORMATTER) + generateRandomString(6);
    }

    /**
     * 生成带前缀的时间戳ID
     */
    public static String generateTimestampId(String prefix) {
        return prefix + generateTimestampId();
    }

    /**
     * 生成订单号
     */
    public static String generateOrderNumber() {
        return "ORD" + generateTimestampId();
    }

    /**
     * 生成支付流水号
     */
    public static String generatePaymentNumber() {
        return "PAY" + generateTimestampId();
    }

    /**
     * 生成退款流水号
     */
    public static String generateRefundNumber() {
        return "REF" + generateTimestampId();
    }

    /**
     * 生成SKU编码
     */
    public static String generateSku(String categoryCode) {
        if (StringUtils.isBlank(categoryCode)) {
            categoryCode = "SKU";
        }
        return categoryCode.toUpperCase() + generateTimestampId();
    }

    /**
     * 生成随机字符串
     */
    public static String generateRandomString(int length) {
        String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(index));
        }
        return sb.toString();
    }

    /**
     * 生成数字随机字符串
     */
    public static String generateRandomNumber(int length) {
        String chars = "0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            int index = (int) (Math.random() * chars.length());
            sb.append(chars.charAt(index));
        }
        return sb.toString();
    }
}