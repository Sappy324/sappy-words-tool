package io.github.sappy.word;

import io.github.sappy.word.core.AhoCorasickMatcher;
import io.github.sappy.word.core.MatchResult;
import io.github.sappy.word.core.MatchType;
import io.github.sappy.word.core.SkipMatcher;
import io.github.sappy.word.dict.WordSourceManager;
import io.github.sappy.word.dict.WordSourceMode;
import io.github.sappy.word.filter.FilterStrategy;
import io.github.sappy.word.filter.WhiteList;
import io.github.sappy.word.normalizer.TextNormalizer;
import io.github.sappy.word.normalizer.NormalizedText;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Sappy-Word 敏感词过滤引擎
 * 
 * 高性能敏感词检测与过滤，支持：
 * - 精确匹配
 * - 拼音匹配（全拼、首字母）
 * - 繁简体匹配
 * - 同音字/形近字匹配
 * - 跳词匹配
 * - 白名单过滤
 * 
 * @author sappy
 * @version 1.0.0
 */
public class SappyWordEngine {

    private final SappyWordConfig config;
    private final WordSourceManager wordSourceManager;
    private final TextNormalizer textNormalizer;
    private final WhiteList whiteList;
    private final SkipMatcher skipMatcher;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    
    private volatile AhoCorasickMatcher matcher;
    private volatile boolean dirty = true;

    private SappyWordEngine(SappyWordConfig config) {
        this.config = config;
        this.wordSourceManager = new WordSourceManager(config.getWordSourceMode());
        this.textNormalizer = new TextNormalizer(config);
        this.whiteList = new WhiteList();
        this.skipMatcher = new SkipMatcher(
            config.getIgnorableChars(),
            config.getMaxSkipDistance(),
            config.getMinCharDensity()
        );
        this.matcher = new AhoCorasickMatcher();
    }

    /**
     * 创建构建器
     */
    public static Builder builder() {
        return new Builder();
    }

    // ========== 词库模式 ==========

