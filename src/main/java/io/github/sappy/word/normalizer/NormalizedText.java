package io.github.sappy.word.normalizer;

/**
 * 标准化后的文本
 */
public class NormalizedText {

    private final String normalized;    // 标准化后的文本
    private final int[] positionMap;    // 标准化位置到原始位置的映射

    public NormalizedText(String normalized, int[] positionMap) {
        this.normalized = normalized;
        this.positionMap = positionMap;
    }

    /**
     * 获取标准化后的文本
     */
    public String getNormalized() {
        return normalized;
    }

    /**
     * 获取位置映射
     */
    public int[] getPositionMap() {
        return positionMap;
    }

    /**
     * 将标准化后的位置映射回原始位置
     */
    public int mapToOriginal(int normalizedIndex) {
        if (positionMap == null || normalizedIndex < 0 || normalizedIndex >= positionMap.length) {
            return normalizedIndex;
        }
        return positionMap[normalizedIndex];
    }

    /**
     * 获取标准化后的文本长度
     */
    public int length() {
        return normalized != null ? normalized.length() : 0;
    }
}
