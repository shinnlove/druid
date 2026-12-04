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
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 DROP VIEW 语句节点，保存 tableSources、级联标志、restrict 等。 */
public class SQLDropViewStatement extends SQLStatementImpl implements SQLDropStatement {
    protected List<SQLExprTableSource> tableSources = new ArrayList<SQLExprTableSource>();

    protected boolean cascade;
    protected boolean restrict;
    protected boolean ifExists;

    public SQLDropViewStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLDropViewStatement(DbType dbType) {
        super(dbType);
    }

    /** 以 new SQLExprTableSource(name) 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLDropViewStatement(SQLName name) {
        this(new SQLExprTableSource(name));
    }

    public SQLDropViewStatement(SQLExprTableSource tableSource) {
        this.tableSources.add(tableSource);
    }

    /** 返回对象持有的 tableSources 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExprTableSource> getTableSources() {
        return tableSources;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLDropViewStatement，使其能回溯所属语法结构。 */
    public void addPartition(SQLExprTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSources.add(tableSource);
    }

    /** 由 this.addTableSource 完成当前操作。 */
    public void setName(SQLName name) {
        this.addTableSource(new SQLExprTableSource(name));
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(name)。 */
    public void addTableSource(SQLName name) {
        this.addTableSource(new SQLExprTableSource(name));
    }

    /** 通过 tableSources.add 更新内部集合，本次使用 tableSource。 */
    public void addTableSource(SQLExprTableSource tableSource) {
        tableSources.add(tableSource);
    }

    /** 读取级联标志，结果来自当前对象的 cascade 字段。 */
    public boolean isCascade() {
        return cascade;
    }

    /** 更新级联标志，后续读取使用当前字段 cascade。 */
    public void setCascade(boolean cascade) {
        this.cascade = cascade;
    }

    /** 将当前 SQLDropViewStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (int i = 0; i < tableSources.size(); i++) {
                SQLExprTableSource item = tableSources.get(i);
                if (item != null) {
                    item.accept(visitor);
                }
            }
        }
        visitor.endVisit(this);
    }

    /** 读取 SQLDropViewStatement 上保存的 restrict 标志。 */
    public boolean isRestrict() {
        return restrict;
    }

    /** 将 restrict 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRestrict(boolean restrict) {
        this.restrict = restrict;
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 返回对象持有的 tableSources 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List getChildren() {
        return tableSources;
    }

    /** 返回 DDLObjectType.VIEW 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.VIEW;
    }
}
