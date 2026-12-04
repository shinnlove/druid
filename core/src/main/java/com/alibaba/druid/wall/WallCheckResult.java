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

import com.alibaba.druid.sql.ast.SQLStatement;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/** WallCheckResult 将语句列表、tableStats、violations、functionStats 等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class WallCheckResult {
    private final List<SQLStatement> statementList;
    private final Map<String, WallSqlTableStat> tableStats;

    private final List<Violation> violations;

    private final Map<String, WallSqlFunctionStat> functionStats;

    private final boolean syntaxError;

    private final WallSqlStat sqlStat;

    private String sql;

    private List<WallUpdateCheckItem> updateCheckItems;

    /** 以 null 委托给同类构造入口，复用其初始化逻辑。 */
    public WallCheckResult() {
        this(null);
    }

    /** 初始化 WallCheckResult，保存 SQL 统计对象。 */
    public WallCheckResult(WallSqlStat sqlStat, List<SQLStatement> stmtList) {
        if (sqlStat != null) {
            tableStats = sqlStat.getTableStats();
            violations = sqlStat.getViolations();
            functionStats = sqlStat.getFunctionStats();
            statementList = stmtList;
            syntaxError = sqlStat.isSyntaxError();
        } else {
            tableStats = Collections.emptyMap();
            violations = Collections.emptyList();
            functionStats = Collections.emptyMap();
            statementList = stmtList;
            syntaxError = false;
        }
        this.sqlStat = sqlStat;
    }

    /** 以 sqlStat, Collections.&lt;SQLStatement&gt;emptyList() 委托给同类构造入口，复用其初始化逻辑。 */
    public WallCheckResult(WallSqlStat sqlStat) {
        this(sqlStat, Collections.<SQLStatement>emptyList());
    }

    /** 初始化 WallCheckResult，保存 SQL 统计对象、tableStats、violations 等。 */
    public WallCheckResult(WallSqlStat sqlStat, List<Violation> violations, Map<String, WallSqlTableStat> tableStats,
                           Map<String, WallSqlFunctionStat> functionStats, List<SQLStatement> statementList,
                           boolean syntaxError) {
        this.sqlStat = sqlStat;
        this.tableStats = tableStats;
        this.violations = violations;
        this.functionStats = functionStats;
        this.statementList = statementList;
        this.syntaxError = syntaxError;
    }

    /** 读取 SQL 文本，结果来自当前对象的 sql 字段。 */
    public String getSql() {
        return sql;
    }

    /** 更新 SQL 文本，后续读取使用当前字段 sql。 */
    public void setSql(String sql) {
        this.sql = sql;
    }

    /** 返回对象持有的 violations 集合，调用方取得的是同一个容器引用。 */
    public List<Violation> getViolations() {
        return violations;
    }

    /** 返回对象持有的 statementList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLStatement> getStatementList() {
        return statementList;
    }

    /** 返回对象持有的 tableStats 映射，调用方取得的是同一个容器引用。 */
    public Map<String, WallSqlTableStat> getTableStats() {
        return tableStats;
    }

    /** 返回对象持有的 functionStats 映射，调用方取得的是同一个容器引用。 */
    public Map<String, WallSqlFunctionStat> getFunctionStats() {
        return functionStats;
    }

    /** 读取 WallCheckResult 上保存的 syntaxError 标志。 */
    public boolean isSyntaxError() {
        return syntaxError;
    }

    /** 读取 SQL 统计对象，结果来自当前对象的 sqlStat 字段。 */
    public WallSqlStat getSqlStat() {
        return sqlStat;
    }

    /** 返回对象持有的 updateCheckItems 集合，调用方取得的是同一个容器引用。 */
    public List<WallUpdateCheckItem> getUpdateCheckItems() {
        return updateCheckItems;
    }

    /** 将 updateCheckItems 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setUpdateCheckItems(List<WallUpdateCheckItem> updateCheckItems) {
        this.updateCheckItems = updateCheckItems;
    }
}
