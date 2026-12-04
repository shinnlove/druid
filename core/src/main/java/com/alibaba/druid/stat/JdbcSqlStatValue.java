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

import com.alibaba.druid.support.monitor.annotation.AggregateType;
import com.alibaba.druid.support.monitor.annotation.MField;
import com.alibaba.druid.support.monitor.annotation.MTable;
import com.alibaba.druid.util.JMXUtils;
import com.alibaba.druid.util.Utils;

import javax.management.JMException;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/** 把一条 SQL 的指标整理成供监控或采集使用的数值对象。getData 将内部字段映射成页面 JSON 所使用的列名。 */
@MTable(name = "druid_sql")
public class JdbcSqlStatValue {
    protected long id;

    protected String sql;

    @MField(groupBy = true, aggregate = AggregateType.None, hashFor = "sql", hashForType = "sql")
    private long sqlHash;

    @MField(aggregate = AggregateType.None)
    protected String dataSource;

    @MField(name = "lastStartTime", aggregate = AggregateType.Max)
    protected long executeLastStartTime;

    @MField(name = "batchTotal", aggregate = AggregateType.Sum)
    protected long executeBatchSizeTotal;

    @MField(name = "batchToMax", aggregate = AggregateType.Max)
    protected int executeBatchSizeMax;

    @MField(name = "execSuccessCount", aggregate = AggregateType.Sum)
    protected long executeSuccessCount;

    @MField(name = "execNanoTotal", aggregate = AggregateType.Sum)
    protected long executeSpanNanoTotal;

    @MField(name = "execNanoMax", aggregate = AggregateType.Sum)
    protected long executeSpanNanoMax;

    @MField(name = "running", aggregate = AggregateType.Last)
    protected int runningCount;

    @MField(aggregate = AggregateType.Max)
    protected int concurrentMax;

    @MField(name = "rsHoldTime", aggregate = AggregateType.Sum)
    protected long resultSetHoldTimeNano;

    @MField(name = "execRsHoldTime", aggregate = AggregateType.Sum)
    protected long executeAndResultSetHoldTime;

    @MField(aggregate = AggregateType.None)
    protected String name;

    @MField(aggregate = AggregateType.None)
    protected String file;

    @MField(aggregate = AggregateType.None)
    protected String dbType;

    @MField(name = "execNanoMaxOccurTime", aggregate = AggregateType.Max)
    protected long executeNanoSpanMaxOccurTime;

    @MField(name = "errorCount", aggregate = AggregateType.Sum)
    protected long executeErrorCount;

    protected Throwable executeErrorLast;

    @MField(name = "errorLastMsg", aggregate = AggregateType.Last)
    protected String executeErrorLastMessage;

    @MField(name = "errorLastClass", aggregate = AggregateType.Last)
    protected String executeErrorLastClass;

    @MField(name = "errorLastStackTrace", aggregate = AggregateType.Last)
    protected String executeErrorLastStackTrace;

    @MField(name = "errorLastTime", aggregate = AggregateType.Last)
    protected long executeErrorLastTime;

    @MField(aggregate = AggregateType.Sum)
    protected long updateCount;

    @MField(aggregate = AggregateType.Sum)
    protected long updateCountMax;

    @MField(aggregate = AggregateType.Sum)
    protected long fetchRowCount;

    @MField(aggregate = AggregateType.Sum)
    protected long fetchRowCountMax;

    @MField(name = "inTxnCount", aggregate = AggregateType.Sum)
    protected long inTransactionCount;

    @MField(aggregate = AggregateType.Last)
    protected String lastSlowParameters;

    @MField(aggregate = AggregateType.Sum)
    protected long clobOpenCount;

    @MField(aggregate = AggregateType.Sum)
    protected long blobOpenCount;

    @MField(aggregate = AggregateType.Sum)
    protected long readStringLength;

    @MField(aggregate = AggregateType.Sum)
    protected long readBytesLength;

    @MField(aggregate = AggregateType.Sum)
    protected long inputStreamOpenCount;

