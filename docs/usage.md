# 快速开始

## 环境要求

- JDK 17
- Maven 3.8+
- Node.js 18+（管理后台）
- MySQL 8.x、Redis 6+（可用 `deploy/docker-compose.yml` 一键起）

## 1. 启动基础设施

```bash
cd deploy
docker compose up -d        # MySQL 3306 + Redis 6379
```

然后导入建库脚本：

```bash
mysql -h127.0.0.1 -uroot -proot < sql/schema.sql
```

## 2. 启动后端服务

每个服务都是独立的 Spring Boot 应用，默认以「单机直连」方式运行（不依赖 Nacos）。
按顺序启动：

```bash
mvn -pl mall-user    -am spring-boot:run
mvn -pl mall-product -am spring-boot:run
mvn -pl mall-cart    -am spring-boot:run
mvn -pl mall-order   -am spring-boot:run
mvn -pl mall-gateway -am spring-boot:run
```

也可以先 `mvn clean package` 再 `java -jar mall-xxx/target/mall-xxx.jar`。

> 接入 Nacos：把各服务的 `NACOS_ENABLED=true`，并将网关路由和 Feign 的地址换成服务名
> （`lb://mall-product`），具体见各模块 `application.yml` 注释。

## 3. 启动管理后台

```bash
cd mall-admin-web
npm install
npm run dev      # http://localhost:5173
```

## 4. 跑一遍主流程

可以直接用 `examples/api.http`（VS Code REST Client / IntelliJ HTTP Client）按顺序执行：

1. 注册：`POST /api/user/auth/register`
2. 登录拿 token：`POST /api/user/auth/login`
3. 浏览商品：`GET /api/product/products`
4. 加入购物车：`POST /api/cart`
5. 下单：`POST /api/order`
6. 支付：`POST /api/order/{id}/pay`

## 常用环境变量

| 变量 | 默认值 | 说明 |
| --- | --- | --- |
| `MYSQL_HOST` | localhost | MySQL 地址 |
| `REDIS_HOST` | localhost | Redis 地址 |
| `MALL_JWT_SECRET` | 内置默认值 | JWT 签名密钥，生产必须覆盖 |
| `NACOS_ENABLED` | false | 是否注册到 Nacos |
