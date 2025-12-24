package io.github.sappy.word.core;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 跳词匹配器
 * <p>
 * 处理敏感词中间插入干扰字符的情况
 * 如：敏.感.词、敏*感*词、敏 感 词
 */
public class SkipMatcher {

    private final Set<Character> ignorableChars;
    private final int maxSkipDistance;
    private final double minCharDensity;

    public SkipMatcher(Set<Character> ignorableChars, int maxSkipDistance, double minCharDensity) {
        this.ignorableChars = ignorableChars != null ? ignorableChars : getDefaultIgnorableChars();
        this.maxSkipDistance = maxSkipDistance > 0 ? maxSkipDistance : 2;
        this.minCharDensity = minCharDensity > 0 ? minCharDensity : 0.5;
    }

    /**
     * 默认可忽略字符
     */
    private static Set<Character> getDefaultIgnorableChars() {
        Set<Character> chars = new HashSet<>();
        chars.add(' ');
        chars.add('\t');
        chars.add('\n');
        chars.add('\r');
        chars.add('.');
        chars.add(',');
        chars.add('*');
        chars.add('-');
        chars.add('_');
        chars.add('~');
        chars.add('!');
        chars.add('@');
        chars.add('#');
        chars.add('$');
        chars.add('%');
        chars.add('^');
        chars.add('&');
        chars.add('(');
        chars.add(')');
        chars.add('[');
        chars.add(']');
        chars.add('{');
        chars.add('}');
        chars.add('/');
        chars.add('\\');
        chars.add('|');
        chars.add('。');
        chars.add('，');
        chars.add('、');
        chars.add('；');
        chars.add('：');
        chars.add('？');
        chars.add('！');
        return chars;
    }

    /**
     * 移除文本中的可忽略字符
     */
    public String removeIgnorableChars(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (!ignorableChars.contains(c)) {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * 在文本中查找跳词匹配
     *
     * @param text    待检测文本
     * @param pattern 敏感词模式
     * @return 匹配结果列表
     */
    public List<MatchResult> findSkipMatches(String text, String pattern) {
        List<MatchResult> results = new ArrayList<>();

        if (text == null || text.isEmpty() || pattern == null || pattern.isEmpty()) {
            return results;
        }

        int textLen = text.length();
        int patternLen = pattern.length();

        for (int i = 0; i <= textLen - patternLen; i++) {
            SkipMatchResult match = trySkipMatch(text, i, pattern);
            if (match != null && isValidMatch(match)) {
                results.add(new MatchResult(
                        pattern,
                        text.substring(match.startIndex, match.endIndex),
                        match.startIndex,
                        match.endIndex,
                        MatchType.SKIP_CHAR
                ));
            }
        }

        return results;
    }

    /**
     * 尝试从指定位置开始进行跳词匹配
     */
    private SkipMatchResult trySkipMatch(String text, int startIndex, String pattern) {
        int textIndex = startIndex;
        int patternIndex = 0;
        int skipCount = 0;
        int consecutiveSkips = 0;

        while (textIndex < text.length() && patternIndex < pattern.length()) {
            char textChar = text.charAt(textIndex);
            char patternChar = pattern.charAt(patternIndex);

            if (textChar == patternChar) {
                patternIndex++;
                textIndex++;
                consecutiveSkips = 0;
            } else if (ignorableChars.contains(textChar)) {
                textIndex++;
                skipCount++;
                consecutiveSkips++;

                // 连续跳过的字符数超过限制
                if (consecutiveSkips > maxSkipDistance) {
                    return null;
                }
            } else {
                // 不匹配且不是可忽略字符
                return null;
            }
        }

        // 检查是否完全匹配了模式
        if (patternIndex == pattern.length()) {
            return new SkipMatchResult(startIndex, textIndex, skipCount);
        }

        return null;
    }

    /**
     * 验证匹配是否有效（字符密度检查）
     */
    private boolean isValidMatch(SkipMatchResult match) {
        int totalLength = match.endIndex - match.startIndex;
        int patternLength = totalLength - match.skipCount;

        if (totalLength == 0) {
            return false;
        }

        double density = (double) patternLength / totalLength;
        return density >= minCharDensity;
    }

    /**
     * 跳词匹配结果
     */
    private static class SkipMatchResult {
        final int startIndex;
        final int endIndex;
        final int skipCount;

        SkipMatchResult(int startIndex, int endIndex, int skipCount) {
            this.startIndex = startIndex;
            this.endIndex = endIndex;
            this.skipCount = skipCount;
        }
    }
}
