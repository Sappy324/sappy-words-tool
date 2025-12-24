package io.github.sappy.word.filter;

import io.github.sappy.word.core.MatchResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * 白名单管理器
 * <p>
 * 支持：
 * - 精确匹配白名单
 * - 上下文白名单
 * - 正则表达式白名单
 */
public class WhiteList {

    private final Set<String> exactWhiteList = ConcurrentHashMap.newKeySet();
    private final Set<String> contextWhiteList = ConcurrentHashMap.newKeySet();
    private final List<Pattern> regexWhiteList = Collections.synchronizedList(new ArrayList<>());
    private final int contextSize;

    public WhiteList() {
        this(10);
    }

    public WhiteList(int contextSize) {
        this.contextSize = contextSize > 0 ? contextSize : 10;
    }

    /**
     * 添加精确匹配白名单词
     */
    public void addExact(String word) {
        if (word != null && !word.isEmpty()) {
            exactWhiteList.add(word);
        }
    }

    /**
     * 添加上下文白名单短语
     */
    public void addContext(String phrase) {
        if (phrase != null && !phrase.isEmpty()) {
            contextWhiteList.add(phrase);
        }
    }

    /**
     * 添加正则表达式白名单
     */
    public void addPattern(String regex) {
        if (regex != null && !regex.isEmpty()) {
            try {
                regexWhiteList.add(Pattern.compile(regex));
            } catch (Exception e) {
                // 忽略无效的正则表达式
            }
        }
    }

    /**
     * 清空白名单
     */
    public void clear() {
        exactWhiteList.clear();
        contextWhiteList.clear();
        regexWhiteList.clear();
    }

    /**
     * 检查匹配结果是否在白名单中
     */
    public boolean isWhiteListed(String text, MatchResult match) {
        String word = match.getWord();

        // 精确匹配检查
        if (exactWhiteList.contains(word)) {
            return true;
        }

        // 上下文检查
        if (isInWhiteListContext(text, match)) {
            return true;
        }

        // 正则表达式检查
        for (Pattern pattern : regexWhiteList) {
            if (pattern.matcher(word).matches()) {
                return true;
            }
        }

        return false;
    }

    /**
     * 检查是否在白名单上下文中
     */
    private boolean isInWhiteListContext(String text, MatchResult match) {
        if (contextWhiteList.isEmpty()) {
            return false;
        }

        String context = extractContext(text, match);
        for (String phrase : contextWhiteList) {
            if (context.contains(phrase)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 提取上下文
     */
    public String extractContext(String text, MatchResult match) {
        if (text == null || match == null) {
            return "";
        }

        int start = Math.max(0, match.getStartIndex() - contextSize);
        int end = Math.min(text.length(), match.getEndIndex() + contextSize);
        return text.substring(start, end);
    }

    /**
     * 过滤匹配结果，移除白名单中的项
     */
    public List<MatchResult> filter(String text, List<MatchResult> matches) {
        if (matches == null || matches.isEmpty()) {
            return matches;
        }

        List<MatchResult> filtered = new ArrayList<>();
        for (MatchResult match : matches) {
            if (!isWhiteListed(text, match)) {
                filtered.add(match);
            }
        }
        return filtered;
    }

    /**
     * 获取精确白名单大小
     */
    public int getExactSize() {
        return exactWhiteList.size();
    }

    /**
     * 获取上下文白名单大小
     */
    public int getContextSize() {
        return contextWhiteList.size();
    }

    /**
     * 获取正则白名单大小
     */
    public int getPatternSize() {
        return regexWhiteList.size();
    }
}
