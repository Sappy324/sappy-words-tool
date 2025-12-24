package io.github.sappy.word.normalizer;

import java.util.HashMap;
import java.util.Map;

/**
 * 繁简体字映射表
 */
public class TraditionalSimplifiedMap {

    private static final Map<Character, Character> TRADITIONAL_TO_SIMPLIFIED = new HashMap<>();

    static {
        // 常用繁简对照（部分）
        String[][] pairs = {
                {"國", "国"}, {"語", "语"}, {"學", "学"}, {"機", "机"}, {"關", "关"},
                {"電", "电"}, {"動", "动"}, {"開", "开"}, {"發", "发"}, {"實", "实"},
                {"會", "会"}, {"經", "经"}, {"過", "过"}, {"問", "问"}, {"時", "时"},
                {"個", "个"}, {"這", "这"}, {"來", "来"}, {"說", "说"}, {"對", "对"},
                {"為", "为"}, {"與", "与"}, {"從", "从"}, {"無", "无"}, {"書", "书"},
                {"長", "长"}, {"門", "门"}, {"見", "见"}, {"車", "车"}, {"馬", "马"},
                {"魚", "鱼"}, {"鳥", "鸟"}, {"龍", "龙"}, {"風", "风"}, {"飛", "飞"},
                {"頭", "头"}, {"體", "体"}, {"愛", "爱"}, {"變", "变"}, {"廣", "广"},
                {"應", "应"}, {"當", "当"}, {"進", "进"}, {"種", "种"}, {"數", "数"},
                {"業", "业"}, {"東", "东"}, {"樂", "乐"}, {"點", "点"}, {"義", "义"}
        };
        for (String[] pair : pairs) {
            TRADITIONAL_TO_SIMPLIFIED.put(pair[0].charAt(0), pair[1].charAt(0));
        }
    }

    public static char toSimplified(char c) {
        return TRADITIONAL_TO_SIMPLIFIED.getOrDefault(c, c);
    }

    public static boolean isTraditional(char c) {
        return TRADITIONAL_TO_SIMPLIFIED.containsKey(c);
    }
}
