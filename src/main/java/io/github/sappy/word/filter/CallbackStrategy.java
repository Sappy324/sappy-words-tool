package io.github.sappy.word.filter;

import io.github.sappy.word.core.MatchResult;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * 回调策略
 * <p>
 * 使用自定义回调函数处理敏感词替换
 */
public class CallbackStrategy implements FilterStrategy {

    private final Function<MatchResult, String> callback;

    public CallbackStrategy(Function<MatchResult, String> callback) {
        this.callback = callback != null ? callback : match -> "***";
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
                sb.append(callback.apply(match));
                lastEnd = match.getEndIndex();
            }
        }
        sb.append(text.substring(lastEnd));

        return sb.toString();
    }
}
