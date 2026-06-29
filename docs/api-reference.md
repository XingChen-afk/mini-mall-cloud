# 接口参考

所有接口都经过网关（`http://localhost:8080`）访问，统一前缀 `/api/{服务}`。
除登录注册和商品 GET 外，其余接口都需要在请求头带 `Authorization: Bearer <token>`。

响应统一为：

```json
{ "code": 200, "message": "操作成功", "data": {}, "timestamp": 1700000000000 }
```

`code` 为 200 表示成功，其余见 `ResultCode`。

## 用户 mall-user

| 方法 | 路径 | 说明 | 是否登录 |
| --- | --- | --- | --- |
| POST | `/api/user/auth/register` | 注册 | 否 |
| POST | `/api/user/auth/login` | 登录，返回 token | 否 |
| GET | `/api/user/users/me` | 当前用户信息 | 是 |
| GET | `/api/user/users/{id}` | 按 ID 查询 | 是 |

登录响应 `data`：`{ token, userId, username, nickname }`

## 商品 mall-product

| 方法 | 路径 | 说明 | 是否登录 |
| --- | --- | --- | --- |
| GET | `/api/product/products` | 分页查询，支持 `keyword`、`categoryId` | 否 |
| GET | `/api/product/products/{id}` | 商品详情（带缓存） | 否 |
| POST | `/api/product/products` | 新增商品 | 是 |
| PUT | `/api/product/products/{id}` | 修改商品 | 是 |
| POST | `/api/product/products/{id}/deduct?count=` | 扣库存（内部） | 是 |
| GET | `/api/product/categories` | 分类列表 | 否 |

## 购物车 mall-cart

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/cart` | 加入购物车 `{ productId, quantity }` |
| GET | `/api/cart` | 当前用户购物车 |
| PUT | `/api/cart/{productId}?quantity=` | 改数量（0 即删除） |
| PUT | `/api/cart/{productId}/checked?checked=` | 勾选/取消 |
| DELETE | `/api/cart/{productId}` | 删除某项 |
| DELETE | `/api/cart` | 清空 |

## 订单 mall-order

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| POST | `/api/order` | 用购物车已勾选商品下单 |
| GET | `/api/order` | 分页查询我的订单 |
| GET | `/api/order/{id}` | 订单详情 |
| POST | `/api/order/{id}/pay` | 支付 |
| POST | `/api/order/{id}/cancel` | 取消 |

订单状态：0 待付款 / 1 已付款 / 2 已发货 / 3 已完成 / 4 已取消。
