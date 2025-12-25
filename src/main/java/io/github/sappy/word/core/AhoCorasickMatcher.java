package io.github.sappy.word.core;

import java.util.*;

/**
 * AC自动机匹配器
 * 
 * 基于 Aho-Corasick 算法实现的多模式字符串匹配
 * 时间复杂度: O(n + m + z)，其中 n 是文本长度，m 是模式总长度，z 是匹配数
 */
public class AhoCorasickMatcher {

    private final AcNode root;
    private boolean built = false;

    public AhoCorasickMatcher() {
        this.root = new AcNode();
    }

    /**
     * 添加模式字符串
     */
    public void addPattern(String pattern) {
        if (pattern == null || pattern.isEmpty()) {
            return;
        }
        AcNode node = root;
        for (int i = 0; i < pattern.length(); i++) {
            char c = pattern.charAt(i);
            node = node.children.computeIfAbsent(c, k -> new AcNode());
        }
        node.isEnd = true;
        node.pattern = pattern;
        node.depth = pattern.length();
        built = false;
    }

    /**
     * 批量构建
     */
    public void build(Collection<String> patterns) {
        if (patterns != null) {
            for (String pattern : patterns) {
                addPattern(pattern);
            }
        }
        buildFailPointers();
    }

    /**
     * 构建失败指针（BFS）
     */
    private void buildFailPointers() {
        Queue<AcNode> queue = new LinkedList<>();
        root.fail = root;

        // 第一层节点的 fail 指针指向 root
        for (AcNode child : root.children.values()) {
            child.fail = root;
            queue.offer(child);
        }

        // BFS 构建其他节点的 fail 指针
        while (!queue.isEmpty()) {
            AcNode curr = queue.poll();

            for (Map.Entry<Character, AcNode> entry : curr.children.entrySet()) {
                char c = entry.getKey();
                AcNode child = entry.getValue();

                // 沿着 fail 链找到能匹配字符 c 的节点
                AcNode fail = curr.fail;
                while (fail != root && !fail.children.containsKey(c)) {
                    fail = fail.fail;
                }

                child.fail = fail.children.getOrDefault(c, root);
                if (child.fail == child) {
                    child.fail = root;
                }

                // 合并输出
                if (child.fail.isEnd) {
                    child.output.add(child.fail.pattern);
                }
                child.output.addAll(child.fail.output);

                queue.offer(child);
            }
        }
        built = true;
    }

    /**
     * 检查文本是否包含任何模式
     */
    public boolean contains(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        ensureBuilt();

        AcNode node = root;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            while (node != root && !node.children.containsKey(c)) {
                node = node.fail;
            }

            node = node.children.getOrDefault(c, root);

            if (node.isEnd || !node.output.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 查找所有匹配
     */
    public List<MatchResult> findAll(String text) {
        List<MatchResult> results = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return results;
        }
        ensureBuilt();

        AcNode node = root;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            while (node != root && !node.children.containsKey(c)) {
                node = node.fail;
            }

            node = node.children.getOrDefault(c, root);

            // 收集当前节点的匹配
            if (node.isEnd && node.pattern != null) {
                int start = i - node.pattern.length() + 1;
                results.add(new MatchResult(node.pattern, start, i + 1));
            }
            
            // 收集 fail 链上的匹配
            for (String pattern : node.output) {
                int start = i - pattern.length() + 1;
                results.add(new MatchResult(pattern, start, i + 1));
            }
        }

        return results;
    }

    /**
     * 查找第一个匹配
     */
    public MatchResult findFirst(String text) {
        if (text == null || text.isEmpty()) {
            return null;
        }
        ensureBuilt();

        AcNode node = root;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);

            while (node != root && !node.children.containsKey(c)) {
                node = node.fail;
            }

            node = node.children.getOrDefault(c, root);

            if (node.isEnd && node.pattern != null) {
                int start = i - node.pattern.length() + 1;
                return new MatchResult(node.pattern, start, i + 1);
            }
            
            if (!node.output.isEmpty()) {
                String pattern = node.output.get(0);
                int start = i - pattern.length() + 1;
                return new MatchResult(pattern, start, i + 1);
            }
        }

        return null;
    }

    /**
     * 替换所有匹配
     */
    public String replace(String text, String replacement) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        List<MatchResult> matches = findAll(text);
        if (matches.isEmpty()) {
            return text;
        }

        // 按起始位置排序
        matches.sort(Comparator.comparingInt(MatchResult::getStartIndex));

        StringBuilder sb = new StringBuilder();
        int lastEnd = 0;

        for (MatchResult match : matches) {
            if (match.getStartIndex() >= lastEnd) {
                sb.append(text, lastEnd, match.getStartIndex());
                sb.append(replacement);
                lastEnd = match.getEndIndex();
            }
        }
        sb.append(text.substring(lastEnd));

        return sb.toString();
    }

    /**
     * 获取模式数量
     */
    public int getPatternCount() {
        return countPatterns(root);
    }

    private int countPatterns(AcNode node) {
        int count = node.isEnd ? 1 : 0;
        for (AcNode child : node.children.values()) {
            count += countPatterns(child);
        }
        return count;
    }

    private void ensureBuilt() {
        if (!built) {
            buildFailPointers();
        }
    }

    /**
     * AC 自动机节点
     */
    private static class AcNode {
        Map<Character, AcNode> children = new HashMap<>();
        AcNode fail;
        boolean isEnd = false;
        String pattern;
        int depth = 0;
        List<String> output = new ArrayList<>();
    }
}
