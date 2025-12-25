package io.github.sappy.word.core;

import java.io.*;
import java.util.*;

/**
 * 双数组 Trie (Double-Array Trie)
 * 
 * 优势：
 * 1. 内存紧凑 - 只用两个 int 数组
 * 2. 查找 O(1) - 直接数组索引
 * 3. 缓存友好 - 连续内存访问
 * 
 * 结构：
 * - base[s] + c = t  (状态转移)
 * - check[t] = s     (验证父节点)
 */
public class DoubleArrayTrie implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final int INITIAL_SIZE = 65536;
    private static final int ROOT_STATE = 0;

    private int[] base;     // 基础数组
    private int[] check;    // 检查数组
    private int[] output;   // 输出表（存储模式长度，0表示非终止）
    private int size;       // 当前数组大小
    private int usedSize;   // 已使用的最大索引

    public DoubleArrayTrie() {
        this.size = INITIAL_SIZE;
        this.base = new int[size];
        this.check = new int[size];
        this.output = new int[size];
        this.usedSize = 1;
        
        // 初始化 check 为 -1 表示空闲
        Arrays.fill(check, -1);
        base[ROOT_STATE] = 1;
        check[ROOT_STATE] = ROOT_STATE;
    }

    /**
     * 从模式集合构建双数组 Trie
     */
    public void build(Collection<String> patterns) {
        if (patterns == null || patterns.isEmpty()) {
            return;
        }

        // 先构建普通 Trie，再转换为双数组
        TrieNode root = buildTrie(patterns);
        
        // BFS 转换为双数组
        convertToDoubleArray(root);
    }

    /**
     * 构建普通 Trie 树
     */
    private TrieNode buildTrie(Collection<String> patterns) {
        TrieNode root = new TrieNode();
        
        for (String pattern : patterns) {
            if (pattern == null || pattern.isEmpty()) {
                continue;
            }
            
            TrieNode node = root;
            for (int i = 0; i < pattern.length(); i++) {
                char c = pattern.charAt(i);
                TrieNode child = node.children.get(c);
                if (child == null) {
                    child = new TrieNode();
                    child.depth = node.depth + 1;
                    child.code = c;
                    node.children.put(c, child);
                }
                node = child;
            }
            node.patternLength = pattern.length();
        }
        
        return root;
    }

    /**
     * 转换为双数组
     */
    private void convertToDoubleArray(TrieNode root) {
        Queue<TrieNode> queue = new LinkedList<>();
        root.index = ROOT_STATE;
        queue.offer(root);

        while (!queue.isEmpty()) {
            TrieNode node = queue.poll();

            if (node.children.isEmpty()) {
                continue;
            }

            // 找到合适的 base 值
            int baseValue = findBase(node.children.keySet());
            base[node.index] = baseValue;

            // 设置子节点
            for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
                char c = entry.getKey();
                TrieNode child = entry.getValue();

                int childIndex = baseValue + c;
                ensureCapacity(childIndex + 1);

                check[childIndex] = node.index;
                child.index = childIndex;

                if (child.patternLength > 0) {
                    output[childIndex] = child.patternLength;
                }

                usedSize = Math.max(usedSize, childIndex + 1);
                queue.offer(child);
            }
        }
    }

    /**
     * 找到合适的 base 值，使所有子节点位置都为空
     */
    private int findBase(Set<Character> children) {
        int baseValue = 1;

        outer:
        while (true) {
            for (char c : children) {
                int pos = baseValue + c;
                ensureCapacity(pos + 1);
                if (check[pos] != -1) {
                    baseValue++;
                    continue outer;
                }
            }
            return baseValue;
        }
    }

    /**
     * 确保数组容量
     */
    private void ensureCapacity(int required) {
        if (required <= size) {
            return;
        }

        int newSize = Math.max(size * 2, required);
        
        int[] newBase = new int[newSize];
        int[] newCheck = new int[newSize];
        int[] newOutput = new int[newSize];
        
        System.arraycopy(base, 0, newBase, 0, size);
        System.arraycopy(check, 0, newCheck, 0, size);
        System.arraycopy(output, 0, newOutput, 0, size);
        
        // 新扩展的部分初始化为 -1
        Arrays.fill(newCheck, size, newSize, -1);
        
        base = newBase;
        check = newCheck;
        output = newOutput;
        size = newSize;
    }

    /**
     * 状态转移
     * 
     * @param state 当前状态
     * @param c 输入字符
     * @return 下一个状态，-1 表示转移失败
     */
    public int transition(int state, char c) {
        if (state < 0 || state >= size) {
            return -1;
        }
        
        int next = base[state] + c;
        if (next >= 0 && next < size && check[next] == state) {
            return next;
        }
        return -1;
    }

    /**
     * 获取输出（模式长度）
     */
    public int getOutput(int state) {
        if (state >= 0 && state < size) {
            return output[state];
        }
        return 0;
    }

    /**
     * 检查状态是否有效
     */
    public boolean isValidState(int state) {
        return state >= 0 && state < size && check[state] != -1;
    }

    /**
     * 获取根状态
     */
    public int getRootState() {
        return ROOT_STATE;
    }

    /**
     * 获取数组大小
     */
    public int getSize() {
        return size;
    }

    /**
     * 获取已使用大小
     */
    public int getUsedSize() {
        return usedSize;
    }

    /**
     * 获取 base 数组（用于序列化）
     */
    public int[] getBase() {
        return base;
    }

    /**
     * 获取 check 数组（用于序列化）
     */
    public int[] getCheck() {
        return check;
    }

    /**
     * 获取 output 数组（用于序列化）
     */
    public int[] getOutputArray() {
        return output;
    }

    /**
     * 序列化为字节数组
     */
    public byte[] serialize() throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(baos);
        
        // 写入版本号
        dos.writeInt(1);
        
        // 写入大小
        dos.writeInt(usedSize);
        
        // 写入数组
        for (int i = 0; i < usedSize; i++) {
            dos.writeInt(base[i]);
        }
        for (int i = 0; i < usedSize; i++) {
            dos.writeInt(check[i]);
        }
        for (int i = 0; i < usedSize; i++) {
            dos.writeInt(output[i]);
        }
        
        dos.flush();
        return baos.toByteArray();
    }

    /**
     * 从字节数组反序列化
     */
    public static DoubleArrayTrie deserialize(byte[] data) throws IOException {
        ByteArrayInputStream bais = new ByteArrayInputStream(data);
        DataInputStream dis = new DataInputStream(bais);
        
        // 读取版本号
        int version = dis.readInt();
        if (version != 1) {
            throw new IOException("Unsupported version: " + version);
        }
        
        // 读取大小
        int usedSize = dis.readInt();
        
        DoubleArrayTrie dat = new DoubleArrayTrie();
        dat.ensureCapacity(usedSize);
        dat.usedSize = usedSize;
        
        // 读取数组
        for (int i = 0; i < usedSize; i++) {
            dat.base[i] = dis.readInt();
        }
        for (int i = 0; i < usedSize; i++) {
            dat.check[i] = dis.readInt();
        }
        for (int i = 0; i < usedSize; i++) {
            dat.output[i] = dis.readInt();
        }
        
        return dat;
    }

    /**
     * 临时 Trie 节点（仅用于构建）
     */
    private static class TrieNode {
        Map<Character, TrieNode> children = new HashMap<>();
        int depth = 0;
        int index = -1;
        int patternLength = 0;
        char code;
    }
}
