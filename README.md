# Sappy Word

[![Maven Central](https://img.shields.io/maven-central/v/io.github.sappy324/sappy-word.svg)](https://search.maven.org/artifact/io.github.sappy324/sappy-word)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java Version](https://img.shields.io/badge/Java-11%2B-blue.svg)](https://www.oracle.com/java/technologies/javase/jdk11-archive-downloads.html)


一个高性能的敏感词过滤 Java 库，支持多种匹配模式和自定义词库。

## ✨ 特性

- 🚀 **高性能** - 基于 AC 自动机算法，支持大规模词库
- 🎯 **多种匹配模式**
    - 精确匹配
    - 拼音匹配（全拼、首字母）
    - 繁简体自动转换
    - 同音字/形近字匹配
    - 跳词匹配（处理中间插入干扰字符）
- 🔧 **灵活配置** - 支持多种匹配选项的开关
- 🔄 **热更新** - 支持动态添加/删除敏感词
- ⚡ **线程安全** - 使用读写锁保证并发安全
- 🎨 **多种过滤策略** - 删除、掩码、自定义替换
- ✅ **白名单机制** - 减少误判

## 📦 安装

### Maven

```xml
<dependency>
    <groupId>io.github.sappy324</groupId>
    <artifactId>sappy-word</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```gradle
implementation 'io.github.sappy324:sappy-word:1.0.0'
```

## 🚀 快速开始

### 基本使用

```java
// 1. 创建引擎
SappyWordEngine engine = SappyWordEngine.builder()
        .enablePinyin(true)           // 启用拼音匹配
        .enableSkipMatch(true)        // 启用跳词匹配
        .normalizeTraditional(true)   // 繁简体转换
        .build();

// 2. 添加敏感词
engine.

addWord("敏感词");
engine.

addWords(Arrays.asList("违禁词1", "违禁词2"));

// 3. 检测文本
boolean contains = engine.contains("这是一段包含敏感词的文本");

// 4. 查找所有匹配
List<MatchResult> matches = engine.findAll("文本内容");
for(
MatchResult match :matches){
        System.out.

println("匹配到: "+match.getWord() +
        " 位置: "+match.

getStartIndex());
        }

// 5. 替换敏感词
String filtered = engine.replace("包含敏感词的文本", "***");
```

### 高级配置

```java
SappyWordEngine engine = SappyWordEngine.builder()
        // 匹配选项
        .enablePinyin(true)              // 拼音匹配
        .enablePinyinInitial(true)       // 拼音首字母匹配
        .enableHomophone(false)          // 同音字匹配
        .enableSimilarChar(false)        // 形近字匹配
        .enableSkipMatch(true)           // 跳词匹配
        .maxSkipDistance(2)              // 最大跳过距离

        // 文本标准化
        .normalizeFullWidth(true)        // 全角转半角
        .normalizeTraditional(true)      // 繁体转简体
        .normalizeUppercase(true)        // 大写转小写
        .build();
```

### 使用过滤策略

```java
// 星号掩码策略
String result = engine.replace(text, new AsteriskMaskStrategy());
// 输出: "这是***的文本"

// 长度掩码策略
String result = engine.replace(text, new LengthMaskStrategy());
// 输出: "这是***的文本" (根据敏感词长度生成星号)

// 删除策略
String result = engine.replace(text, new DeleteStrategy());
// 输出: "这是的文本"

// 自定义回调策略
String result = engine.replace(text, new CallbackStrategy(match -> {
    return "[已过滤]";
}));
```

### 白名单功能

```java
// 添加精确白名单
engine.addWhiteList("正常词汇");

// 添加正则白名单
engine.

addWhiteListPattern("技术.*");

// 添加上下文白名单
engine.

addWhiteListContext("这是正常的敏感词用法");
```

### 词库管理

```java
// 加载内置词库
engine.loadBuiltinDictionary();

// 动态添加敏感词
engine.

addWord("新增敏感词");

// 批量添加
engine.

addWords(Arrays.asList("词1", "词2","词3"));

// 移除敏感词
        engine.

removeWord("某个词");

// 清空自定义词库
engine.

clearCustomWords();

// 获取统计信息
int totalWords = engine.getWordCount();
int builtinWords = engine.getBuiltinWordCount();
int customWords = engine.getCustomWordCount();
```

## 📖 核心概念

### AC 自动机算法

本库使用 Aho-Corasick 算法实现多模式字符串匹配，时间复杂度为 O(n + m + z)，其中：

- n: 文本长度
- m: 模式总长度
- z: 匹配数量

### 文本标准化

在匹配前，文本会经过标准化处理：

- 全角字符转半角
- 繁体字转简体字
- 大写字母转小写
- 特殊字符映射
- 重复字符折叠

### 跳词匹配

支持检测中间插入干扰字符的敏感词，例如：

- "敏*感*词" → "敏感词"
- "敏 感 词" → "敏感词"
- "敏-感-词" → "敏感词"

## 🔧 配置说明

| 配置项                    | 说明        | 默认值     |
|------------------------|-----------|---------|
| `enablePinyin`         | 启用拼音匹配    | `true`  |
| `enablePinyinInitial`  | 启用拼音首字母匹配 | `true`  |
| `enableHomophone`      | 启用同音字匹配   | `false` |
| `enableSimilarChar`    | 启用形近字匹配   | `false` |
| `enableSkipMatch`      | 启用跳词匹配    | `true`  |
| `maxSkipDistance`      | 最大跳过字符数   | `2`     |
| `normalizeFullWidth`   | 全角转半角     | `true`  |
| `normalizeTraditional` | 繁体转简体     | `true`  |
| `normalizeUppercase`   | 大写转小写     | `true`  |

## 🎯 性能

- 支持百万级词库
- 单次匹配耗时 < 1ms（10KB 文本）
- 内存占用优化
- 线程安全，支持高并发

## 📝 许可证

本项目采用 [MIT License](LICENSE) 开源协议。

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## 📧 联系方式

- GitHub: [@Sappy324](https://github.com/Sappy324)
- Email: sappy324@outlook.com

## ⭐ Star History

如果这个项目对你有帮助，请给个 Star ⭐️
