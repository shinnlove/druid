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

/** 单次 HTTP 请求的临时计数器。Web 过滤器绑定到 ThreadLocal，JDBC 监听器在同一线程找到它，请求结束时将结果汇入长期统计。 */
public class WebRequestStat {
    private long startNano;
    private long startMillis;
    private long endNano;
    private long jdbcCommitCount;
    private long jdbcRollbackCount;
    private long jdbcExecuteCount;
    private long jdbcUpdateCount;
    private long jdbcFetchRowCount;
    private long jdbcExecuteNano;
    private long jdbcExecuteErrorCount;

    private long jdbcPoolConnectCount;
    private long jdbcPoolCloseCount;

    private long jdbcResultSetOpenCount;
    private long jdbcResultSetCloseCount;

    public WebRequestStat() {
    }

    /** 初始化 WebRequestStat，保存 startNano 纳秒值。 */
    public WebRequestStat(long startNano) {
        this.startNano = startNano;
    }

    /** 初始化 WebRequestStat，保存 startNano 纳秒值、startMillis 毫秒值。 */
    public WebRequestStat(long startNano, long startMillis) {
        this.startNano = startNano;
        this.startMillis = startMillis;
    }

    private static ThreadLocal<WebRequestStat> localRequestStat = new ThreadLocal<WebRequestStat>();

    /** 由 localRequestStat.get 完成返回值计算。 */
    public static WebRequestStat current() {
        return localRequestStat.get();
    }

    /** 由 localRequestStat.set 完成当前操作。 */
    public static void set(WebRequestStat requestStat) {
        localRequestStat.set(requestStat);
    }

    /** 读取 startNano 纳秒值，结果来自当前对象的 startNano 字段。 */
    public long getStartNano() {
        return startNano;
    }

    /** 更新 startNano 纳秒值，后续读取使用当前字段 startNano。 */
    public void setStartNano(long startNano) {
        this.startNano = startNano;
    }

    /** 读取 startMillis 毫秒值，结果来自当前对象的 startMillis 字段。 */
    public long getStartMillis() {
        return startMillis;
    }

    /** 更新 startMillis 毫秒值，后续读取使用当前字段 startMillis。 */
    public void setStartMillis(long startMillis) {
        this.startMillis = startMillis;
    }

    /** 读取 endNano 纳秒值，结果来自当前对象的 endNano 字段。 */
    public long getEndNano() {
        return endNano;
    }

    /** 更新 endNano 纳秒值，后续读取使用当前字段 endNano。 */
    public void setEndNano(long endNano) {
        this.endNano = endNano;
    }

    /** 累计 jdbcUpdateCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void addJdbcUpdateCount(long count) {
        this.jdbcUpdateCount += count;
    }

    /** 累计 jdbcFetchRowCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void addJdbcFetchRowCount(long count) {
        this.jdbcFetchRowCount += count;
    }

    /** 累计 jdbcExecuteCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void incrementJdbcExecuteCount() {
        this.jdbcExecuteCount++;
    }

    /** 读取 jdbcExecuteCount 计数，结果来自当前对象的 jdbcExecuteCount 字段。 */
    public long getJdbcExecuteCount() {
        return jdbcExecuteCount;
    }

    /** 读取 jdbcExecuteNano 纳秒值，结果来自当前对象的 jdbcExecuteNano 字段。 */
    public long getJdbcExecuteTimeNano() {
        return jdbcExecuteNano;
    }

    /** 累计 jdbcExecuteNano 纳秒值，更新 WebRequestStat 上的本次统计。 */
    public void addJdbcExecuteTimeNano(long nano) {
        jdbcExecuteNano += nano;
    }

    /** 读取 jdbcUpdateCount 计数，结果来自当前对象的 jdbcUpdateCount 字段。 */
    public long getJdbcUpdateCount() {
        return jdbcUpdateCount;
    }

    /** 读取 jdbcFetchRowCount 计数，结果来自当前对象的 jdbcFetchRowCount 字段。 */
    public long getJdbcFetchRowCount() {
        return jdbcFetchRowCount;
    }

    /** 读取 jdbcCommitCount 计数，结果来自当前对象的 jdbcCommitCount 字段。 */
    public long getJdbcCommitCount() {
        return jdbcCommitCount;
    }

    /** 累计 jdbcCommitCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void incrementJdbcCommitCount() {
        this.jdbcCommitCount++;
    }

    /** 读取 jdbcRollbackCount 计数，结果来自当前对象的 jdbcRollbackCount 字段。 */
    public long getJdbcRollbackCount() {
        return jdbcRollbackCount;
    }

    /** 累计 jdbcRollbackCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void incrementJdbcRollbackCount() {
        this.jdbcRollbackCount++;
    }

    /** 读取 jdbcExecuteErrorCount 计数，结果来自当前对象的 jdbcExecuteErrorCount 字段。 */
    public long getJdbcExecuteErrorCount() {
        return jdbcExecuteErrorCount;
    }

    /** 累计 jdbcExecuteErrorCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void incrementJdbcExecuteErrorCount() {
        jdbcExecuteErrorCount++;
    }

    /** 读取 jdbcPoolConnectCount 计数，结果来自当前对象的 jdbcPoolConnectCount 字段。 */
    public long getJdbcPoolConnectionOpenCount() {
        return jdbcPoolConnectCount;
    }

    /** 累计 jdbcPoolConnectCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void incrementJdbcPoolConnectCount() {
        this.jdbcPoolConnectCount++;
    }

    /** 读取 jdbcPoolCloseCount 计数，结果来自当前对象的 jdbcPoolCloseCount 字段。 */
    public long getJdbcPoolConnectionCloseCount() {
        return jdbcPoolCloseCount;
    }

    /** 累计 jdbcPoolCloseCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void incrementJdbcPoolCloseCount() {
        this.jdbcPoolCloseCount++;
    }

    /** 读取 jdbcResultSetOpenCount 计数，结果来自当前对象的 jdbcResultSetOpenCount 字段。 */
    public long getJdbcResultSetOpenCount() {
        return jdbcResultSetOpenCount;
    }

    /** 累计 jdbcResultSetOpenCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void incrementJdbcResultSetOpenCount() {
        this.jdbcResultSetOpenCount++;
    }

    /** 读取 jdbcResultSetCloseCount 计数，结果来自当前对象的 jdbcResultSetCloseCount 字段。 */
    public long getJdbcResultSetCloseCount() {
        return jdbcResultSetCloseCount;
    }

    /** 累计 jdbcResultSetCloseCount 计数，更新 WebRequestStat 上的本次统计。 */
    public void incrementJdbcResultSetCloseCount() {
        this.jdbcResultSetCloseCount++;
    }

}
