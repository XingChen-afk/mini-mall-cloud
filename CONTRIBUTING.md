# 贡献指南

这是个人练习项目，但也欢迎 issue 和 PR。

## 开发环境

- JDK 17、Maven 3.8+
- Node.js 18+
- MySQL 8、Redis 6+（可用 `deploy/docker-compose.yml`）

## 提交前

请确保：

```bash
mvn -B verify                              # 后端编译 + 测试通过
cd mall-admin-web && npm run lint && npm run test:unit
```

## 分支与提交信息

- 从 `main` 切分支开发，命名如 `feat/xxx`、`fix/xxx`。
- 提交信息尽量遵循 [Conventional Commits](https://www.conventionalcommits.org/)：
  `feat: ...`、`fix: ...`、`docs: ...`、`refactor: ...`、`test: ...`。
- 一个提交只做一件事，方便 review 和回溯。

## 代码风格

- 后端遵循常规 Java 风格，4 空格缩进；公共方法写 Javadoc。
- 前端 2 空格缩进，遵守仓库的 ESLint 配置。
- 统一 UTF-8 + LF 换行（见 `.editorconfig` / `.gitattributes`）。

## 提 PR

- 关联对应 issue。
- 说明改了什么、为什么、怎么自测的。
- 不要提交本地配置或任何密钥。
