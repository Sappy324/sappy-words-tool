package io.github.sappy.word.filter;

import io.github.sappy.word.core.MatchResult;

import java.util.Comparator;
import java.util.List;

/**
 * 星号替换策略
 * <p>
 * 将敏感词替换为固定的星号字符串，如 "***"
 */
public class AsteriskMaskStrategy implements FilterStrategy {

    private final String mask;

    public AsteriskMaskStrategy() {
        this("***");
    }

    public AsteriskMaskStrategy(String mask) {
        this.mask = mask != null ? mask : "***";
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
                sb.append(mask);
                lastEnd = match.getEndIndex();
            }
        }
        sb.append(text.substring(lastEnd));

        return sb.toString();
    }
}