    @MField(aggregate = AggregateType.Sum)
    protected long readerOpenCount;

    @MField(name = "h1", aggregate = AggregateType.Sum)
    protected long histogram_0_1;

    @MField(name = "h10", aggregate = AggregateType.Sum)
    protected long histogram_1_10;

    @MField(name = "h100", aggregate = AggregateType.Sum)
    protected int histogram_10_100;

    @MField(name = "h1000", aggregate = AggregateType.Sum)
    protected int histogram_100_1000;

    @MField(name = "h10000", aggregate = AggregateType.Sum)
    protected int histogram_1000_10000;

    @MField(name = "h100000", aggregate = AggregateType.Sum)
    protected int histogram_10000_100000;

    @MField(name = "h1000000", aggregate = AggregateType.Sum)
    protected int histogram_100000_1000000;

    @MField(name = "hmore", aggregate = AggregateType.Sum)
    protected int histogram_1000000_more;

    public long[] getExecuteHistogram() {
        return new long[]{histogram_0_1, //
                histogram_1_10, //
                histogram_10_100, //
                histogram_100_1000, //
                histogram_1000_10000, //
                histogram_10000_100000, //
                histogram_100000_1000000, //
                histogram_1000000_more, //
        };
    }

    @MField(name = "eh1", aggregate = AggregateType.Sum)
    protected long executeAndResultHoldTime_0_1;

    @MField(name = "eh10", aggregate = AggregateType.Sum)
    protected long executeAndResultHoldTime_1_10;

    @MField(name = "eh100", aggregate = AggregateType.Sum)
    protected int executeAndResultHoldTime_10_100;

    @MField(name = "eh1000", aggregate = AggregateType.Sum)
    protected int executeAndResultHoldTime_100_1000;

    @MField(name = "eh10000", aggregate = AggregateType.Sum)
    protected int executeAndResultHoldTime_1000_10000;

    @MField(name = "eh100000", aggregate = AggregateType.Sum)
    protected int executeAndResultHoldTime_10000_100000;

    @MField(name = "eh1000000", aggregate = AggregateType.Sum)
    protected int executeAndResultHoldTime_100000_1000000;

    @MField(name = "ehmore", aggregate = AggregateType.Sum)
    protected int executeAndResultHoldTime_1000000_more;

    public long[] getExecuteAndResultHoldHistogram() {
        return new long[]{executeAndResultHoldTime_0_1, //
                executeAndResultHoldTime_1_10, //
                executeAndResultHoldTime_10_100, //
                executeAndResultHoldTime_100_1000, //
                executeAndResultHoldTime_1000_10000, //
                executeAndResultHoldTime_10000_100000, //
                executeAndResultHoldTime_100000_1000000, //
                executeAndResultHoldTime_1000000_more, //
        };
    }

    @MField(name = "f1", aggregate = AggregateType.Sum)
    protected long fetchRowCount_0_1;

    @MField(name = "f10", aggregate = AggregateType.Sum)
    protected long fetchRowCount_1_10;

    @MField(name = "f100", aggregate = AggregateType.Sum)
    protected long fetchRowCount_10_100;

    @MField(name = "f1000", aggregate = AggregateType.Sum)
    protected int fetchRowCount_100_1000;

    @MField(name = "f10000", aggregate = AggregateType.Sum)
    protected int fetchRowCount_1000_10000;

    @MField(name = "fmore", aggregate = AggregateType.Sum)
    protected int fetchRowCount_10000_more;

    public long[] getFetchRowHistogram() {
        return new long[]{fetchRowCount_0_1, //
                fetchRowCount_1_10, //
                fetchRowCount_10_100, //
                fetchRowCount_100_1000, //
                fetchRowCount_1000_10000, //
                fetchRowCount_10000_more, //
        };
    }

    @MField(name = "u1", aggregate = AggregateType.Sum)
    protected long updateCount_0_1;

