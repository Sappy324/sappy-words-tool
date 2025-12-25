package io.github.sappy.word;

import io.github.sappy.word.core.MatchType;

import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 引擎统计信息
 */
public class Statistics {

    private final AtomicLong checkCount = new AtomicLong(0);
    private final AtomicLong filterCount = new AtomicLong(0);
    private final AtomicLong matchCount = new AtomicLong(0);
    private final AtomicLong totalCheckTime = new AtomicLong(0);
    private final AtomicLong totalFilterTime = new AtomicLong(0);
    
    private final Map<MatchType, AtomicLong> matchTypeStats = new EnumMap<>(MatchType.class);

    public Statistics() {
        for (MatchType type : MatchType.values()) {
            matchTypeStats.put(type, new AtomicLong(0));
        }
    }

    /**
     * 记录一次检查
     */
    public void recordCheck(long timeNanos) {
        checkCount.incrementAndGet();
        totalCheckTime.addAndGet(timeNanos);
    }

    /**
     * 记录一次过滤
     */
    public void recordFilter(long timeNanos) {
        filterCount.incrementAndGet();
        totalFilterTime.addAndGet(timeNanos);
    }

    /**
     * 记录一次匹配
     */
    public void recordMatch(MatchType type) {
        matchCount.incrementAndGet();
        matchTypeStats.get(type).incrementAndGet();
    }

    /**
     * 获取检查次数
     */
    public long getCheckCount() {
        return checkCount.get();
    }

    /**
     * 获取过滤次数
     */
    public long getFilterCount() {
        return filterCount.get();
    }

    /**
     * 获取匹配次数
     */
    public long getMatchCount() {
        return matchCount.get();
    }

    /**
     * 获取平均检查时间（纳秒）
     */
    public double getAverageCheckTimeNanos() {
        long count = checkCount.get();
        return count > 0 ? (double) totalCheckTime.get() / count : 0;
    }

    /**
     * 获取平均检查时间（毫秒）
     */
    public double getAverageCheckTimeMillis() {
        return getAverageCheckTimeNanos() / 1_000_000.0;
    }

    /**
     * 获取平均过滤时间（纳秒）
     */
    public double getAverageFilterTimeNanos() {
        long count = filterCount.get();
        return count > 0 ? (double) totalFilterTime.get() / count : 0;
    }

    /**
     * 获取平均过滤时间（毫秒）
     */
    public double getAverageFilterTimeMillis() {
        return getAverageFilterTimeNanos() / 1_000_000.0;
    }

    /**
     * 获取按匹配类型的统计
     */
    public Map<MatchType, Long> getMatchTypeStats() {
        Map<MatchType, Long> result = new EnumMap<>(MatchType.class);
        for (Map.Entry<MatchType, AtomicLong> entry : matchTypeStats.entrySet()) {
            result.put(entry.getKey(), entry.getValue().get());
        }
        return result;
    }

    /**
     * 获取指定匹配类型的统计
     */
    public long getMatchTypeCount(MatchType type) {
        return matchTypeStats.get(type).get();
    }

    /**
     * 重置统计
     */
    public void reset() {
        checkCount.set(0);
        filterCount.set(0);
        matchCount.set(0);
        totalCheckTime.set(0);
        totalFilterTime.set(0);
        for (AtomicLong counter : matchTypeStats.values()) {
            counter.set(0);
        }
    }

    @Override
    public String toString() {
        return "Statistics{" +
                "checkCount=" + checkCount.get() +
                ", filterCount=" + filterCount.get() +
                ", matchCount=" + matchCount.get() +
                ", avgCheckTime=" + String.format("%.3f", getAverageCheckTimeMillis()) + "ms" +
                ", avgFilterTime=" + String.format("%.3f", getAverageFilterTimeMillis()) + "ms" +
                '}';
    }
}
