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
package com.alibaba.druid.stat;

import com.alibaba.druid.util.Histogram;
import com.alibaba.druid.util.JMXUtils;

import javax.management.JMException;
import javax.management.openmbean.CompositeData;

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/** 数据源级语句统计。执行前后更新整个数据源的在途量、执行次数和耗时，单条 SQL 的细分指标另由 JdbcSqlStat 保存。 */
public class JdbcStatementStat implements JdbcStatementStatMBean {
    private final AtomicLong createCount = new AtomicLong(0);                                     // 执行createStatement的计数
    private final AtomicLong prepareCount = new AtomicLong(0);                                     // 执行parepareStatement的计数
    private final AtomicLong prepareCallCount = new AtomicLong(0);                                     // 执行preCall的计数
    private final AtomicLong closeCount = new AtomicLong(0);                                     // Statement关闭的计数

    private final AtomicInteger runningCount = new AtomicInteger();
    private final AtomicInteger concurrentMax = new AtomicInteger();

    private final AtomicLong count = new AtomicLong();
    private final AtomicLong errorCount = new AtomicLong();

    private final AtomicLong nanoTotal = new AtomicLong();

    private Throwable lastError;
    private long lastErrorTime;

    private long lastSampleTime;

    private final Histogram histogram = new Histogram(new long[]{10, 100, 1000, 1000 * 10});

    /** 由 histogram.getRanges 完成返回值计算。 */
    public long[] getHistogramRanges() {
        return histogram.getRanges();
    }

    /** 由 histogram.toArray 完成返回值计算。 */
    public long[] getHistogramValues() {
        return histogram.toArray();
    }

    /** 清除当前对象保存的 lastError、lastErrorTime、lastSampleTime，开始下一轮使用或计数。 */
    public void reset() {
        runningCount.set(0);
        concurrentMax.set(0);
        count.set(0);
        errorCount.set(0);
        nanoTotal.set(0);
        lastError = null;
        lastErrorTime = 0;
        lastSampleTime = 0;

        createCount.set(0);
        prepareCount.set(0);
        prepareCallCount.set(0);
        closeCount.set(0);

        histogram.reset();
    }

    /** 通过 runningCount 原子递减共享状态，供并发调用更新同一对象。 */
    public void afterExecute(long nanoSpan) {
        runningCount.decrementAndGet();

        nanoTotal.addAndGet(nanoSpan);

        long millis = nanoSpan / (1000 * 1000);
        histogram.record(millis);
    }

    /** 通过 runningCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void beforeExecute() {
        int invoking = runningCount.incrementAndGet();

        for (; ; ) {
            int max = concurrentMax.get();
            if (invoking > max) {
                if (concurrentMax.compareAndSet(max, invoking)) {
                    break;
                }
            } else {
                break;
            }
        }

        count.incrementAndGet();
        lastSampleTime = System.currentTimeMillis();
    }

    /** 由 errorCount.get 完成返回值计算。 */
    public long getErrorCount() {
        return errorCount.get();
    }

    /** 由 runningCount.get 完成返回值计算。 */
    public int getRunningCount() {
        return runningCount.get();
    }

    /** 由 concurrentMax.get 完成返回值计算。 */
    public int getConcurrentMax() {
        return concurrentMax.get();
    }

    /** 由 count.get 完成返回值计算。 */
    public long getExecuteCount() {
        return count.get();
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getExecuteLastTime() {
        if (lastSampleTime == 0) {
            return null;
        }

        return new Date(lastSampleTime);
    }

    /** 由 nanoTotal.get 完成返回值计算。 */
    public long getNanoTotal() {
        return nanoTotal.get();
    }

    /** 由 nanoTotal.get 完成返回值计算。 */
    public long getMillisTotal() {
        return nanoTotal.get() / (1000 * 1000);
    }

    /** 向调用方提供当前对象持有的 Throwable，底层引用保存在 lastError。 */
    public Throwable getLastException() {
        return lastError;
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getLastErrorTime() {
        if (lastErrorTime <= 0) {
            return null;
        }

        return new Date(lastErrorTime);
    }

    /** 通过 errorCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void error(Throwable error) {
        errorCount.incrementAndGet();
        lastError = error;
        lastErrorTime = System.currentTimeMillis();
    }

    /** 由 closeCount.get 完成返回值计算。 */
    @Override
    public long getCloseCount() {
        return closeCount.get();
    }

    /** 由 createCount.get 完成返回值计算。 */
    @Override
    public long getCreateCount() {
        return createCount.get();
    }

    /** 由 this.getNanoTotal 完成返回值计算。 */
    @Override
    public long getExecuteMillisTotal() {
        return this.getNanoTotal() / (1000 * 1000);
    }

    /** 由 prepareCallCount.get 完成返回值计算。 */
    @Override
    public long getPrepareCallCount() {
        return prepareCallCount.get();
    }

    /** 由 prepareCount.get 完成返回值计算。 */
    @Override
    public long getPrepareCount() {
        return prepareCount.get();
    }

    /** 由 this.getExecuteCount 完成返回值计算。 */
    @Override
    public long getExecuteSuccessCount() {
        return this.getExecuteCount() - this.getErrorCount() - this.getRunningCount();
    }

    /** 由 JMXUtils.getErrorCompositeData 完成返回值计算。 */
    @Override
    public CompositeData getLastError() throws JMException {
        return JMXUtils.getErrorCompositeData(this.getLastException());
    }

    /** 通过 createCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementCreateCounter() {
        createCount.incrementAndGet();
    }

    /** 通过 prepareCallCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementPrepareCallCount() {
        prepareCallCount.incrementAndGet();
    }

    /** 通过 prepareCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementPrepareCounter() {
        prepareCount.incrementAndGet();
    }

    /** 通过 closeCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementStatementCloseCounter() {
        closeCount.incrementAndGet();
    }
}
