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

import com.alibaba.druid.pool.DruidPooledPreparedStatement.PreparedStatementKey;

import java.sql.PreparedStatement;

/**
 * 包装一条可复用的底层 PreparedStatement，记录关联的缓存键与使用状态，使逻辑语句的关闭可以和底层语句的关闭分开。
 *
 * @author wenshao [szujobs@hotmail.com]
 */
public final class PreparedStatementHolder {
    public final PreparedStatementKey key;
    public final PreparedStatement statement;
    protected int hitCount;

    protected int fetchRowPeak = -1;

    private int defaultRowPrefetch = -1;
    private int rowPrefetch = -1;

    private boolean enterOracleImplicitCache;

    protected int inUseCount;
    private boolean pooling;

    /** 初始化 PreparedStatementHolder，保存键列或键值、语句对象。 */
    public PreparedStatementHolder(PreparedStatementKey key, PreparedStatement stmt) {
        this.key = key;
        this.statement = stmt;
    }

    /** 读取 PreparedStatementHolder 上保存的 enterOracleImplicitCache 标志。 */
    public boolean isEnterOracleImplicitCache() {
        return enterOracleImplicitCache;
    }

    /** 将 enterOracleImplicitCache 标志写入当前 PreparedStatementHolder 实例。 */
    public void setEnterOracleImplicitCache(boolean enterOracleImplicitCache) {
        this.enterOracleImplicitCache = enterOracleImplicitCache;
    }

    public int getDefaultRowPrefetch() {
        return defaultRowPrefetch;
    }

    /** 将 defaultRowPrefetch 数值写入当前 PreparedStatementHolder 实例。 */
    public void setDefaultRowPrefetch(int defaultRowPrefetch) {
        this.defaultRowPrefetch = defaultRowPrefetch;
    }

    public int getRowPrefetch() {
        return rowPrefetch;
    }

    /** 将 rowPrefetch 数值写入当前 PreparedStatementHolder 实例。 */
    public void setRowPrefetch(int rowPrefetch) {
        this.rowPrefetch = rowPrefetch;
    }

    public int getFetchRowPeak() {
        return fetchRowPeak;
    }

    public void setFetchRowPeak(int fetchRowPeak) {
        if (fetchRowPeak > this.fetchRowPeak) {
            this.fetchRowPeak = fetchRowPeak;
        }
    }

    /** 累计 hitCount 计数，更新 PreparedStatementHolder 上的本次统计。 */
    public void incrementHitCount() {
        hitCount++;
    }

    /** 读取 hitCount 计数，结果来自当前对象的 hitCount 字段。 */
    public int getHitCount() {
        return hitCount;
    }

    public boolean isInUse() {
        return inUseCount > 0;
    }

    /** 累计 inUseCount 计数，更新 PreparedStatementHolder 上的本次统计。 */
    public void incrementInUseCount() {
        inUseCount++;
    }

    /** 扣减 inUseCount 计数，更新 PreparedStatementHolder 上的本次统计。 */
    public void decrementInUseCount() {
        inUseCount--;
    }

    /** 读取 inUseCount 计数，结果来自当前对象的 inUseCount 字段。 */
    public int getInUseCount() {
        return inUseCount;
    }

    /** 读取 PreparedStatementHolder 上保存的 pooling 标志。 */
    public boolean isPooling() {
        return pooling;
    }

    /** 将 pooling 标志写入当前 PreparedStatementHolder 实例。 */
    public void setPooling(boolean pooling) {
        this.pooling = pooling;
    }

}