    /**
     * 设置词库模式
     */
    public void setWordSourceMode(WordSourceMode mode) {
        lock.writeLock().lock();
        try {
            wordSourceManager.setMode(mode);
            dirty = true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * 获取当前词库模式
     */
    public WordSourceMode getWordSourceMode() {
        return wordSourceManager.getMode();
    }

    // ========== 内置词库 ==========

    /**
     * 加载内置词库
     */
    public void loadBuiltinDictionary() {
        lock.writeLock().lock();
        try {
            wordSourceManager.loadBuiltinDictionary();
            dirty = true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ========== 用户自定义词（热添加）==========

    /**
     * 添加单个敏感词
     */
    public void addWord(String word) {
        if (word != null && !word.trim().isEmpty()) {
            lock.writeLock().lock();
            try {
                wordSourceManager.addCustomWord(word.trim());
                dirty = true;
            } finally {
                lock.writeLock().unlock();
            }
        }
    }

    /**
     * 批量添加敏感词
     */
    public void addWords(Collection<String> words) {
        if (words != null && !words.isEmpty()) {
            lock.writeLock().lock();
            try {
                wordSourceManager.addCustomWords(words);
                dirty = true;
            } finally {
                lock.writeLock().unlock();
            }
        }
    }

    /**
     * 移除敏感词
     */
    public void removeWord(String word) {
        if (word != null) {
            lock.writeLock().lock();
            try {
                wordSourceManager.removeCustomWord(word.trim());
                dirty = true;
            } finally {
                lock.writeLock().unlock();
            }
        }
    }

    /**
     * 清空用户自定义词
     */
    public void clearCustomWords() {
        lock.writeLock().lock();
        try {
            wordSourceManager.clearCustomWords();
            dirty = true;
        } finally {
            lock.writeLock().unlock();
        }
    }

    // ========== 白名单 ==========

    /**
     * 添加白名单词
     */
    public void addWhiteList(String word) {
        whiteList.addExact(word);
    }

    /**
     * 添加白名单正则
     */
    public void addWhiteListPattern(String regex) {
        whiteList.addPattern(regex);
    }

    /**
     * 添加上下文白名单
     */
    public void addWhiteListContext(String phrase) {
        whiteList.addContext(phrase);
    }

    /**
     * 清空白名单
     */
    public void clearWhiteList() {
        whiteList.clear();
    }

    // ========== 核心匹配方法 ==========

    /**
     * 检查文本是否包含敏感词
     */
    public boolean contains(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        
        lock.readLock().lock();
        try {
            ensureBuilt();
            NormalizedText normalized = textNormalizer.normalize(text);
            
            // 1. 先用AC自动机快速检测
            if (matcher.contains(normalized.getNormalized())) {
                return true;
            }
            
            // 2. 如果启用跳词匹配，再检测跳词
            if (config.isEnableSkipMatch()) {
                Collection<String> allWords = wordSourceManager.getEffectiveWords();
                for (String word : allWords) {
                    List<MatchResult> skipMatches = skipMatcher.findSkipMatches(text, word);
                    if (!skipMatches.isEmpty()) {
                        return true;
                    }
                }
            }
            
            return false;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 查找所有敏感词
     */
    public List<MatchResult> findAll(String text) {
        if (text == null || text.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        
        lock.readLock().lock();
        try {
            ensureBuilt();
            NormalizedText normalized = textNormalizer.normalize(text);
            
            // 1. AC自动机精确匹配
            List<MatchResult> matches = new ArrayList<>(matcher.findAll(normalized.getNormalized()));
            
            // 2. 跳词匹配（如果启用）
            if (config.isEnableSkipMatch()) {
                Collection<String> allWords = wordSourceManager.getEffectiveWords();
                for (String word : allWords) {
                    List<MatchResult> skipMatches = skipMatcher.findSkipMatches(text, word);
                    // 添加跳词匹配结果，避免重复
                    for (MatchResult skipMatch : skipMatches) {
                        if (!isDuplicate(matches, skipMatch)) {
                            matches.add(skipMatch);
                        }
                    }
                }
            }
            
            // 3. 应用白名单过滤
            return whiteList.filter(text, matches);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 检查是否为重复匹配
     */
    private boolean isDuplicate(List<MatchResult> matches, MatchResult newMatch) {
        for (MatchResult existing : matches) {
            // 如果位置重叠，认为是重复
            if (isOverlap(existing, newMatch)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 检查两个匹配是否重叠
     */
    private boolean isOverlap(MatchResult m1, MatchResult m2) {
        return !(m1.getEndIndex() <= m2.getStartIndex() || m2.getEndIndex() <= m1.getStartIndex());
    }

    /**
     * 查找第一个敏感词
     */
    public MatchResult findFirst(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        
        lock.readLock().lock();
        try {
            ensureBuilt();
            NormalizedText normalized = textNormalizer.normalize(text);
            MatchResult match = matcher.findFirst(normalized.getNormalized());
            
            // 检查白名单
            if (match != null && whiteList.isWhiteListed(text, match)) {
                return null;
            }
            return match;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 替换敏感词
     */
    public String replace(String text, String replacement) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        lock.readLock().lock();
        try {
            ensureBuilt();
            List<MatchResult> matches = findAll(text);
            if (matches.isEmpty()) {
                return text;
            }
            
            // 使用 AC 自动机的替换方法
            return matcher.replace(text, replacement);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * 使用策略替换敏感词
     */
    public String replace(String text, FilterStrategy strategy) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        lock.readLock().lock();
        try {
            ensureBuilt();
            List<MatchResult> matches = findAll(text);
            return strategy.apply(text, matches);
        } finally {
            lock.readLock().unlock();
        }
    }

    // ========== 统计 ==========

    /**
     * 获取当前生效的词数（去重后）
     */
    public int getWordCount() {
        return wordSourceManager.getEffectiveWordCount();
    }

    /**
     * 获取内置词数
     */
    public int getBuiltinWordCount() {
        return wordSourceManager.getBuiltinWordCount();
    }

    /**
     * 获取用户词数
     */
    public int getCustomWordCount() {
        return wordSourceManager.getCustomWordCount();
    }

    // ========== 内部方法 ==========

    private void ensureBuilt() {
        if (dirty) {
            // 升级为写锁
            lock.readLock().unlock();
            lock.writeLock().lock();
            try {
                if (dirty) {
                    rebuild();
                    dirty = false;
                }
                // 降级为读锁
                lock.readLock().lock();
            } finally {
                lock.writeLock().unlock();
            }
        }
    }

    private void rebuild() {
        Collection<String> words = wordSourceManager.getEffectiveWords();
        AhoCorasickMatcher newMatcher = new AhoCorasickMatcher();
        newMatcher.build(words);
        this.matcher = newMatcher;
    }

    // ========== Builder ==========

    public static class Builder {
        private final SappyWordConfig config = new SappyWordConfig();

        public Builder wordSourceMode(WordSourceMode mode) {
            config.setWordSourceMode(mode);
            return this;
        }

        public Builder enablePinyin(boolean enable) {
            config.setEnablePinyin(enable);
            return this;
        }

        public Builder enablePinyinInitial(boolean enable) {
            config.setEnablePinyinInitial(enable);
            return this;
        }

        public Builder enableHomophone(boolean enable) {
            config.setEnableHomophone(enable);
            return this;
        }

        public Builder enableSimilarChar(boolean enable) {
            config.setEnableSimilarChar(enable);
            return this;
        }

        public Builder enableSkipMatch(boolean enable) {
            config.setEnableSkipMatch(enable);
            return this;
        }

        public Builder maxSkipDistance(int distance) {
            config.setMaxSkipDistance(distance);
            return this;
        }

        public Builder normalizeFullWidth(boolean enable) {
            config.setNormalizeFullWidth(enable);
            return this;
        }

        public Builder normalizeTraditional(boolean enable) {
            config.setNormalizeTraditional(enable);
            return this;
        }

        public Builder normalizeUppercase(boolean enable) {
            config.setNormalizeUppercase(enable);
            return this;
        }

        public SappyWordEngine build() {
            return new SappyWordEngine(config);
        }
    }
}
