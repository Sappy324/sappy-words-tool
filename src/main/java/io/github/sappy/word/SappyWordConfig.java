package io.github.sappy.word;

import io.github.sappy.word.dict.WordSourceMode;

import java.util.HashSet;
import java.util.Set;

/**
 * Sappy-Word 配置类
 */
public class SappyWordConfig {

    // 词库模式
    private WordSourceMode wordSourceMode = WordSourceMode.CUSTOM;

    // 匹配选项
    private boolean enablePinyin = true;
    private boolean enablePinyinInitial = true;
    private boolean enableHomophone = false;
    private boolean enableSimilarChar = false;
    private boolean enableSkipMatch = true;

    // 跳词配置
    private int maxSkipDistance = 2;
    private double minCharDensity = 0.5;
    private Set<Character> ignorableChars = new HashSet<>();

    // 标准化配置
    private boolean normalizeFullWidth = true;
    private boolean normalizeTraditional = true;
    private boolean normalizeUppercase = true;
    private boolean normalizeHomoglyph = true;
    private boolean collapseRepeated = true;

    // 性能配置
    private int initialCapacity = 10000;
    private boolean enableStatistics = true;

    public SappyWordConfig() {
        // 默认忽略的字符
        ignorableChars.add(' ');
        ignorableChars.add('\t');
        ignorableChars.add('.');
        ignorableChars.add(',');
        ignorableChars.add('*');
        ignorableChars.add('-');
        ignorableChars.add('_');
    }

    // Getters and Setters

    public WordSourceMode getWordSourceMode() {
        return wordSourceMode;
    }

    public void setWordSourceMode(WordSourceMode wordSourceMode) {
        this.wordSourceMode = wordSourceMode;
    }

    public boolean isEnablePinyin() {
        return enablePinyin;
    }

    public void setEnablePinyin(boolean enablePinyin) {
        this.enablePinyin = enablePinyin;
    }

    public boolean isEnablePinyinInitial() {
        return enablePinyinInitial;
    }

    public void setEnablePinyinInitial(boolean enablePinyinInitial) {
        this.enablePinyinInitial = enablePinyinInitial;
    }

    public boolean isEnableHomophone() {
        return enableHomophone;
    }

    public void setEnableHomophone(boolean enableHomophone) {
        this.enableHomophone = enableHomophone;
    }

    public boolean isEnableSimilarChar() {
        return enableSimilarChar;
    }

    public void setEnableSimilarChar(boolean enableSimilarChar) {
        this.enableSimilarChar = enableSimilarChar;
    }

    public boolean isEnableSkipMatch() {
        return enableSkipMatch;
    }

    public void setEnableSkipMatch(boolean enableSkipMatch) {
        this.enableSkipMatch = enableSkipMatch;
    }

    public int getMaxSkipDistance() {
        return maxSkipDistance;
    }

    public void setMaxSkipDistance(int maxSkipDistance) {
        this.maxSkipDistance = maxSkipDistance;
    }

    public double getMinCharDensity() {
        return minCharDensity;
    }

    public void setMinCharDensity(double minCharDensity) {
        this.minCharDensity = minCharDensity;
    }

    public Set<Character> getIgnorableChars() {
        return ignorableChars;
    }

    public void setIgnorableChars(Set<Character> ignorableChars) {
        this.ignorableChars = ignorableChars;
    }

    public boolean isNormalizeFullWidth() {
        return normalizeFullWidth;
    }

    public void setNormalizeFullWidth(boolean normalizeFullWidth) {
        this.normalizeFullWidth = normalizeFullWidth;
    }

    public boolean isNormalizeTraditional() {
        return normalizeTraditional;
    }

    public void setNormalizeTraditional(boolean normalizeTraditional) {
        this.normalizeTraditional = normalizeTraditional;
    }

    public boolean isNormalizeUppercase() {
        return normalizeUppercase;
    }

    public void setNormalizeUppercase(boolean normalizeUppercase) {
        this.normalizeUppercase = normalizeUppercase;
    }

    public boolean isNormalizeHomoglyph() {
        return normalizeHomoglyph;
    }

    public void setNormalizeHomoglyph(boolean normalizeHomoglyph) {
        this.normalizeHomoglyph = normalizeHomoglyph;
    }

    public boolean isCollapseRepeated() {
        return collapseRepeated;
    }

    public void setCollapseRepeated(boolean collapseRepeated) {
        this.collapseRepeated = collapseRepeated;
    }

    public int getInitialCapacity() {
        return initialCapacity;
    }

    public void setInitialCapacity(int initialCapacity) {
        this.initialCapacity = initialCapacity;
    }

    public boolean isEnableStatistics() {
        return enableStatistics;
    }

    public void setEnableStatistics(boolean enableStatistics) {
        this.enableStatistics = enableStatistics;
    }
}
