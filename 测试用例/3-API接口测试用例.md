# 全球服装鞋类独立站 - API接口测试用例

## API接口测试用例

### 1. 用户认证接口测试

#### 1.1 用户注册接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API001 | /api/auth/register | POST | 正常注册 | `{"email":"test@test.com","password":"Test123!","name":"测试用户"}` | `{"success":true,"message":"注册成功"}` | 高 |
| API002 | /api/auth/register | POST | 邮箱重复 | `{"email":"admin@test.com","password":"Test123!","name":"重复用户"}` | `{"success":false,"message":"邮箱已被注册"}` | 高 |
| API003 | /api/auth/register | POST | 密码格式错误 | `{"email":"test2@test.com","password":"123","name":"测试用户"}` | `{"success":false,"message":"密码格式不正确"}` | 中 |
| API004 | /api/auth/register | POST | 必填字段缺失 | `{"email":"test3@test.com"}` | `{"success":false,"message":"请填写必填字段"}` | 中 |

#### 1.2 用户登录接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API005 | /api/auth/login | POST | 正常登录 | `{"email":"user@test.com","password":"User123!"}` | `{"success":true,"token":"jwt_token","user":{...}}` | 高 |
| API006 | /api/auth/login | POST | 密码错误 | `{"email":"user@test.com","password":"wrong_pwd"}` | `{"success":false,"message":"密码错误"}` | 高 |
| API007 | /api/auth/login | POST | 账号不存在 | `{"email":"notexist@test.com","password":"Test123!"}` | `{"success":false,"message":"账号不存在"}` | 中 |
| API008 | /api/auth/login | POST | 账号被禁用 | `{"email":"banned@test.com","password":"Test123!"}` | `{"success":false,"message":"账号已被禁用"}` | 中 |

#### 1.3 Token验证接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求头 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API009 | /api/auth/verify | GET | 有效Token | `Authorization: Bearer valid_token` | `{"success":true,"user":{...}}` | 高 |
| API010 | /api/auth/verify | GET | 无效Token | `Authorization: Bearer invalid_token` | `{"success":false,"message":"无效的Token"}` | 高 |
| API011 | /api/auth/verify | GET | Token过期 | `Authorization: Bearer expired_token` | `{"success":false,"message":"Token已过期"}` | 高 |
| API012 | /api/auth/verify | GET | 缺少Token | 无Authorization头 | `{"success":false,"message":"请先登录"}` | 中 |

### 2. 产品管理接口测试

#### 2.1 产品列表接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API013 | /api/products | GET | 获取产品列表 | `?page=1&size=20` | `{"success":true,"data":{"content":[...],"totalElements":100}}` | 高 |
| API014 | /api/products | GET | 分类筛选 | `?categoryId=1&page=1&size=20` | 返回指定分类的产品列表 | 高 |
| API015 | /api/products | GET | 关键词搜索 | `?keyword=运动鞋&page=1&size=20` | 返回匹配关键词的产品列表 | 高 |
| API016 | /api/products | GET | 价格范围筛选 | `?minPrice=100&maxPrice=500&page=1&size=20` | 返回价格范围内的产品列表 | 中 |
| API017 | /api/products | GET | 排序功能 | `?sort=price,asc&page=1&size=20` | 返回按价格升序排列的产品列表 | 中 |

#### 2.2 产品详情接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API018 | /api/products/{id} | GET | 获取产品详情 | 产品ID: 1 | `{"success":true,"data":{"id":1,"name":"产品名称",...}}` | 高 |
| API019 | /api/products/{id} | GET | 产品不存在 | 产品ID: 99999 | `{"success":false,"message":"产品不存在"}` | 中 |
| API020 | /api/products/{id} | GET | 产品已下架 | 下架产品ID | `{"success":false,"message":"产品已下架"}` | 中 |

#### 2.3 产品操作接口(管理员)
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API021 | /api/admin/products | POST | 创建产品 | 完整产品信息JSON | `{"success":true,"data":{"id":新产品ID}}` | 高 |
| API022 | /api/admin/products/{id} | PUT | 更新产品 | 更新的产品信息JSON | `{"success":true,"message":"更新成功"}` | 高 |
| API023 | /api/admin/products/{id} | DELETE | 删除产品 | 产品ID | `{"success":true,"message":"删除成功"}` | 高 |
| API024 | /api/admin/products/{id}/status | PUT | 上架产品 | `{"status":"ACTIVE"}` | `{"success":true,"message":"上架成功"}` | 高 |
| API025 | /api/admin/products/{id}/status | PUT | 下架产品 | `{"status":"INACTIVE"}` | `{"success":true,"message":"下架成功"}` | 高 |

### 3. 购物车接口测试

