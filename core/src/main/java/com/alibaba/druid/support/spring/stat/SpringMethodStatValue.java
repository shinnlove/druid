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

import com.alibaba.druid.support.monitor.annotation.AggregateType;
import com.alibaba.druid.support.monitor.annotation.MField;
import com.alibaba.druid.support.monitor.annotation.MTable;
import com.alibaba.druid.util.Utils;

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/** SpringMethodStatValue 将 className、signature、正在执行数、最大并发数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
@MTable(name = "druid_springmethod")
public class SpringMethodStatValue {
    @MField(groupBy = true, aggregate = AggregateType.None)
    private String className;

    @MField(groupBy = true, aggregate = AggregateType.None)
    private String signature;

    @MField(aggregate = AggregateType.Last)
    private int runningCount;

    @MField(aggregate = AggregateType.Max)
    private int concurrentMax;

    @MField(aggregate = AggregateType.Sum)
    private long executeCount;

    @MField(aggregate = AggregateType.Sum)
    private long executeErrorCount;

    @MField(aggregate = AggregateType.Sum)
    private long executeTimeNano;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcFetchRowCount;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcUpdateCount;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcExecuteCount;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcExecuteErrorCount;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcExecuteTimeNano;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcCommitCount;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcRollbackCount;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcPoolConnectionOpenCount;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcPoolConnectionCloseCount;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcResultSetOpenCount;

    @MField(aggregate = AggregateType.Sum)
    private long jdbcResultSetCloseCount;

    @MField(aggregate = AggregateType.Last)
    private String lastErrorClass;

    @MField(aggregate = AggregateType.Last)
    private String lastErrorMessage;

    @MField(aggregate = AggregateType.Last)
    private String lastErrorStackTrace;

    @MField(aggregate = AggregateType.Last)
    private long lastErrorTimeMillis;

    @MField(name = "h1", aggregate = AggregateType.Sum)
    long histogram_0_1;

    @MField(name = "h10", aggregate = AggregateType.Sum)
    long histogram_1_10;

    @MField(name = "h100", aggregate = AggregateType.Sum)
    long histogram_10_100;

    @MField(name = "h1000", aggregate = AggregateType.Sum)
    long histogram_100_1000;

    @MField(name = "h10000", aggregate = AggregateType.Sum)
    int histogram_1000_10000;

    @MField(name = "h100000", aggregate = AggregateType.Sum)
    int histogram_10000_100000;

    @MField(name = "h1000000", aggregate = AggregateType.Sum)
    int histogram_100000_1000000;

    @MField(name = "hmore", aggregate = AggregateType.Sum)
    int histogram_1000000_more;

    /** 读取 SpringMethodStatValue 保存的 className 字符串。 */
    public String getClassName() {
        return className;
    }

    /** 将 className 文本写入当前 SpringMethodStatValue 实例。 */
    public void setClassName(String className) {
        this.className = className;
    }

    /** 本方法向 getData 等本类调用点返回 String。 */
    public String getSignature() {
        return signature;
    }

    /** 将 signature 文本写入当前 SpringMethodStatValue 实例。 */
    public void setSignature(String signature) {
        this.signature = signature;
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

    /** 读取 executeCount 计数，结果来自当前对象的 executeCount 字段。 */
    public long getExecuteCount() {
        return executeCount;
    }

    /** 更新 executeCount 计数，后续读取使用当前字段 executeCount。 */
    public void setExecuteCount(long executeCount) {
        this.executeCount = executeCount;
    }

    /** 读取执行错误数，结果来自当前对象的 executeErrorCount 字段。 */
    public long getExecuteErrorCount() {
        return executeErrorCount;
    }

    /** 更新执行错误数，后续读取使用当前字段 executeErrorCount。 */
    public void setExecuteErrorCount(long executeErrorCount) {
        this.executeErrorCount = executeErrorCount;
    }

    /** 读取 executeTimeNano 纳秒值，结果来自当前对象的 executeTimeNano 字段。 */
    public long getExecuteTimeNano() {
        return executeTimeNano;
    }

    /** 更新 executeTimeNano 纳秒值，后续读取使用当前字段 executeTimeNano。 */
    public void setExecuteTimeNano(long executeTimeNano) {
        this.executeTimeNano = executeTimeNano;
    }

    /** 读取 jdbcFetchRowCount 计数，结果来自当前对象的 jdbcFetchRowCount 字段。 */
    public long getJdbcFetchRowCount() {
        return jdbcFetchRowCount;
    }

    /** 更新 jdbcFetchRowCount 计数，后续读取使用当前字段 jdbcFetchRowCount。 */
    public void setJdbcFetchRowCount(long jdbcFetchRowCount) {
        this.jdbcFetchRowCount = jdbcFetchRowCount;
    }

    /** 读取 jdbcUpdateCount 计数，结果来自当前对象的 jdbcUpdateCount 字段。 */
    public long getJdbcUpdateCount() {
        return jdbcUpdateCount;
    }

    /** 更新 jdbcUpdateCount 计数，后续读取使用当前字段 jdbcUpdateCount。 */
    public void setJdbcUpdateCount(long jdbcUpdateCount) {
        this.jdbcUpdateCount = jdbcUpdateCount;
    }

    /** 读取 jdbcExecuteCount 计数，结果来自当前对象的 jdbcExecuteCount 字段。 */
    public long getJdbcExecuteCount() {
        return jdbcExecuteCount;
    }

    /** 更新 jdbcExecuteCount 计数，后续读取使用当前字段 jdbcExecuteCount。 */
    public void setJdbcExecuteCount(long jdbcExecuteCount) {
        this.jdbcExecuteCount = jdbcExecuteCount;
    }

    /** 读取 jdbcExecuteErrorCount 计数，结果来自当前对象的 jdbcExecuteErrorCount 字段。 */
    public long getJdbcExecuteErrorCount() {
        return jdbcExecuteErrorCount;
    }

    /** 更新 jdbcExecuteErrorCount 计数，后续读取使用当前字段 jdbcExecuteErrorCount。 */
    public void setJdbcExecuteErrorCount(long jdbcExecuteErrorCount) {
        this.jdbcExecuteErrorCount = jdbcExecuteErrorCount;
    }

    /** 读取 jdbcExecuteTimeNano 纳秒值，结果来自当前对象的 jdbcExecuteTimeNano 字段。 */
    public long getJdbcExecuteTimeNano() {
        return jdbcExecuteTimeNano;
    }

    /** 更新 jdbcExecuteTimeNano 纳秒值，后续读取使用当前字段 jdbcExecuteTimeNano。 */
    public void setJdbcExecuteTimeNano(long jdbcExecuteTimeNano) {
        this.jdbcExecuteTimeNano = jdbcExecuteTimeNano;
    }

    /** 读取 jdbcCommitCount 计数，结果来自当前对象的 jdbcCommitCount 字段。 */
    public long getJdbcCommitCount() {
        return jdbcCommitCount;
    }

    /** 更新 jdbcCommitCount 计数，后续读取使用当前字段 jdbcCommitCount。 */
    public void setJdbcCommitCount(long jdbcCommitCount) {
        this.jdbcCommitCount = jdbcCommitCount;
    }

    /** 读取 jdbcRollbackCount 计数，结果来自当前对象的 jdbcRollbackCount 字段。 */
    public long getJdbcRollbackCount() {
        return jdbcRollbackCount;
    }

    /** 更新 jdbcRollbackCount 计数，后续读取使用当前字段 jdbcRollbackCount。 */
    public void setJdbcRollbackCount(long jdbcRollbackCount) {
        this.jdbcRollbackCount = jdbcRollbackCount;
    }

    /** 读取 jdbcPoolConnectionOpenCount 计数，结果来自当前对象的 jdbcPoolConnectionOpenCount 字段。 */
    public long getJdbcPoolConnectionOpenCount() {
        return jdbcPoolConnectionOpenCount;
    }

    /** 更新 jdbcPoolConnectionOpenCount 计数，后续读取使用当前字段 jdbcPoolConnectionOpenCount。 */
    public void setJdbcPoolConnectionOpenCount(long jdbcPoolConnectionOpenCount) {
        this.jdbcPoolConnectionOpenCount = jdbcPoolConnectionOpenCount;
    }

    /** 读取 jdbcPoolConnectionCloseCount 计数，结果来自当前对象的 jdbcPoolConnectionCloseCount 字段。 */
    public long getJdbcPoolConnectionCloseCount() {
        return jdbcPoolConnectionCloseCount;
    }

    /** 更新 jdbcPoolConnectionCloseCount 计数，后续读取使用当前字段 jdbcPoolConnectionCloseCount。 */
    public void setJdbcPoolConnectionCloseCount(long jdbcPoolConnectionCloseCount) {
        this.jdbcPoolConnectionCloseCount = jdbcPoolConnectionCloseCount;
    }

    /** 读取 jdbcResultSetOpenCount 计数，结果来自当前对象的 jdbcResultSetOpenCount 字段。 */
    public long getJdbcResultSetOpenCount() {
        return jdbcResultSetOpenCount;
    }

    /** 更新 jdbcResultSetOpenCount 计数，后续读取使用当前字段 jdbcResultSetOpenCount。 */
    public void setJdbcResultSetOpenCount(long jdbcResultSetOpenCount) {
        this.jdbcResultSetOpenCount = jdbcResultSetOpenCount;
    }

    /** 读取 jdbcResultSetCloseCount 计数，结果来自当前对象的 jdbcResultSetCloseCount 字段。 */
    public long getJdbcResultSetCloseCount() {
        return jdbcResultSetCloseCount;
    }

    /** 更新 jdbcResultSetCloseCount 计数，后续读取使用当前字段 jdbcResultSetCloseCount。 */
    public void setJdbcResultSetCloseCount(long jdbcResultSetCloseCount) {
        this.jdbcResultSetCloseCount = jdbcResultSetCloseCount;
    }

    public void setLastError(Throwable lastError) {
        if (lastError != null) {
            lastErrorClass = lastError.getClass().getName();
            lastErrorMessage = lastError.getMessage();
            lastErrorStackTrace = Utils.toString(lastError.getStackTrace());
        }
    }

    /** 读取 lastErrorTimeMillis 时间（毫秒），结果来自当前对象的 lastErrorTimeMillis 字段。 */
    public long getLastErrorTimeMillis() {
        return lastErrorTimeMillis;
    }

    /** 更新 lastErrorTimeMillis 时间（毫秒），后续读取使用当前字段 lastErrorTimeMillis。 */
    public void setLastErrorTimeMillis(long lastErrorTimeMillis) {
        this.lastErrorTimeMillis = lastErrorTimeMillis;
    }

    /** 从内部计时值换算 getExecuteTimeMillis 所用单位，计算为 getExecuteTimeNano() / (1000 * 1000)。 */
    public long getExecuteTimeMillis() {
        return getExecuteTimeNano() / (1000 * 1000);
    }

    /** 从内部计时值换算 getJdbcExecuteTimeMillis 所用单位，计算为 getJdbcExecuteTimeNano() / (1000 * 1000)。 */
    public long getJdbcExecuteTimeMillis() {
        return getJdbcExecuteTimeNano() / (1000 * 1000);
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getLastErrorTime() {
        if (lastErrorTimeMillis <= 0) {
            return null;
        }

        return new Date(lastErrorTimeMillis);
    }

    /** 本方法向 getData 等本类调用点返回 long[]。 */
    public long[] getHistogram() {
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

    /** 生成可供读取的字段映射，包含 Class、Method、RunningCount、ConcurrentMax 等。 */
    public Map<String, Object> getData() {
        Map<String, Object> data = new LinkedHashMap<String, Object>();

        data.put("Class", this.getClassName());
        data.put("Method", this.getSignature());

        data.put("RunningCount", this.getRunningCount());
        data.put("ConcurrentMax", this.getConcurrentMax());
        data.put("ExecuteCount", this.getExecuteCount());
        data.put("ExecuteErrorCount", this.getExecuteErrorCount());
        data.put("ExecuteTimeMillis", this.getExecuteTimeMillis());

        data.put("JdbcCommitCount", this.getJdbcCommitCount());
        data.put("JdbcRollbackCount", this.getJdbcRollbackCount());

        data.put("JdbcPoolConnectionOpenCount", this.getJdbcPoolConnectionOpenCount());
        data.put("JdbcPoolConnectionCloseCount", this.getJdbcPoolConnectionCloseCount());

        data.put("JdbcResultSetOpenCount", this.getJdbcResultSetOpenCount());
        data.put("JdbcResultSetCloseCount", this.getJdbcResultSetCloseCount());

        data.put("JdbcExecuteCount", this.getJdbcExecuteCount());
        data.put("JdbcExecuteErrorCount", this.getJdbcExecuteErrorCount());
        data.put("JdbcExecuteTimeMillis", this.getJdbcExecuteTimeMillis());
        data.put("JdbcFetchRowCount", this.getJdbcFetchRowCount());
        data.put("JdbcUpdateCount", this.getJdbcUpdateCount());

        if (this.lastErrorClass == null) {
            data.put("LastError", null);
        } else {
            Map<String, Object> map = new LinkedHashMap<String, Object>(3);
            map.put("Class", lastErrorClass);
            map.put("Message", lastErrorMessage);
            map.put("StackTrace", lastErrorStackTrace);
            data.put("LastError", map);
        }

        data.put("LastErrorTime", this.getLastErrorTime());

        data.put("Histogram", this.getHistogram());

        return data;
    }
}
