# Global Fashion Store API功能完整汇总

## 📋 文档说明

本文档是Global Fashion Store电商系统的API功能完整汇总，将所有API接口按客户端前台系统和管理员后端系统进行分类整理。

### 相关文档
- `02-API文档.yaml` - 基础API文档模板
- `03-客户端前台系统API文档.yaml` - 客户端前台完整API文档
- `04-管理员后端系统API文档.yaml` - 管理员后端完整API文档

---

## 🎯 客户端前台系统API功能

### 1. 用户认证模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/users/register` | POST | 用户注册 | 公开 |
| `/api/users/login` | POST | 用户登录 | 公开 |
| `/api/users/profile` | GET | 获取用户信息 | 登录用户 |
| `/api/users/profile` | PUT | 更新用户信息 | 登录用户 |

### 2. 商品浏览模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/products` | GET | 获取商品列表（分页、筛选、排序） | 公开 |
| `/api/products/{id}` | GET | 获取商品详情 | 公开 |
| `/api/categories` | GET | 获取分类列表 | 公开 |
| `/api/categories/tree` | GET | 获取分类树结构 | 公开 |
| `/api/brands` | GET | 获取品牌列表 | 公开 |

### 3. 商品搜索模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/search` | GET | 商品搜索（关键词、筛选、排序） | 公开 |
| `/api/search/suggestions` | GET | 搜索建议 | 公开 |
| `/api/search/history` | GET | 搜索历史 | 登录用户 |

### 4. 购物车管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/cart` | GET | 获取购物车信息 | 登录用户 |
| `/api/cart/items` | POST | 添加商品到购物车 | 登录用户 |
| `/api/cart/items/{productId}` | PUT | 更新购物车商品数量 | 登录用户 |
| `/api/cart/items/{productId}` | DELETE | 从购物车移除商品 | 登录用户 |
| `/api/cart/items/batch` | DELETE | 批量移除购物车商品 | 登录用户 |
| `/api/cart/clear` | DELETE | 清空购物车 | 登录用户 |
| `/api/cart/items/select` | PUT | 选择购物车商品 | 登录用户 |
| `/api/cart/items/select-all` | PUT | 全选购物车商品 | 登录用户 |
| `/api/cart/count` | GET | 获取购物车商品数量 | 登录用户 |
| `/api/cart/stock-check` | GET | 检查购物车商品库存 | 登录用户 |

### 5. 订单管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/orders` | GET | 获取用户订单列表 | 登录用户 |
| `/api/orders` | POST | 创建订单 | 登录用户 |
| `/api/orders/{id}` | GET | 获取订单详情 | 登录用户 |
| `/api/orders/{id}/cancel` | POST | 取消订单 | 登录用户 |
| `/api/orders/{id}/confirm` | POST | 确认收货 | 登录用户 |

### 6. 支付模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/payments` | POST | 创建支付 | 登录用户 |
| `/api/payments/{id}/status` | GET | 查询支付状态 | 登录用户 |
| `/api/payments/methods` | GET | 获取支付方式 | 公开 |

### 7. 收藏管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/wishlist` | GET | 获取收藏列表 | 登录用户 |
| `/api/wishlist/add` | POST | 添加收藏 | 登录用户 |
| `/api/wishlist/remove` | DELETE | 移除收藏 | 登录用户 |
| `/api/wishlist/batch` | POST | 批量添加收藏 | 登录用户 |
| `/api/wishlist/check` | POST | 检查收藏状态 | 登录用户 |

### 8. 评价系统模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/reviews` | POST | 创建商品评价 | 登录用户 |
| `/api/reviews/{id}` | PUT | 更新评价 | 登录用户 |
| `/api/reviews/{id}` | DELETE | 删除评价 | 登录用户 |
| `/api/reviews/product/{productId}` | GET | 获取商品评价列表 | 公开 |
| `/api/reviews/user` | GET | 获取用户评价列表 | 登录用户 |

### 9. 地址管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/addresses` | GET | 获取用户地址列表 | 登录用户 |
| `/api/addresses` | POST | 创建收货地址 | 登录用户 |
| `/api/addresses/{id}` | PUT | 更新收货地址 | 登录用户 |
| `/api/addresses/{id}` | DELETE | 删除收货地址 | 登录用户 |
| `/api/addresses/{id}/default` | PUT | 设置默认地址 | 登录用户 |

### 10. 通知消息模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/notifications` | GET | 获取用户通知列表 | 登录用户 |
| `/api/notifications/{id}/read` | PUT | 标记通知已读 | 登录用户 |
| `/api/notifications/mark-all-read` | PUT | 标记所有通知已读 | 登录用户 |

### 11. 推荐系统模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/recommendations/user/{userId}` | GET | 获取用户个性化推荐 | 公开 |
| `/api/recommendations/product/{productId}/related` | GET | 获取相关商品推荐 | 公开 |
| `/api/recommendations/popular` | GET | 获取热门商品推荐 | 公开 |

