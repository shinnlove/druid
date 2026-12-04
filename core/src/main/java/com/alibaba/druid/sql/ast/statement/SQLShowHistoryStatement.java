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

import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SHOW HISTORY 语句节点，保存表节点、tables、properties 等。 */
public class SQLShowHistoryStatement extends SQLStatementImpl implements SQLShowStatement {
    protected SQLExprTableSource table;
    private boolean tables;
    private List<SQLAssignItem> properties = new ArrayList<>();
    private List<SQLAssignItem> partitions = new ArrayList<>();

    public SQLShowHistoryStatement() {
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLShowHistoryStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    /** 将当前 SQLShowHistoryStatement 交给 SQLASTVisitor。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (table != null) {
                table.accept(visitor);
            }
        }
    }

    /** 读取 SQLShowHistoryStatement 上保存的 tables 标志。 */
    public boolean isTables() {
        return tables;
    }

    /** 将 tables 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setTables(boolean tables) {
        this.tables = tables;
    }

    /** 返回对象持有的 properties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getProperties() {
        return properties;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }
}
