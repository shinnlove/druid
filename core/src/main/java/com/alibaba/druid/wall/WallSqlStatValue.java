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

import com.alibaba.druid.support.monitor.annotation.AggregateType;
import com.alibaba.druid.support.monitor.annotation.MField;
import com.alibaba.druid.support.monitor.annotation.MTable;

import java.util.LinkedHashMap;
import java.util.Map;

/** WallSqlStatValue 将 SQL 文本、SQL 哈希、sqlSample、sqlSampleHash 等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
@MTable(name = "druid_wall_sql")
public class WallSqlStatValue {
    private String sql;

    @MField(groupBy = true, aggregate = AggregateType.None, hashFor = "sql", hashForType = "sql")
    private long sqlHash;

    private String sqlSample;

    @MField(groupBy = true, aggregate = AggregateType.None, hashFor = "sqlSample", hashForType = "sqlSample")
    private long sqlSampleHash;

    @MField(aggregate = AggregateType.Sum)
    private long executeCount;

    @MField(aggregate = AggregateType.Sum)
    private long executeErrorCount;

    @MField(aggregate = AggregateType.Sum)
    private long fetchRowCount;

    @MField(aggregate = AggregateType.Sum)
    private long updateCount;

    @MField(aggregate = AggregateType.Last)
    private boolean syntaxError;

    @MField(aggregate = AggregateType.Last)
    private String violationMessage;

    public WallSqlStatValue() {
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

    public String getSqlSample() {
        return sqlSample;
    }

    /** 将 sqlSample 文本写入当前 WallSqlStatValue 实例。 */
    public void setSqlSample(String sqlSample) {
        this.sqlSample = sqlSample;
    }

    /** 读取 executeCount 计数，结果来自当前对象的 executeCount 字段。 */
    public long getExecuteCount() {
        return executeCount;
    }

    /** 更新 executeCount 计数，后续读取使用当前字段 executeCount。 */
    public void setExecuteCount(long executeCount) {
        this.executeCount = executeCount;
    }

    /** 读取实际读取行数，结果来自当前对象的 fetchRowCount 字段。 */
    public long getFetchRowCount() {
        return fetchRowCount;
    }

    /** 更新实际读取行数，后续读取使用当前字段 fetchRowCount。 */
    public void setFetchRowCount(long fetchRowCount) {
        this.fetchRowCount = fetchRowCount;
    }

    /** 读取更新行数，结果来自当前对象的 updateCount 字段。 */
    public long getUpdateCount() {
        return updateCount;
    }

    /** 更新更新行数，后续读取使用当前字段 updateCount。 */
    public void setUpdateCount(long updateCount) {
        this.updateCount = updateCount;
    }

    /** 读取 WallSqlStatValue 上保存的 syntaxError 标志。 */
    public boolean isSyntaxError() {
        return syntaxError;
    }

    /** 将 syntaxError 标志写入当前 WallSqlStatValue 实例。 */
    public void setSyntaxError(boolean syntaxError) {
        this.syntaxError = syntaxError;
    }

    public String getViolationMessage() {
        return violationMessage;
    }

    /** 将 violationMessage 文本写入当前 WallSqlStatValue 实例。 */
    public void setViolationMessage(String violationMessage) {
        this.violationMessage = violationMessage;
    }

    /** 读取执行错误数，结果来自当前对象的 executeErrorCount 字段。 */
    public long getExecuteErrorCount() {
        return executeErrorCount;
    }

    /** 更新执行错误数，后续读取使用当前字段 executeErrorCount。 */
    public void setExecuteErrorCount(long executeErrorCount) {
        this.executeErrorCount = executeErrorCount;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> sqlStatMap = new LinkedHashMap<String, Object>();
        sqlStatMap.put("sql", sql);
        if (!sql.equals(sqlSample)) {
            sqlStatMap.put("sample", sqlSample);
        }
        sqlStatMap.put("executeCount", getExecuteCount());

        if (executeErrorCount > 0) {
            sqlStatMap.put("executeErrorCount", executeErrorCount);
        }

        if (fetchRowCount > 0) {
            sqlStatMap.put("fetchRowCount", fetchRowCount);
        }

        if (updateCount > 0) {
            sqlStatMap.put("updateCount", updateCount);
        }

        if (violationMessage != null) {
            sqlStatMap.put("violationMessage", violationMessage);
        }

        return sqlStatMap;
    }
}
