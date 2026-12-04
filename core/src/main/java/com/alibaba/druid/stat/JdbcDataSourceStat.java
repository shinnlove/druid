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

import com.alibaba.druid.Constants;
import com.alibaba.druid.filter.Filter;
import com.alibaba.druid.filter.stat.StatFilter;
import com.alibaba.druid.proxy.jdbc.DataSourceProxy;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;
import com.alibaba.druid.util.Histogram;

import javax.management.JMException;
import javax.management.openmbean.CompositeType;
import javax.management.openmbean.TabularData;
import javax.management.openmbean.TabularDataSupport;
import javax.management.openmbean.TabularType;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/** 一套数据源统计，持有连接、语句和结果集的计数器，并用 SQL 文本索引 JdbcSqlStat。SQL 条目表有容量上限，读取快照与新增条目走不同的锁路径。 */
public class JdbcDataSourceStat implements JdbcDataSourceStatMBean {
    private static final Log LOG = LogFactory.getLog(JdbcDataSourceStat.class);

    private final String name;
    private final String url;
    private String dbType;

    private final JdbcConnectionStat connectionStat = new JdbcConnectionStat();
    private final JdbcResultSetStat resultSetStat = new JdbcResultSetStat();
    private final JdbcStatementStat statementStat = new JdbcStatementStat();

    private int maxSqlSize = 1000;

    private ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    /** 按插入顺序排列的 SQL 统计项，在读写锁保护下访问，条目数受 maxSqlSize 约束。 */
    private final LinkedHashMap<String, JdbcSqlStat> sqlStatMap;

    private final AtomicLong skipSqlCount = new AtomicLong();

    private final Histogram connectionHoldHistogram = new Histogram(new long[]{ //
            //
            1, 10, 100, 1000, 10 * 1000, //
            100 * 1000, 1000 * 1000
            //
    });

    private final ConcurrentMap<Long, JdbcConnectionStat.Entry> connections = new ConcurrentHashMap<Long, JdbcConnectionStat.Entry>(
            16,
            0.75f,
            1);

    private final AtomicLong clobOpenCount = new AtomicLong();
    private final AtomicLong blobOpenCount = new AtomicLong();
    private final AtomicLong keepAliveCheckCount = new AtomicLong();

    private boolean resetStatEnable = true;

    private static JdbcDataSourceStat global;

    static {
        String dbType = null;
        {
            String property = System.getProperty("druid.globalDbType");
            if (property != null && property.length() > 0) {
                dbType = property;
            }
        }
        global = new JdbcDataSourceStat("Global", "Global", dbType);
    }

    /** 读取全局标志，结果来自当前对象的 global 字段。 */
    public static JdbcDataSourceStat getGlobal() {
        return global;
    }

    /** 更新全局标志，后续读取使用当前字段 global。 */
    public static void setGlobal(JdbcDataSourceStat value) {
        global = value;
    }

    public void configFromProperties(Properties properties) {
    }

    /** 读取 resetStatEnable 开关，结果来自当前对象的 resetStatEnable 字段。 */
    public boolean isResetStatEnable() {
        return resetStatEnable;
    }

    /** 更新 resetStatEnable 开关，后续读取使用当前字段 resetStatEnable。 */
    public void setResetStatEnable(boolean resetStatEnable) {
        this.resetStatEnable = resetStatEnable;
    }

    /** 以 name, url, null 委托给同类构造入口，复用其初始化逻辑。 */
    public JdbcDataSourceStat(String name, String url) {
        this(name, url, null);
    }

    /** 以 name, url, dbType, null 委托给同类构造入口，复用其初始化逻辑。 */
    public JdbcDataSourceStat(String name, String url, String dbType) {
        this(name, url, dbType, null);
    }

    /** 初始化 JdbcDataSourceStat，保存名称节点、连接地址、数据库方言。 */
    @SuppressWarnings("serial")
    public JdbcDataSourceStat(String name, String url, String dbType, Properties connectProperties) {
        this.name = name;
        this.url = url;
        this.dbType = dbType;

        if (connectProperties != null) {
            Object arg = connectProperties.get(Constants.DRUID_STAT_SQL_MAX_SIZE);

            if (arg == null) {
                arg = System.getProperty(Constants.DRUID_STAT_SQL_MAX_SIZE);
            }

            if (arg != null) {
                try {
                    maxSqlSize = Integer.parseInt(arg.toString());
                } catch (NumberFormatException ex) {
                    LOG.error("maxSize parse error", ex);
                }
            }
        }

        sqlStatMap = new LinkedHashMap<String, JdbcSqlStat>(16, 0.75f, false) {
            /** 通过 skipSqlCount 原子递增共享状态，供并发调用更新同一对象。 */
            protected boolean removeEldestEntry(Map.Entry<String, JdbcSqlStat> eldest) {
                boolean remove = (size() > maxSqlSize);

                if (remove) {
                    JdbcSqlStat sqlStat = eldest.getValue();
                    if (sqlStat.getRunningCount() > 0 || sqlStat.getExecuteCount() > 0) {
                        skipSqlCount.incrementAndGet();
                    }
                }

                return remove;
            }
        };
    }

