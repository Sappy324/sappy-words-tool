package io.github.sappy.word.variant;

import java.util.*;

/**
 * 拼音字典
 * 包含常用汉字的拼音映射（支持多音字）
 */
public class PinyinDict {

    private static final Map<Character, List<String>> PINYIN_MAP = new HashMap<>();

    static {
        // 常用汉字拼音（部分，支持多音字）
        put('啊', "a");
        put('爱', "ai");
        put('安', "an");
        put('八', "ba");
        put('把', "ba");
        put('白', "bai");
        put('百', "bai");
        put('办', "ban");
        put('半', "ban");
        put('帮', "bang");
        put('包', "bao");
        put('报', "bao");
        put('北', "bei");
        put('被', "bei");
        put('本', "ben");
        put('比', "bi");
        put('边', "bian");
        put('变', "bian");
        put('表', "biao");
        put('别', "bie");
        put('病', "bing");
        put('不', "bu");
        put('部', "bu");
    }

    private static void put(char c, String... pinyins) {
        PINYIN_MAP.put(c, Arrays.asList(pinyins));
    }

    public static List<String> getPinyin(char c) {
        return PINYIN_MAP.getOrDefault(c, Collections.emptyList());
    }

    public static String getFirstPinyin(char c) {
        List<String> list = PINYIN_MAP.get(c);
        return list != null && !list.isEmpty() ? list.get(0) : null;
    }

    public static boolean hasPinyin(char c) {
        return PINYIN_MAP.containsKey(c);
    }
}