---

## 🔧 管理员后端系统API功能

### 1. A/B测试管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/admin/abtest` | GET | 获取A/B测试列表 | 管理员 |
| `/api/admin/abtest` | POST | 创建A/B测试 | 管理员 |
| `/api/admin/abtest/{testId}` | GET | 获取A/B测试详情 | 管理员 |
| `/api/admin/abtest/{testId}` | PUT | 更新A/B测试 | 管理员 |
| `/api/admin/abtest/{testId}` | DELETE | 删除A/B测试 | 管理员 |
| `/api/admin/abtest/{testId}/start` | POST | 启动A/B测试 | 管理员 |
| `/api/admin/abtest/{testId}/stop` | POST | 停止A/B测试 | 管理员 |
| `/api/admin/abtest/{testId}/pause` | POST | 暂停A/B测试 | 管理员 |
| `/api/admin/abtest/{testId}/resume` | POST | 恢复A/B测试 | 管理员 |
| `/api/admin/abtest/{testId}/assign` | POST | 分配用户分组 | 管理员 |
| `/api/admin/abtest/{testId}/groups` | GET | 获取用户分组 | 管理员 |
| `/api/admin/abtest/{testId}/conversion` | POST | 记录转化事件 | 管理员 |
| `/api/admin/abtest/{testId}/results` | GET | 获取测试结果 | 管理员 |
| `/api/admin/abtest/{testId}/statistics` | GET | 获取统计分析 | 管理员 |

### 2. 数据采集管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/admin/crawler/crawl/single` | POST | 单个产品爬取 | 管理员 |
| `/api/admin/crawler/crawl/batch` | POST | 批量产品爬取 | 管理员 |
| `/api/admin/crawler/task/{taskId}/status` | GET | 查看任务状态 | 管理员 |
| `/api/admin/crawler/task/{taskId}/cancel` | POST | 取消爬取任务 | 管理员 |
| `/api/admin/crawler/task/{taskId}/results` | GET | 获取爬取结果 | 管理员 |
| `/api/admin/crawler/tasks` | GET | 获取任务列表 | 管理员 |
| `/api/admin/crawler/statistics` | GET | 获取爬虫统计 | 管理员 |
| `/api/admin/crawler/health` | GET | 爬虫健康检查 | 管理员 |

### 3. 权限管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/admin/permissions` | GET | 获取权限列表 | 管理员 |
| `/api/admin/permissions` | POST | 创建权限 | 管理员 |
| `/api/admin/permissions/{id}` | PUT | 更新权限 | 管理员 |
| `/api/admin/permissions/{id}` | DELETE | 删除权限 | 管理员 |
| `/api/admin/permissions/tree` | GET | 获取权限树 | 管理员 |
| `/api/admin/permissions/batch` | POST | 批量操作权限 | 管理员 |

### 4. 角色管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/admin/roles` | GET | 获取角色列表 | 管理员 |
| `/api/admin/roles` | POST | 创建角色 | 管理员 |
| `/api/admin/roles/{id}` | PUT | 更新角色 | 管理员 |
| `/api/admin/roles/{id}` | DELETE | 删除角色 | 管理员 |
| `/api/admin/roles/{id}/permissions` | GET | 获取角色权限 | 管理员 |
| `/api/admin/roles/{id}/permissions` | POST | 分配角色权限 | 管理员 |
| `/api/admin/roles/{id}/users` | GET | 获取角色用户 | 管理员 |
| `/api/admin/roles/batch` | POST | 批量操作角色 | 管理员 |

### 5. 商品管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/products` | POST | 创建商品 | 管理员 |
| `/api/products/{id}` | PUT | 更新商品 | 管理员 |
| `/api/products/{id}` | DELETE | 删除商品 | 管理员 |
| `/api/products/batch` | POST | 批量操作商品 | 管理员 |
| `/api/products/{id}/status` | PUT | 更新商品状态 | 管理员 |
| `/api/products/export` | GET | 导出商品数据 | 管理员 |
| `/api/products/import` | POST | 导入商品数据 | 管理员 |

### 6. 分类管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/categories` | POST | 创建分类 | 管理员 |
| `/api/categories/{id}` | PUT | 更新分类 | 管理员 |
| `/api/categories/{id}` | DELETE | 删除分类 | 管理员 |
| `/api/categories/batch` | DELETE | 批量删除分类 | 管理员 |
| `/api/categories/tree` | GET | 获取分类树 | 管理员 |
| `/api/categories/{id}/move` | PUT | 移动分类 | 管理员 |

### 7. 品牌管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/brands` | POST | 创建品牌 | 管理员 |
| `/api/brands/{brandId}` | PUT | 更新品牌 | 管理员 |
| `/api/brands/{brandId}` | DELETE | 删除品牌 | 管理员 |
| `/api/brands/{brandId}/verify` | POST | 品牌认证 | 管理员 |
| `/api/brands/{brandId}/statistics` | GET | 品牌统计 | 管理员 |
| `/api/brands/batch` | POST | 批量操作品牌 | 管理员 |

