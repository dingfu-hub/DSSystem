package com.globalfashion;

import java.time.LocalDateTime;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 全球服装电商系统最小化启动类
 * 仅包含基础Web功能，用于验证服务启动
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@SpringBootApplication
@RestController
public class GlobalFashionMinimalApplication {

    public static void main(String[] args) {
        System.out.println("===========================================");
        System.out.println("正在启动全球服装电商系统...");
        System.out.println("===========================================");
        
        SpringApplication.run(GlobalFashionMinimalApplication.class, args);
        
        System.out.println("===========================================");
        System.out.println("全球服装电商系统启动成功！");
        System.out.println("访问地址: http://localhost:8088");
        System.out.println("健康检查: http://localhost:8088/health");
        System.out.println("API状态: http://localhost:8088/api/status");
        System.out.println("===========================================");
    }

    @GetMapping("/")
    public String home() {
        return "<!DOCTYPE html>" +
               "<html><head><title>全球服装电商 - 时尚引领生活</title>" +
               "<meta charset='UTF-8'>" +
               "<meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=0'>" +
               "<meta name='format-detection' content='telephone=no'>" +
               "<style>" +
               "* { margin: 0; padding: 0; box-sizing: border-box; -webkit-tap-highlight-color: transparent; }" +
               "body { font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; font-size: 16px; line-height: 1.5; overflow-x: hidden; }" +
               ".header { background: #fff; box-shadow: 0 2px 10px rgba(0,0,0,0.1); position: sticky; top: 0; z-index: 100; }" +
               ".nav { max-width: 1200px; margin: 0 auto; display: flex; justify-content: space-between; align-items: center; padding: 1rem 2rem; }" +
               ".logo { font-size: 1.8rem; font-weight: bold; color: #e74c3c; }" +
               ".nav-menu { display: flex; list-style: none; gap: 2rem; }" +
               ".nav-menu a { text-decoration: none; color: #333; font-weight: 500; transition: color 0.3s; }" +
               ".nav-menu a:hover { color: #e74c3c; }" +
               ".search-box { display: flex; align-items: center; gap: 1rem; }" +
               ".search-input { padding: 0.5rem 1rem; border: 2px solid #eee; border-radius: 25px; width: 300px; }" +
               ".search-btn { background: #e74c3c; color: white; border: none; padding: 0.5rem 1rem; border-radius: 25px; cursor: pointer; }" +
               ".user-actions { display: flex; gap: 1rem; align-items: center; }" +
               ".user-actions a { color: #333; text-decoration: none; padding: 0.5rem; }" +
               ".banner { height: 400px; background: linear-gradient(45deg, #667eea, #764ba2); color: white; display: flex; align-items: center; justify-content: center; }" +
               ".banner-content { text-align: center; }" +
               ".banner h1 { font-size: 3rem; margin-bottom: 1rem; }" +
               ".banner p { font-size: 1.2rem; margin-bottom: 2rem; }" +
               ".shop-now { background: #e74c3c; color: white; padding: 1rem 2rem; border-radius: 25px; text-decoration: none; font-weight: bold; }" +
               ".categories { max-width: 1200px; margin: 3rem auto; padding: 0 2rem; }" +
               ".section-title { font-size: 2rem; text-align: center; margin-bottom: 2rem; color: #333; }" +
               ".category-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 2rem; }" +
               ".category-card { background: white; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.1); overflow: hidden; transition: transform 0.3s; }" +
               ".category-card:hover { transform: translateY(-5px); }" +
               ".category-img { height: 150px; background: #f8f9fa; display: flex; align-items: center; justify-content: center; font-size: 3rem; }" +
               ".category-info { padding: 1rem; text-align: center; }" +
               ".category-name { font-weight: bold; color: #333; margin-bottom: 0.5rem; }" +
               ".category-count { color: #666; font-size: 0.9rem; }" +
               ".products { background: #f8f9fa; padding: 3rem 0; }" +
               ".products-container { max-width: 1200px; margin: 0 auto; padding: 0 2rem; }" +
               ".product-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 2rem; }" +
               ".product-card { background: white; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.1); overflow: hidden; transition: transform 0.3s; }" +
               ".product-card:hover { transform: translateY(-5px); }" +
               ".product-img { height: 200px; background: #eee; display: flex; align-items: center; justify-content: center; font-size: 2rem; }" +
               ".product-info { padding: 1rem; }" +
               ".product-name { font-weight: bold; margin-bottom: 0.5rem; }" +
               ".product-price { color: #e74c3c; font-size: 1.2rem; font-weight: bold; margin-bottom: 0.5rem; }" +
               ".product-desc { color: #666; font-size: 0.9rem; margin-bottom: 1rem; }" +
               ".add-cart { background: #e74c3c; color: white; border: none; padding: 0.5rem 1rem; border-radius: 6px; cursor: pointer; width: 100%; }" +
               ".footer { background: #333; color: white; padding: 2rem 0; text-align: center; }" +
               "@media (max-width: 768px) { .nav { flex-direction: column; gap: 1rem; } .search-box { order: -1; } .banner h1 { font-size: 2rem; } }" +
               "</style></head><body>" +
               "<header class='header'>" +
               "<nav class='nav'>" +
               "<div class='logo'>🛍️ 全球服装</div>" +
               "<ul class='nav-menu'>" +
               "<li><a href='/'>首页</a></li>" +
               "<li><a href='/products'>男装</a></li>" +
               "<li><a href='/products'>女装</a></li>" +
               "<li><a href='/products'>童装</a></li>" +
               "<li><a href='/products'>鞋类</a></li>" +
               "<li><a href='/products'>配饰</a></li>" +
               "</ul>" +
               "<div class='search-box'>" +
               "<input type='text' placeholder='搜索商品...' class='search-input'>" +
               "<button class='search-btn'>搜索</button>" +
               "</div>" +
               "<div class='user-actions'>" +
               "<a href='/profile'>👤 登录</a>" +
               "<a href='/cart'>🛒 购物车(0)</a>" +
               "</div>" +
               "</nav>" +
               "</header>" +
               "<section class='banner'>" +
               "<div class='banner-content'>" +
               "<h1>时尚引领生活</h1>" +
               "<p>全球精选品牌 | 品质保证 | 快速配送</p>" +
               "<a href='/products' class='shop-now'>立即购物</a>" +
               "</div>" +
               "</section>" +
               "<section class='categories'>" +
               "<h2 class='section-title'>热门分类</h2>" +
               "<div class='category-grid'>" +
               "<div class='category-card'><div class='category-img'>👕</div><div class='category-info'><div class='category-name'>男装</div><div class='category-count'>1,250+ 商品</div></div></div>" +
               "<div class='category-card'><div class='category-img'>👗</div><div class='category-info'><div class='category-name'>女装</div><div class='category-count'>2,180+ 商品</div></div></div>" +
               "<div class='category-card'><div class='category-img'>👶</div><div class='category-info'><div class='category-name'>童装</div><div class='category-count'>980+ 商品</div></div></div>" +
               "<div class='category-card'><div class='category-img'>👟</div><div class='category-info'><div class='category-name'>运动鞋</div><div class='category-count'>650+ 商品</div></div></div>" +
               "<div class='category-card'><div class='category-img'>👞</div><div class='category-info'><div class='category-name'>正装鞋</div><div class='category-count'>420+ 商品</div></div></div>" +
               "<div class='category-card'><div class='category-img'>👒</div><div class='category-info'><div class='category-name'>配饰</div><div class='category-count'>1,680+ 商品</div></div></div>" +
               "</div>" +
               "</section>" +
               "<section class='products'>" +
               "<div class='products-container'>" +
               "<h2 class='section-title'>热销商品</h2>" +
               "<div class='product-grid'>" +
               "<div class='product-card'>" +
               "<div class='product-img'>👕</div>" +
               "<div class='product-info'>" +
               "<div class='product-name'>经典商务衬衫</div>" +
               "<div class='product-price'>¥299</div>" +
               "<div class='product-desc'>高品质纯棉面料，商务休闲两相宜</div>" +
               "<button class='add-cart'>加入购物车</button>" +
               "</div></div>" +
               "<div class='product-card'>" +
               "<div class='product-img'>👗</div>" +
               "<div class='product-info'>" +
               "<div class='product-name'>时尚连衣裙</div>" +
               "<div class='product-price'>¥459</div>" +
               "<div class='product-desc'>优雅设计，展现女性魅力</div>" +
               "<button class='add-cart'>加入购物车</button>" +
               "</div></div>" +
               "<div class='product-card'>" +
               "<div class='product-img'>👟</div>" +
               "<div class='product-info'>" +
               "<div class='product-name'>运动跑鞋</div>" +
               "<div class='product-price'>¥699</div>" +
               "<div class='product-desc'>专业运动科技，舒适透气</div>" +
               "<button class='add-cart'>加入购物车</button>" +
               "</div></div>" +
               "<div class='product-card'>" +
               "<div class='product-img'>🧥</div>" +
               "<div class='product-info'>" +
               "<div class='product-name'>羽绒外套</div>" +
               "<div class='product-price'>¥899</div>" +
               "<div class='product-desc'>保暖舒适，时尚百搭</div>" +
               "<button class='add-cart'>加入购物车</button>" +
               "</div></div>" +
               "<div class='product-card'>" +
               "<div class='product-img'>👖</div>" +
               "<div class='product-info'>" +
               "<div class='product-name'>修身牛仔裤</div>" +
               "<div class='product-price'>¥359</div>" +
               "<div class='product-desc'>经典设计，修身显瘦</div>" +
               "<button class='add-cart'>加入购物车</button>" +
               "</div></div>" +
               "<div class='product-card'>" +
               "<div class='product-img'>👒</div>" +
               "<div class='product-info'>" +
               "<div class='product-name'>时尚帽子</div>" +
               "<div class='product-price'>¥129</div>" +
               "<div class='product-desc'>防晒遮阳，时尚单品</div>" +
               "<button class='add-cart'>加入购物车</button>" +
               "</div></div>" +
               "</div>" +
               "</div>" +
               "</section>" +
               "<footer class='footer'>" +
               "<p>&copy; 2025 全球服装电商. 时尚引领生活，品质成就未来.</p>" +
               "</footer>" +
               "</body></html>";
    }

