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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLQueryExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 REPLACE 语句节点，保存 lowPriority、delayed、表来源等。 */
public class SQLReplaceStatement extends SQLStatementImpl {
    protected boolean lowPriority;
    protected boolean delayed;

    protected SQLExprTableSource tableSource;
    protected final List<SQLExpr> columns = new ArrayList<SQLExpr>();
    protected List<SQLInsertStatement.ValuesClause> valuesList = new ArrayList<SQLInsertStatement.ValuesClause>();
    protected SQLQueryExpr query;

    protected List<SQLCommentHint> hints;
    protected List<SQLAssignItem> partitions;

    public SQLName getTableName() {
        if (tableSource == null) {
            return null;
        }

        return (SQLName) tableSource.getExpr();
    }

    /** 由 this.setTableSource 完成当前操作。 */
    public void setTableName(SQLName tableName) {
        this.setTableSource(new SQLExprTableSource(tableName));
    }

    /** 取得表来源对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableSource() {
        return tableSource;
    }

    /** 设置表来源，并把传入子节点的父引用指向当前 SQLReplaceStatement，使其能回溯所属语法结构。 */
    public void setTableSource(SQLExprTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSource = tableSource;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLReplaceStatement，使其能回溯所属语法结构。 */
    public void addColumn(SQLExpr column) {
        if (column != null) {
            column.setParent(this);
        }
        this.columns.add(column);
    }

    /** 读取 SQLReplaceStatement 上保存的 lowPriority 标志。 */
    public boolean isLowPriority() {
        return lowPriority;
    }

    /** 更新 lowPriority，同一字段也在 clone 中使用。 */
    public void setLowPriority(boolean lowPriority) {
        this.lowPriority = lowPriority;
    }

    /** 读取 SQLReplaceStatement 上保存的 delayed 标志。 */
    public boolean isDelayed() {
        return delayed;
    }

    /** 更新 delayed，同一字段也在 clone 中使用。 */
    public void setDelayed(boolean delayed) {
        this.delayed = delayed;
    }

    /** 取得查询主体对应的 SQLQueryExpr 子结构。 */
    public SQLQueryExpr getQuery() {
        return query;
    }

    /** 设置查询主体，并把传入子节点的父引用指向当前 SQLReplaceStatement，使其能回溯所属语法结构。 */
    public void setQuery(SQLQueryExpr query) {
        if (query != null) {
            query.setParent(this);
        }
        this.query = query;
    }

    /** 返回对象持有的 valuesList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLInsertStatement.ValuesClause> getValuesList() {
        return valuesList;
    }

    /** 构造 SQLReplaceStatement 的副本，h、表来源、clause 等使用各自的 clone 复制。 */
    @Override
    public SQLStatement clone() {
        SQLReplaceStatement x = new SQLReplaceStatement();
        x.setDbType(this.dbType);

        if (headHints != null) {
            for (SQLCommentHint h : headHints) {
                SQLCommentHint clone = h.clone();
                clone.setParent(x);
                x.headHints.add(clone);
            }
        }

        if (hints != null && !hints.isEmpty()) {
            for (SQLCommentHint h : hints) {
                SQLCommentHint clone = h.clone();
                clone.setParent(x);
                x.getHints().add(clone);
            }
        }

        x.lowPriority = this.lowPriority;
        x.delayed = this.delayed;

        if (this.tableSource != null) {
            x.tableSource = this.tableSource.clone();
        }

        for (SQLInsertStatement.ValuesClause clause : valuesList) {
            x.getValuesList().add(clause.clone());
        }

        for (SQLExpr column : columns) {
            x.addColumn(column.clone());
        }

        if (query != null) {
            x.query = this.query.clone();
        }

        if (partitions != null) {
            for (SQLAssignItem partition : partitions) {
                x.addPartition(partition.clone());
            }
        }

        return x;
    }

    /** 将当前 SQLReplaceStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表来源、列清单、valuesList 列表、查询主体，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSource);
            acceptChild(visitor, columns);
            acceptChild(visitor, valuesList);
            acceptChild(visitor, query);
        }
        visitor.endVisit(this);
    }

    public int getHintsSize() {
        if (hints == null) {
            return 0;
        }

        return hints.size();
    }

    public List<SQLCommentHint> getHints() {
        if (hints == null) {
            hints = new ArrayList<SQLCommentHint>(2);
        }
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLReplaceStatement，使其能回溯所属语法结构。 */
    public void addPartition(SQLAssignItem partition) {
        if (partition != null) {
            partition.setParent(this);
        }

        if (partitions == null) {
            partitions = new ArrayList<SQLAssignItem>();
        }

        this.partitions.add(partition);
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }
}
