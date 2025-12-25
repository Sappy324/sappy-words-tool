package io.github.sappy.word.dict;

/**
 * 词库来源模式
 */
public enum WordSourceMode {
    
    /**
     * 仅使用内置词库
     */
    BUILTIN,
    
    /**
     * 仅使用用户自定义词
     */
    CUSTOM,
    
    /**
     * 混合模式（内置 + 用户自定义，自动去重）
     */
    COMBINED
}