    /** 读取保存在 this.maxSqlSize 的 int 值。 */
    public int getMaxSqlSize() {
        return this.maxSqlSize;
    }

    /** 通过 lock.writeLock() 保护 setMaxSqlSize 中共享状态的访问，锁的释放与临界区成对出现。 */
    public void setMaxSqlSize(int value) {
        if (value == this.maxSqlSize) {
            return;
        }

        lock.writeLock().lock();
        try {
            if (value < this.maxSqlSize) {
                int removeCount = this.maxSqlSize - value;
                Iterator<Map.Entry<String, JdbcSqlStat>> iter = sqlStatMap.entrySet().iterator();
                while (iter.hasNext()) {
                    iter.next();
                    if (removeCount > 0) {
                        iter.remove();
                        removeCount--;
                    } else {
                        break;
                    }
                }
            }
            this.maxSqlSize = value;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public String getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(String dbType) {
        this.dbType = dbType;
    }

    /** 由 skipSqlCount.get 完成返回值计算。 */
    public long getSkipSqlCount() {
        return skipSqlCount.get();
    }

    /** 由 skipSqlCount.getAndSet 完成返回值计算。 */
    public long getSkipSqlCountAndReset() {
        return skipSqlCount.getAndSet(0);
    }

    /** 通过 lock.writeLock() 保护 reset 中共享状态的访问，锁的释放与临界区成对出现。 */
    public void reset() {
        if (!isResetStatEnable()) {
            return;
        }

        blobOpenCount.set(0);
        clobOpenCount.set(0);

        connectionStat.reset();
        statementStat.reset();
        resultSetStat.reset();
        connectionHoldHistogram.reset();
        skipSqlCount.set(0);

        lock.writeLock().lock();
        try {
            Iterator<Map.Entry<String, JdbcSqlStat>> iter = sqlStatMap.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry<String, JdbcSqlStat> entry = iter.next();
                JdbcSqlStat stat = entry.getValue();
                if (stat.getExecuteCount() == 0 && stat.getRunningCount() == 0) {
                    stat.setRemoved(true);
                    iter.remove();
                } else {
                    stat.reset();
                }
            }
        } finally {
            lock.writeLock().unlock();
        }

        for (JdbcConnectionStat.Entry connectionStat : connections.values()) {
            connectionStat.reset();
        }
    }

    /** 读取 connectionHoldHistogram 分布直方图，结果来自当前对象的 connectionHoldHistogram 字段。 */
    public Histogram getConnectionHoldHistogram() {
        return connectionHoldHistogram;
    }

    /** 向调用方提供当前对象持有的 JdbcConnectionStat，底层引用保存在 connectionStat。 */
    public JdbcConnectionStat getConnectionStat() {
        return connectionStat;
    }

    /** 向调用方提供当前对象持有的 JdbcResultSetStat，底层引用保存在 resultSetStat。 */
    public JdbcResultSetStat getResultSetStat() {
        return resultSetStat;
    }

    /** 向调用方提供当前对象持有的 JdbcStatementStat，底层引用保存在 statementStat。 */
    public JdbcStatementStat getStatementStat() {
        return statementStat;
    }

    /** 读取连接地址，结果来自当前对象的 url 字段。 */
    @Override
    public String getConnectionUrl() {
        return url;
    }

    @Override
    public TabularData getSqlList() throws JMException {
        Map<String, JdbcSqlStat> sqlStatMap = this.getSqlStatMap();
        CompositeType rowType = JdbcSqlStat.getCompositeType();
        String[] indexNames = rowType.keySet().toArray(new String[rowType.keySet().size()]);

        TabularType tabularType = new TabularType("SqlListStatistic", "SqlListStatistic", rowType, indexNames);
        TabularData data = new TabularDataSupport(tabularType);

        for (Map.Entry<String, JdbcSqlStat> entry : sqlStatMap.entrySet()) {
            data.put(entry.getValue().getCompositeData());
        }

        return data;
    }

    /** 根据运行时类型分别处理 StatFilter，对应分支可在此方法中定位。 */
    public static StatFilter getStatFilter(DataSourceProxy dataSource) {
        for (Filter filter : dataSource.getProxyFilters()) {
            if (filter instanceof StatFilter) {
                return (StatFilter) filter;
            }
        }

        return null;
    }

    /** 按入参在数据源的 SQL 统计条目中查找，返回已经存在的记录。 */
    public JdbcSqlStat getSqlStat(int id) {
        return getSqlStat((long) id);
    }

    /** 按入参在数据源的 SQL 统计条目中查找，返回已经存在的记录。 */
    public JdbcSqlStat getSqlStat(long id) {
        lock.readLock().lock();
        try {
            for (Map.Entry<String, JdbcSqlStat> entry : this.sqlStatMap.entrySet()) {
                if (entry.getValue().getId() == id) {
                    return entry.getValue();
                }
            }

            return null;
        } finally {
            lock.readLock().unlock();
        }
    }

    /** 读取连接集合，结果来自当前对象的 connections 字段。 */
    public final ConcurrentMap<Long, JdbcConnectionStat.Entry> getConnections() {
        return connections;
    }

    @Override
    public TabularData getConnectionList() throws JMException {
        CompositeType rowType = JdbcConnectionStat.Entry.getCompositeType();
        String[] indexNames = rowType.keySet().toArray(new String[rowType.keySet().size()]);

        TabularType tabularType = new TabularType("ConnectionListStatistic", "ConnectionListStatistic", rowType,
                indexNames);
        TabularData data = new TabularDataSupport(tabularType);

        for (Map.Entry<Long, JdbcConnectionStat.Entry> entry : getConnections().entrySet()) {
            data.put(entry.getValue().getCompositeData());
        }

        return data;
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return name;
    }

    /** 读取连接地址，结果来自当前对象的 url 字段。 */
    public String getUrl() {
        return url;
    }

    /** 在读锁保护下复制索引到另一张 Map，读取方可以遍历快照，条目仍指向对应的 JdbcSqlStat。 */
    public Map<String, JdbcSqlStat> getSqlStatMap() {
        Map<String, JdbcSqlStat> map = new LinkedHashMap<String, JdbcSqlStat>(sqlStatMap.size());
        lock.readLock().lock();
        try {
            map.putAll(sqlStatMap);
        } finally {
            lock.readLock().unlock();
        }
        return map;
    }

    /** 在锁保护下读取 getSqlStatMapAndReset 所需的状态，退出时释放锁。 */
    public List<JdbcSqlStatValue> getSqlStatMapAndReset() {
        List<JdbcSqlStat> stats = new ArrayList<JdbcSqlStat>(sqlStatMap.size());
        lock.writeLock().lock();
        try {
            Iterator<Map.Entry<String, JdbcSqlStat>> iter = sqlStatMap.entrySet().iterator();
            while (iter.hasNext()) {
                Map.Entry<String, JdbcSqlStat> entry = iter.next();
                JdbcSqlStat stat = entry.getValue();
                if (stat.getExecuteCount() == 0 && stat.getRunningCount() == 0) {
                    stat.setRemoved(true);
                    iter.remove();
                } else {
                    stats.add(entry.getValue());
                }
            }
        } finally {
            lock.writeLock().unlock();
        }

        List<JdbcSqlStatValue> values = new ArrayList<JdbcSqlStatValue>(stats.size());
        for (JdbcSqlStat stat : stats) {
            JdbcSqlStatValue value = stat.getValueAndReset();
            if (value.getExecuteCount() == 0 && value.getRunningCount() == 0) {
                continue;
            }
            values.add(value);
        }
        return values;
    }

    /** 在锁保护下读取 getRuningSqlList 所需的状态，退出时释放锁。 */
    public List<JdbcSqlStatValue> getRuningSqlList() {
        List<JdbcSqlStat> stats = new ArrayList<JdbcSqlStat>(sqlStatMap.size());
        lock.readLock().lock();
        try {
            for (Map.Entry<String, JdbcSqlStat> entry : sqlStatMap.entrySet()) {
                JdbcSqlStat stat = entry.getValue();
                if (stat.getRunningCount() >= 0) {
                    stats.add(entry.getValue());
                }
            }
        } finally {
            lock.readLock().unlock();
        }

        List<JdbcSqlStatValue> values = new ArrayList<JdbcSqlStatValue>(stats.size());
        for (JdbcSqlStat stat : stats) {
            JdbcSqlStatValue value = stat.getValue(false);
            if (value.getRunningCount() > 0) {
                values.add(value);
            }
        }
        return values;
    }

    /** 按入参在数据源的 SQL 统计条目中查找，返回已经存在的记录。 */
    public JdbcSqlStat getSqlStat(String sql) {
        lock.readLock().lock();
        try {
            return sqlStatMap.get(sql);
        } finally {
            lock.readLock().unlock();
        }
    }

    /** 在写锁下按 SQL 文本查找，未命中时设置数据库类型与名称并登记条目，使并发访问相同 SQL 的线程共用统计对象。 */
    public JdbcSqlStat createSqlStat(String sql) {
        // 查找和首次登记在同一把写锁内完成，避免相同统计键并发产生两个计数器。
        lock.writeLock().lock();
        try {
            JdbcSqlStat sqlStat = sqlStatMap.get(sql);
            if (sqlStat == null) {
                sqlStat = new JdbcSqlStat(sql);
                sqlStat.setDbType(this.dbType);
                sqlStat.setName(this.name);
                sqlStatMap.put(sql, sqlStat);
            }

            return sqlStat;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /** 由 this.connections.size 完成返回值计算。 */
    @Override
    public long getConnectionActiveCount() {
        return this.connections.size();
    }

    /** 处理 getConnectionConnectAliveMillis 时通过 getEstablishNano 与关联对象交互。 */
    @Override
    public long getConnectionConnectAliveMillis() {
        long nowNano = System.nanoTime();
        long aliveNanoSpan = this.getConnectionStat().getAliveTotal();

        for (JdbcConnectionStat.Entry connection : connections.values()) {
            aliveNanoSpan += nowNano - connection.getEstablishNano();
        }
        return aliveNanoSpan / (1000 * 1000);
    }

    /** 处理 getConnectionConnectAliveMillisMax 时通过 getEstablishNano 与关联对象交互。 */
    public long getConnectionConnectAliveMillisMax() {
        long max = this.getConnectionStat().getAliveNanoMax();

        long nowNano = System.nanoTime();
        for (JdbcConnectionStat.Entry connection : connections.values()) {
            long connectionAliveNano = nowNano - connection.getEstablishNano();
            if (connectionAliveNano > max) {
                max = connectionAliveNano;
            }
        }
        return max / (1000 * 1000);
    }

    /** 处理 getConnectionConnectAliveMillisMin 时通过 getEstablishNano 与关联对象交互。 */
    public long getConnectionConnectAliveMillisMin() {
        long min = this.getConnectionStat().getAliveNanoMin();

        long nowNano = System.nanoTime();
        for (JdbcConnectionStat.Entry connection : connections.values()) {
            long connectionAliveNano = nowNano - connection.getEstablishNano();
            if (connectionAliveNano < min || min == 0) {
                min = connectionAliveNano;
            }
        }
        return min / (1000 * 1000);
    }

    /** 由 connectionStat.getHistogramRanges 完成返回值计算。 */
    public long[] getConnectionHistogramRanges() {
        return connectionStat.getHistogramRanges();
    }

    /** 由 connectionStat.getHistorgramValues 完成返回值计算。 */
    public long[] getConnectionHistogramValues() {
        return connectionStat.getHistorgramValues();
    }

    /** 由 clobOpenCount.get 完成返回值计算。 */
    public long getClobOpenCount() {
        return clobOpenCount.get();
    }

    /** 由 clobOpenCount.getAndSet 完成返回值计算。 */
    public long getClobOpenCountAndReset() {
        return clobOpenCount.getAndSet(0);
    }

    /** 通过 clobOpenCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementClobOpenCount() {
        clobOpenCount.incrementAndGet();
    }

    /** 由 blobOpenCount.get 完成返回值计算。 */
    public long getBlobOpenCount() {
        return blobOpenCount.get();
    }

    /** 由 blobOpenCount.getAndSet 完成返回值计算。 */
    public long getBlobOpenCountAndReset() {
        return blobOpenCount.getAndSet(0);
    }

    /** 通过 blobOpenCount 原子递增共享状态，供并发调用更新同一对象。 */
    public void incrementBlobOpenCount() {
        blobOpenCount.incrementAndGet();
    }

    /** 由 keepAliveCheckCount.get 完成返回值计算。 */
    public long getKeepAliveCheckCount() {
        return keepAliveCheckCount.get();
    }

    /** 由 keepAliveCheckCount.getAndSet 完成返回值计算。 */
    public long getKeepAliveCheckCountAndReset() {
        return keepAliveCheckCount.getAndSet(0);
    }

    /** 通过 keepAliveCheckCount 原子累加共享状态，供并发调用更新同一对象。 */
    public void addKeepAliveCheckCount(long delta) {
        keepAliveCheckCount.addAndGet(delta);
    }
}
