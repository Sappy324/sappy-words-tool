package io.github.sappy.word.variant;

import java.util.*;

/**
 * 形近字字典
 */
public class SimilarCharDict {

    private static final Map<Character, Set<Character>> SIMILAR_MAP = new HashMap<>();

    static {
        // 常用形近字组（部分）
        addGroup('己', '已', '巳');
        addGroup('戊', '戌', '戍', '戎');
        addGroup('未', '末');
        addGroup('土', '士');
        addGroup('日', '曰');
        addGroup('人', '入');
        addGroup('大', '太', '犬');
        addGroup('王', '玉');
        addGroup('干', '千', '于');
        addGroup('天', '夫', '夭');
        addGroup('午', '牛');
        addGroup('刀', '力');
        addGroup('又', '叉');
        addGroup('口', '囗');
        addGroup('目', '日');
    }

    private static void addGroup(char... chars) {
        Set<Character> group = new HashSet<>();
        for (char c : chars) {
            group.add(c);
        }
        for (char c : chars) {
            Set<Character> others = new HashSet<>(group);
            others.remove(c);
            SIMILAR_MAP.put(c, others);
        }
    }

    public static Set<Character> getSimilarChars(char c) {
        return SIMILAR_MAP.getOrDefault(c, Collections.emptySet());
    }

    public static boolean hasSimilarChar(char c) {
        return SIMILAR_MAP.containsKey(c);
    }
}