    @GetMapping("/health")
    public String health() {
        return "{\n" +
               "  \"status\": \"UP\",\n" +
               "  \"timestamp\": \"" + LocalDateTime.now() + "\",\n" +
               "  \"service\": \"Global Fashion Store\",\n" +
               "  \"version\": \"1.0.0\",\n" +
               "  \"environment\": \"development\",\n" +
               "  \"port\": 8088\n" +
               "}";
    }
    
    @GetMapping("/api/status")
    public String apiStatus() {
        return "{\n" +
               "  \"apiStatus\": \"AVAILABLE\",\n" +
               "  \"message\": \"电商系统API服务可用\",\n" +
               "  \"timestamp\": \"" + LocalDateTime.now() + "\",\n" +
               "  \"endpoints\": [\"/\", \"/health\", \"/api/status\", \"/info\", \"/products\", \"/categories\", \"/cart\", \"/profile\"]\n" +
               "}";
    }

    @GetMapping("/info")
    public String info() {
        return "<!DOCTYPE html>" +
               "<html><head><title>系统信息</title><meta charset='UTF-8'>" +
               "<style>body{font-family:Arial;margin:40px;background:#f5f5f5}" +
               ".container{background:white;padding:30px;border-radius:8px;box-shadow:0 2px 10px rgba(0,0,0,0.1)}" +
               ".title{color:#2c3e50}" +
               ".feature{margin:10px 0;padding:8px;background:#ecf0f1;border-radius:4px}" +
               "</style></head><body>" +
               "<div class='container'>" +
               "<h1 class='title'>全球服装电商系统 v1.0.0</h1>" +
               "<p>这是一个基于Spring Boot 3.2的现代化电商平台</p>" +
               "<h3>支持功能：</h3>" +
               "<div class='feature'>👥 用户管理 - 用户注册、登录、个人中心</div>" +
               "<div class='feature'>🛍️ 商品管理 - 商品展示、分类、搜索</div>" +
               "<div class='feature'>📦 订单处理 - 下单、支付、物流跟踪</div>" +
               "<div class='feature'>💳 支付集成 - 多种支付方式支持</div>" +
               "<div class='feature'>📊 库存管理 - 实时库存、预警系统</div>" +
               "<div class='feature'>🎫 优惠券系统 - 折扣、促销活动</div>" +
               "<div class='feature'>🌍 多语言支持 - 国际化功能</div>" +
               "<div class='feature'>📱 响应式设计 - 移动端适配</div>" +
               "<p><strong>当前状态：</strong>最小化启动模式，用于验证基础服务功能</p>" +
               "</div></body></html>";
    }

