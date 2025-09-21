# 安全策略

## 支持的版本

| 版本 | 是否维护 |
| --- | --- |
| 0.1.x | ✅ |

## 报告漏洞

如果你发现了安全问题，请**不要**直接开公开 issue。

请通过 GitHub 的 [私密漏洞报告](https://docs.github.com/en/code-security/security-advisories)
功能，或私下联系仓库维护者。请尽量提供：

- 问题描述与影响范围
- 复现步骤
- 可能的修复建议（如有）

我会在确认后尽快处理，并在修复发布后致谢报告者（如你愿意）。

## 一些约定

- 仓库里不提交任何密钥、token、真实数据库密码。
- `application.yml` 中的密码、JWT secret 等都是占位默认值，生产环境必须通过环境变量覆盖。
- 本地配置请放在 `application-local.yml`（已在 `.gitignore` 中）。
