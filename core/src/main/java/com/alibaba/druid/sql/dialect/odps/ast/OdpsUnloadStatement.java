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
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLExternalRecordFormat;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** odps 方言的 UNLOAD 语句节点，保存 serdeProperties、properties、分区清单等。 */
public class OdpsUnloadStatement extends SQLStatementImpl {
    protected final List<SQLAssignItem> serdeProperties = new ArrayList<SQLAssignItem>();
    protected final List<SQLAssignItem> properties = new ArrayList<SQLAssignItem>();
    private final List<SQLAssignItem> partitions = new ArrayList<SQLAssignItem>();
    protected SQLExpr location;
    protected SQLExternalRecordFormat rowFormat;
    protected SQLExpr storedAs;
    private SQLTableSource from;

    /** 构造时将 odps 方言传给父类作为解析或输出上下文。 */
    public OdpsUnloadStatement() {
        super(DbType.odps);
    }

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OdpsASTVisitor) visitor);
    }

    /** 将当前 OdpsUnloadStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问 FROM 子句中的数据来源、分区清单、location、rowFormat 等，最后回调 endVisit。 */
    protected void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, from);
            acceptChild(visitor, partitions);
            acceptChild(visitor, location);
            acceptChild(visitor, rowFormat);
            acceptChild(visitor, storedAs);
            acceptChild(visitor, properties);
        }
        visitor.endVisit(this);
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLTableSource 子结构。 */
    public SQLTableSource getFrom() {
        return from;
    }

    /** 复用同名重载，实际传入  new SQLExprTableSource(x)。 */
    public void setFrom(SQLName x) {
        setFrom(
                new SQLExprTableSource(x));
    }

    /** 设置 FROM 子句中的数据来源，并把传入子节点的父引用指向当前 OdpsUnloadStatement，使其能回溯所属语法结构。 */
    public void setFrom(SQLTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.from = x;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }

    /** 取得 location 对应的 SQLExpr 子结构。 */
    public SQLExpr getLocation() {
        return location;
    }

    /** 把传入的 SQLExpr 直接保存为 location。 */
    public void setLocation(SQLExpr location) {
        this.location = location;
    }

    /** 取得 rowFormat 对应的 SQLExternalRecordFormat 子结构。 */
    public SQLExternalRecordFormat getRowFormat() {
        return rowFormat;
    }

    /** 设置 rowFormat，并把传入子节点的父引用指向当前 OdpsUnloadStatement，使其能回溯所属语法结构。 */
    public void setRowFormat(SQLExternalRecordFormat x) {
        if (x != null) {
            x.setParent(this);
        }
        this.rowFormat = x;
    }

    /** 取得 storedAs 对应的 SQLExpr 子结构。 */
    public SQLExpr getStoredAs() {
        return storedAs;
    }

    /** 设置 storedAs，并把传入子节点的父引用指向当前 OdpsUnloadStatement，使其能回溯所属语法结构。 */
    public void setStoredAs(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.storedAs = x;
    }

    /** 返回对象持有的 serdeProperties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getSerdeProperties() {
        return serdeProperties;
    }

    /** 返回对象持有的 properties 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getProperties() {
        return properties;
    }
}
