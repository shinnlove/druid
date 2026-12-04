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

import java.util.Date;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/** 数据源级结果集统计。打开、读取和关闭出现在查询生命周期的不同位置，关闭时才掌握这次结果集的持有时长与实际抓取行数。 */
public class JdbcResultSetStat implements JdbcResultSetStatMBean {
    private final AtomicInteger openingCount = new AtomicInteger();
    private final AtomicInteger openingMax = new AtomicInteger();

    private final AtomicLong openCount = new AtomicLong();
    private final AtomicLong errorCount = new AtomicLong();

    private final AtomicLong aliveNanoTotal = new AtomicLong();
    private final AtomicLong aliveNanoMax = new AtomicLong();
    private final AtomicLong aliveNanoMin = new AtomicLong();
    private Throwable lastError;
    private long lastErrorTime;

    private long lastOpenTime;

    private final AtomicLong fetchRowCount = new AtomicLong(0);  // 总共读取的行数
    private final AtomicLong closeCount = new AtomicLong(0);  // ResultSet打开的计数

    /** 清除当前对象保存的 lastError、lastErrorTime、lastOpenTime，开始下一轮使用或计数。 */
    public void reset() {
        openingMax.set(0);
        openCount.set(0);
        errorCount.set(0);
        aliveNanoTotal.set(0);
        aliveNanoMax.set(0);
        aliveNanoMin.set(0);
        lastError = null;
        lastErrorTime = 0;
        lastOpenTime = 0;
        fetchRowCount.set(0);
        closeCount.set(0);
    }

    /** 通过 openingCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void beforeOpen() {
        int invoking = openingCount.incrementAndGet();

        for (; ; ) {
            int max = openingMax.get();
            if (invoking > max) {
                if (openingMax.compareAndSet(max, invoking)) {
                    break;
                }
            } else {
                break;
            }
        }

        openCount.incrementAndGet();
        lastOpenTime = System.currentTimeMillis();
    }

    /** 由 errorCount.get 完成返回值计算。 */
    public long getErrorCount() {
        return errorCount.get();
    }

    /** 由 openingCount.get 完成返回值计算。 */
    public int getOpeningCount() {
        return openingCount.get();
    }

    /** 由 openingMax.get 完成返回值计算。 */
    public int getOpeningMax() {
        return openingMax.get();
    }

    /** 由 openCount.get 完成返回值计算。 */
    public long getOpenCount() {
        return openCount.get();
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getLastOpenTime() {
        if (lastOpenTime == 0) {
            return null;
        }

        return new Date(lastOpenTime);
    }

    /** 由 aliveNanoTotal.get 完成返回值计算。 */
    public long getAliveNanoTotal() {
        return aliveNanoTotal.get();
    }

    /** 由 aliveNanoTotal.get 完成返回值计算。 */
    public long getAliveMillisTotal() {
        return aliveNanoTotal.get() / (1000 * 1000);
    }

    /** 由 aliveNanoMin.get 完成返回值计算。 */
    public long getAliveMilisMin() {
        return aliveNanoMin.get() / (1000 * 1000);
    }

    /** 由 aliveNanoMax.get 完成返回值计算。 */
    public long getAliveMilisMax() {
        return aliveNanoMax.get() / (1000 * 1000);
    }

    /** 通过 openingCount 原子递减共享状态，供并发调用更新同一对象。 */
    public void afterClose(long aliveNano) {
        openingCount.decrementAndGet();

        aliveNanoTotal.addAndGet(aliveNano);

        for (; ; ) {
            long max = aliveNanoMax.get();
            if (aliveNano > max) {
                if (aliveNanoMax.compareAndSet(max, aliveNano)) {
                    break;
                }
            } else {
                break;
            }
        }

        for (; ; ) {
            long min = aliveNanoMin.get();
            if (aliveNano < min) {
                if (aliveNanoMin.compareAndSet(min, aliveNano)) {
                    break;
                }
            } else {
                break;
            }
        }
    }

    /** 向调用方提供当前对象持有的 Throwable，底层引用保存在 lastError。 */
    public Throwable getLastError() {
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

    /** 从内部计时值换算 getHoldMillisTotal 所用单位，计算为 getAliveNanoTotal() / (1000 * 1000)。 */
    @Override
    public long getHoldMillisTotal() {
        return getAliveNanoTotal() / (1000 * 1000);
    }

    /** 由 fetchRowCount.get 完成返回值计算。 */
    @Override
    public long getFetchRowCount() {
        return fetchRowCount.get();
    }

    /** 由 closeCount.get 完成返回值计算。 */
    @Override
    public long getCloseCount() {
        return closeCount.get();
    }

    /** 通过 fetchRowCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addFetchRowCount(long fetchCount) {
        fetchRowCount.addAndGet(fetchCount);
    }

    /** 通过 closeCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementCloseCounter() {
        closeCount.incrementAndGet();
    }

}
