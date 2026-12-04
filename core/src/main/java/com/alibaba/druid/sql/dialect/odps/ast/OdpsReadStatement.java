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
package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** odps 方言的 READ 语句节点，保存表节点、分区定义、列清单等。 */
public class OdpsReadStatement extends OdpsStatementImpl {
    private SQLExprTableSource table;
    private List<SQLAssignItem> partition = new ArrayList<SQLAssignItem>();
    private List<SQLName> columns = new ArrayList<SQLName>();
    private SQLExpr rowCount;

    /** 将当前 OdpsReadStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问表节点、列清单、分区定义、行数，最后回调 endVisit。 */
    @Override
    protected void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, table);
            this.acceptChild(visitor, columns);
            this.acceptChild(visitor, partition);
            this.acceptChild(visitor, rowCount);
        }
        visitor.endVisit(this);
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    public void setTable(SQLExprTableSource table) {
        if (table != null) {
            table.setParent(table);
        }
        this.table = table;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(table)。 */
    public void setTable(SQLName table) {
        this.setTable(new SQLExprTableSource(table));
    }

    /** 返回对象持有的 partition 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartition() {
        return partition;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 取得行数对应的 SQLExpr 子结构。 */
    public SQLExpr getRowCount() {
        return rowCount;
    }

    /** 把传入的 SQLExpr 直接保存为行数。 */
    public void setRowCount(SQLExpr rowCount) {
        this.rowCount = rowCount;
    }

}
