package io.github.sappy.word.core;

/**
 * 匹配类型枚举
 */
public enum MatchType {
    
    /**
     * 精确匹配
     */
    EXACT,
    
    /**
     * 全拼匹配
     */
    PINYIN_FULL,
    
    /**
     * 首字母匹配
     */
    PINYIN_INITIAL,
    
    /**
     * 混合拼音匹配（中文+拼音）
     */
    PINYIN_MIXED,
    
    /**
     * 同音字匹配
     */
    HOMOPHONE,
    
    /**
     * 形近字匹配
     */
    SIMILAR_CHAR,
    
    /**
     * 繁体字匹配
     */
    TRADITIONAL,
    
    /**
     * 跳词匹配（忽略干扰字符）
     */
    SKIP_CHAR
}
