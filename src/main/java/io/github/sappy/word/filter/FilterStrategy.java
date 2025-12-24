package io.github.sappy.word.filter;

import io.github.sappy.word.core.MatchResult;

import java.util.List;

/**
 * 过滤策略接口
 */
public interface FilterStrategy {

    /**
     * 应用过滤策略
     *
     * @param text    原始文本
     * @param matches 匹配结果列表
     * @return 过滤后的文本
     */
    String apply(String text, List<MatchResult> matches);
}
