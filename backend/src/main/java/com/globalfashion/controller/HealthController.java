package com.globalfashion.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.globalfashion.common.result.ApiResult;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

/**
 * 健康检查和快速测试接口
 */
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @PersistenceContext
    private EntityManager entityManager;

    @GetMapping
    public ApiResult<Map<String, Object>> health() {
        Map<String, Object> data = new HashMap<>();
        data.put("status", "OK");
        data.put("timestamp", LocalDateTime.now());
        data.put("message", "系统运行正常");
        return ApiResult.success(data);
    }

    @PostMapping("/init-database")
    @Transactional
    public ApiResult<Map<String, Object>> initDatabase() {
        try {
            // 手动创建基本表结构
            String[] createTableSqls = {
                // users表
                "CREATE TABLE IF NOT EXISTS users ("
                + "  id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + "  username VARCHAR(50) UNIQUE NOT NULL,"
                + "  email VARCHAR(100) UNIQUE NOT NULL,"
                + "  password VARCHAR(100) NOT NULL,"
                + "  full_name VARCHAR(50),"
                + "  nickname VARCHAR(50),"
                + "  phone VARCHAR(20),"
                + "  avatar VARCHAR(500),"
                + "  gender VARCHAR(10),"
                + "  birth_date DATE,"
                + "  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',"
                + "  user_type VARCHAR(20) DEFAULT 'INDIVIDUAL',"
                + "  last_login_at TIMESTAMP,"
                + "  last_login_ip VARCHAR(45),"
                + "  login_count INT DEFAULT 0,"
                + "  email_verified BOOLEAN DEFAULT FALSE,"
                + "  phone_verified BOOLEAN DEFAULT FALSE,"
                + "  two_factor_enabled BOOLEAN DEFAULT FALSE,"
                + "  remark VARCHAR(200),"
                + "  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                + ")",
                // orders表
                "CREATE TABLE IF NOT EXISTS orders ("
                + "  id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + "  order_number VARCHAR(50) UNIQUE NOT NULL,"
                + "  user_id BIGINT NOT NULL,"
                + "  order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',"
                + "  payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',"
                + "  total_amount DECIMAL(12,2) NOT NULL,"
                + "  discount_amount DECIMAL(12,2) DEFAULT 0.00,"
                + "  shipping_fee DECIMAL(10,2) DEFAULT 0.00,"
                + "  paid_amount DECIMAL(12,2),"
                + "  coupon_code VARCHAR(100),"
                + "  payment_method VARCHAR(20),"
                + "  payment_transaction_id VARCHAR(100),"
                + "  payment_time TIMESTAMP,"
                + "  notes VARCHAR(500),"
                + "  shipping_name VARCHAR(100),"
                + "  shipping_phone VARCHAR(20),"
                + "  shipping_address VARCHAR(500),"
                + "  shipping_postal_code VARCHAR(50),"
                + "  shipping_country VARCHAR(100),"
                + "  shipping_state VARCHAR(100),"
                + "  shipping_city VARCHAR(100),"
                + "  shipping_company VARCHAR(100),"
                + "  tracking_number VARCHAR(100),"
                + "  delivered_time TIMESTAMP,"
                + "  cancelled_time TIMESTAMP,"
                + "  shipped_time TIMESTAMP,"
                + "  completed_time TIMESTAMP,"
                + "  cancel_reason VARCHAR(500),"
                + "  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                + ")",
                // payments表
                "CREATE TABLE IF NOT EXISTS payments ("
                + "  id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + "  order_id BIGINT NOT NULL,"
                + "  payment_method VARCHAR(30) NOT NULL,"
                + "  amount DECIMAL(12,2) NOT NULL,"
                + "  currency VARCHAR(3) NOT NULL DEFAULT 'CNY',"
                + "  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',"
                + "  fee DECIMAL(12,2) DEFAULT 0.00,"
                + "  external_transaction_id VARCHAR(100),"
                + "  gateway_transaction_id VARCHAR(100),"
                + "  gateway_response TEXT,"
                + "  payment_note TEXT,"
                + "  paid_at TIMESTAMP,"
                + "  expired_at TIMESTAMP,"
                + "  is_refundable BOOLEAN DEFAULT TRUE,"
                + "  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                + ")"
            };

            for (String sql : createTableSqls) {
                entityManager.createNativeQuery(sql).executeUpdate();
            }

            Map<String, Object> response = new HashMap<>();
            response.put("message", "数据库初始化成功");
            response.put("tablesCreated", createTableSqls.length);

            return ApiResult.success("数据库初始化成功", response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("errorType", e.getClass().getSimpleName());
            if (e.getCause() != null) {
                error.put("cause", e.getCause().getMessage());
            }
            return ApiResult.error("数据库初始化失败: " + e.getMessage());
        }
    }

    @PostMapping("/rebuild-database")
    @Transactional
    public ApiResult<Map<String, Object>> rebuildDatabase() {
        try {
            // 先删除现有表（按顺序，避免外键约束问题）
            String[] dropTableSqls = {
                "DROP TABLE IF EXISTS payment_transactions",
                "DROP TABLE IF EXISTS order_items",
                "DROP TABLE IF EXISTS payments",
                "DROP TABLE IF EXISTS orders",
                "DROP TABLE IF EXISTS users"
            };

            for (String sql : dropTableSqls) {
                entityManager.createNativeQuery(sql).executeUpdate();
            }

            // 重新创建表结构
            String[] createTableSqls = {
                // users表
                "CREATE TABLE IF NOT EXISTS users ("
                + "  id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + "  username VARCHAR(50) UNIQUE NOT NULL,"
                + "  email VARCHAR(100) UNIQUE NOT NULL,"
                + "  password VARCHAR(100) NOT NULL,"
                + "  full_name VARCHAR(50),"
                + "  nickname VARCHAR(50),"
                + "  phone VARCHAR(20),"
                + "  avatar VARCHAR(500),"
                + "  gender VARCHAR(10),"
                + "  birth_date DATE,"
                + "  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',"
                + "  user_type VARCHAR(20) DEFAULT 'INDIVIDUAL',"
                + "  last_login_at TIMESTAMP,"
                + "  last_login_ip VARCHAR(45),"
                + "  login_count INT DEFAULT 0,"
                + "  email_verified BOOLEAN DEFAULT FALSE,"
                + "  phone_verified BOOLEAN DEFAULT FALSE,"
                + "  two_factor_enabled BOOLEAN DEFAULT FALSE,"
                + "  remark VARCHAR(200),"
                + "  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                + ")",
                // orders表
                "CREATE TABLE IF NOT EXISTS orders ("
                + "  id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + "  order_number VARCHAR(50) UNIQUE NOT NULL,"
                + "  user_id BIGINT NOT NULL,"
                + "  order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',"
                + "  payment_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',"
                + "  total_amount DECIMAL(12,2) NOT NULL,"
                + "  discount_amount DECIMAL(12,2) DEFAULT 0.00,"
                + "  shipping_fee DECIMAL(10,2) DEFAULT 0.00,"
                + "  paid_amount DECIMAL(12,2),"
                + "  coupon_code VARCHAR(100),"
                + "  payment_method VARCHAR(20),"
                + "  payment_transaction_id VARCHAR(100),"
                + "  payment_time TIMESTAMP,"
                + "  notes VARCHAR(500),"
                + "  shipping_name VARCHAR(100),"
                + "  shipping_phone VARCHAR(20),"
                + "  shipping_address VARCHAR(500),"
                + "  shipping_postal_code VARCHAR(50),"
                + "  shipping_country VARCHAR(100),"
                + "  shipping_state VARCHAR(100),"
                + "  shipping_city VARCHAR(100),"
                + "  shipping_company VARCHAR(100),"
                + "  tracking_number VARCHAR(100),"
                + "  delivered_time TIMESTAMP,"
                + "  cancelled_time TIMESTAMP,"
                + "  shipped_time TIMESTAMP,"
                + "  completed_time TIMESTAMP,"
                + "  cancel_reason VARCHAR(500),"
                + "  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                + ")",
                // payments表 - 修复fee字段精度
                "CREATE TABLE IF NOT EXISTS payments ("
                + "  id BIGINT AUTO_INCREMENT PRIMARY KEY,"
                + "  order_id BIGINT NOT NULL,"
                + "  payment_method VARCHAR(30) NOT NULL,"
                + "  amount DECIMAL(12,2) NOT NULL,"
                + "  currency VARCHAR(3) NOT NULL DEFAULT 'CNY',"
                + "  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',"
                + "  fee DECIMAL(12,2) DEFAULT 0.00,"
                + "  external_transaction_id VARCHAR(100),"
                + "  gateway_transaction_id VARCHAR(100),"
                + "  gateway_response TEXT,"
                + "  payment_note TEXT,"
                + "  paid_at TIMESTAMP,"
                + "  expired_at TIMESTAMP,"
                + "  is_refundable BOOLEAN DEFAULT TRUE,"
                + "  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,"
                + "  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP"
                + ")"
            };

            for (String sql : createTableSqls) {
                entityManager.createNativeQuery(sql).executeUpdate();
            }

            Map<String, Object> response = new HashMap<>();
            response.put("message", "数据库重建成功");
            response.put("tablesDropped", dropTableSqls.length);
            response.put("tablesCreated", createTableSqls.length);

            return ApiResult.success("数据库重建成功", response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("errorType", e.getClass().getSimpleName());
            if (e.getCause() != null) {
                error.put("cause", e.getCause().getMessage());
            }
            return ApiResult.error("数据库重建失败: " + e.getMessage());
        }
    }

    @PostMapping("/create-test-order")
    @Transactional
    public ApiResult<Map<String, Object>> createTestOrder(@RequestBody Map<String, Object> request) {
        try {
            // 直接使用SQL创建订单数据
            String sql = "INSERT INTO orders (order_number, user_id, order_status, payment_status, total_amount, discount_amount, shipping_fee, shipping_name, shipping_phone, shipping_address, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            String orderNumber = "TEST_" + System.currentTimeMillis();
            entityManager.createNativeQuery(sql)
                    .setParameter(1, orderNumber)
                    .setParameter(2, 1L)
                    .setParameter(3, "PENDING")
                    .setParameter(4, "PENDING")
                    .setParameter(5, new BigDecimal("199.99"))
                    .setParameter(6, BigDecimal.ZERO)
                    .setParameter(7, BigDecimal.ZERO)
                    .setParameter(8, "测试用户")
                    .setParameter(9, "13800138000")
                    .setParameter(10, "测试地址")
                    .setParameter(11, LocalDateTime.now())
                    .setParameter(12, LocalDateTime.now())
                    .executeUpdate();

            Map<String, Object> response = new HashMap<>();
            response.put("orderId", 1L);
            response.put("orderNumber", orderNumber);
            response.put("totalAmount", new BigDecimal("199.99"));
            response.put("status", "PENDING");

            return ApiResult.success("测试订单创建成功", response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("errorType", e.getClass().getSimpleName());
            if (e.getCause() != null) {
                error.put("cause", e.getCause().getMessage());
            }
            return ApiResult.error("创建测试订单失败: " + e.getMessage());
        }
    }

    @PostMapping("/test-payment")
    @Transactional
    public ApiResult<Map<String, Object>> testPayment(@RequestBody Map<String, Object> request) {
        try {
            // 直接使用SQL创建支付数据，绕过JPA实体
            String sql = "INSERT INTO payments (order_id, payment_method, amount, currency, status, fee, expired_at, created_at, updated_at, is_refundable) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            entityManager.createNativeQuery(sql)
                    .setParameter(1, 1L)
                    .setParameter(2, "CREDIT_CARD")
                    .setParameter(3, new BigDecimal("199.99"))
                    .setParameter(4, "CNY")
                    .setParameter(5, "PENDING")
                    .setParameter(6, new BigDecimal("5.00")) // 手动设置手续费
                    .setParameter(7, LocalDateTime.now().plusMinutes(30))
                    .setParameter(8, LocalDateTime.now())
                    .setParameter(9, LocalDateTime.now())
                    .setParameter(10, true)
                    .executeUpdate();

            Map<String, Object> response = new HashMap<>();
            response.put("paymentId", 1L);
            response.put("orderId", 1L);
            response.put("amount", new BigDecimal("199.99"));
            response.put("fee", new BigDecimal("5.00"));
            response.put("status", "PENDING");

            return ApiResult.success("测试支付创建成功", response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            error.put("errorType", e.getClass().getSimpleName());
            if (e.getCause() != null) {
                error.put("cause", e.getCause().getMessage());
            }
            return ApiResult.error("测试支付创建失败: " + e.getMessage());
        }
    }
}
