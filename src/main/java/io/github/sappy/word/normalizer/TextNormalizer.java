package io.github.sappy.word.normalizer;

import io.github.sappy.word.SappyWordConfig;

/**
 * 文本标准化器
 * <p>
 * 支持：
 * - 全角转半角
 * - 繁体转简体
 * - 大写转小写
 * - 特殊字符映射
 * - 重复字符折叠
 */
public class TextNormalizer {

    private final boolean normalizeFullWidth;
    private final boolean normalizeTraditional;
    private final boolean normalizeUppercase;
    private final boolean normalizeHomoglyph;
    private final boolean collapseRepeated;

    public TextNormalizer(SappyWordConfig config) {
        this.normalizeFullWidth = config.isNormalizeFullWidth();
        this.normalizeTraditional = config.isNormalizeTraditional();
        this.normalizeUppercase = config.isNormalizeUppercase();
        this.normalizeHomoglyph = config.isNormalizeHomoglyph();
        this.collapseRepeated = config.isCollapseRepeated();
    }

    /**
     * 标准化文本
     */
    public NormalizedText normalize(String text) {
        if (text == null || text.isEmpty()) {
            return new NormalizedText(text, new int[0]);
        }

        StringBuilder sb = new StringBuilder();
        int[] positionMap = new int[text.length()];
        int normalizedIndex = 0;
        char lastChar = 0;

        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            char normalized = normalizeChar(c);

            // 重复字符折叠
            if (collapseRepeated && normalized == lastChar && isChinese(normalized)) {
                continue;
            }

            if (normalizedIndex < positionMap.length) {
                positionMap[normalizedIndex] = i;
            }
            sb.append(normalized);
            lastChar = normalized;
            normalizedIndex++;
        }

        // 调整位置映射数组大小
        int[] finalPositionMap = new int[normalizedIndex];
        System.arraycopy(positionMap, 0, finalPositionMap, 0, normalizedIndex);

        return new NormalizedText(sb.toString(), finalPositionMap);
    }

    /**
     * 标准化单个字符
     */
    private char normalizeChar(char c) {
        // 全角转半角
        if (normalizeFullWidth) {
            c = toHalfWidth(c);
        }

        // 大写转小写
        if (normalizeUppercase && c >= 'A' && c <= 'Z') {
            c = (char) (c + 32);
        }

        // 繁体转简体（简化版，完整版需要字典）
        if (normalizeTraditional) {
            c = toSimplified(c);
        }

        // 特殊字符映射
        if (normalizeHomoglyph) {
            c = mapHomoglyph(c);
        }

        return c;
    }

    /**
     * 全角转半角
     */
    private char toHalfWidth(char c) {
        // 全角空格
        if (c == '\u3000') {
            return ' ';
        }
        // 全角字符 (！到～)
        if (c >= '\uFF01' && c <= '\uFF5E') {
            return (char) (c - 0xFEE0);
        }
        return c;
    }

    /**
     * 繁体转简体
     */
    private char toSimplified(char c) {
        return TraditionalSimplifiedMap.toSimplified(c);
    }

    /**
     * 同形字映射
     */
    private char mapHomoglyph(char c) {
        // 常见的同形字映射
        switch (c) {
            // 数字同形字
            case 'О':
            case 'о':
            case 'Ο':
            case 'ο':
                return 'o';  // 西里尔/希腊字母 O
            case 'І':
            case 'і':
            case 'Ι':
            case 'ι':
                return 'i';  // 西里尔/希腊字母 I
            case 'А':
            case 'а':
            case 'Α':
            case 'α':
                return 'a';  // 西里尔/希腊字母 A
            case 'Е':
            case 'е':
            case 'Ε':
            case 'ε':
                return 'e';  // 西里尔/希腊字母 E
            case '①':
                return '1';
            case '②':
                return '2';
            case '③':
                return '3';
            case '④':
                return '4';
            case '⑤':
                return '5';
            case '⑥':
                return '6';
            case '⑦':
                return '7';
            case '⑧':
                return '8';
            case '⑨':
                return '9';
            case '⑩':
                return '0';
            default:
                return c;
        }
    }

    /**
     * 判断是否为中文字符
     */
    private boolean isChinese(char c) {
        return c >= '\u4E00' && c <= '\u9FFF';
    }
}
