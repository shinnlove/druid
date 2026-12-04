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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** odps 方言的 RESTORE 语句节点，保存 properties、分区清单、表节点等。 */
public class OdpsRestoreStatement
        extends OdpsStatementImpl implements SQLAlterStatement {
    private final List<SQLAssignItem> properties = new ArrayList<SQLAssignItem>();
    private final List<SQLAssignItem> partitions = new ArrayList<SQLAssignItem>();
    private SQLExprTableSource table;
    private SQLExpr to;

    private String alias;

    public OdpsRestoreStatement() {
        super.dbType = DbType.odps;
    }

    /** 将当前 OdpsRestoreStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问表节点，最后回调 endVisit。 */
    @Override
    protected void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, table);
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

    /** 返回对象持有的 properties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getProperties() {
        return properties;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }

    /** 取得 to 对应的 SQLExpr 子结构。 */
    public SQLExpr getTo() {
        return to;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 OdpsRestoreStatement，使其能回溯所属语法结构。 */
    public void setTo(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.to = x;
    }

    /** 读取别名，结果来自当前对象的 alias 字段。 */
    public String getAlias() {
        return alias;
    }

    /** 更新别名，后续读取使用当前字段 alias。 */
    public void setAlias(String alias) {
        this.alias = alias;
    }
}