    @MField(name = "u10", aggregate = AggregateType.Sum)
    protected long updateCount_1_10;

    @MField(name = "u100", aggregate = AggregateType.Sum)
    protected long updateCount_10_100;

    @MField(name = "u1000", aggregate = AggregateType.Sum)
    protected int updateCount_100_1000;

    @MField(name = "u10000", aggregate = AggregateType.Sum)
    protected int updateCount_1000_10000;

    @MField(name = "umore", aggregate = AggregateType.Sum)
    protected int updateCount_10000_more;

    public long[] getUpdateHistogram() {
        return new long[]{updateCount_0_1, //
                updateCount_1_10, //
                updateCount_10_100, //
                updateCount_100_1000, //
                updateCount_1000_10000, //
                updateCount_10000_more, //
        };
    }

    /** 本方法向 getData 等本类调用点返回 long。 */
    public long getExecuteCount() {
        return executeErrorCount + executeSuccessCount;
    }

    /** 从内部计时值换算 getExecuteMillisMax 所用单位，计算为 executeSpanNanoMax / (1000 * 1000)。 */
    public long getExecuteMillisMax() {
        return executeSpanNanoMax / (1000 * 1000);
    }

    /** 从内部计时值换算 getExecuteMillisTotal 所用单位，计算为 executeSpanNanoTotal / (1000 * 1000)。 */
    public long getExecuteMillisTotal() {
        return executeSpanNanoTotal / (1000 * 1000);
    }

    /** 读取 SQL 文本，结果来自当前对象的 sql 字段。 */
    public String getSql() {
        return sql;
    }

    /** 更新 SQL 文本，后续读取使用当前字段 sql。 */
    public void setSql(String sql) {
        this.sql = sql;
    }

    /** 读取 SQL 哈希，结果来自当前对象的 sqlHash 字段。 */
    public long getSqlHash() {
        return sqlHash;
    }

    /** 更新 SQL 哈希，后续读取使用当前字段 sqlHash。 */
    public void setSqlHash(long sqlHash) {
        this.sqlHash = sqlHash;
    }

    public long getId() {
        return id;
    }

    /** 将 id 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setId(long id) {
        this.id = id;
    }

    /** 读取数据源，结果来自当前对象的 dataSource 字段。 */
    public String getDataSource() {
        return dataSource;
    }

    /** 更新数据源，后续读取使用当前字段 dataSource。 */
    public void setDataSource(String dataSource) {
        this.dataSource = dataSource;
    }

