# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2024-12-24

### Added

- 初始版本发布
- AC 自动机算法实现
- 多种匹配模式支持
    - 精确匹配
    - 拼音匹配（全拼、首字母）
    - 繁简体匹配
    - 同音字/形近字匹配
    - 跳词匹配
- 文本标准化功能
    - 全角转半角
    - 繁体转简体
    - 大写转小写
    - 特殊字符映射
- 多种过滤策略
    - 星号掩码
    - 长度掩码
    - 删除策略
    - 自定义回调
- 白名单机制
- 词库管理功能
    - 内置词库
    - 自定义词库
    - 热更新支持
- 线程安全保证
- 统计功能

### Features

- 高性能 AC 自动机算法
- 灵活的配置选项
- 完善的 API 设计
- 详细的 Javadoc 文档

[1.0.0]: https://github.com/Sappy324/sappy-word/releases/tag/v1.0.0