#### 3.1 购物车操作接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API026 | /api/cart | GET | 获取购物车 | 无 | `{"success":true,"data":{"items":[...],"totalAmount":299.00}}` | 高 |
| API027 | /api/cart/items | POST | 添加商品到购物车 | `{"productId":1,"quantity":2,"specs":{"color":"红色","size":"L"}}` | `{"success":true,"message":"添加成功"}` | 高 |
| API028 | /api/cart/items/{id} | PUT | 更新购物车商品数量 | `{"quantity":3}` | `{"success":true,"message":"更新成功"}` | 高 |
| API029 | /api/cart/items/{id} | DELETE | 删除购物车商品 | 商品ID | `{"success":true,"message":"删除成功"}` | 高 |
| API030 | /api/cart/clear | DELETE | 清空购物车 | 无 | `{"success":true,"message":"购物车已清空"}` | 中 |

#### 3.2 购物车验证接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API031 | /api/cart/validate | POST | 购物车验证 | 无 | `{"success":true,"data":{"valid":true,"invalidItems":[]}}` | 高 |
| API032 | /api/cart/items | POST | 添加超库存商品 | `{"productId":1,"quantity":999}` | `{"success":false,"message":"库存不足"}` | 高 |
| API033 | /api/cart/items | POST | 添加已下架商品 | `{"productId":下架商品ID,"quantity":1}` | `{"success":false,"message":"商品已下架"}` | 中 |

### 4. 订单管理接口测试

#### 4.1 订单创建接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API034 | /api/orders | POST | 创建订单 | 完整订单信息JSON | `{"success":true,"data":{"orderNumber":"ORD-20240308-001"}}` | 高 |
| API035 | /api/orders | POST | 地址信息缺失 | 缺少收货地址的订单信息 | `{"success":false,"message":"请填写收货地址"}` | 中 |
| API036 | /api/orders | POST | 库存不足创建订单 | 包含缺货商品的订单 | `{"success":false,"message":"商品库存不足"}` | 高 |

#### 4.2 订单查询接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API037 | /api/orders | GET | 获取用户订单列表 | `?page=1&size=10` | `{"success":true,"data":{"content":[...]}}` | 高 |
| API038 | /api/orders/{orderNumber} | GET | 获取订单详情 | 订单号 | `{"success":true,"data":{"orderNumber":"ORD-xxx",...}}` | 高 |
| API039 | /api/orders/{orderNumber} | GET | 订单不存在 | 不存在的订单号 | `{"success":false,"message":"订单不存在"}` | 中 |
| API040 | /api/orders/{orderNumber} | GET | 无权限查看订单 | 其他用户的订单号 | `{"success":false,"message":"无权限查看此订单"}` | 中 |

#### 4.3 订单状态操作接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API041 | /api/orders/{orderNumber}/cancel | PUT | 取消订单 | `{"reason":"不想要了"}` | `{"success":true,"message":"订单取消成功"}` | 高 |
| API042 | /api/orders/{orderNumber}/cancel | PUT | 取消已支付订单 | 已支付订单的取消请求 | `{"success":false,"message":"已支付订单无法取消"}` | 中 |
| API043 | /api/orders/{orderNumber}/refund | POST | 申请退款 | `{"reason":"质量问题","amount":299.00}` | `{"success":true,"message":"退款申请已提交"}` | 高 |

### 5. 支付接口测试

#### 5.1 支付创建接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API044 | /api/payments/create | POST | 创建支付订单 | `{"orderNumber":"ORD-xxx","paymentMethod":"ALIPAY"}` | `{"success":true,"data":{"paymentUrl":"https://..."}}` | 高 |
| API045 | /api/payments/create | POST | 订单已支付 | 已支付订单的支付请求 | `{"success":false,"message":"订单已支付"}` | 中 |
| API046 | /api/payments/create | POST | 订单已取消 | 已取消订单的支付请求 | `{"success":false,"message":"订单已取消"}` | 中 |

#### 5.2 支付回调接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API047 | /api/payments/notify/alipay | POST | 支付宝支付成功回调 | 支付宝回调参数 | `{"success":true}` + 订单状态更新 | 高 |
| API048 | /api/payments/notify/wechat | POST | 微信支付成功回调 | 微信回调参数 | `{"success":true}` + 订单状态更新 | 高 |
| API049 | /api/payments/{paymentId}/status | GET | 查询支付状态 | 支付ID | `{"success":true,"data":{"status":"SUCCESS"}}` | 中 |

### 6. 分类品牌接口测试

#### 6.1 分类接口测试
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API050 | /api/categories/tree | GET | 获取分类树 | 无 | `{"success":true,"data":[{"id":1,"name":"服装","children":[...]}]}` | 高 |
| API051 | /api/categories/{id} | GET | 获取分类详情 | 分类ID | `{"success":true,"data":{"id":1,"name":"服装",...}}` | 中 |
| API052 | /api/admin/categories | POST | 创建分类(管理员) | `{"name":"新分类","parentId":1}` | `{"success":true,"data":{"id":新分类ID}}` | 中 |

