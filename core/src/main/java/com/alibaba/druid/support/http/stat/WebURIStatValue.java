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
package com.alibaba.druid.support.http.stat;

import com.alibaba.druid.support.monitor.annotation.AggregateType;
import com.alibaba.druid.support.monitor.annotation.MField;
import com.alibaba.druid.support.monitor.annotation.MTable;
import com.alibaba.druid.support.profile.ProfileEntryStatValue;

import java.util.*;

/** WebURIStatValue 将 uri、正在执行数、最大并发数、requestCount 计数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
@MTable(name = "druid_weburi")
public class WebURIStatValue {
    @MField(groupBy = true, aggregate = AggregateType.None)
    protected String uri;

    @MField(aggregate = AggregateType.Last)
    protected int runningCount;

    @MField(aggregate = AggregateType.Max)
    protected int concurrentMax;

    @MField(aggregate = AggregateType.Sum)
    protected long requestCount;

    @MField(aggregate = AggregateType.Sum)
    protected long requestTimeNano;

    @MField(aggregate = AggregateType.Max)
    protected long requestTimeNanoMax;

    @MField(aggregate = AggregateType.Last)
    protected Date requestTimeNanoMaxOccurTime;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcFetchRowCount;

    @MField(aggregate = AggregateType.Max)
    protected long jdbcFetchRowPeak;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcUpdateCount;

    @MField(aggregate = AggregateType.Max)
    protected long jdbcUpdatePeak;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcExecuteCount;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcExecuteErrorCount;

    @MField(aggregate = AggregateType.Max)
    protected long jdbcExecutePeak;             // 单次请求执行SQL次数的峰值

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcExecuteTimeNano;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcCommitCount;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcRollbackCount;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcPoolConnectionOpenCount;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcPoolConnectionCloseCount;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcResultSetOpenCount;

    @MField(aggregate = AggregateType.Sum)
    protected long jdbcResultSetCloseCount;

    @MField(aggregate = AggregateType.Sum)
    protected long errorCount;

    @MField(aggregate = AggregateType.Last)
    protected Date lastAccessTime;

    private List<ProfileEntryStatValue> profileEntryStatValueList;

    @MField(name = "h1", aggregate = AggregateType.Sum)
    protected long histogram_0_1;

    @MField(name = "h10", aggregate = AggregateType.Sum)
    protected long histogram_1_10;

    @MField(name = "h100", aggregate = AggregateType.Sum)
    protected long histogram_10_100;
    @MField(name = "h1000", aggregate = AggregateType.Sum)
    protected long histogram_100_1000;

    @MField(name = "h10000", aggregate = AggregateType.Sum)
    protected int histogram_1000_10000;

    @MField(name = "h100000", aggregate = AggregateType.Sum)
    protected int histogram_10000_100000;

    @MField(name = "h1000000", aggregate = AggregateType.Sum)
    protected int histogram_100000_1000000;

    @MField(name = "hmore", aggregate = AggregateType.Sum)
    protected int histogram_1000000_more;

    /** 本方法向 getStatData 等本类调用点返回 long[]。 */
    public long[] getHistogram() {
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

    /** 返回对象持有的 profileEntryStatValueList 集合，调用方取得的是同一个容器引用。 */
    public List<ProfileEntryStatValue> getProfileEntryStatValueList() {
        return profileEntryStatValueList;
    }

    /** 更新 profileEntryStatValueList 列表，后续读取使用当前字段 profileEntryStatValueList。 */
    public void setProfileEntryStatValueList(List<ProfileEntryStatValue> profileEntryStatValueList) {
        this.profileEntryStatValueList = profileEntryStatValueList;
    }

    /** 本方法向 getStatData 等本类调用点返回 String。 */
    public String getUri() {
        return uri;
    }

    /** 将 uri 文本写入当前 WebURIStatValue 实例。 */
    public void setUri(String uri) {
        this.uri = uri;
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

    /** 读取 requestCount 计数，结果来自当前对象的 requestCount 字段。 */
    public long getRequestCount() {
        return requestCount;
    }

    /** 更新 requestCount 计数，后续读取使用当前字段 requestCount。 */
    public void setRequestCount(long requestCount) {
        this.requestCount = requestCount;
    }

    /** 读取 requestTimeNano 纳秒值，结果来自当前对象的 requestTimeNano 字段。 */
    public long getRequestTimeNano() {
        return requestTimeNano;
    }

    /** 更新 requestTimeNano 纳秒值，后续读取使用当前字段 requestTimeNano。 */
    public void setRequestTimeNano(long requestTimeNano) {
        this.requestTimeNano = requestTimeNano;
    }

    /** 读取 WebURIStatValue 保存的 requestTimeNanoMax 数值。 */
    public long getRequestTimeNanoMax() {
        return requestTimeNanoMax;
    }

    /** 将 requestTimeNanoMax 数值写入当前 WebURIStatValue 实例。 */
    public void setRequestTimeNanoMax(long requestTimeNanoMax) {
        this.requestTimeNanoMax = requestTimeNanoMax;
    }

    /** 向调用方提供当前对象持有的 Date，底层引用保存在 requestTimeNanoMaxOccurTime。 */
    public Date getRequestTimeNanoMaxOccurTime() {
        return requestTimeNanoMaxOccurTime;
    }

    public void setRequestTimeNanoMaxOccurTime(long requestTimeNanoMaxOccurTime) {
        if (requestTimeNanoMaxOccurTime > 0) {
            this.requestTimeNanoMaxOccurTime = new Date(requestTimeNanoMaxOccurTime);
        } else {
            this.requestTimeNanoMaxOccurTime = null;
        }
    }

    /** 读取 jdbcFetchRowCount 计数，结果来自当前对象的 jdbcFetchRowCount 字段。 */
    public long getJdbcFetchRowCount() {
        return jdbcFetchRowCount;
    }

    /** 更新 jdbcFetchRowCount 计数，后续读取使用当前字段 jdbcFetchRowCount。 */
    public void setJdbcFetchRowCount(long jdbcFetchRowCount) {
        this.jdbcFetchRowCount = jdbcFetchRowCount;
    }

    /** 本方法向 getStatData 等本类调用点返回 long。 */
    public long getJdbcFetchRowPeak() {
        return jdbcFetchRowPeak;
    }

    /** 将 jdbcFetchRowPeak 数值写入当前 WebURIStatValue 实例。 */
    public void setJdbcFetchRowPeak(long jdbcFetchRowPeak) {
        this.jdbcFetchRowPeak = jdbcFetchRowPeak;
    }

    /** 读取 jdbcUpdateCount 计数，结果来自当前对象的 jdbcUpdateCount 字段。 */
    public long getJdbcUpdateCount() {
        return jdbcUpdateCount;
    }

    /** 更新 jdbcUpdateCount 计数，后续读取使用当前字段 jdbcUpdateCount。 */
    public void setJdbcUpdateCount(long jdbcUpdateCount) {
        this.jdbcUpdateCount = jdbcUpdateCount;
    }

    /** 本方法向 getStatData 等本类调用点返回 long。 */
    public long getJdbcUpdatePeak() {
        return jdbcUpdatePeak;
    }

    /** 将 jdbcUpdatePeak 数值写入当前 WebURIStatValue 实例。 */
    public void setJdbcUpdatePeak(long jdbcUpdatePeak) {
        this.jdbcUpdatePeak = jdbcUpdatePeak;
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

    /** 本方法向 getStatData 等本类调用点返回 long。 */
    public long getJdbcExecutePeak() {
        return jdbcExecutePeak;
    }

    /** 将 jdbcExecutePeak 数值写入当前 WebURIStatValue 实例。 */
    public void setJdbcExecutePeak(long jdbcExecutePeak) {
        this.jdbcExecutePeak = jdbcExecutePeak;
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

    /** 读取 errorCount 计数，结果来自当前对象的 errorCount 字段。 */
    public long getErrorCount() {
        return errorCount;
    }

    /** 更新 errorCount 计数，后续读取使用当前字段 errorCount。 */
    public void setErrorCount(long errorCount) {
        this.errorCount = errorCount;
    }

    public void setLastAccessTimeMillis(long lastAccessTimeMillis) {
        if (lastAccessTimeMillis > 0) {
            this.lastAccessTime = new Date(lastAccessTimeMillis);
        } else {
            this.lastAccessTime = null;
        }
    }

    /** 从内部计时值换算 getRequestTimeMillis 所用单位，计算为 getRequestTimeNano() / (1000 * 1000)。 */
    public long getRequestTimeMillis() {
        return getRequestTimeNano() / (1000 * 1000);
    }

    /** 从内部计时值换算 getRequestTimeMillisMax 所用单位，计算为 getRequestTimeNanoMax() / (1000 * 1000)。 */
    public long getRequestTimeMillisMax() {
        return getRequestTimeNanoMax() / (1000 * 1000);
    }

    /** 向调用方提供当前对象持有的 Date，底层引用保存在 lastAccessTime。 */
    public Date getLastAccessTime() {
        return lastAccessTime;
    }

    /** 从内部计时值换算 getJdbcExecuteTimeMillis 所用单位，计算为 getJdbcExecuteTimeNano() / (1000 * 1000)。 */
    public long getJdbcExecuteTimeMillis() {
        return getJdbcExecuteTimeNano() / (1000 * 1000);
    }

    /** 生成可供读取的字段映射，包含 URI、RunningCount、ConcurrentMax、RequestCount 等。 */
    public Map<String, Object> getStatData() {
        Map<String, Object> data = new LinkedHashMap<String, Object>();

        data.put("URI", this.getUri());
        data.put("RunningCount", this.getRunningCount());
        data.put("ConcurrentMax", this.getConcurrentMax());
        data.put("RequestCount", this.getRequestCount());
        data.put("RequestTimeMillis", this.getRequestTimeMillis());
        data.put("ErrorCount", this.getErrorCount());
        data.put("LastAccessTime", this.getLastAccessTime());

        data.put("JdbcCommitCount", this.getJdbcCommitCount());
        data.put("JdbcRollbackCount", this.getJdbcRollbackCount());

        data.put("JdbcExecuteCount", this.getJdbcExecuteCount());
        data.put("JdbcExecuteErrorCount", this.getJdbcExecuteErrorCount());
        data.put("JdbcExecutePeak", this.getJdbcExecutePeak());
        data.put("JdbcExecuteTimeMillis", this.getJdbcExecuteTimeMillis());

        data.put("JdbcFetchRowCount", this.getJdbcFetchRowCount());
        data.put("JdbcFetchRowPeak", this.getJdbcFetchRowPeak());

        data.put("JdbcUpdateCount", this.getJdbcUpdateCount());
        data.put("JdbcUpdatePeak", this.getJdbcUpdatePeak());

        data.put("JdbcPoolConnectionOpenCount", this.getJdbcPoolConnectionOpenCount());
        data.put("JdbcPoolConnectionCloseCount", this.getJdbcPoolConnectionCloseCount());

        data.put("JdbcResultSetOpenCount", this.getJdbcResultSetOpenCount());
        data.put("JdbcResultSetCloseCount", this.getJdbcResultSetCloseCount());
        data.put("Histogram", this.getHistogram());

        if (this.profileEntryStatValueList != null) {
            int size = profileEntryStatValueList.size();
            List<Map<String, Object>> profileDataList = new ArrayList<Map<String, Object>>(size);
            for (ProfileEntryStatValue profileEntryStatValue : profileEntryStatValueList) {
                profileDataList.add(profileEntryStatValue.getData());
            }
            data.put("Profiles", profileDataList);
        }

        data.put("RequestTimeMillisMax", this.getRequestTimeMillisMax());
        data.put("RequestTimeMillisMaxOccurTime", this.getRequestTimeNanoMaxOccurTime());

        return data;
    }
}
