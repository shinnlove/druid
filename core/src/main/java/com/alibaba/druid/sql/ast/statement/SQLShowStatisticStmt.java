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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 SHOW STATISTIC STMT 语法节点，保存表来源、full、分区清单等。 */
public class SQLShowStatisticStmt extends SQLStatementImpl implements SQLShowStatement {
    private SQLExprTableSource tableSource;
    private boolean full;
    private final List<SQLAssignItem> partitions = new ArrayList<SQLAssignItem>(4);
    private final List<SQLName> columns = new ArrayList<>();

    /** 构造时将 odps 方言传给父类作为解析或输出上下文。 */
    public SQLShowStatisticStmt() {
        super(DbType.odps);
    }

    /** 取得表来源对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableSource() {
        return tableSource;
    }

    /** 把传入的 SQLExprTableSource 直接保存为表来源。 */
    public void setTableSource(SQLExprTableSource tableSource) {
        this.tableSource = tableSource;
    }

    /** 将当前 SQLShowStatisticStmt 交给 SQLASTVisitor。访问器要求继续时，依次访问表来源，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSource);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表来源，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.tableSource);
    }

    /** 读取 SQLShowStatisticStmt 上保存的 full 标志。 */
    public boolean isFull() {
        return full;
    }

    /** 将 full 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFull(boolean full) {
        this.full = full;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLShowStatisticStmt，使其能回溯所属语法结构。 */
    public void addPartition(SQLAssignItem partition) {
        if (partition != null) {
            partition.setParent(this);
        }
        this.partitions.add(partition);
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }
}