#### 6.2 品牌接口测试
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API053 | /api/brands | GET | 获取品牌列表 | `?page=1&size=20` | `{"success":true,"data":{"content":[...]}}` | 高 |
| API054 | /api/brands/featured | GET | 获取特色品牌 | 无 | `{"success":true,"data":[...]}` | 中 |
| API055 | /api/admin/brands | POST | 创建品牌(管理员) | `{"name":"新品牌","description":"品牌描述"}` | `{"success":true,"data":{"id":新品牌ID}}` | 中 |

### 7. 优惠券接口测试

#### 7.1 优惠券查询接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API056 | /api/coupons/available | GET | 获取可用优惠券 | 无 | `{"success":true,"data":[...]}` | 中 |
| API057 | /api/coupons/validate | POST | 验证优惠券 | `{"code":"SAVE10","orderAmount":100}` | `{"success":true,"data":{"discount":10}}` | 高 |
| API058 | /api/coupons/validate | POST | 无效优惠券 | `{"code":"INVALID","orderAmount":100}` | `{"success":false,"message":"优惠券无效"}` | 中 |

### 8. 用户信息接口测试

#### 8.1 个人信息接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API059 | /api/users/profile | GET | 获取个人信息 | 无 | `{"success":true,"data":{"id":1,"name":"用户名",...}}` | 高 |
| API060 | /api/users/profile | PUT | 更新个人信息 | `{"name":"新名称","phone":"13800138000"}` | `{"success":true,"message":"更新成功"}` | 高 |
| API061 | /api/users/password | PUT | 修改密码 | `{"oldPassword":"old","newPassword":"new"}` | `{"success":true,"message":"密码修改成功"}` | 高 |

#### 8.2 收货地址接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API062 | /api/users/addresses | GET | 获取收货地址列表 | 无 | `{"success":true,"data":[...]}` | 高 |
| API063 | /api/users/addresses | POST | 添加收货地址 | 完整地址信息JSON | `{"success":true,"data":{"id":新地址ID}}` | 高 |
| API064 | /api/users/addresses/{id} | PUT | 更新收货地址 | 更新的地址信息 | `{"success":true,"message":"更新成功"}` | 高 |
| API065 | /api/users/addresses/{id} | DELETE | 删除收货地址 | 地址ID | `{"success":true,"message":"删除成功"}` | 中 |

### 9. 文件上传接口测试

#### 9.1 图片上传接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API066 | /api/upload/image | POST | 上传产品图片 | multipart/form-data文件 | `{"success":true,"data":{"url":"图片URL"}}` | 高 |
| API067 | /api/upload/image | POST | 上传非图片文件 | .txt文件 | `{"success":false,"message":"文件格式不支持"}` | 中 |
| API068 | /api/upload/image | POST | 上传超大文件 | 大于5MB的图片 | `{"success":false,"message":"文件大小超出限制"}` | 中 |

### 10. 统计接口测试

#### 10.1 数据统计接口
| 用例ID | 接口地址 | 请求方法 | 测试场景 | 请求参数 | 期望结果 | 优先级 |
|--------|----------|----------|----------|----------|----------|---------|
| API069 | /api/admin/statistics/dashboard | GET | 获取控制台统计数据 | 无 | `{"success":true,"data":{"todayOrders":10,...}}` | 中 |
| API070 | /api/admin/statistics/sales | GET | 获取销售统计 | `?startDate=2024-03-01&endDate=2024-03-31` | `{"success":true,"data":{"totalSales":10000,...}}` | 中 |
| API071 | /api/admin/statistics/products | GET | 获取产品统计 | 无 | `{"success":true,"data":{"totalProducts":1000,...}}` | 低 |

---

## API测试工具推荐

### 1. Postman测试集合
```json
{
  "info": {
    "name": "全球服装鞋类独立站API测试",
    "description": "完整的API测试用例集合"
  },
  "item": [
    {
      "name": "用户认证",
      "item": [...]
    },
    {
      "name": "产品管理", 
      "item": [...]
    }
  ]
}
```

### 2. 自动化测试脚本
```javascript
// 示例：订单创建测试
pm.test("创建订单成功", function () {
    pm.response.to.have.status(200);
    const response = pm.response.json();
    pm.expect(response.success).to.be.true;
    pm.expect(response.data.orderNumber).to.exist;
});
```

### 3. 性能测试指标
- 响应时间 < 500ms
- 并发用户数 > 1000
- 成功率 > 99.9%
- 错误率 < 0.1%

### 4. 安全测试要点
- SQL注入防护
- XSS攻击防护  
- CSRF防护
- 权限验证
- 数据加密