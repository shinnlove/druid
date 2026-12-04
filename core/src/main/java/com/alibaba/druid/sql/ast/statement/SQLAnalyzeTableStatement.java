/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ANALYZE TABLE 语句节点，保存 tableSources、分区定义、forColums 等。 */
public class SQLAnalyzeTableStatement extends SQLStatementImpl {
    protected final List<SQLExprTableSource> tableSources = new ArrayList<SQLExprTableSource>();

    private SQLPartitionRef partition;
    private boolean forColums;
    private List<SQLName> columns = new ArrayList<>();
    private boolean cacheMetadata;
    private boolean noscan;
    private boolean computeStatistics;

    private SQLIdentifierExpr adbSchema; // for ADB
    private List<SQLIdentifierExpr> adbColumns = new ArrayList<SQLIdentifierExpr>(); // for ADB
    private List<SQLIdentifierExpr> adbColumnsGroup = new ArrayList<SQLIdentifierExpr>(); // for ADB
    private SQLExpr adbWhere; // for ADB

    public SQLAnalyzeTableStatement() {
    }

    /** 将当前 SQLAnalyzeTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 tableSources、分区定义、列清单、adbSchema 等，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, tableSources);
            this.acceptChild(visitor, partition);
            this.acceptChild(visitor, columns);
            this.acceptChild(visitor, adbSchema);
            this.acceptChild(visitor, adbColumns);
            this.acceptChild(visitor, adbColumnsGroup);
            this.acceptChild(visitor, adbWhere);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 tableSources 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExprTableSource> getTables() {
        return tableSources;
    }

    public SQLExprTableSource getTable() {
        if (tableSources.isEmpty()) {
            return null;
        }

        if (tableSources.size() == 1) {
            return tableSources.get(0);
        }

        throw new UnsupportedOperationException();
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLAnalyzeTableStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource table) {
        if (table != null) {
            table.setParent(this);
        }

        if (tableSources.isEmpty()) {
            if (table == null) {
                return;
            }

            tableSources.add(table);
            return;
        }

        if (tableSources.size() == 1) {
            if (table == null) {
                this.tableSources.remove(0);
            } else {
                tableSources.set(0, table);
            }
            return;
        }

        throw new UnsupportedOperationException();
    }

    /** 取得 adbSchema 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getAdbSchema() {
        return adbSchema;
    }

    /** 把传入的 SQLIdentifierExpr 直接保存为 adbSchema。 */
    public void setAdbSchema(SQLIdentifierExpr adbSchema) {
        this.adbSchema = adbSchema;
    }

    /** 返回对象持有的 adbColumns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLIdentifierExpr> getAdbColumns() {
        return adbColumns;
    }

    /** 将 adbColumns 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setAdbColumns(List<SQLIdentifierExpr> adbColumns) {
        this.adbColumns = adbColumns;
    }

    /** 返回对象持有的 adbColumnsGroup 集合，调用方取得的是同一个容器引用。 */
    public List<SQLIdentifierExpr> getAdbColumnsGroup() {
        return adbColumnsGroup;
    }

    /** 将 adbColumnsGroup 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setAdbColumnsGroup(List<SQLIdentifierExpr> adbColumnsGroup) {
        this.adbColumnsGroup = adbColumnsGroup;
    }

    /** 取得 adbWhere 对应的 SQLExpr 子结构。 */
    public SQLExpr getAdbWhere() {
        return adbWhere;
    }

    /** 把传入的 SQLExpr 直接保存为 adbWhere。 */
    public void setAdbWhere(SQLExpr adbWhere) {
        this.adbWhere = adbWhere;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(table)。 */
    public void setTable(SQLName table) {
        this.setTable(new SQLExprTableSource(table));
    }

    /** 取得分区定义对应的 SQLPartitionRef 子结构。 */
    public SQLPartitionRef getPartition() {
        return partition;
    }

    /** 设置分区定义，并把传入子节点的父引用指向当前 SQLAnalyzeTableStatement，使其能回溯所属语法结构。 */
    public void setPartition(SQLPartitionRef x) {
        if (x != null) {
            x.setParent(this);
        }
        this.partition = x;
    }

    /** 读取 SQLAnalyzeTableStatement 上保存的 forColums 标志。 */
    public boolean isForColums() {
        return forColums;
    }

    /** 将 forColums 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForColums(boolean forColums) {
        this.forColums = forColums;
    }

    /** 读取 SQLAnalyzeTableStatement 上保存的 cacheMetadata 标志。 */
    public boolean isCacheMetadata() {
        return cacheMetadata;
    }

    /** 将 cacheMetadata 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCacheMetadata(boolean cacheMetadata) {
        this.cacheMetadata = cacheMetadata;
    }

    /** 读取 SQLAnalyzeTableStatement 上保存的 noscan 标志。 */
    public boolean isNoscan() {
        return noscan;
    }

    /** 将 noscan 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoscan(boolean noscan) {
        this.noscan = noscan;
    }

    /** 读取 SQLAnalyzeTableStatement 上保存的 computeStatistics 标志。 */
    public boolean isComputeStatistics() {
        return computeStatistics;
    }

    /** 将 computeStatistics 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setComputeStatistics(boolean computeStatistics) {
        this.computeStatistics = computeStatistics;
    }
}
