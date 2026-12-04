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
package com.alibaba.druid.wall;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLongFieldUpdater;

import static com.alibaba.druid.util.JdbcSqlStatUtils.get;

/** WallSqlStat 将 executeCount 计数、执行错误数、实际读取行数、更新行数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class WallSqlStat {
    private volatile long executeCount;
    private volatile long executeErrorCount;
    private volatile long fetchRowCount;
    private volatile long updateCount;

    static final AtomicLongFieldUpdater<WallSqlStat> executeCountUpdater = AtomicLongFieldUpdater.newUpdater(WallSqlStat.class,
            "executeCount");
    static final AtomicLongFieldUpdater<WallSqlStat> executeErrorCountUpdater = AtomicLongFieldUpdater.newUpdater(WallSqlStat.class,
            "executeErrorCount");

    static final AtomicLongFieldUpdater<WallSqlStat> fetchRowCountUpdater = AtomicLongFieldUpdater.newUpdater(WallSqlStat.class,
            "fetchRowCount");
    static final AtomicLongFieldUpdater<WallSqlStat> updateCountUpdater = AtomicLongFieldUpdater.newUpdater(WallSqlStat.class,
            "updateCount");
    private final Map<String, WallSqlTableStat> tableStats;

    private final List<Violation> violations;

    private final Map<String, WallSqlFunctionStat> functionStats;

    private final boolean syntaxError;

    private String sample;

    private long sqlHash;

    /** 以 tableStats, functionStats, Collections.&lt;Violation&gt;emptyList(), syntaxError 委托给同类构造入口，复用其初始化逻辑。 */
    public WallSqlStat(Map<String, WallSqlTableStat> tableStats, Map<String, WallSqlFunctionStat> functionStats,
                       boolean syntaxError) {
        this(tableStats, functionStats, Collections.<Violation>emptyList(), syntaxError);
    }

    /** 初始化 WallSqlStat，保存 violations、tableStats、functionStats 等。 */
    public WallSqlStat(Map<String, WallSqlTableStat> tableStats, Map<String, WallSqlFunctionStat> functionStats,
                       List<Violation> violations, boolean syntaxError) {
        this.violations = violations;
        this.tableStats = tableStats;
        this.functionStats = functionStats;
        this.syntaxError = syntaxError;
    }

    /** 读取 SQL 哈希，结果来自当前对象的 sqlHash 字段。 */
    public long getSqlHash() {
        return sqlHash;
    }

    /** 更新 SQL 哈希，后续读取使用当前字段 sqlHash。 */
    public void setSqlHash(long sqlHash) {
        this.sqlHash = sqlHash;
    }

    public String getSample() {
        return sample;
    }

    /** 将 sample 文本写入当前 WallSqlStat 实例。 */
    public void setSample(String sample) {
        this.sample = sample;
    }

    /** 通过 executeCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public long incrementAndGetExecuteCount() {
        return executeCountUpdater.incrementAndGet(this);
    }

    /** 通过 executeErrorCountUpdater 原子递增共享状态，供并发调用更新同一对象。 */
    public long incrementAndGetExecuteErrorCount() {
        return executeErrorCountUpdater.incrementAndGet(this);
    }

    /** 读取 executeCount 计数，结果来自当前对象的 executeCount 字段。 */
    public long getExecuteCount() {
        return executeCount;
    }

    /** 读取执行错误数，结果来自当前对象的 executeErrorCount 字段。 */
    public long getExecuteErrorCount() {
        return executeErrorCount;
    }

    /** 通过 fetchRowCountUpdater 原子累加共享状态，供并发调用更新同一对象。 */
    public long addAndFetchRowCount(long delta) {
        return fetchRowCountUpdater.addAndGet(this, delta);
    }

    /** 读取实际读取行数，结果来自当前对象的 fetchRowCount 字段。 */
    public long getEffectRowCount() {
        return fetchRowCount;
    }

    /** 读取更新行数，结果来自当前对象的 updateCount 字段。 */
    public long getUpdateCount() {
        return updateCount;
    }

    /** 通过 updateCountUpdater 原子累加共享状态，供并发调用更新同一对象。 */
    public void addUpdateCount(long delta) {
        updateCountUpdater.addAndGet(this, delta);
    }

    /** 返回对象持有的 tableStats 映射，调用方取得的是同一个容器引用。 */
    public Map<String, WallSqlTableStat> getTableStats() {
        return tableStats;
    }

    /** 返回对象持有的 functionStats 映射，调用方取得的是同一个容器引用。 */
    public Map<String, WallSqlFunctionStat> getFunctionStats() {
        return functionStats;
    }

    /** 返回对象持有的 violations 集合，调用方取得的是同一个容器引用。 */
    public List<Violation> getViolations() {
        return violations;
    }

    /** 读取 WallSqlStat 上保存的 syntaxError 标志。 */
    public boolean isSyntaxError() {
        return syntaxError;
    }

    public WallSqlStatValue getStatValue(boolean reset) {
        final WallSqlStatValue statValue = new WallSqlStatValue();

        statValue.setExecuteCount(get(this, executeCountUpdater, reset));
        statValue.setExecuteErrorCount(get(this, executeErrorCountUpdater, reset));
        statValue.setFetchRowCount(get(this, fetchRowCountUpdater, reset));
        statValue.setUpdateCount(get(this, updateCountUpdater, reset));
        statValue.setSyntaxError(this.syntaxError);
        statValue.setSqlSample(sample);
        if (violations.size() > 0) {
            String violationMessage = violations.get(0).getMessage();
            statValue.setViolationMessage(violationMessage);
        }

        return statValue;
    }
}
