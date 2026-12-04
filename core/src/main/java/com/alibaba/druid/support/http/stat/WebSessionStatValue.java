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

import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/** WebSessionStatValue 将 sessionId、正在执行数、最大并发数、requestCount 计数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class WebSessionStatValue {
    String sessionId;

    int runningCount;
    int concurrentMax;
    long requestCount;
    long requestErrorCount;
    long requestTimeNano;
    long jdbcFetchRowCount;
    long jdbcUpdateCount;
    long jdbcExecuteCount;
    long jdbcExecuteTimeNano;
    long jdbcCommitCount;
    long jdbcRollbackCount;
    long createTimeMillis;
    long lastAccessTimeMillis;
    String remoteAddress;
    String principal;
    String userAgent;

    int requestIntervalHistogram_0_1;
    int requestIntervalHistogram_1_10;
    int requestIntervalHistogram_10_100;
    int requestIntervalHistogram_100_1000;
    int requestIntervalHistogram_1000_10000;
    int requestIntervalHistogram_10000_100000;
    int requestIntervalHistogram_100000_1000000;
    int requestIntervalHistogram_1000000_10000000;
    int requestIntervalHistogram_10000000_more;

    /** 读取 WebSessionStatValue 保存的 sessionId 字符串。 */
    public String getSessionId() {
        return sessionId;
    }

    /** 将 sessionId 文本写入当前 WebSessionStatValue 实例。 */
    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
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

    /** 读取 requestErrorCount 计数，结果来自当前对象的 requestErrorCount 字段。 */
    public long getRequestErrorCount() {
        return requestErrorCount;
    }

    /** 更新 requestErrorCount 计数，后续读取使用当前字段 requestErrorCount。 */
    public void setRequestErrorCount(long requestErrorCount) {
        this.requestErrorCount = requestErrorCount;
    }

    /** 读取 requestTimeNano 纳秒值，结果来自当前对象的 requestTimeNano 字段。 */
    public long getRequestTimeNano() {
        return requestTimeNano;
    }

    /** 更新 requestTimeNano 纳秒值，后续读取使用当前字段 requestTimeNano。 */
    public void setRequestTimeNano(long requestTimeNano) {
        this.requestTimeNano = requestTimeNano;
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

    /** 读取 createTimeMillis 时间（毫秒），结果来自当前对象的 createTimeMillis 字段。 */
    public long getCreateTimeMillis() {
        return createTimeMillis;
    }

    /** 更新 createTimeMillis 时间（毫秒），后续读取使用当前字段 createTimeMillis。 */
    public void setCreateTimeMillis(long createTimeMillis) {
        this.createTimeMillis = createTimeMillis;
    }

    /** 读取 lastAccessTimeMillis 时间（毫秒），结果来自当前对象的 lastAccessTimeMillis 字段。 */
    public long getLastAccessTimeMillis() {
        return lastAccessTimeMillis;
    }

    /** 更新 lastAccessTimeMillis 时间（毫秒），后续读取使用当前字段 lastAccessTimeMillis。 */
    public void setLastAccessTimeMillis(long lastAccessTimeMillis) {
        this.lastAccessTimeMillis = lastAccessTimeMillis;
    }

    /** 本方法向 getStatData 等本类调用点返回 String。 */
    public String getRemoteAddress() {
        return remoteAddress;
    }

    /** 将 remoteAddress 文本写入当前 WebSessionStatValue 实例。 */
    public void setRemoteAddress(String remoteAddresses) {
        this.remoteAddress = remoteAddresses;
    }

    /** 本方法向 getStatData 等本类调用点返回 String。 */
    public String getPrincipal() {
        return principal;
    }

    /** 将 principal 文本写入当前 WebSessionStatValue 实例。 */
    public void setPrincipal(String principal) {
        this.principal = principal;
    }

    /** 本方法向 getStatData 等本类调用点返回 String。 */
    public String getUserAgent() {
        return userAgent;
    }

    /** 将 userAgent 文本写入当前 WebSessionStatValue 实例。 */
    public void setUserAgent(String userAgent) {
        this.userAgent = userAgent;
    }

    /** 从内部计时值换算 getRequestTimeMillis 所用单位，计算为 getRequestTimeNano() / (1000 * 1000)。 */
    public long getRequestTimeMillis() {
        return getRequestTimeNano() / (1000 * 1000);
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getCreateTime() {
        if (createTimeMillis == -1L) {
            return null;
        }

        return new Date(createTimeMillis);
    }

    /** 返回 Date 实例，供调用方继续使用。 */
    public Date getLastAccessTime() {
        if (lastAccessTimeMillis < 0L) {
            return null;
        }

        return new Date(lastAccessTimeMillis);
    }

    /** 从内部计时值换算 getJdbcExecuteTimeMillis 所用单位，计算为 getJdbcExecuteTimeNano() / (1000 * 1000)。 */
    public long getJdbcExecuteTimeMillis() {
        return getJdbcExecuteTimeNano() / (1000 * 1000);
    }

    /** 本方法向 getStatData 等本类调用点返回 long[]。 */
    public long[] getRequestInterval() {
        return new long[]{
                //
                requestIntervalHistogram_0_1, //
                requestIntervalHistogram_1_10, //
                requestIntervalHistogram_10_100, //
                requestIntervalHistogram_100_1000, //
                requestIntervalHistogram_1000_10000, //
                requestIntervalHistogram_10000_100000, //
                requestIntervalHistogram_100000_1000000, //
                requestIntervalHistogram_1000000_10000000, //
                requestIntervalHistogram_10000000_more //
        };
    }

    /** 生成可供读取的字段映射，包含 SESSIONID、Principal、RunningCount、ConcurrentMax 等。 */
    public Map<String, Object> getStatData() {
        Map<String, Object> data = new LinkedHashMap<String, Object>();

        data.put("SESSIONID", this.getSessionId());
        data.put("Principal", this.getPrincipal());
        data.put("RunningCount", this.getRunningCount());
        data.put("ConcurrentMax", this.getConcurrentMax());
        data.put("RequestCount", this.getRequestCount());
        data.put("RequestTimeMillisTotal", this.getRequestTimeMillis());
        data.put("CreateTime", this.getCreateTime());
        data.put("LastAccessTime", this.getLastAccessTime());
        data.put("RemoteAddress", this.getRemoteAddress());

        data.put("JdbcCommitCount", this.getJdbcCommitCount());
        data.put("JdbcRollbackCount", this.getJdbcRollbackCount());

        data.put("JdbcExecuteCount", this.getJdbcExecuteCount());
        data.put("JdbcExecuteTimeMillis", this.getJdbcExecuteTimeMillis());
        data.put("JdbcFetchRowCount", this.getJdbcFetchRowCount());
        data.put("JdbcUpdateCount", this.getJdbcUpdateCount());

        data.put("UserAgent", this.getUserAgent());
        data.put("RequestInterval", this.getRequestInterval());

        return data;
    }
}