### 8. 库存管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/inventory/products/{productId}` | GET | 获取商品库存信息 | 管理员 |
| `/api/inventory/products/batch` | GET | 批量获取库存信息 | 管理员 |
| `/api/inventory/operations` | POST | 执行库存操作 | 管理员 |
| `/api/inventory/operations/batch` | POST | 批量执行库存操作 | 管理员 |
| `/api/inventory/reservations` | POST | 库存预占 | 管理员 |
| `/api/inventory/reservations/{id}/confirm` | POST | 确认预占 | 管理员 |
| `/api/inventory/reservations/{id}/release` | DELETE | 释放预占 | 管理员 |
| `/api/inventory/low-stock` | GET | 获取低库存商品 | 管理员 |
| `/api/inventory/out-of-stock` | GET | 获取缺货商品 | 管理员 |
| `/api/inventory/logs` | GET | 获取库存日志 | 管理员 |

### 9. 订单管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/orders/admin/all` | GET | 获取所有订单 | 管理员 |
| `/api/orders/{id}/status` | PUT | 更新订单状态 | 管理员 |
| `/api/orders/{id}/ship` | POST | 订单发货 | 管理员 |
| `/api/orders/statistics` | GET | 订单统计 | 管理员 |
| `/api/orders/export` | GET | 导出订单数据 | 管理员 |

### 10. 支付管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/payments` | GET | 获取支付记录列表 | 管理员 |
| `/api/payments/{paymentId}/refund` | POST | 处理退款 | 管理员 |
| `/api/payments/statistics` | GET | 支付统计 | 管理员 |
| `/api/payments/methods/config` | GET | 获取支付配置 | 管理员 |
| `/api/payments/methods/config` | PUT | 更新支付配置 | 管理员 |

### 11. 评价管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/reviews/admin` | GET | 获取所有评价 | 管理员 |
| `/api/reviews/{id}/approve` | POST | 审核评价 | 管理员 |
| `/api/reviews/{id}/reject` | POST | 拒绝评价 | 管理员 |
| `/api/reviews/{id}/reply` | POST | 回复评价 | 管理员 |
| `/api/reviews/statistics` | GET | 评价统计 | 管理员 |

### 12. 用户管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/users` | GET | 获取用户列表 | 管理员 |
| `/api/users/{id}` | GET | 获取用户详情 | 管理员 |
| `/api/users/{id}/status` | PUT | 更新用户状态 | 管理员 |
| `/api/users/{id}/roles` | GET | 获取用户角色 | 管理员 |
| `/api/users/{id}/roles` | POST | 分配用户角色 | 管理员 |
| `/api/users/statistics` | GET | 用户统计 | 管理员 |

### 13. 通知管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/notifications/send` | POST | 发送单个通知 | 管理员 |
| `/api/notifications/broadcast` | POST | 广播通知 | 管理员 |
| `/api/notifications/templates` | GET | 获取通知模板 | 管理员 |
| `/api/notifications/templates` | POST | 创建通知模板 | 管理员 |
| `/api/notifications/statistics` | GET | 通知统计 | 管理员 |

### 14. 系统管理模块
| 接口路径 | 方法 | 功能描述 | 权限要求 |
|---------|------|----------|----------|
| `/api/system/health` | GET | 系统健康检查 | 管理员 |
| `/api/system/status` | GET | 系统状态信息 | 管理员 |
| `/api/system/config` | GET | 系统配置 | 管理员 |
| `/api/system/config` | PUT | 更新系统配置 | 管理员 |
| `/api/system/logs` | GET | 系统日志 | 管理员 |

---

## 📊 统计汇总

### 客户端前台系统
- **模块数量**: 11个核心模块
- **API接口数量**: 约60+个接口
- **主要功能**: 用户购物体验、商品浏览、订单管理、个人中心

### 管理员后端系统  
- **模块数量**: 14个管理模块
- **API接口数量**: 约120+个接口
- **主要功能**: 业务管理、数据分析、系统运维、权限控制

### 总计
- **总模块数**: 25个功能模块
- **总接口数**: 180+个RESTful API接口
- **技术栈**: Spring Boot 3.2 + Java 21 + PostgreSQL + Redis + Elasticsearch
- **架构特点**: 微服务架构、前后端分离、企业级安全认证

---

## 🔗 相关链接

- [项目完成报告](../项目100%完成报告.md)
- [API文档模板](./02-API文档.yaml)
- [客户端API详细文档](./03-客户端前台系统API文档.yaml)
- [管理员API详细文档](./04-管理员后端系统API文档.yaml)
- [Swagger UI](http://localhost:8080/swagger-ui.html) (本地开发环境)

---

*文档更新时间: 2025-09-10*  
*项目版本: v1.0.0*  
*技术团队: Global Fashion Team*