    @GetMapping("/products")
    public String products() {
        return "{́\n" +
               "  \"message\": \"商品管理模块在开发中\",\n" +
               "  \"features\": [\n" +
               "    \"商品展示和分类\",\n" +
               "    \"多语言商品信息\",\n" +
               "    \"智能搜索和筛选\",\n" +
               "    \"价格比较和推荐\"\n" +
               "  ],\n" +
               "  \"status\": \"coming_soon\"\n" +
               "}";
    }

    @GetMapping("/categories")
    public String categories() {
        return "[\n" +
               "  { \"id\": 1, \"name\": \"男装\", \"icon\": \"👕\", \"count\": 1250 },\n" +
               "  { \"id\": 2, \"name\": \"女装\", \"icon\": \"👗\", \"count\": 2180 },\n" +
               "  { \"id\": 3, \"name\": \"童装\", \"icon\": \"👶\", \"count\": 980 },\n" +
               "  { \"id\": 4, \"name\": \"运动鞋\", \"icon\": \"👟\", \"count\": 650 },\n" +
               "  { \"id\": 5, \"name\": \"正装鞋\", \"icon\": \"👞\", \"count\": 420 },\n" +
               "  { \"id\": 6, \"name\": \"配饰\", \"icon\": \"👒\", \"count\": 1680 }\n" +
               "]";
    }

    @GetMapping("/cart")
    public String cart() {
        return "{́\n" +
               "  \"message\": \"购物车功能在开发中\",\n" +
               "  \"features\": [\n" +
               "    \"添加/移除商品\",\n" +
               "    \"数量调整和价格计算\",\n" +
               "    \"优惠券使用\",\n" +
               "    \"多种支付方式\"\n" +
               "  ],\n" +
               "  \"cart_items\": 0,\n" +
               "  \"total_amount\": \"$0.00\",\n" +
               "  \"status\": \"empty\"\n" +
               "}";
    }

    @GetMapping("/profile")
    public String profile() {
        return "{́\n" +
               "  \"message\": \"个人中心功能在开发中\",\n" +
               "  \"features\": [\n" +
               "    \"用户信息管理\",\n" +
               "    \"订单历史查看\",\n" +
               "    \"收藏夹管理\",\n" +
               "    \"地址簿管理\",\n" +
               "    \"积分和优惠券\"\n" +
               "  ],\n" +
               "  \"user_type\": \"guest\",\n" +
               "  \"login_required\": true\n" +
               "}";
    }
}