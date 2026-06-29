# mall-admin-web

mini-mall-cloud 的管理后台，基于 Vue 3 + Vite + Element Plus。

## 本地开发

```bash
npm install
npm run dev
```

默认通过 Vite 代理把 `/api` 转发到网关 `http://localhost:8080`，因此本地需要先把
后端各服务和网关起起来。

## 常用命令

| 命令 | 说明 |
| --- | --- |
| `npm run dev` | 启动开发服务器 |
| `npm run build` | 打包到 `dist/` |
| `npm run lint` | ESLint 检查 |
| `npm run test:unit` | 运行 Vitest 单元测试 |

## 目录结构

```
src/
├── api/        # 按模块封装的接口请求
├── layouts/    # 后台整体布局
├── router/     # 路由与登录守卫
├── store/      # Pinia 状态（登录态）
├── utils/      # 通用工具（金额、状态格式化）
└── views/      # 页面
```
