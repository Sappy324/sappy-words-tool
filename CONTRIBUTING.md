# 贡献指南

感谢你考虑为 Sappy Word 做出贡献！

## 如何贡献

### 报告 Bug

如果你发现了 Bug，请创建一个 Issue，并包含以下信息：

- Bug 的详细描述
- 复现步骤
- 期望的行为
- 实际的行为
- 你的环境信息（Java 版本、操作系统等）
- 相关的代码片段或日志

### 提出新功能

如果你有新功能的想法：

1. 先创建一个 Issue 讨论这个功能
2. 说明为什么需要这个功能
3. 描述你期望的 API 设计
4. 等待维护者的反馈

### 提交代码

1. Fork 这个仓库
2. 创建你的特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交你的改动 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 创建一个 Pull Request

### 代码规范

- 遵循 Java 代码规范
- 保持代码简洁清晰
- 添加必要的注释和 Javadoc
- 确保所有测试通过
- 新功能需要添加相应的测试

### 提交信息规范

提交信息应该清晰地描述改动内容：

- `feat: 添加新功能`
- `fix: 修复 Bug`
- `docs: 更新文档`
- `style: 代码格式调整`
- `refactor: 代码重构`
- `test: 添加测试`
- `chore: 构建/工具链相关`

## 开发环境设置

1. 确保安装了 JDK 11+
2. 克隆仓库
3. 运行 `mvn clean install`
4. 导入到你喜欢的 IDE

## 运行测试

```bash
mvn test
```

## 构建项目

```bash
mvn clean package
```

## 问题？

如果有任何问题，欢迎创建 Issue 或发送邮件到 sappy324@example.com

再次感谢你的贡献！ 🎉
