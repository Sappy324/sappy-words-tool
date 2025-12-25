package io.github.sappy.word.variant;

import io.github.sappy.word.core.MatchType;

import java.util.*;

/**
 * 拼音变体生成器
 * 
 * 支持：
 * - 全拼生成
 * - 首字母生成
 * - 混合拼音匹配
 * - 多音字处理
 */
public class PinyinVariantGenerator {

    /**
     * 生成敏感词的所有拼音变体
     */
    public Set<WordVariant> generateVariants(String word) {
        Set<WordVariant> variants = new HashSet<>();
        
        if (word == null || word.isEmpty()) {
            return variants;
        }

        // 生成全拼变体
        List<String> fullPinyins = generateFullPinyin(word);
        for (String pinyin : fullPinyins) {
            variants.add(new WordVariant(pinyin, MatchType.PINYIN_FULL));
        }

        // 生成首字母变体
        List<String> initials = generatePinyinInitials(word);
        for (String initial : initials) {
            variants.add(new WordVariant(initial, MatchType.PINYIN_INITIAL));
        }

        return variants;
    }

    /**
     * 生成全拼
     */
    public List<String> generateFullPinyin(String chinese) {
        if (chinese == null || chinese.isEmpty()) {
            return Collections.emptyList();
        }

        List<List<String>> charPinyins = new ArrayList<>();
        for (int i = 0; i < chinese.length(); i++) {
            char c = chinese.charAt(i);
            List<String> pinyins = PinyinDict.getPinyin(c);
            if (pinyins.isEmpty()) {
                // 非汉字，保留原字符
                charPinyins.add(Collections.singletonList(String.valueOf(c)));
            } else {
                charPinyins.add(pinyins);
            }
        }

        // 笛卡尔积生成所有组合
        return cartesianProduct(charPinyins);
    }

    /**
     * 生成首字母
     */
    public List<String> generatePinyinInitials(String chinese) {
        if (chinese == null || chinese.isEmpty()) {
            return Collections.emptyList();
        }

        List<List<String>> charInitials = new ArrayList<>();
        for (int i = 0; i < chinese.length(); i++) {
            char c = chinese.charAt(i);
            List<String> pinyins = PinyinDict.getPinyin(c);
            if (pinyins.isEmpty()) {
                // 非汉字，保留原字符
                charInitials.add(Collections.singletonList(String.valueOf(c)));
            } else {
                Set<String> initials = new HashSet<>();
                for (String pinyin : pinyins) {
                    if (!pinyin.isEmpty()) {
                        initials.add(String.valueOf(pinyin.charAt(0)));
                    }
                }
                charInitials.add(new ArrayList<>(initials));
            }
        }

        return cartesianProduct(charInitials);
    }

    /**
     * 笛卡尔积
     */
    private List<String> cartesianProduct(List<List<String>> lists) {
        List<String> result = new ArrayList<>();
        if (lists.isEmpty()) {
            return result;
        }

        result.add("");
        for (List<String> list : lists) {
            List<String> newResult = new ArrayList<>();
            for (String prefix : result) {
                for (String item : list) {
                    newResult.add(prefix + item);
                }
            }
            result = newResult;
            
            // 限制组合数量，防止爆炸
            if (result.size() > 100) {
                return result.subList(0, 100);
            }
        }

        return result;
    }

    /**
     * 词变体
     */
    public static class WordVariant {
        private final String variant;
        private final MatchType type;

        public WordVariant(String variant, MatchType type) {
            this.variant = variant;
            this.type = type;
        }

        public String getVariant() {
            return variant;
        }

        public MatchType getType() {
            return type;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            WordVariant that = (WordVariant) o;
            return variant.equals(that.variant) && type == that.type;
        }

        @Override
        public int hashCode() {
            return Objects.hash(variant, type);
        }
    }
}
