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
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** 通用 SQL 的 DROP TABLE 语句节点，保存提示列表、tableSources、purge 等。 */
public class SQLDropTableStatement extends SQLStatementImpl implements SQLDropStatement {
    private List<SQLCommentHint> hints;

    protected List<SQLExprTableSource> tableSources = new ArrayList<>();
    protected boolean purge;
    protected boolean cascade;
    protected boolean restrict;
    protected boolean ifExists;
    private boolean temporary;
    private boolean external;
    private boolean isDropPartition;
    private SQLExpr where;

    public SQLDropTableStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLDropTableStatement(DbType dbType) {
        super(dbType);
    }

    /** 以 new SQLExprTableSource(name), dbType 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLDropTableStatement(SQLName name, DbType dbType) {
        this(new SQLExprTableSource(name), dbType);
    }

    /** 以 name, null 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLDropTableStatement(SQLName name) {
        this(name, null);
    }

    /** 以 tableSource, null 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLDropTableStatement(SQLExprTableSource tableSource) {
        this(tableSource, null);
    }

    public SQLDropTableStatement(SQLExprTableSource tableSource, DbType dbType) {
        this(dbType);
        this.tableSources.add(tableSource);
    }

    /** 返回对象持有的 tableSources 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExprTableSource> getTableSources() {
        return tableSources;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLDropTableStatement，使其能回溯所属语法结构。 */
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

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(name)。 */
    public void addTableSource(String name) {
        this.addTableSource(new SQLIdentifierExpr(name));
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(name)。 */
    public void addTableSource(SQLName name) {
        this.addTableSource(new SQLExprTableSource(name));
    }

    /** 通过 tableSources.add 更新内部集合，本次使用 tableSource。 */
    public void addTableSource(SQLExprTableSource tableSource) {
        tableSources.add(tableSource);
    }

    /** 将当前 SQLDropTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 tableSources，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, tableSources);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 tableSources 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List getChildren() {
        return this.tableSources;
    }

    /** 读取 SQLDropTableStatement 上保存的 purge 标志。 */
    public boolean isPurge() {
        return purge;
    }

    /** 将 purge 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPurge(boolean purge) {
        this.purge = purge;
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 读取级联标志，结果来自当前对象的 cascade 字段。 */
    public boolean isCascade() {
        return cascade;
    }

    /** 更新级联标志，后续读取使用当前字段 cascade。 */
    public void setCascade(boolean cascade) {
        this.cascade = cascade;
    }

    /** 读取 SQLDropTableStatement 上保存的 restrict 标志。 */
    public boolean isRestrict() {
        return restrict;
    }

    /** 将 restrict 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRestrict(boolean restrict) {
        this.restrict = restrict;
    }

    /** 读取临时对象标志，结果来自当前对象的 temporary 字段。 */
    public boolean isTemporary() {
        return temporary;
    }

    /** 更新临时对象标志，后续读取使用当前字段 temporary。 */
    public void setTemporary(boolean temporary) {
        this.temporary = temporary;
    }

    /** 读取 SQLDropTableStatement 上保存的 external 标志。 */
    public boolean isExternal() {
        return external;
    }

    /** 将 external 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExternal(boolean external) {
        this.external = external;
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }

    /** 读取 SQLDropTableStatement 上保存的 isDropPartition 标志。 */
    public boolean isDropPartition() {
        return isDropPartition;
    }

    /** 将 isDropPartition 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDropPartition(boolean dropPartition) {
        isDropPartition = dropPartition;
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 设置 WHERE 筛选条件，并把传入子节点的父引用指向当前 SQLDropTableStatement，使其能回溯所属语法结构。 */
    public void setWhere(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.where = x;
    }

    /** 返回 DDLObjectType.TABLE 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.TABLE;
    }

    public SQLName getName() {
        if (tableSources.size() == 1) {
            SQLExprTableSource dataSource0 = tableSources.get(0);
            return dataSource0.getName();
        }
        return null;
    }

    /** 将当前节点内容复制到目标对象，WHERE 筛选条件使用各自的 clone 复制。 */
    protected void cloneTo(SQLDropTableStatement x) {
        if (hints != null) {
            x.hints = new ArrayList<>(hints);
        }
        tableSources.forEach(e -> x.addTableSource(e.clone()));
        x.purge = purge;
        x.cascade = cascade;
        x.restrict = restrict;
        x.ifExists = ifExists;
        x.temporary = temporary;
        x.external = external;
        x.isDropPartition = isDropPartition;
        if (where != null) {
            x.where = where.clone();
        }
    }

    /** 新建 SQLDropTableStatement，交给 cloneTo 复制节点内容后返回。 */
    public SQLDropTableStatement clone() {
        SQLDropTableStatement x = new SQLDropTableStatement();
        cloneTo(x);
        return x;
    }

    /** 比较节点时使用 purge、级联标志、restrict 等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLDropTableStatement that = (SQLDropTableStatement) o;
        return purge == that.purge
                && cascade == that.cascade
                && restrict == that.restrict
                && ifExists == that.ifExists
                && temporary == that.temporary
                && external == that.external
                && isDropPartition == that.isDropPartition
                && Objects.equals(hints, that.hints)
                && Objects.equals(tableSources, that.tableSources)
                && Objects.equals(where, that.where);
    }

    /** 按 Boolean 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = Objects.hashCode(hints);
        result = 31 * result + Objects.hashCode(tableSources);
        result = 31 * result + Boolean.hashCode(purge);
        result = 31 * result + Boolean.hashCode(cascade);
        result = 31 * result + Boolean.hashCode(restrict);
        result = 31 * result + Boolean.hashCode(ifExists);
        result = 31 * result + Boolean.hashCode(temporary);
        result = 31 * result + Boolean.hashCode(external);
        result = 31 * result + Boolean.hashCode(isDropPartition);
        result = 31 * result + Objects.hashCode(where);
        return result;
    }
}
