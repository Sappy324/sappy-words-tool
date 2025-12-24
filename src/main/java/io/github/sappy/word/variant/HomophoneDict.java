package io.github.sappy.word.variant;

import java.util.*;

/**
 * 同音字字典
 */
public class HomophoneDict {

    private static final Map<Character, Set<Character>> HOMOPHONE_MAP = new HashMap<>();

    static {
        // 常用同音字组（部分）
        addGroup('一', '壹', '依', '衣', '医', '伊');
        addGroup('二', '贰', '尔', '耳', '饵');
        addGroup('三', '叁', '散', '伞');
        addGroup('四', '肆', '死', '寺', '似');
        addGroup('五', '伍', '午', '武', '舞', '物');
        addGroup('六', '陆', '录', '路', '露');
        addGroup('七', '柒', '妻', '期', '欺', '漆');
        addGroup('八', '捌', '巴', '吧', '爸', '把');
        addGroup('九', '玖', '久', '酒', '旧', '救');
        addGroup('十', '拾', '石', '时', '实', '食');
        addGroup('是', '事', '市', '式', '试', '视', '室');
        addGroup('的', '地', '得', '德');
        addGroup('我', '窝', '握');
        addGroup('你', '泥', '尼', '逆');
        addGroup('他', '她', '它', '塔', '踏');
    }

    private static void addGroup(char... chars) {
        Set<Character> group = new HashSet<>();
        for (char c : chars) {
            group.add(c);
        }
        for (char c : chars) {
            Set<Character> others = new HashSet<>(group);
            others.remove(c);
            HOMOPHONE_MAP.put(c, others);
        }
    }

    public static Set<Character> getHomophones(char c) {
        return HOMOPHONE_MAP.getOrDefault(c, Collections.emptySet());
    }

    public static boolean hasHomophone(char c) {
        return HOMOPHONE_MAP.containsKey(c);
    }
}
