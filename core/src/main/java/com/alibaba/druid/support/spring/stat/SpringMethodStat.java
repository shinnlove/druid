/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.support.spring.stat;

import com.alibaba.druid.support.profile.Profiler;

import java.util.Date;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicIntegerFieldUpdater;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicLongFieldUpdater;

import static com.alibaba.druid.util.JdbcSqlStatUtils.get;

/** 汇总指定 Spring 方法的调用，记录次数、错误及耗时，并通过线程上下文确定当前正在执行的方法。 */
public class SpringMethodStat {
    private static final ThreadLocal<SpringMethodStat> currentLocal = new ThreadLocal<SpringMethodStat>();

    private final SpringMethodInfo methodInfo;

    private final AtomicInteger runningCount = new AtomicInteger();
    private final AtomicInteger concurrentMax = new AtomicInteger();
    private final AtomicLong executeCount = new AtomicLong(0);
    private final AtomicLong executeErrorCount = new AtomicLong(0);
    private final AtomicLong executeTimeNano = new AtomicLong();

    private final AtomicLong jdbcFetchRowCount = new AtomicLong();
    private final AtomicLong jdbcUpdateCount = new AtomicLong();
    private final AtomicLong jdbcExecuteCount = new AtomicLong();
    private final AtomicLong jdbcExecuteErrorCount = new AtomicLong();
    private final AtomicLong jdbcExecuteTimeNano = new AtomicLong();

    private final AtomicLong jdbcCommitCount = new AtomicLong();
    private final AtomicLong jdbcRollbackCount = new AtomicLong();

    private final AtomicLong jdbcPoolConnectionOpenCount = new AtomicLong();
    private final AtomicLong jdbcPoolConnectionCloseCount = new AtomicLong();

    private final AtomicLong jdbcResultSetOpenCount = new AtomicLong();
    private final AtomicLong jdbcResultSetCloseCount = new AtomicLong();

    private volatile Throwable lastError;
    private volatile long lastErrorTimeMillis;

    private volatile long histogram_0_1;
    private volatile long histogram_1_10;
    private volatile long histogram_10_100;
    private volatile long histogram_100_1000;
    private volatile int histogram_1000_10000;
    private volatile int histogram_10000_100000;
    private volatile int histogram_100000_1000000;
    private volatile int histogram_1000000_more;

    static final AtomicLongFieldUpdater<SpringMethodStat> histogram_0_1_Updater = AtomicLongFieldUpdater.newUpdater(SpringMethodStat.class,
            "histogram_0_1");
    static final AtomicLongFieldUpdater<SpringMethodStat> histogram_1_10_Updater = AtomicLongFieldUpdater.newUpdater(SpringMethodStat.class,
            "histogram_1_10");
    static final AtomicLongFieldUpdater<SpringMethodStat> histogram_10_100_Updater = AtomicLongFieldUpdater.newUpdater(SpringMethodStat.class,
            "histogram_10_100");
    static final AtomicLongFieldUpdater<SpringMethodStat> histogram_100_1000_Updater = AtomicLongFieldUpdater.newUpdater(SpringMethodStat.class,
            "histogram_100_1000");
    static final AtomicIntegerFieldUpdater<SpringMethodStat> histogram_1000_10000_Updater = AtomicIntegerFieldUpdater.newUpdater(SpringMethodStat.class,
            "histogram_1000_10000");
    static final AtomicIntegerFieldUpdater<SpringMethodStat> histogram_10000_100000_Updater = AtomicIntegerFieldUpdater.newUpdater(SpringMethodStat.class,
            "histogram_10000_100000");
    static final AtomicIntegerFieldUpdater<SpringMethodStat> histogram_100000_1000000_Updater = AtomicIntegerFieldUpdater.newUpdater(SpringMethodStat.class,
            "histogram_100000_1000000");
    static final AtomicIntegerFieldUpdater<SpringMethodStat> histogram_1000000_more_Updater = AtomicIntegerFieldUpdater.newUpdater(SpringMethodStat.class,
            "histogram_1000000_more");

    /** 初始化 SpringMethodStat，保存 methodInfo。 */
    public SpringMethodStat(SpringMethodInfo methodInfo) {
        this.methodInfo = methodInfo;
    }

