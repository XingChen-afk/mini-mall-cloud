# 示例

## api.http

一份从注册到下单的完整请求脚本，覆盖了用户、商品、购物车、订单四个服务的主要接口。

用法：
- VS Code：安装 **REST Client** 插件，打开 `api.http`，点每个请求上方的 “Send Request”。
- IntelliJ IDEA：内置 HTTP Client，直接打开即可运行。

按从上到下的顺序执行：登录后脚本会自动把 token 带进后续请求，下单后会自动把订单 ID 带进支付请求。

> 运行前请先启动网关（8080）和四个服务，并执行过 `sql/schema.sql`、`sql/seed.sql`。
