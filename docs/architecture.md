# 架构设计

## 总览

mini-mall-cloud 是一个用于学习的电商微服务项目，按业务域拆成若干个独立的 Spring Boot 服务，
统一由网关对外暴露，前端是一个 Vue3 管理后台。

```
                ┌──────────────────────────┐
                │   mall-admin-web (Vue3)   │
                └────────────┬─────────────┘
                             │  HTTP /api/**
                ┌────────────▼─────────────┐
                │   mall-gateway  :8080     │  JWT 鉴权 + 路由
                └───┬─────┬──────┬──────┬───┘
        /api/user   │     │ /api/product │ /api/cart     /api/order
            ┌───────▼──┐ ┌▼────────────┐ ┌▼──────────┐ ┌▼──────────┐
            │ mall-user│ │ mall-product│ │ mall-cart │ │ mall-order│
            │  :8081   │ │   :8082     │ │  :8083    │ │  :8084    │
            └────┬─────┘ └──────┬──────┘ └─────┬─────┘ └─────┬─────┘
                 │              │              │  Feign      │ Feign
              MySQL          MySQL +         Redis ◄─────────┘
            (mall_user)   Redis 缓存       (购物车)      MySQL(mall_order)
```

## 模块职责

| 模块 | 端口 | 职责 | 存储 |
| --- | --- | --- | --- |
| mall-common | — | 统一响应、异常、JWT 工具、当前用户上下文 | — |
| mall-gateway | 8080 | 统一入口、JWT 校验、把用户信息透传给下游、CORS | — |
| mall-user | 8081 | 注册、登录、个人信息 | MySQL + Redis |
| mall-product | 8082 | 分类、商品、库存，详情走 Redis 缓存 | MySQL + Redis |
| mall-cart | 8083 | 购物车增删改查 | Redis Hash |
| mall-order | 8084 | 下单、支付、取消 | MySQL |

## 关键设计

### 鉴权放在网关

客户端登录后拿到 JWT，之后每次请求都带在 `Authorization: Bearer <token>` 头里。
网关的 `AuthGlobalFilter` 统一校验 token，校验通过后把 `userId` / `username`
放进 `X-User-Id` / `X-User-Name` 请求头转发给下游。

下游服务因此**不需要重复解析 token**，只要从请求头里取当前用户即可，这部分逻辑封装在
`mall-common` 的 `UserContextInterceptor` 里。

### 购物车用 Redis Hash

购物车天然是「一个用户 → 多条商品」的结构，用 Redis Hash 存最合适：

- key：`mall:cart:{userId}`
- field：`productId`
- value：购物车条目的 JSON

读写都是 O(1)，也省去了一张库存意义不大的购物车表。

### 商品详情缓存

商品详情是典型的读多写少场景。`mall-product` 在查询详情时先读
`mall:product:detail:{id}`，未命中再查库并回填，TTL 30 分钟；商品更新或扣库存时主动删缓存。

### 服务间调用

订单服务下单时需要：读取购物车（mall-cart）、扣减库存（mall-product）、清空购物车。
这些跨服务调用通过 OpenFeign 完成。未接入注册中心时可以用配置直连地址，接入 Nacos 后
按服务名 + 负载均衡寻址。

## 已知简化

这是一个练习项目，为了聚焦主流程，有意做了一些简化，详见 [design-notes.md](./design-notes.md)。