    public SpringMethodStatValue getStatValue(boolean reset) {
        SpringMethodStatValue val = new SpringMethodStatValue();

        val.setClassName(this.getMethodInfo().getClassName());
        val.setSignature(this.getMethodInfo().getSignature());

        val.setRunningCount(this.getRunningCount());

        val.setConcurrentMax(get(this.concurrentMax, reset));
        val.setExecuteCount(get(this.executeCount, reset));
        val.setExecuteErrorCount(get(this.executeErrorCount, reset));
        val.setExecuteTimeNano(get(this.executeTimeNano, reset));

        val.setJdbcFetchRowCount(get(this.jdbcFetchRowCount, reset));
        val.setJdbcUpdateCount(get(this.jdbcUpdateCount, reset));
        val.setJdbcExecuteCount(get(this.jdbcExecuteCount, reset));
        val.setJdbcExecuteErrorCount(get(this.jdbcExecuteErrorCount, reset));
        val.setJdbcExecuteTimeNano(get(this.jdbcExecuteTimeNano, reset));

        val.setJdbcCommitCount(get(this.jdbcCommitCount, reset));
        val.setJdbcRollbackCount(get(this.jdbcRollbackCount, reset));

        val.setJdbcPoolConnectionOpenCount(get(this.jdbcPoolConnectionOpenCount, reset));
        val.setJdbcPoolConnectionCloseCount(get(this.jdbcPoolConnectionCloseCount, reset));

        val.setJdbcResultSetOpenCount(get(this.jdbcResultSetOpenCount, reset));
        val.setJdbcResultSetCloseCount(get(this.jdbcResultSetCloseCount, reset));

        val.setLastError(this.lastError);
        val.setLastErrorTimeMillis(this.lastErrorTimeMillis);
        if (reset) {
            this.lastError = null;
            this.lastErrorTimeMillis = 0;
        }

        val.histogram_0_1 = get(this, histogram_0_1_Updater, reset);
        val.histogram_1_10 = get(this, histogram_1_10_Updater, reset);
        val.histogram_10_100 = get(this, histogram_10_100_Updater, reset);
        val.histogram_100_1000 = get(this, histogram_100_1000_Updater, reset);
        val.histogram_1000_10000 = get(this, histogram_1000_10000_Updater, reset);
        val.histogram_10000_100000 = get(this, histogram_10000_100000_Updater, reset);
        val.histogram_100000_1000000 = get(this, histogram_100000_1000000_Updater, reset);
        val.histogram_1000000_more = get(this, histogram_1000000_more_Updater, reset);

        return val;
    }

    /** 清除当前对象保存的 lastError、lastErrorTimeMillis，开始下一轮使用或计数。 */
    public void reset() {
        concurrentMax.set(0);
        executeCount.set(0);
        executeErrorCount.set(0);
        executeTimeNano.set(0);

        jdbcFetchRowCount.set(0);
        jdbcUpdateCount.set(0);
        jdbcExecuteCount.set(0);
        jdbcExecuteErrorCount.set(0);
        jdbcExecuteTimeNano.set(0);

        jdbcCommitCount.set(0);
        jdbcRollbackCount.set(0);

        jdbcPoolConnectionOpenCount.set(0);
        jdbcPoolConnectionCloseCount.set(0);

        jdbcResultSetOpenCount.set(0);
        jdbcResultSetCloseCount.set(0);

        lastError = null;
        lastErrorTimeMillis = 0;

        histogram_0_1_Updater.set(this, 0);
        histogram_1_10_Updater.set(this, 0);
        histogram_10_100_Updater.set(this, 0);
        histogram_100_1000_Updater.set(this, 0);
        histogram_1000_10000_Updater.set(this, 0);
        histogram_10000_100000_Updater.set(this, 0);
        histogram_100000_1000000_Updater.set(this, 0);
        histogram_1000000_more_Updater.set(this, 0);
    }

    /** 向调用方提供当前对象持有的 SpringMethodInfo，底层引用保存在 methodInfo。 */
    public SpringMethodInfo getMethodInfo() {
        return methodInfo;
    }

    /** 由 currentLocal.get 完成返回值计算。 */
    public static SpringMethodStat current() {
        return currentLocal.get();
    }

    /** 由 currentLocal.set 完成当前操作。 */
    public static void setCurrent(SpringMethodStat current) {
        currentLocal.set(current);
    }

