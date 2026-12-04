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
package com.alibaba.druid.sql.dialect.spark.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.ast.statement.SQLSelectQuery;
import com.alibaba.druid.sql.dialect.spark.visitor.SparkASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** spark 方言的 CACHE TABLE 语句节点，保存名称节点、查询主体、选项集合等。 */
public class SparkCacheTableStatement extends SQLStatementImpl implements SQLCreateStatement {
    private SQLName name;
    private SQLSelect query;
    protected List<SQLAssignItem> options = new ArrayList<SQLAssignItem>();
    private boolean lazy;
    private boolean as;

    public SparkCacheTableStatement() {
        this.dbType = DbType.spark;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SparkCacheTableStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得查询主体对应的 SQLSelect 子结构。 */
    public SQLSelect getQuery() {
        return query;
    }

    /** 复用同名重载，实际传入 new SQLSelect(query)。 */
    public void setQuery(SQLSelectQuery query) {
        this.setQuery(new SQLSelect(query));
    }

    /** 设置查询主体，并把传入子节点的父引用指向当前 SparkCacheTableStatement，使其能回溯所属语法结构。 */
    public void setQuery(SQLSelect query) {
        if (query != null) {
            query.setParent(this);
        }
        this.query = query;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 追加选项，并把传入子节点的父引用指向当前 SparkCacheTableStatement，使其能回溯所属语法结构。 */
    public void addOption(SQLAssignItem item) {
        item.setParent(this);
        this.options.add(item);
    }

    /** 追加选项，并把传入子节点的父引用指向当前 SparkCacheTableStatement，使其能回溯所属语法结构。 */
    public void addOption(String name, SQLExpr value) {
        SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr(name), value);
        assignItem.setParent(this);
        addOption(assignItem);
    }

    /** 读取 SparkCacheTableStatement 上保存的 lazy 标志。 */
    public boolean isLazy() {
        return lazy;
    }

    /** 将 lazy 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLazy(boolean lazy) {
        this.lazy = lazy;
    }

    /** 读取 SparkCacheTableStatement 上保存的 as 标志。 */
    public boolean isAs() {
        return as;
    }

    /** 将 as 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAs(boolean as) {
        this.as = as;
    }

    /** 将通用访问器分派到 SparkASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof SparkASTVisitor) {
            this.accept0((SparkASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 SparkCacheTableStatement 交给 SparkASTVisitor。访问器要求继续时，依次访问名称节点、查询主体，最后回调 endVisit。 */
    public void accept0(SparkASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, query);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露名称节点、查询主体，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (name != null) {
            children.add(name);
        }
        if (this.query != null) {
            children.add(query);
        }
        return children;
    }
}
