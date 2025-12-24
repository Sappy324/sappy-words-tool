package io.github.sappy.word.filter;

import io.github.sappy.word.core.MatchResult;

import java.util.Comparator;
import java.util.List;

/**
 * 长度替换策略
 * <p>
 * 将敏感词替换为相同长度的掩码字符
 */
public class LengthMaskStrategy implements FilterStrategy {

    private final char maskChar;

    public LengthMaskStrategy() {
        this('*');
    }

    public LengthMaskStrategy(char maskChar) {
        this.maskChar = maskChar;
    }

    @Override
    public String apply(String text, List<MatchResult> matches) {
        if (text == null || text.isEmpty() || matches == null || matches.isEmpty()) {
            return text;
        }

        // 按起始位置排序
        matches.sort(Comparator.comparingInt(MatchResult::getStartIndex));

        StringBuilder sb = new StringBuilder();
        int lastEnd = 0;

        for (MatchResult match : matches) {
            if (match.getStartIndex() >= lastEnd) {
                sb.append(text, lastEnd, match.getStartIndex());
                // 生成相同长度的掩码
                int length = match.getEndIndex() - match.getStartIndex();
                for (int i = 0; i < length; i++) {
                    sb.append(maskChar);
                }
                lastEnd = match.getEndIndex();
            }
        }
        sb.append(text.substring(lastEnd));

        return sb.toString();
    }
}