    /** 通过 runningCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void beforeInvoke() {
        currentLocal.set(this);

        int running = runningCount.incrementAndGet();

        for (; ; ) {
            int max = concurrentMax.get();
            if (running > max) {
                if (concurrentMax.compareAndSet(max, running)) {
                    break;
                }
            } else {
                break;
            }
        }

        executeCount.incrementAndGet();

        Profiler.enter(methodInfo.getSignature(), Profiler.PROFILE_TYPE_SPRING);
    }

    /** 通过 runningCount 原子递减共享状态，供并发调用更新同一对象。 */
    public void afterInvoke(Throwable error, long nanos) {
        runningCount.decrementAndGet();
        executeTimeNano.addAndGet(nanos);
        histogramRecord(nanos);

        if (error != null) {
            executeErrorCount.incrementAndGet();
            lastError = error;
            lastErrorTimeMillis = System.currentTimeMillis();
        }

        Profiler.release(nanos);
    }

    /** 本类 afterInvoke 会调用此方法，处理其中的 histogramRecord 步骤。 */
    private void histogramRecord(long nanos) {
        final long millis = nanos / 1000 / 1000;

        if (millis < 1) {
            histogram_0_1_Updater.incrementAndGet(this);
        } else if (millis < 10) {
            histogram_1_10_Updater.incrementAndGet(this);
        } else if (millis < 100) {
            histogram_10_100_Updater.incrementAndGet(this);
        } else if (millis < 1000) {
            histogram_100_1000_Updater.incrementAndGet(this);
        } else if (millis < 10000) {
            histogram_1000_10000_Updater.incrementAndGet(this);
        } else if (millis < 100000) {
            histogram_10000_100000_Updater.incrementAndGet(this);
        } else if (millis < 1000000) {
            histogram_100000_1000000_Updater.incrementAndGet(this);
        } else {
            histogram_1000000_more_Updater.incrementAndGet(this);
        }
    }

    public long[] getHistogramValues() {
        return new long[]{
                //
                histogram_0_1, //
                histogram_1_10, //
                histogram_10_100, //
                histogram_100_1000, //
                histogram_1000_10000, //
                histogram_10000_100000, //
                histogram_100000_1000000, //
                histogram_1000000_more //
        };
    }

