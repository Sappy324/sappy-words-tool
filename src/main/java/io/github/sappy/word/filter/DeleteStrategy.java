package io.github.sappy.word.filter;

import io.github.sappy.word.core.MatchResult;

import java.util.Comparator;
import java.util.List;

/**
 * 删除策略
 * <p>
 * 直接删除敏感词
 */
public class DeleteStrategy implements FilterStrategy {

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
                // 不添加任何内容，直接删除
                lastEnd = match.getEndIndex();
            }
        }
        sb.append(text.substring(lastEnd));

        return sb.toString();
    }
}
