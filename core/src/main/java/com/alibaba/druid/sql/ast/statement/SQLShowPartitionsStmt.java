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
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SHOW PARTITIONS STMT 语法节点，保存表来源、分区定义、WHERE 筛选条件。 */
public class SQLShowPartitionsStmt extends SQLStatementImpl implements SQLShowStatement {
    private SQLExprTableSource tableSource;

    private List<SQLAssignItem> partition = new ArrayList<SQLAssignItem>();

    private SQLExpr where;

    /** 构造时将 odps 方言传给父类作为解析或输出上下文。 */
    public SQLShowPartitionsStmt() {
        super(DbType.odps);
    }

    /** 取得表来源对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableSource() {
        return tableSource;
    }

    public void setTableSource(SQLExpr table) {
        if (table == null) {
            return;
        }

        setTableSource(new SQLExprTableSource(table));
    }

    /** 把传入的 SQLExprTableSource 直接保存为表来源。 */
    public void setTableSource(SQLExprTableSource tableSource) {
        this.tableSource = tableSource;
    }

    /** 返回对象持有的 partition 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartition() {
        return partition;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 设置 WHERE 筛选条件，并把传入子节点的父引用指向当前 SQLShowPartitionsStmt，使其能回溯所属语法结构。 */
    public void setWhere(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.where = x;
    }

    /** 将当前 SQLShowPartitionsStmt 交给 SQLASTVisitor。访问器要求继续时，依次访问表来源、分区定义、WHERE 筛选条件，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSource);
            acceptChild(visitor, partition);
            acceptChild(visitor, where);
        }
        visitor.endVisit(this);
    }
}
