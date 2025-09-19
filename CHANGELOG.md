# 更新日志

本项目遵循 [语义化版本](https://semver.org/lang/zh-CN/)，格式参考
[Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/)。

## [Unreleased]

### 计划中
- 下单后只移除已结算的购物车商品（目前是清空整车）
- 取消订单回补库存
- 接入 Nacos 配置中心与链路追踪

## [0.1.0] - 2026-06-29

### 新增
- 公共模块：统一响应 `Result`、全局异常处理、JWT 工具、当前用户上下文
- 网关：基于 Spring Cloud Gateway 的统一入口与 JWT 鉴权
- 用户服务：注册、登录（BCrypt + JWT）、个人信息
- 商品服务：分类与商品 CRUD、分页查询、商品详情 Redis 缓存、原子扣减库存
- 购物车服务：基于 Redis Hash 的购物车增删改查
- 订单服务：从购物车下单、支付、取消，订单状态机
- Vue3 管理后台：登录、商品 / 订单 / 用户页面
- CI：后端（Maven）+ 前端（Vite）双流水线、CodeQL、Dependabot

[Unreleased]: https://github.com/wugaoyan/mini-mall-cloud/compare/v0.1.0...HEAD
[0.1.0]: https://github.com/wugaoyan/mini-mall-cloud/releases/tag/v0.1.0
