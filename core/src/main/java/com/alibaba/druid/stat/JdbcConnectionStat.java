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
import javax.management.openmbean.CompositeDataSupport;
import javax.management.openmbean.CompositeType;
import javax.management.openmbean.OpenType;
import javax.management.openmbean.SimpleType;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 连接级 JDBC 统计。Entry 描述某个连接最近执行的 SQL 等状态，汇总对象则累计连接、事务和存活时间等指标。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public class JdbcConnectionStat implements JdbcConnectionStatMBean {
    private final AtomicInteger activeCount = new AtomicInteger();
    private final AtomicInteger activeCountMax = new AtomicInteger();

    private final AtomicInteger connectingCount = new AtomicInteger();
    private final AtomicInteger connectingMax = new AtomicInteger();

    private final AtomicLong connectCount = new AtomicLong();
    private final AtomicLong connectErrorCount = new AtomicLong();
    private Throwable connectErrorLast;
    private final AtomicLong connectNanoTotal = new AtomicLong(0);                       // 连接建立消耗时间总和（纳秒）
    private final AtomicLong connectNanoMax = new AtomicLong(0);                       // 连接建立消耗最大时间（纳秒）

    private final AtomicLong errorCount = new AtomicLong();

    private final AtomicLong aliveNanoTotal = new AtomicLong();
    private Throwable lastError;
    private long lastErrorTime;

    private long connectLastTime;

    private final AtomicLong closeCount = new AtomicLong(0);                       // 执行Connection.close的计数
    private final AtomicLong transactionStartCount = new AtomicLong(0);
    private final AtomicLong commitCount = new AtomicLong(0);                       // 执行commit的计数
    private final AtomicLong rollbackCount = new AtomicLong(0);                       // 执行rollback的计数

    private final AtomicLong aliveNanoMin = new AtomicLong();
    private final AtomicLong aliveNanoMax = new AtomicLong();

    private final Histogram histogram = new Histogram(TimeUnit.SECONDS, new long[]{ //
            1, 5, 15, 60, 300, 1800});

    public JdbcConnectionStat() {
    }

    /** 清除当前对象保存的 lastError、lastErrorTime、connectLastTime，开始下一轮使用或计数。 */
    public void reset() {
        connectingMax.set(0);
        connectErrorCount.set(0);
        errorCount.set(0);
        aliveNanoTotal.set(0);
        aliveNanoMin.set(0);
        aliveNanoMax.set(0);
        lastError = null;
        lastErrorTime = 0;
        connectLastTime = 0;

        connectCount.set(0);
        closeCount.set(0);
        transactionStartCount.set(0);
        commitCount.set(0);
        rollbackCount.set(0);
        connectNanoTotal.set(0);
        connectNanoMax.set(0);

        histogram.reset();
    }

    /** 通过 connectingCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void beforeConnect() {
        int invoking = connectingCount.incrementAndGet();

        for (; ; ) {
            int max = connectingMax.get();
            if (invoking > max) {
                if (connectingMax.compareAndSet(max, invoking)) {
                    break;
                } else {
                    continue;
                }
            } else {
                break;
            }
        }

        connectCount.incrementAndGet();
        connectLastTime = System.currentTimeMillis();
    }

    /** 通过 connectingCount 原子递减共享状态，供并发调用更新同一对象。 */
    public void afterConnected(long delta) {
        connectingCount.decrementAndGet();
        connectNanoTotal.addAndGet(delta);
        for (; ; ) {
            // connectNanoMax
            long max = connectNanoMax.get();
            if (delta > max) {
                if (connectNanoMax.compareAndSet(max, delta)) {
                    break;
                } else {
                    continue;
                }
            } else {
                break;
            }
        }

        activeCount.incrementAndGet();
    }

    /** 由 this.connectNanoMax.get 完成返回值计算。 */
    public long getConnectNanoMax() {
        return this.connectNanoMax.get();
    }

    /** 由 this.connectNanoMax.get 完成返回值计算。 */
    public long getConnectMillisMax() {
        return this.connectNanoMax.get() / (1000 * 1000);
    }

    /** 通过 activeCountMax 比较并更新共享状态，供并发调用更新同一对象。 */
    public void setActiveCount(int activeCount) {
        this.activeCount.set(activeCount);

        for (; ; ) {
            int max = activeCountMax.get();
            if (activeCount > max) {
                if (activeCountMax.compareAndSet(max, activeCount)) {
                    break;
                } else {
                    continue;
                }
            } else {
                break;
            }
        }
    }

    /** 由 activeCount.get 完成返回值计算。 */
    public int getActiveCount() {
        return activeCount.get();
    }

    /** 由 this.activeCount.get 完成返回值计算。 */
    public int getAtiveCountMax() {
        return this.activeCount.get();
    }

    /** 由 errorCount.get 完成返回值计算。 */
    public long getErrorCount() {
        return errorCount.get();
    }

    /** 由 connectingCount.get 完成返回值计算。 */
    public int getConnectingCount() {
        return connectingCount.get();
    }

    /** 由 connectingMax.get 完成返回值计算。 */
    public int getConnectingMax() {
        return connectingMax.get();
    }

    /** 由 aliveNanoTotal.get 完成返回值计算。 */
    public long getAliveTotal() {
        return aliveNanoTotal.get();
    }

    /** 由 aliveNanoMin.get 完成返回值计算。 */
    public long getAliveNanoMin() {
        return aliveNanoMin.get();
    }

    /** 由 aliveNanoMin.get 完成返回值计算。 */
    public long getAliveMillisMin() {
        return aliveNanoMin.get() / (1000 * 1000);
    }

    /** 由 aliveNanoMax.get 完成返回值计算。 */
    public long getAliveNanoMax() {
        return aliveNanoMax.get();
    }

    /** 由 aliveNanoMax.get 完成返回值计算。 */
    public long getAliveMillisMax() {
        return aliveNanoMax.get() / (1000 * 1000);
    }

    /** 通过 activeCount 原子递减共享状态，供并发调用更新同一对象。 */
    public void afterClose(long aliveNano) {
        activeCount.decrementAndGet();
        aliveNanoTotal.addAndGet(aliveNano);

        for (; ; ) {
            long max = aliveNanoMax.get();
            if (aliveNano > max) {
                if (aliveNanoMax.compareAndSet(max, aliveNano)) {
                    break;
                } else {
                    continue;
                }
            } else {
                break;
            }
        }

        for (; ; ) {
            long min = aliveNanoMin.get();
            if (min == 0 || aliveNano < min) {
                if (aliveNanoMin.compareAndSet(min, aliveNano)) {
                    break;
                } else {
                    continue;
                }
            } else {
                break;
            }
        }

        long aliveMillis = aliveNano / (1000 * 1000);
        histogram.record(aliveMillis);
    }

    /** 向调用方提供当前对象持有的 Throwable，底层引用保存在 lastError。 */
    public Throwable getErrorLast() {
        return lastError;
    }

    /** 读取保存在 this.connectErrorLast 的 Throwable 值。 */
    public Throwable getConnectErrorLast() {
        return this.connectErrorLast;
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getErrorLastTime() {
        if (lastErrorTime <= 0) {
            return null;
        }

        return new Date(lastErrorTime);
    }

    /** 通过 connectErrorCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void connectError(Throwable error) {
        connectErrorCount.incrementAndGet();
        connectErrorLast = error;

        errorCount.incrementAndGet();
        lastError = error;
        lastErrorTime = System.currentTimeMillis();
    }

    /** 通过 errorCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void error(Throwable error) {
        errorCount.incrementAndGet();
        lastError = error;
        lastErrorTime = System.currentTimeMillis();
    }

    /** 由 this.closeCount.get 完成返回值计算。 */
    @Override
    public long getCloseCount() {
        return this.closeCount.get();
    }

    /** 由 this.commitCount.get 完成返回值计算。 */
    @Override
    public long getCommitCount() {
        return this.commitCount.get();
    }

    /** 由 connectCount.get 完成返回值计算。 */
    @Override
    public long getConnectCount() {
        return connectCount.get();
    }

    /** 由 connectNanoTotal.get 完成返回值计算。 */
    @Override
    public long getConnectMillis() {
        return connectNanoTotal.get() / (1000 * 1000);
    }

    /** 由 this.activeCountMax.get 完成返回值计算。 */
    @Override
    public int getActiveMax() {
        return this.activeCountMax.get();
    }

    /** 由 rollbackCount.get 完成返回值计算。 */
    @Override
    public long getRollbackCount() {
        return rollbackCount.get();
    }

    /** 由 connectErrorCount.get 完成返回值计算。 */
    @Override
    public long getConnectErrorCount() {
        return connectErrorCount.get();
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    @Override
    public Date getConnectLastTime() {
        if (connectLastTime == 0) {
            return null;
        }

        return new Date(connectLastTime);
    }

    /** 通过 closeCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementConnectionCloseCount() {
        closeCount.incrementAndGet();
    }

    /** 通过 commitCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementConnectionCommitCount() {
        commitCount.incrementAndGet();
    }

    /** 通过 rollbackCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementConnectionRollbackCount() {
        rollbackCount.incrementAndGet();
    }

    /** 通过 transactionStartCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementTransactionStartCount() {
        transactionStartCount.incrementAndGet();
    }

    /** 由 transactionStartCount.get 完成返回值计算。 */
    public long getTransactionStartCount() {
        return transactionStartCount.get();
    }

    public static class Entry implements EntryMBean {
        private long id;
        private long establishTime;
        private long establishNano;
        private Date connectTime;
        private long connectTimespanNano;
        private Exception connectStackTraceException;

        private String lastSql;
        private Exception lastStatementStatckTraceException;
        protected Throwable lastError;
        protected long lastErrorTime;
        private final String dataSource;

        /** 初始化 Entry，保存 id、数据源。 */
        public Entry(String dataSource, long connectionId) {
            this.id = connectionId;
            this.dataSource = dataSource;
        }

        /** 清除当前对象保存的 lastSql、lastStatementStatckTraceException、lastError、lastErrorTime，开始下一轮使用或计数。 */
        public void reset() {
            this.lastSql = null;
            this.lastStatementStatckTraceException = null;
            this.lastError = null;
            this.lastErrorTime = 0;
        }

        /** 返回 Date 实例，供调用方继续使用。 */
        public Date getEstablishTime() {
            if (establishTime <= 0) {
                return null;
            }
            return new Date(establishTime);
        }

        /** 将 establishTime 数值写入当前 Entry 实例。 */
        public void setEstablishTime(long establishTime) {
            this.establishTime = establishTime;
        }

        /** 读取 establishNano 纳秒值，结果来自当前对象的 establishNano 字段。 */
        public long getEstablishNano() {
            return establishNano;
        }

        /** 更新 establishNano 纳秒值，后续读取使用当前字段 establishNano。 */
        public void setEstablishNano(long establishNano) {
            this.establishNano = establishNano;
        }

        /** 向调用方提供当前对象持有的 Date，底层引用保存在 connectTime。 */
        public Date getConnectTime() {
            return connectTime;
        }

        /** 用传入的 Date 替换当前 ConnectTime 属性引用。 */
        public void setConnectTime(Date connectTime) {
            this.connectTime = connectTime;
        }

        /** 读取 connectTimespanNano 纳秒值，结果来自当前对象的 connectTimespanNano 字段。 */
        public long getConnectTimespanNano() {
            return connectTimespanNano;
        }

        /** 更新 connectTimespanNano 纳秒值，后续读取使用当前字段 connectTimespanNano。 */
        public void setConnectTimespanNano(long connectTimespanNano) {
            this.connectTimespanNano = connectTimespanNano;
        }

        /** 返回 lastSql 字段，同一属性也由 reset 访问。 */
        public String getLastSql() {
            return lastSql;
        }

        /** 更新 lastSql，同一字段也在 reset 中使用。 */
        public void setLastSql(String lastSql) {
            this.lastSql = lastSql;
        }

        /** 本方法向 getCompositeData 等本类调用点返回 String。 */
        public String getConnectStackTrace() {
            if (connectStackTraceException == null) {
                return null;
            }

            StringWriter buf = new StringWriter();
            connectStackTraceException.printStackTrace(new PrintWriter(buf));
            return buf.toString();
        }

        /** 用传入的 Exception 替换当前 ConnectStackTrace 属性引用。 */
        public void setConnectStackTrace(Exception connectStackTraceException) {
            this.connectStackTraceException = connectStackTraceException;
        }

        /** 本方法向 getCompositeData 等本类调用点返回 String。 */
        public String getLastStatementStatckTrace() {
            if (lastStatementStatckTraceException == null) {
                return null;
            }

            StringWriter buf = new StringWriter();
            lastStatementStatckTraceException.printStackTrace(new PrintWriter(buf));
            return buf.toString();
        }

        /** 用传入的 Exception 替换当前 LastStatementStatckTrace 属性引用。 */
        public void setLastStatementStatckTrace(Exception lastStatementStatckTrace) {
            this.lastStatementStatckTraceException = lastStatementStatckTrace;
        }

        public void error(Throwable lastError) {
            this.lastError = lastError;
            this.lastErrorTime = System.currentTimeMillis();
        }

        /** 返回 Date 实例，供调用方继续使用。 */
        public Date getLastErrorTime() {
            if (lastErrorTime <= 0) {
                return null;
            }
            return new Date(lastErrorTime);
        }

        private static String[] indexNames = {"ID", "ConnectTime", "ConnectTimespan", "EstablishTime",
                "AliveTimespan", "LastSql", "LastError", "LastErrorTime",
                "ConnectStatckTrace", "LastStatementStackTrace", "DataSource"};
        private static String[] indexDescriptions = indexNames;

        /** 返回 CompositeType 实例，供调用方继续使用。 */
        public static CompositeType getCompositeType() throws JMException {
            OpenType<?>[] indexTypes = new OpenType<?>[]{SimpleType.LONG, SimpleType.DATE, SimpleType.LONG,
                    SimpleType.DATE, SimpleType.LONG,

                    SimpleType.STRING, JMXUtils.getThrowableCompositeType(), SimpleType.DATE, SimpleType.STRING,
                    SimpleType.STRING,

                    SimpleType.STRING};

            return new CompositeType("ConnectionStatistic", "Connection Statistic", indexNames, indexDescriptions,
                    indexTypes);
        }

        /** 读取数据源，结果来自当前对象的 dataSource 字段。 */
        public String getDataSource() {
            return this.dataSource;
        }

        /** 返回 CompositeDataSupport 实例，供调用方继续使用。 */
        public CompositeDataSupport getCompositeData() throws JMException {
            Map<String, Object> map = new HashMap<String, Object>();

            map.put("ID", id);
            map.put("ConnectTime", getConnectTime());
            map.put("ConnectTimespan", getConnectTimespanNano() / (1000 * 1000));
            map.put("EstablishTime", getEstablishTime());
            map.put("AliveTimespan", (System.nanoTime() - getEstablishNano()) / (1000 * 1000));

            map.put("LastSql", getLastSql());
            map.put("LastError", JMXUtils.getErrorCompositeData(this.lastError));
            map.put("LastErrorTime", getLastErrorTime());
            map.put("ConnectStatckTrace", getConnectStackTrace());
            map.put("LastStatementStackTrace", getLastStatementStatckTrace());

            map.put("DataSource", this.getDataSource());

            return new CompositeDataSupport(getCompositeType(), map);
        }
    }

    /** 暴露 Entry 的 JMX 管理契约。可从 getEstablishTime、getEstablishNano、getConnectTime 等查到具体可读属性或管理操作。 */
    public interface EntryMBean {
        Date getEstablishTime();

        long getEstablishNano();

        Date getConnectTime();

        long getConnectTimespanNano();

        String getLastSql();

        String getConnectStackTrace();

        String getLastStatementStatckTrace();

        Date getLastErrorTime();

        void reset();
    }

    /** 由 this.histogram.toArray 完成返回值计算。 */
    public long[] getHistorgramValues() {
        return this.histogram.toArray();
    }

    /** 由 this.histogram.getRanges 完成返回值计算。 */
    public long[] getHistogramRanges() {
        return this.histogram.getRanges();
    }
}