    /** 读取 JdbcSqlStatValue 保存的 executeLastStartTime 数值。 */
    public long getExecuteLastStartTimeMillis() {
        return executeLastStartTime;
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getExecuteLastStartTime() {
        if (executeLastStartTime <= 0) {
            return null;
        }

        return new Date(executeLastStartTime);
    }

    /** 将 executeLastStartTime 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setExecuteLastStartTime(long executeLastStartTime) {
        this.executeLastStartTime = executeLastStartTime;
    }

    /** 读取 JdbcSqlStatValue 保存的 executeBatchSizeTotal 数值。 */
    public long getExecuteBatchSizeTotal() {
        return executeBatchSizeTotal;
    }

    /** 将 executeBatchSizeTotal 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setExecuteBatchSizeTotal(long executeBatchSizeTotal) {
        this.executeBatchSizeTotal = executeBatchSizeTotal;
    }

    /** 读取 JdbcSqlStatValue 保存的 executeBatchSizeMax 数值。 */
    public int getExecuteBatchSizeMax() {
        return executeBatchSizeMax;
    }

    /** 将 executeBatchSizeMax 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setExecuteBatchSizeMax(int executeBatchSizeMax) {
        this.executeBatchSizeMax = executeBatchSizeMax;
    }

    /** 读取执行成功数，结果来自当前对象的 executeSuccessCount 字段。 */
    public long getExecuteSuccessCount() {
        return executeSuccessCount;
    }

    /** 更新执行成功数，后续读取使用当前字段 executeSuccessCount。 */
    public void setExecuteSuccessCount(long executeSuccessCount) {
        this.executeSuccessCount = executeSuccessCount;
    }

    public long getExecuteSpanNanoTotal() {
        return executeSpanNanoTotal;
    }

    /** 将 executeSpanNanoTotal 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setExecuteSpanNanoTotal(long executeSpanNanoTotal) {
        this.executeSpanNanoTotal = executeSpanNanoTotal;
    }

    public long getExecuteSpanNanoMax() {
        return executeSpanNanoMax;
    }

    /** 将 executeSpanNanoMax 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setExecuteSpanNanoMax(long executeSpanNanoMax) {
        this.executeSpanNanoMax = executeSpanNanoMax;
    }

    /** 读取正在执行数，结果来自当前对象的 runningCount 字段。 */
    public int getRunningCount() {
        return runningCount;
    }

    /** 更新正在执行数，后续读取使用当前字段 runningCount。 */
    public void setRunningCount(int runningCount) {
        this.runningCount = runningCount;
    }

    /** 读取最大并发数，结果来自当前对象的 concurrentMax 字段。 */
    public int getConcurrentMax() {
        return concurrentMax;
    }

    /** 更新最大并发数，后续读取使用当前字段 concurrentMax。 */
    public void setConcurrentMax(int concurrentMax) {
        this.concurrentMax = concurrentMax;
    }

    /** 读取 resultSetHoldTimeNano 纳秒值，结果来自当前对象的 resultSetHoldTimeNano 字段。 */
    public long getResultSetHoldTimeNano() {
        return resultSetHoldTimeNano;
    }

    /** 更新 resultSetHoldTimeNano 纳秒值，后续读取使用当前字段 resultSetHoldTimeNano。 */
    public void setResultSetHoldTimeNano(long resultSetHoldTimeNano) {
        this.resultSetHoldTimeNano = resultSetHoldTimeNano;
    }

    /** 读取 JdbcSqlStatValue 保存的 executeAndResultSetHoldTime 数值。 */
    public long getExecuteAndResultSetHoldTimeNano() {
        return executeAndResultSetHoldTime;
    }

    /** 将 executeAndResultSetHoldTime 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setExecuteAndResultSetHoldTime(long executeAndResultSetHoldTime) {
        this.executeAndResultSetHoldTime = executeAndResultSetHoldTime;
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return name;
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 本方法向 getData 等本类调用点返回 String。 */
    public String getFile() {
        return file;
    }

    /** 将 file 文本写入当前 JdbcSqlStatValue 实例。 */
    public void setFile(String file) {
        this.file = file;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public String getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(String dbType) {
        this.dbType = dbType;
    }

    /** 读取 JdbcSqlStatValue 保存的 executeNanoSpanMaxOccurTime 数值。 */
    public long getExecuteNanoSpanMaxOccurTimeMillis() {
        return executeNanoSpanMaxOccurTime;
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getExecuteNanoSpanMaxOccurTime() {
        if (executeNanoSpanMaxOccurTime <= 0) {
            return null;
        }
        return new Date(executeNanoSpanMaxOccurTime);
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getExecuteErrorLastTime() {
        if (executeErrorLastTime <= 0) {
            return null;
        }
        return new Date(executeErrorLastTime);
    }

    /** 将 executeNanoSpanMaxOccurTime 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setExecuteNanoSpanMaxOccurTime(long executeNanoSpanMaxOccurTime) {
        this.executeNanoSpanMaxOccurTime = executeNanoSpanMaxOccurTime;
    }

    /** 读取执行错误数，结果来自当前对象的 executeErrorCount 字段。 */
    public long getExecuteErrorCount() {
        return executeErrorCount;
    }

    /** 更新执行错误数，后续读取使用当前字段 executeErrorCount。 */
    public void setExecuteErrorCount(long executeErrorCount) {
        this.executeErrorCount = executeErrorCount;
    }

    /** 向调用方提供当前对象持有的 Throwable，底层引用保存在 executeErrorLast。 */
    public Throwable getExecuteErrorLast() {
        return executeErrorLast;
    }

    public void setExecuteErrorLast(Throwable executeErrorLast) {
        this.executeErrorLast = executeErrorLast;

        if (executeErrorLast != null) {
            this.executeErrorLastMessage = executeErrorLast.getMessage();
            this.executeErrorLastClass = executeErrorLast.getClass().getName();
            this.executeErrorLastStackTrace = Utils.toString(executeErrorLast.getStackTrace());
        }
    }

    /** 读取 JdbcSqlStatValue 保存的 executeErrorLastTime 数值。 */
    public long getExecuteErrorLastTimeMillis() {
        return executeErrorLastTime;
    }

    /** 将 executeErrorLastTime 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setExecuteErrorLastTime(long executeErrorLastTime) {
        this.executeErrorLastTime = executeErrorLastTime;
    }

    /** 读取更新行数，结果来自当前对象的 updateCount 字段。 */
    public long getUpdateCount() {
        return updateCount;
    }

    /** 更新更新行数，后续读取使用当前字段 updateCount。 */
    public void setUpdateCount(long updateCount) {
        this.updateCount = updateCount;
    }

    /** 读取 JdbcSqlStatValue 保存的 updateCountMax 数值。 */
    public long getUpdateCountMax() {
        return updateCountMax;
    }

    /** 将 updateCountMax 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setUpdateCountMax(long updateCountMax) {
        this.updateCountMax = updateCountMax;
    }

    /** 读取实际读取行数，结果来自当前对象的 fetchRowCount 字段。 */
    public long getFetchRowCount() {
        return fetchRowCount;
    }

    /** 更新实际读取行数，后续读取使用当前字段 fetchRowCount。 */
    public void setFetchRowCount(long fetchRowCount) {
        this.fetchRowCount = fetchRowCount;
    }

    /** 读取 JdbcSqlStatValue 保存的 fetchRowCountMax 数值。 */
    public long getFetchRowCountMax() {
        return fetchRowCountMax;
    }

    /** 将 fetchRowCountMax 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setFetchRowCountMax(long fetchRowCountMax) {
        this.fetchRowCountMax = fetchRowCountMax;
    }

    /** 读取 inTransactionCount 计数，结果来自当前对象的 inTransactionCount 字段。 */
    public long getInTransactionCount() {
        return inTransactionCount;
    }

    /** 更新 inTransactionCount 计数，后续读取使用当前字段 inTransactionCount。 */
    public void setInTransactionCount(long inTransactionCount) {
        this.inTransactionCount = inTransactionCount;
    }

    public String getLastSlowParameters() {
        return lastSlowParameters;
    }

    /** 将 lastSlowParameters 文本写入当前 JdbcSqlStatValue 实例。 */
    public void setLastSlowParameters(String lastSlowParameters) {
        this.lastSlowParameters = lastSlowParameters;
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

    /** 读取 JdbcSqlStatValue 保存的 readStringLength 数值。 */
    public long getReadStringLength() {
        return readStringLength;
    }

    /** 将 readStringLength 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setReadStringLength(long readStringLength) {
        this.readStringLength = readStringLength;
    }

    /** 读取 JdbcSqlStatValue 保存的 readBytesLength 数值。 */
    public long getReadBytesLength() {
        return readBytesLength;
    }

    /** 将 readBytesLength 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setReadBytesLength(long readBytesLength) {
        this.readBytesLength = readBytesLength;
    }

    /** 读取 inputStreamOpenCount 计数，结果来自当前对象的 inputStreamOpenCount 字段。 */
    public long getInputStreamOpenCount() {
        return inputStreamOpenCount;
    }

    /** 更新 inputStreamOpenCount 计数，后续读取使用当前字段 inputStreamOpenCount。 */
    public void setInputStreamOpenCount(long inputStreamOpenCount) {
        this.inputStreamOpenCount = inputStreamOpenCount;
    }

    /** 读取 readerOpenCount 计数，结果来自当前对象的 readerOpenCount 字段。 */
    public long getReaderOpenCount() {
        return readerOpenCount;
    }

    /** 更新 readerOpenCount 计数，后续读取使用当前字段 readerOpenCount。 */
    public void setReaderOpenCount(long readerOpenCount) {
        this.readerOpenCount = readerOpenCount;
    }

    /** 本方法向 getData 等本类调用点返回 long[]。 */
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

    /** 本方法向 getData 等本类调用点返回 long[]。 */
    public long[] getFetchRowCountHistogramValues() {
        return new long[]{
                //
                fetchRowCount_0_1, //
                fetchRowCount_1_10, //
                fetchRowCount_10_100, //
                fetchRowCount_100_1000, //
                fetchRowCount_1000_10000, //
                fetchRowCount_10000_more //
        };
    }

    /** 本方法向 getData 等本类调用点返回 long[]。 */
    public long[] getUpdateCountHistogramValues() {
        return new long[]{
                //
                updateCount_0_1, //
                updateCount_1_10, //
                updateCount_10_100, //
                updateCount_100_1000, //
                updateCount_1000_10000, //
                updateCount_10000_more //
        };
    }

    /** 本方法向 getData 等本类调用点返回 long[]。 */
    public long[] getExecuteAndResultHoldTimeHistogramValues() {
        return new long[]{
                //
                executeAndResultHoldTime_0_1, //
                executeAndResultHoldTime_1_10, //
                executeAndResultHoldTime_10_100, //
                executeAndResultHoldTime_100_1000, //
                executeAndResultHoldTime_1000_10000, //
                executeAndResultHoldTime_10000_100000, //
                executeAndResultHoldTime_100000_1000000, //
                executeAndResultHoldTime_1000000_more //
        };
    }

    /** 从内部计时值换算 getResultSetHoldTimeMilis 所用单位，计算为 getResultSetHoldTimeNano() / (1000 * 1000)。 */
    public long getResultSetHoldTimeMilis() {
        return getResultSetHoldTimeNano() / (1000 * 1000);
    }

    /** 从内部计时值换算 getExecuteAndResultSetHoldTimeMilis 所用单位，计算为 getExecuteAndResultSetHoldTimeNano() / (1000 * 1000)。 */
    public long getExecuteAndResultSetHoldTimeMilis() {
        return getExecuteAndResultSetHoldTimeNano() / (1000 * 1000);
    }

    /** 生成可供读取的字段映射，包含 ID、DataSource、SQL、ExecuteCount 等。 */
    public Map<String, Object> getData() throws JMException {
        Map<String, Object> map = new HashMap<String, Object>(48);

        // 0 - 4
        map.put("ID", id);
        map.put("DataSource", dataSource);
        map.put("SQL", sql);
        map.put("ExecuteCount", getExecuteCount());
        map.put("ErrorCount", getExecuteErrorCount());

        // 5 - 9
        map.put("TotalTime", getExecuteMillisTotal());
        map.put("LastTime", getExecuteLastStartTime());
        map.put("MaxTimespan", getExecuteMillisMax());
        map.put("LastError", JMXUtils.getErrorCompositeData(this.getExecuteErrorLast()));
        map.put("EffectedRowCount", getUpdateCount());

        // 10 - 14
        map.put("FetchRowCount", getFetchRowCount());
        map.put("MaxTimespanOccurTime", getExecuteNanoSpanMaxOccurTime());
        map.put("BatchSizeMax", (long) getExecuteBatchSizeMax());
        map.put("BatchSizeTotal", getExecuteBatchSizeTotal());
        map.put("ConcurrentMax", (long) getConcurrentMax());

        // 15 -
        map.put("RunningCount", (long) getRunningCount()); // 15
        map.put("Name", getName()); // 16
        map.put("File", getFile()); // 17

        if (executeErrorLastMessage != null) {
            map.put("LastErrorMessage", executeErrorLastMessage); // 18
            map.put("LastErrorClass", executeErrorLastClass); // 19

            map.put("LastErrorStackTrace", executeErrorLastStackTrace); // 20
            map.put("LastErrorTime", new Date(executeErrorLastTime)); // 21
        } else {
            map.put("LastErrorMessage", null);
            map.put("LastErrorClass", null);
            map.put("LastErrorStackTrace", null);
            map.put("LastErrorTime", null);
        }

        map.put("DbType", dbType); // 22
        map.put("URL", null); // 23
        map.put("InTransactionCount", getInTransactionCount()); // 24

        map.put("Histogram", this.getHistogramValues()); // 25
        map.put("LastSlowParameters", lastSlowParameters); // 26
        map.put("ResultSetHoldTime", getResultSetHoldTimeMilis()); // 27
        map.put("ExecuteAndResultSetHoldTime", this.getExecuteAndResultSetHoldTimeMilis()); // 28
        map.put("FetchRowCountHistogram", this.getFetchRowCountHistogramValues()); // 29

        map.put("EffectedRowCountHistogram", this.getUpdateCountHistogramValues()); // 30
        map.put("ExecuteAndResultHoldTimeHistogram", this.getExecuteAndResultHoldTimeHistogramValues()); // 31
        map.put("EffectedRowCountMax", getUpdateCountMax()); // 32
        map.put("FetchRowCountMax", getFetchRowCountMax()); // 33
        map.put("ClobOpenCount", getClobOpenCount()); // 34

        map.put("BlobOpenCount", getBlobOpenCount()); // 35
        map.put("ReadStringLength", getReadStringLength()); // 36
        map.put("ReadBytesLength", getReadBytesLength()); // 37
        map.put("InputStreamOpenCount", getInputStreamOpenCount()); // 38
        map.put("ReaderOpenCount", getReaderOpenCount()); // 39

        map.put("HASH", getSqlHash()); // 40

        return map;
    }

    public long getHistogram_0_1() {
        return histogram_0_1;
    }

    /** 将 histogram_0_1 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setHistogram_0_1(long histogram_0_1) {
        this.histogram_0_1 = histogram_0_1;
    }

    public long getHistogram_1_10() {
        return histogram_1_10;
    }

    /** 将 histogram_1_10 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setHistogram_1_10(long histogram_1_10) {
        this.histogram_1_10 = histogram_1_10;
    }

    public int getHistogram_10_100() {
        return histogram_10_100;
    }

    /** 将 histogram_10_100 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setHistogram_10_100(int histogram_10_100) {
        this.histogram_10_100 = histogram_10_100;
    }

    public int getHistogram_100_1000() {
        return histogram_100_1000;
    }

    /** 将 histogram_100_1000 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setHistogram_100_1000(int histogram_100_1000) {
        this.histogram_100_1000 = histogram_100_1000;
    }

    public int getHistogram_1000_10000() {
        return histogram_1000_10000;
    }

    /** 将 histogram_1000_10000 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setHistogram_1000_10000(int histogram_1000_10000) {
        this.histogram_1000_10000 = histogram_1000_10000;
    }

    public int getHistogram_10000_100000() {
        return histogram_10000_100000;
    }

    /** 将 histogram_10000_100000 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setHistogram_10000_100000(int histogram_10000_100000) {
        this.histogram_10000_100000 = histogram_10000_100000;
    }

    public int getHistogram_100000_1000000() {
        return histogram_100000_1000000;
    }

    /** 将 histogram_100000_1000000 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setHistogram_100000_1000000(int histogram_100000_1000000) {
        this.histogram_100000_1000000 = histogram_100000_1000000;
    }

    public int getHistogram_1000000_more() {
        return histogram_1000000_more;
    }

    /** 将 histogram_1000000_more 数值写入当前 JdbcSqlStatValue 实例。 */
    public void setHistogram_1000000_more(int histogram_1000000_more) {
        this.histogram_1000000_more = histogram_1000000_more;
    }

}
