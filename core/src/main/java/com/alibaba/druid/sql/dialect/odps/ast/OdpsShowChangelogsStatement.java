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
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** odps 方言的 SHOW CHANGELOGS 语句节点，保存表节点、tables、properties 等。 */
public class OdpsShowChangelogsStatement extends SQLStatementImpl {
    protected SQLExprTableSource table;
    private boolean tables;
    private List<SQLAssignItem> properties = new ArrayList<>();
    private List<SQLAssignItem> partitions = new ArrayList<>();
    private SQLExpr id;

    public OdpsShowChangelogsStatement() {
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 OdpsShowChangelogsStatement，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OdpsASTVisitor) visitor);
    }

    /** 将当前 OdpsShowChangelogsStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问表节点、properties、分区清单、id，最后回调 endVisit。 */
    public void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, table);
            acceptChild(visitor, properties);
            acceptChild(visitor, partitions);
            acceptChild(visitor, id);
        }
        visitor.endVisit(this);
    }

    /** 读取 OdpsShowChangelogsStatement 上保存的 tables 标志。 */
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

    /** 取得 id 对应的 SQLExpr 子结构。 */
    public SQLExpr getId() {
        return id;
    }

    /** 设置 id，并把传入子节点的父引用指向当前 OdpsShowChangelogsStatement，使其能回溯所属语法结构。 */
    public void setId(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.id = x;
    }
}
