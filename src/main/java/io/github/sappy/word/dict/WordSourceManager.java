package io.github.sappy.word.dict;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 词库来源管理器
 * <p>
 * 支持三种模式：
 * - BUILTIN: 仅使用内置词库
 * - CUSTOM: 仅使用用户自定义词
 * - COMBINED: 混合模式（自动去重）
 */
public class WordSourceManager {

    private static final String BUILTIN_DICT_PATH = "/dict/sensitive-words.txt";

    private volatile WordSourceMode mode;
    private final Set<String> builtinWords = ConcurrentHashMap.newKeySet();
    private final Set<String> customWords = ConcurrentHashMap.newKeySet();
    private volatile boolean builtinLoaded = false;

    public WordSourceManager(WordSourceMode mode) {
        this.mode = mode != null ? mode : WordSourceMode.CUSTOM;
    }

    /**
     * 设置词库模式
     */
    public void setMode(WordSourceMode mode) {
        this.mode = mode != null ? mode : WordSourceMode.CUSTOM;
    }

    /**
     * 获取当前模式
     */
    public WordSourceMode getMode() {
        return mode;
    }

    /**
     * 加载内置词库
     */
    public void loadBuiltinDictionary() {
        if (builtinLoaded) {
            return;
        }

        synchronized (builtinWords) {
            if (builtinLoaded) {
                return;
            }

            try (InputStream is = getClass().getResourceAsStream(BUILTIN_DICT_PATH)) {
                if (is != null) {
                    try (BufferedReader reader = new BufferedReader(
                            new InputStreamReader(is, StandardCharsets.UTF_8))) {
                        String line;
                        while ((line = reader.readLine()) != null) {
                            line = line.trim();
                            if (!line.isEmpty() && !line.startsWith("#")) {
                                builtinWords.add(line);
                            }
                        }
                    }
                }
            } catch (IOException e) {
                // 忽略加载失败，使用空词库
            }

            builtinLoaded = true;
        }
    }

    /**
     * 添加用户自定义词
     */
    public void addCustomWord(String word) {
        if (word != null && !word.isEmpty()) {
            customWords.add(word);
        }
    }

    /**
     * 批量添加用户自定义词
     */
    public void addCustomWords(Collection<String> words) {
        if (words != null) {
            for (String word : words) {
                if (word != null && !word.trim().isEmpty()) {
                    customWords.add(word.trim());
                }
            }
        }
    }

    /**
     * 移除用户自定义词
     */
    public void removeCustomWord(String word) {
        if (word != null) {
            customWords.remove(word);
        }
    }

    /**
     * 清空用户自定义词
     */
    public void clearCustomWords() {
        customWords.clear();
    }

    /**
     * 获取当前生效的词集合（根据模式，自动去重）
     */
    public Set<String> getEffectiveWords() {
        switch (mode) {
            case BUILTIN:
                return new HashSet<>(builtinWords);
            case CUSTOM:
                return new HashSet<>(customWords);
            case COMBINED:
            default:
                Set<String> combined = new HashSet<>(builtinWords);
                combined.addAll(customWords);
                return combined;
        }
    }

    /**
     * 获取当前生效的词数量
     */
    public int getEffectiveWordCount() {
        return getEffectiveWords().size();
    }

    /**
     * 获取内置词数量
     */
    public int getBuiltinWordCount() {
        return builtinWords.size();
    }

    /**
     * 获取用户自定义词数量
     */
    public int getCustomWordCount() {
        return customWords.size();
    }
}
