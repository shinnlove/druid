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
package com.alibaba.druid.pool;

import com.alibaba.druid.stat.JdbcSqlStatValue;
import com.alibaba.druid.support.monitor.annotation.AggregateType;
import com.alibaba.druid.support.monitor.annotation.MField;
import com.alibaba.druid.support.monitor.annotation.MTable;

import java.util.Date;
import java.util.List;

/** DruidDataSourceStatValue 将名称节点、数据库方言、driverClassName、连接地址等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
@MTable(name = "druid_datasource")
public class DruidDataSourceStatValue {
    @MField(groupBy = true, aggregate = AggregateType.None)
    protected String name;

    @MField(aggregate = AggregateType.None)
    protected String dbType;

    @MField(aggregate = AggregateType.None)
    protected String driverClassName;

    protected String url;
    protected String userName;
    protected List<String> filterClassNames;
    protected boolean removeAbandoned;

    protected int initialSize;
    protected int minIdle;
    protected int maxActive;
    protected int queryTimeout;
    protected int transactionQueryTimeout;
    protected int loginTimeout;
    protected String validConnectionCheckerClassName;
    protected String exceptionSorterClassName;
    protected boolean testOnBorrow;
    protected boolean testOnReturn;
    protected boolean testWhileIdle;
    protected boolean defaultAutoCommit;
    protected boolean defaultReadOnly;
    protected Integer defaultTransactionIsolation;

    @MField(aggregate = AggregateType.Last)
    protected int activeCount;

    @MField(aggregate = AggregateType.Max)
    protected int activePeak;

    @MField(aggregate = AggregateType.Max)
    protected long activePeakTime;

    @MField(aggregate = AggregateType.Last)
    protected int poolingCount;

    @MField(aggregate = AggregateType.Max)
    protected int poolingPeak;

    @MField(aggregate = AggregateType.Max)
    protected long poolingPeakTime;

    @MField(aggregate = AggregateType.Sum)
    protected long connectCount;

    @MField(aggregate = AggregateType.Sum)
    protected long closeCount;

    @MField(aggregate = AggregateType.Sum)
    protected long waitThreadCount;

    @MField(aggregate = AggregateType.Sum)
    protected long notEmptyWaitCount;

    @MField(aggregate = AggregateType.Sum)
    protected long notEmptyWaitNanos;

    @MField(aggregate = AggregateType.Sum)
    protected long logicConnectErrorCount;

    @MField(aggregate = AggregateType.Sum)
    protected long physicalConnectCount;

    @MField(aggregate = AggregateType.Sum)
    protected long physicalCloseCount;

    @MField(aggregate = AggregateType.Sum)
    protected long physicalConnectErrorCount;

    @MField(aggregate = AggregateType.Sum)
    protected long executeCount;

    @MField(aggregate = AggregateType.Sum)
    protected long errorCount;

    @MField(aggregate = AggregateType.Sum)
    protected long commitCount;
    @MField(aggregate = AggregateType.Sum)
    protected long rollbackCount;
    @MField(aggregate = AggregateType.Sum)
    protected long pstmtCacheHitCount;
    @MField(aggregate = AggregateType.Sum)
    protected long pstmtCacheMissCount;
    @MField(aggregate = AggregateType.Sum)
    protected long startTransactionCount;

    @MField(aggregate = AggregateType.Sum)
    protected long keepAliveCheckCount;

    // protected long[] transactionHistogram;
    protected long[] connectionHoldTimeHistogram;

    @MField(aggregate = AggregateType.Sum)
    protected long txn_0_1;
    @MField(aggregate = AggregateType.Sum)
    protected long txn_1_10;
    @MField(aggregate = AggregateType.Sum)
    protected long txn_10_100;
    @MField(aggregate = AggregateType.Sum)
    protected long txn_100_1000;
    @MField(aggregate = AggregateType.Sum)
    protected long txn_1000_10000;
    @MField(aggregate = AggregateType.Sum)
    protected long txn_10000_100000;
    @MField(aggregate = AggregateType.Sum)
    protected long txn_more;

    @MField(aggregate = AggregateType.Sum)
    protected long clobOpenCount;

    @MField(aggregate = AggregateType.Sum)
    protected long blobOpenCount;

    @MField(aggregate = AggregateType.Sum)
    protected long sqlSkipCount;

    protected List<JdbcSqlStatValue> sqlList;

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getPoolingPeakTime() {
        if (poolingPeakTime <= 0) {
            return null;
        }

        return new Date(poolingPeakTime);
    }

    /** 读取 sqlSkipCount 计数，结果来自当前对象的 sqlSkipCount 字段。 */
    public long getSqlSkipCount() {
        return sqlSkipCount;
    }

    /** 更新 sqlSkipCount 计数，后续读取使用当前字段 sqlSkipCount。 */
    public void setSqlSkipCount(long sqlSkipCount) {
        this.sqlSkipCount = sqlSkipCount;
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getActivePeakTime() {
        if (activePeakTime <= 0) {
            return null;
        }

        return new Date(activePeakTime);
    }

    /** 从内部计时值换算 getNotEmptyWaitMillis 所用单位，计算为 notEmptyWaitNanos / (1000 * 1000)。 */
    public long getNotEmptyWaitMillis() {
        return notEmptyWaitNanos / (1000 * 1000);
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return name;
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public String getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(String dbType) {
        this.dbType = dbType;
    }

    /** 读取 DruidDataSourceStatValue 保存的 driverClassName 字符串。 */
    public String getDriverClassName() {
        return driverClassName;
    }

    /** 将 driverClassName 文本写入当前 DruidDataSourceStatValue 实例。 */
    public void setDriverClassName(String driverClassName) {
        this.driverClassName = driverClassName;
    }

    /** 读取连接地址，结果来自当前对象的 url 字段。 */
    public String getUrl() {
        return url;
    }

    /** 更新连接地址，后续读取使用当前字段 url。 */
    public void setUrl(String url) {
        this.url = url;
    }

    /** 读取 DruidDataSourceStatValue 保存的 userName 字符串。 */
    public String getUserName() {
        return userName;
    }

    /** 将 userName 文本写入当前 DruidDataSourceStatValue 实例。 */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /** 返回对象持有的 filterClassNames 集合，调用方取得的是同一个容器引用。 */
    public List<String> getFilterClassNames() {
        return filterClassNames;
    }

    /** 将 filterClassNames 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setFilterClassNames(List<String> filterClassNames) {
        this.filterClassNames = filterClassNames;
    }

    /** 读取 DruidDataSourceStatValue 上保存的 removeAbandoned 标志。 */
    public boolean isRemoveAbandoned() {
        return removeAbandoned;
    }

    /** 将 removeAbandoned 标志写入当前 DruidDataSourceStatValue 实例。 */
    public void setRemoveAbandoned(boolean removeAbandoned) {
        this.removeAbandoned = removeAbandoned;
    }

    /** 读取初始连接数，结果来自当前对象的 initialSize 字段。 */
    public int getInitialSize() {
        return initialSize;
    }

    /** 更新初始连接数，后续读取使用当前字段 initialSize。 */
    public void setInitialSize(int initialSize) {
        this.initialSize = initialSize;
    }

    /** 读取最小空闲目标，结果来自当前对象的 minIdle 字段。 */
    public int getMinIdle() {
        return minIdle;
    }

    /** 更新最小空闲目标，后续读取使用当前字段 minIdle。 */
    public void setMinIdle(int minIdle) {
        this.minIdle = minIdle;
    }

    /** 读取池容量上限，结果来自当前对象的 maxActive 字段。 */
    public int getMaxActive() {
        return maxActive;
    }

    /** 更新池容量上限，后续读取使用当前字段 maxActive。 */
    public void setMaxActive(int maxActive) {
        this.maxActive = maxActive;
    }

    /** 读取 queryTimeout 超时设置，结果来自当前对象的 queryTimeout 字段。 */
    public int getQueryTimeout() {
        return queryTimeout;
    }

    /** 更新 queryTimeout 超时设置，后续读取使用当前字段 queryTimeout。 */
    public void setQueryTimeout(int queryTimeout) {
        this.queryTimeout = queryTimeout;
    }

    /** 读取 transactionQueryTimeout 超时设置，结果来自当前对象的 transactionQueryTimeout 字段。 */
    public int getTransactionQueryTimeout() {
        return transactionQueryTimeout;
    }

    /** 更新 transactionQueryTimeout 超时设置，后续读取使用当前字段 transactionQueryTimeout。 */
    public void setTransactionQueryTimeout(int transactionQueryTimeout) {
        this.transactionQueryTimeout = transactionQueryTimeout;
    }

    /** 读取 loginTimeout 超时设置，结果来自当前对象的 loginTimeout 字段。 */
    public int getLoginTimeout() {
        return loginTimeout;
    }

    /** 更新 loginTimeout 超时设置，后续读取使用当前字段 loginTimeout。 */
    public void setLoginTimeout(int loginTimeout) {
        this.loginTimeout = loginTimeout;
    }

    /** 读取 DruidDataSourceStatValue 保存的 validConnectionCheckerClassName 字符串。 */
    public String getValidConnectionCheckerClassName() {
        return validConnectionCheckerClassName;
    }

    /** 将 validConnectionCheckerClassName 文本写入当前 DruidDataSourceStatValue 实例。 */
    public void setValidConnectionCheckerClassName(String validConnectionCheckerClassName) {
        this.validConnectionCheckerClassName = validConnectionCheckerClassName;
    }

    /** 读取 DruidDataSourceStatValue 保存的 exceptionSorterClassName 字符串。 */
    public String getExceptionSorterClassName() {
        return exceptionSorterClassName;
    }

    /** 将 exceptionSorterClassName 文本写入当前 DruidDataSourceStatValue 实例。 */
    public void setExceptionSorterClassName(String exceptionSorterClassName) {
        this.exceptionSorterClassName = exceptionSorterClassName;
    }

    /** 读取 DruidDataSourceStatValue 上保存的 testOnBorrow 标志。 */
    public boolean isTestOnBorrow() {
        return testOnBorrow;
    }

    /** 将 testOnBorrow 标志写入当前 DruidDataSourceStatValue 实例。 */
    public void setTestOnBorrow(boolean testOnBorrow) {
        this.testOnBorrow = testOnBorrow;
    }

    /** 读取 DruidDataSourceStatValue 上保存的 testOnReturn 标志。 */
    public boolean isTestOnReturn() {
        return testOnReturn;
    }

    /** 将 testOnReturn 标志写入当前 DruidDataSourceStatValue 实例。 */
    public void setTestOnReturn(boolean testOnReturn) {
        this.testOnReturn = testOnReturn;
    }

    /** 读取 DruidDataSourceStatValue 上保存的 testWhileIdle 标志。 */
    public boolean isTestWhileIdle() {
        return testWhileIdle;
    }

    /** 将 testWhileIdle 标志写入当前 DruidDataSourceStatValue 实例。 */
    public void setTestWhileIdle(boolean testWhileIdle) {
        this.testWhileIdle = testWhileIdle;
    }

    /** 读取 DruidDataSourceStatValue 上保存的 defaultAutoCommit 标志。 */
    public boolean isDefaultAutoCommit() {
        return defaultAutoCommit;
    }

    /** 将 defaultAutoCommit 标志写入当前 DruidDataSourceStatValue 实例。 */
    public void setDefaultAutoCommit(boolean defaultAutoCommit) {
        this.defaultAutoCommit = defaultAutoCommit;
    }

    /** 读取 DruidDataSourceStatValue 上保存的 defaultReadOnly 标志。 */
    public boolean isDefaultReadOnly() {
        return defaultReadOnly;
    }

    /** 将 defaultReadOnly 标志写入当前 DruidDataSourceStatValue 实例。 */
    public void setDefaultReadOnly(boolean defaultReadOnly) {
        this.defaultReadOnly = defaultReadOnly;
    }

    public Integer getDefaultTransactionIsolation() {
        return defaultTransactionIsolation;
    }

    /** 将 defaultTransactionIsolation 数值写入当前 DruidDataSourceStatValue 实例。 */
    public void setDefaultTransactionIsolation(Integer defaultTransactionIsolation) {
        this.defaultTransactionIsolation = defaultTransactionIsolation;
    }

    /** 读取已借出连接数，结果来自当前对象的 activeCount 字段。 */
    public int getActiveCount() {
        return activeCount;
    }

    /** 更新已借出连接数，后续读取使用当前字段 activeCount。 */
    public void setActiveCount(int activeCount) {
        this.activeCount = activeCount;
    }

    /** 读取活动连接数峰值，结果来自当前对象的 activePeak 字段。 */
    public int getActivePeak() {
        return activePeak;
    }

    /** 更新活动连接数峰值，后续读取使用当前字段 activePeak。 */
    public void setActivePeak(int activePeak) {
        this.activePeak = activePeak;
    }

    /** 读取空闲连接数，结果来自当前对象的 poolingCount 字段。 */
    public int getPoolingCount() {
        return poolingCount;
    }

    /** 更新空闲连接数，后续读取使用当前字段 poolingCount。 */
    public void setPoolingCount(int poolingCount) {
        this.poolingCount = poolingCount;
    }

    /** 读取空闲连接数峰值，结果来自当前对象的 poolingPeak 字段。 */
    public int getPoolingPeak() {
        return poolingPeak;
    }

    /** 更新空闲连接数峰值，后续读取使用当前字段 poolingPeak。 */
    public void setPoolingPeak(int poolingPeak) {
        this.poolingPeak = poolingPeak;
    }

    /** 读取 connectCount 计数，结果来自当前对象的 connectCount 字段。 */
    public long getConnectCount() {
        return connectCount;
    }

    /** 更新 connectCount 计数，后续读取使用当前字段 connectCount。 */
    public void setConnectCount(long connectCount) {
        this.connectCount = connectCount;
    }

    /** 读取 closeCount 计数，结果来自当前对象的 closeCount 字段。 */
    public long getCloseCount() {
        return closeCount;
    }

    /** 更新 closeCount 计数，后续读取使用当前字段 closeCount。 */
    public void setCloseCount(long closeCount) {
        this.closeCount = closeCount;
    }

    /** 读取 waitThreadCount 计数，结果来自当前对象的 waitThreadCount 字段。 */
    public long getWaitThreadCount() {
        return waitThreadCount;
    }

    /** 更新 waitThreadCount 计数，后续读取使用当前字段 waitThreadCount。 */
    public void setWaitThreadCount(long waitThreadCount) {
        this.waitThreadCount = waitThreadCount;
    }

    /** 读取 notEmptyWaitCount 计数，结果来自当前对象的 notEmptyWaitCount 字段。 */
    public long getNotEmptyWaitCount() {
        return notEmptyWaitCount;
    }

    /** 更新 notEmptyWaitCount 计数，后续读取使用当前字段 notEmptyWaitCount。 */
    public void setNotEmptyWaitCount(long notEmptyWaitCount) {
        this.notEmptyWaitCount = notEmptyWaitCount;
    }

    /** 读取 notEmptyWaitNanos 纳秒值，结果来自当前对象的 notEmptyWaitNanos 字段。 */
    public long getNotEmptyWaitNanos() {
        return notEmptyWaitNanos;
    }

    /** 更新 notEmptyWaitNanos 纳秒值，后续读取使用当前字段 notEmptyWaitNanos。 */
    public void setNotEmptyWaitNanos(long notEmptyWaitNanos) {
        this.notEmptyWaitNanos = notEmptyWaitNanos;
    }

    /** 读取 logicConnectErrorCount 计数，结果来自当前对象的 logicConnectErrorCount 字段。 */
    public long getLogicConnectErrorCount() {
        return logicConnectErrorCount;
    }

    /** 更新 logicConnectErrorCount 计数，后续读取使用当前字段 logicConnectErrorCount。 */
    public void setLogicConnectErrorCount(long logicConnectErrorCount) {
        this.logicConnectErrorCount = logicConnectErrorCount;
    }

    /** 读取 physicalConnectCount 计数，结果来自当前对象的 physicalConnectCount 字段。 */
    public long getPhysicalConnectCount() {
        return physicalConnectCount;
    }

    /** 更新 physicalConnectCount 计数，后续读取使用当前字段 physicalConnectCount。 */
    public void setPhysicalConnectCount(long physicalConnectCount) {
        this.physicalConnectCount = physicalConnectCount;
    }

    /** 读取 physicalCloseCount 计数，结果来自当前对象的 physicalCloseCount 字段。 */
    public long getPhysicalCloseCount() {
        return physicalCloseCount;
    }

    /** 更新 physicalCloseCount 计数，后续读取使用当前字段 physicalCloseCount。 */
    public void setPhysicalCloseCount(long physicalCloseCount) {
        this.physicalCloseCount = physicalCloseCount;
    }

    /** 读取 physicalConnectErrorCount 计数，结果来自当前对象的 physicalConnectErrorCount 字段。 */
    public long getPhysicalConnectErrorCount() {
        return physicalConnectErrorCount;
    }

    /** 更新 physicalConnectErrorCount 计数，后续读取使用当前字段 physicalConnectErrorCount。 */
    public void setPhysicalConnectErrorCount(long physicalConnectErrorCount) {
        this.physicalConnectErrorCount = physicalConnectErrorCount;
    }

    /** 读取 executeCount 计数，结果来自当前对象的 executeCount 字段。 */
    public long getExecuteCount() {
        return executeCount;
    }

    /** 更新 executeCount 计数，后续读取使用当前字段 executeCount。 */
    public void setExecuteCount(long executeCount) {
        this.executeCount = executeCount;
    }

    /** 读取 errorCount 计数，结果来自当前对象的 errorCount 字段。 */
    public long getErrorCount() {
        return errorCount;
    }

    /** 更新 errorCount 计数，后续读取使用当前字段 errorCount。 */
    public void setErrorCount(long errorCount) {
        this.errorCount = errorCount;
    }

    /** 读取 commitCount 计数，结果来自当前对象的 commitCount 字段。 */
    public long getCommitCount() {
        return commitCount;
    }

    /** 更新 commitCount 计数，后续读取使用当前字段 commitCount。 */
    public void setCommitCount(long commitCount) {
        this.commitCount = commitCount;
    }

    /** 读取 rollbackCount 计数，结果来自当前对象的 rollbackCount 字段。 */
    public long getRollbackCount() {
        return rollbackCount;
    }

    /** 更新 rollbackCount 计数，后续读取使用当前字段 rollbackCount。 */
    public void setRollbackCount(long rollbackCount) {
        this.rollbackCount = rollbackCount;
    }

    /** 读取 pstmtCacheHitCount 计数，结果来自当前对象的 pstmtCacheHitCount 字段。 */
    public long getPstmtCacheHitCount() {
        return pstmtCacheHitCount;
    }

    /** 更新 pstmtCacheHitCount 计数，后续读取使用当前字段 pstmtCacheHitCount。 */
    public void setPstmtCacheHitCount(long pstmtCacheHitCount) {
        this.pstmtCacheHitCount = pstmtCacheHitCount;
    }

    /** 读取 pstmtCacheMissCount 计数，结果来自当前对象的 pstmtCacheMissCount 字段。 */
    public long getPstmtCacheMissCount() {
        return pstmtCacheMissCount;
    }

    /** 更新 pstmtCacheMissCount 计数，后续读取使用当前字段 pstmtCacheMissCount。 */
    public void setPstmtCacheMissCount(long pstmtCacheMissCount) {
        this.pstmtCacheMissCount = pstmtCacheMissCount;
    }

    /** 读取 startTransactionCount 计数，结果来自当前对象的 startTransactionCount 字段。 */
    public long getStartTransactionCount() {
        return startTransactionCount;
    }

    /** 更新 startTransactionCount 计数，后续读取使用当前字段 startTransactionCount。 */
    public void setStartTransactionCount(long startTransactionCount) {
        this.startTransactionCount = startTransactionCount;
    }

    public long[] getTransactionHistogram() {
        return new long[]{
                txn_0_1, // txn_0_1
                txn_1_10,
                txn_10_100,
                txn_100_1000,
                txn_1000_10000,
                txn_10000_100000,
                txn_more, //
        };
    }

    public void setTransactionHistogram(long[] values) {
        txn_0_1 = values[0];
        txn_1_10 = values[1];
        txn_10_100 = values[2];
        txn_100_1000 = values[3];
        txn_1000_10000 = values[4];
        txn_10000_100000 = values[5];
        txn_more = values[6];
    }

    /** 返回内部 connectionHoldTimeHistogram 数组的引用，读取时沿用当前数组的元素顺序。 */
    public long[] getConnectionHoldTimeHistogram() {
        return connectionHoldTimeHistogram;
    }

    /** 更新 connectionHoldTimeHistogram 分布直方图，后续读取使用当前字段 connectionHoldTimeHistogram。 */
    public void setConnectionHoldTimeHistogram(long[] connectionHoldTimeHistogram) {
        this.connectionHoldTimeHistogram = connectionHoldTimeHistogram;
    }

    /** 读取 clobOpenCount 计数，结果来自当前对象的 clobOpenCount 字段。 */
    public long getClobOpenCount() {
        return clobOpenCount;
    }

    /** 更新 clobOpenCount 计数，后续读取使用当前字段 clobOpenCount。 */
    public void setClobOpenCount(long clobOpenCount) {
        this.clobOpenCount = clobOpenCount;
    }

    /** 读取 blobOpenCount 计数，结果来自当前对象的 blobOpenCount 字段。 */
    public long getBlobOpenCount() {
        return blobOpenCount;
    }

    /** 更新 blobOpenCount 计数，后续读取使用当前字段 blobOpenCount。 */
    public void setBlobOpenCount(long blobOpenCount) {
        this.blobOpenCount = blobOpenCount;
    }

    /** 返回对象持有的 sqlList 集合，调用方取得的是同一个容器引用。 */
    public List<JdbcSqlStatValue> getSqlList() {
        return sqlList;
    }

    /** 更新 sqlList 列表，后续读取使用当前字段 sqlList。 */
    public void setSqlList(List<JdbcSqlStatValue> sqlList) {
        this.sqlList = sqlList;
    }

    /** 将 activePeakTime 数值写入当前 DruidDataSourceStatValue 实例。 */
    public void setActivePeakTime(long activePeakTime) {
        this.activePeakTime = activePeakTime;
    }

    /** 将 poolingPeakTime 数值写入当前 DruidDataSourceStatValue 实例。 */
    public void setPoolingPeakTime(long poolingPeakTime) {
        this.poolingPeakTime = poolingPeakTime;
    }

    /** 读取 keepAliveCheckCount 计数，结果来自当前对象的 keepAliveCheckCount 字段。 */
    public long getKeepAliveCheckCount() {
        return keepAliveCheckCount;
    }

    /** 更新 keepAliveCheckCount 计数，后续读取使用当前字段 keepAliveCheckCount。 */
    public void setKeepAliveCheckCount(long keepAliveCheckCount) {
        this.keepAliveCheckCount = keepAliveCheckCount;
    }
}