    /** 向调用方提供当前对象持有的 Throwable，底层引用保存在 lastError。 */
    public Throwable getLastError() {
        return lastError;
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getLastErrorTime() {
        if (lastErrorTimeMillis <= 0) {
            return null;
        }

        return new Date(lastErrorTimeMillis);
    }

    /** 读取 lastErrorTimeMillis 时间（毫秒），结果来自当前对象的 lastErrorTimeMillis 字段。 */
    public long getLastErrorTimeMillis() {
        return lastErrorTimeMillis;
    }

    /** 由 this.runningCount.get 完成返回值计算。 */
    public int getRunningCount() {
        return this.runningCount.get();
    }

    /** 由 concurrentMax.get 完成返回值计算。 */
    public int getConcurrentMax() {
        return concurrentMax.get();
    }

    /** 由 executeCount.get 完成返回值计算。 */
    public long getExecuteCount() {
        return executeCount.get();
    }

    /** 由 executeErrorCount.get 完成返回值计算。 */
    public long getExecuteErrorCount() {
        return executeErrorCount.get();
    }

    /** 由 executeTimeNano.get 完成返回值计算。 */
    public long getExecuteTimeNano() {
        return executeTimeNano.get();
    }

    /** 从内部计时值换算 getExecuteTimeMillis 所用单位，计算为 getExecuteTimeNano() / (1000 * 1000)。 */
    public long getExecuteTimeMillis() {
        return getExecuteTimeNano() / (1000 * 1000);
    }

    /** 通过 jdbcFetchRowCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcFetchRowCount(long delta) {
        this.jdbcFetchRowCount.addAndGet(delta);
    }

    /** 由 jdbcFetchRowCount.get 完成返回值计算。 */
    public long getJdbcFetchRowCount() {
        return jdbcFetchRowCount.get();
    }

    /** 通过 jdbcUpdateCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcUpdateCount(long updateCount) {
        this.jdbcUpdateCount.addAndGet(updateCount);
    }

    /** 由 jdbcUpdateCount.get 完成返回值计算。 */
    public long getJdbcUpdateCount() {
        return jdbcUpdateCount.get();
    }

    /** 通过 jdbcExecuteCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementJdbcExecuteCount() {
        jdbcExecuteCount.incrementAndGet();
    }

    /** 通过 jdbcExecuteCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcExecuteCount(long executeCount) {
        jdbcExecuteCount.addAndGet(executeCount);
    }

    /** 由 jdbcExecuteCount.get 完成返回值计算。 */
    public long getJdbcExecuteCount() {
        return jdbcExecuteCount.get();
    }

    /** 由 jdbcExecuteErrorCount.get 完成返回值计算。 */
    public long getJdbcExecuteErrorCount() {
        return jdbcExecuteErrorCount.get();
    }

    /** 通过 jdbcExecuteErrorCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcExecuteErrorCount(long executeCount) {
        jdbcExecuteErrorCount.addAndGet(executeCount);
    }

    /** 通过 jdbcExecuteErrorCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementJdbcExecuteErrorCount() {
        jdbcExecuteErrorCount.incrementAndGet();
    }

    /** 从内部计时值换算 getJdbcExecuteTimeMillis 所用单位，计算为 getJdbcExecuteTimeNano() / (1000 * 1000)。 */
    public long getJdbcExecuteTimeMillis() {
        return getJdbcExecuteTimeNano() / (1000 * 1000);
    }

    /** 由 jdbcExecuteTimeNano.get 完成返回值计算。 */
    public long getJdbcExecuteTimeNano() {
        return jdbcExecuteTimeNano.get();
    }

    /** 通过 jdbcExecuteTimeNano 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcExecuteTimeNano(long nano) {
        jdbcExecuteTimeNano.addAndGet(nano);
    }

    /** 通过 jdbcCommitCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementJdbcCommitCount() {
        jdbcCommitCount.incrementAndGet();
    }

    /** 由 jdbcCommitCount.get 完成返回值计算。 */
    public long getJdbcCommitCount() {
        return jdbcCommitCount.get();
    }

    /** 通过 jdbcCommitCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcCommitCount(long commitCount) {
        this.jdbcCommitCount.addAndGet(commitCount);
    }

    /** 通过 jdbcRollbackCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementJdbcRollbackCount() {
        jdbcRollbackCount.incrementAndGet();
    }

    /** 由 jdbcRollbackCount.get 完成返回值计算。 */
    public long getJdbcRollbackCount() {
        return jdbcRollbackCount.get();
    }

    /** 通过 jdbcRollbackCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcRollbackCount(long rollbackCount) {
        this.jdbcRollbackCount.addAndGet(rollbackCount);
    }

    /** 由 jdbcPoolConnectionOpenCount.get 完成返回值计算。 */
    public long getJdbcPoolConnectionOpenCount() {
        return jdbcPoolConnectionOpenCount.get();
    }

    /** 通过 jdbcPoolConnectionOpenCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcPoolConnectionOpenCount(long delta) {
        jdbcPoolConnectionOpenCount.addAndGet(delta);
    }

    /** 通过 jdbcPoolConnectionOpenCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementJdbcPoolConnectionOpenCount() {
        jdbcPoolConnectionOpenCount.incrementAndGet();
    }

    /** 由 jdbcPoolConnectionCloseCount.get 完成返回值计算。 */
    public long getJdbcPoolConnectionCloseCount() {
        return jdbcPoolConnectionCloseCount.get();
    }

    /** 通过 jdbcPoolConnectionCloseCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcPoolConnectionCloseCount(long delta) {
        jdbcPoolConnectionCloseCount.addAndGet(delta);
    }

    /** 通过 jdbcPoolConnectionCloseCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementJdbcPoolConnectionCloseCount() {
        jdbcPoolConnectionCloseCount.incrementAndGet();
    }

    /** 由 jdbcResultSetOpenCount.get 完成返回值计算。 */
    public long getJdbcResultSetOpenCount() {
        return jdbcResultSetOpenCount.get();
    }

    /** 通过 jdbcResultSetOpenCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcResultSetOpenCount(long delta) {
        jdbcResultSetOpenCount.addAndGet(delta);
    }

    /** 通过 jdbcResultSetOpenCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementJdbcResultSetOpenCount() {
        jdbcResultSetOpenCount.incrementAndGet();
    }

    /** 由 jdbcResultSetCloseCount.get 完成返回值计算。 */
    public long getJdbcResultSetCloseCount() {
        return jdbcResultSetCloseCount.get();
    }

    /** 通过 jdbcResultSetCloseCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addJdbcResultSetCloseCount(long delta) {
        jdbcResultSetCloseCount.addAndGet(delta);
    }

    /** 通过 jdbcResultSetCloseCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementJdbcResultSetCloseCount() {
        jdbcResultSetCloseCount.incrementAndGet();
    }

    public Map<String, Object> getStatData() {
        return getStatValue(false).getData();
    }
}
