package io.github.sappy.word.variant;

import io.github.sappy.word.core.MatchType;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * 综合变体生成器
 * <p>
 * 整合拼音、同音字、形近字变体生成
 */
public class VariantGenerator {

    private final PinyinVariantGenerator pinyinGenerator;
    private final boolean enablePinyin;
    private final boolean enablePinyinInitial;
    private final boolean enableHomophone;
    private final boolean enableSimilarChar;

    public VariantGenerator(boolean enablePinyin, boolean enablePinyinInitial,
                            boolean enableHomophone, boolean enableSimilarChar) {
        this.pinyinGenerator = new PinyinVariantGenerator();
        this.enablePinyin = enablePinyin;
        this.enablePinyinInitial = enablePinyinInitial;
        this.enableHomophone = enableHomophone;
        this.enableSimilarChar = enableSimilarChar;
    }

    /**
     * 生成敏感词的所有变体
     */
    public Set<WordVariant> generateAllVariants(String word) {
        Set<WordVariant> variants = new HashSet<>();

        if (word == null || word.isEmpty()) {
            return variants;
        }

        // 原词
        variants.add(new WordVariant(word, MatchType.EXACT));

        // 拼音变体
        if (enablePinyin || enablePinyinInitial) {
            Set<PinyinVariantGenerator.WordVariant> pinyinVariants =
                    pinyinGenerator.generateVariants(word);
            for (PinyinVariantGenerator.WordVariant pv : pinyinVariants) {
                if (enablePinyin && pv.getType() == MatchType.PINYIN_FULL) {
                    variants.add(new WordVariant(pv.getVariant(), pv.getType()));
                }
                if (enablePinyinInitial && pv.getType() == MatchType.PINYIN_INITIAL) {
                    variants.add(new WordVariant(pv.getVariant(), pv.getType()));
                }
            }
        }

        // 同音字变体
        if (enableHomophone) {
            Set<String> homophoneVariants = generateHomophoneVariants(word);
            for (String v : homophoneVariants) {
                if (!v.equals(word)) {
                    variants.add(new WordVariant(v, MatchType.HOMOPHONE));
                }
            }
        }

        // 形近字变体
        if (enableSimilarChar) {
            Set<String> similarVariants = generateSimilarCharVariants(word);
            for (String v : similarVariants) {
                if (!v.equals(word)) {
                    variants.add(new WordVariant(v, MatchType.SIMILAR_CHAR));
                }
            }
        }

        return variants;
    }

    /**
     * 生成同音字变体
     */
    private Set<String> generateHomophoneVariants(String word) {
        Set<String> variants = new HashSet<>();
        variants.add(word);

        // 对每个字符生成同音字替换
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            Set<Character> homophones = HomophoneDict.getHomophones(c);

            Set<String> newVariants = new HashSet<>();
            for (String v : variants) {
                for (char h : homophones) {
                    String newVariant = v.substring(0, i) + h + v.substring(i + 1);
                    newVariants.add(newVariant);
                }
            }
            variants.addAll(newVariants);

            // 限制变体数量
            if (variants.size() > 50) {
                break;
            }
        }

        return variants;
    }

    /**
     * 生成形近字变体
     */
    private Set<String> generateSimilarCharVariants(String word) {
        Set<String> variants = new HashSet<>();
        variants.add(word);

        // 对每个字符生成形近字替换
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            Set<Character> similarChars = SimilarCharDict.getSimilarChars(c);

            Set<String> newVariants = new HashSet<>();
            for (String v : variants) {
                for (char s : similarChars) {
                    String newVariant = v.substring(0, i) + s + v.substring(i + 1);
                    newVariants.add(newVariant);
                }
            }
            variants.addAll(newVariants);

            // 限制变体数量
            if (variants.size() > 50) {
                break;
            }
        }

        return variants;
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
