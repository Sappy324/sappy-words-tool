package io.github.sappy.word.core;

/**
 * 匹配结果
 */
public class MatchResult {

    // 原始敏感词
    private final String word;

    // 实际匹配到的文本
    private final String matchedText;

    // 起始位置
    private final int startIndex;

    // 结束位置
    private final int endIndex;

    // 匹配类型
    private final MatchType matchType;

    public MatchResult(String word, int startIndex, int endIndex) {
        this(word, word, startIndex, endIndex, MatchType.EXACT);
    }

    public MatchResult(String word, String matchedText, int startIndex, int endIndex, MatchType matchType) {
        this.word = word;
        this.matchedText = matchedText;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.matchType = matchType;
    }

    public String getWord() {
        return word;
    }

    public String getMatchedText() {
        return matchedText;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public MatchType getMatchType() {
        return matchType;
    }

    public int getLength() {
        return endIndex - startIndex;
    }

    @Override
    public String toString() {
        return "MatchResult{" +
                "word='" + word + '\'' +
                ", matchedText='" + matchedText + '\'' +
                ", startIndex=" + startIndex +
                ", endIndex=" + endIndex +
                ", matchType=" + matchType +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        MatchResult that = (MatchResult) o;
        return startIndex == that.startIndex &&
                endIndex == that.endIndex &&
                word.equals(that.word);
    }

    @Override
    public int hashCode() {
        int result = word.hashCode();
        result = 31 * result + startIndex;
        result = 31 * result + endIndex;
        return result;
    }
}
