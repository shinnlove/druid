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
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLLiteralExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER VIEW 语句节点，保存 force、子查询、IF NOT EXISTS 标志等。 */
public class SQLAlterViewStatement extends SQLStatementImpl implements SQLCreateStatement {
    private boolean force;
    // protected SQLName   name;
    protected SQLSelect subQuery;
    protected boolean ifNotExists;

    protected String algorithm;
    protected SQLName definer;
    protected String sqlSecurity;

    protected SQLExprTableSource tableSource;

    protected final List<SQLTableElement> columns = new ArrayList<>();
    protected final List<SQLAssignItem> options = new ArrayList<>();
    protected final List<SQLName> unsetOptions = new ArrayList<>();

    private boolean withCheckOption;
    private boolean withCascaded;
    private boolean withLocal;
    private boolean withReadOnly;

    private SQLLiteralExpr comment;

    public SQLAlterViewStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLAlterViewStatement(DbType dbType) {
        super(dbType);
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    public String computeName() {
        if (tableSource == null) {
            return null;
        }

        SQLExpr expr = tableSource.getExpr();
        if (expr instanceof SQLName) {
            String name = ((SQLName) expr).getSimpleName();
            return SQLUtils.normalize(name);
        }

        return null;
    }

    /** 根据运行时类型分别处理 SQLPropertyExpr，对应分支可在此方法中定位。 */
    public String getSchema() {
        SQLName name = getName();
        if (name == null) {
            return null;
        }

        if (name instanceof SQLPropertyExpr) {
            return ((SQLPropertyExpr) name).getOwnernName();
        }

        return null;
    }

    /** 本方法向 getSchema 等本类调用点返回 SQLName。 */
    public SQLName getName() {
        if (tableSource == null) {
            return null;
        }

        return (SQLName) tableSource.getExpr();
    }

    /** 由 this.setTableSource 完成当前操作。 */
    public void setName(SQLName name) {
        this.setTableSource(new SQLExprTableSource(name));
    }

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(name)。 */
    public void setName(String name) {
        this.setName(new SQLIdentifierExpr(name));
    }

    /** 取得表来源对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableSource() {
        return tableSource;
    }

    /** 设置表来源，并把传入子节点的父引用指向当前 SQLAlterViewStatement，使其能回溯所属语法结构。 */
    public void setTableSource(SQLExprTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSource = tableSource;
    }

    /** 读取 SQLAlterViewStatement 上保存的 withCheckOption 标志。 */
    public boolean isWithCheckOption() {
        return withCheckOption;
    }

    /** 将 withCheckOption 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithCheckOption(boolean withCheckOption) {
        this.withCheckOption = withCheckOption;
    }

    /** 读取 SQLAlterViewStatement 上保存的 withCascaded 标志。 */
    public boolean isWithCascaded() {
        return withCascaded;
    }

    /** 将 withCascaded 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithCascaded(boolean withCascaded) {
        this.withCascaded = withCascaded;
    }

    /** 读取 SQLAlterViewStatement 上保存的 withLocal 标志。 */
    public boolean isWithLocal() {
        return withLocal;
    }

    /** 将 withLocal 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithLocal(boolean withLocal) {
        this.withLocal = withLocal;
    }

    /** 读取 SQLAlterViewStatement 上保存的 withReadOnly 标志。 */
    public boolean isWithReadOnly() {
        return withReadOnly;
    }

    /** 将 withReadOnly 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithReadOnly(boolean withReadOnly) {
        this.withReadOnly = withReadOnly;
    }

    /** 取得子查询对应的 SQLSelect 子结构。 */
    public SQLSelect getSubQuery() {
        return subQuery;
    }

    /** 设置子查询，并把传入子节点的父引用指向当前 SQLAlterViewStatement，使其能回溯所属语法结构。 */
    public void setSubQuery(SQLSelect subQuery) {
        if (subQuery != null) {
            subQuery.setParent(this);
        }
        this.subQuery = subQuery;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLTableElement> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLAlterViewStatement，使其能回溯所属语法结构。 */
    public void addColumn(SQLTableElement column) {
        if (column != null) {
            column.setParent(this);
        }
        this.columns.add(column);
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 取得注释对应的 SQLLiteralExpr 子结构。 */
    public SQLLiteralExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLAlterViewStatement，使其能回溯所属语法结构。 */
    public void setComment(SQLLiteralExpr comment) {
        if (comment != null) {
            comment.setParent(this);
        }
        this.comment = comment;
    }

    /** 读取算法选项，结果来自当前对象的 algorithm 字段。 */
    public String getAlgorithm() {
        return algorithm;
    }

    /** 更新算法选项，后续读取使用当前字段 algorithm。 */
    public void setAlgorithm(String algorithm) {
        this.algorithm = algorithm;
    }

    /** 取得 definer 对应的 SQLName 子结构。 */
    public SQLName getDefiner() {
        return definer;
    }

    /** 设置 definer，并把传入子节点的父引用指向当前 SQLAlterViewStatement，使其能回溯所属语法结构。 */
    public void setDefiner(SQLName definer) {
        if (definer != null) {
            definer.setParent(this);
        }
        this.definer = definer;
    }

    public String getSqlSecurity() {
        return sqlSecurity;
    }

    /** 将 sqlSecurity 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setSqlSecurity(String sqlSecurity) {
        this.sqlSecurity = sqlSecurity;
    }

    /** 读取 SQLAlterViewStatement 上保存的 force 标志。 */
    public boolean isForce() {
        return force;
    }

    /** 将 force 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForce(boolean force) {
        this.force = force;
    }

    /** 将当前 SQLAlterViewStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表来源、列清单、注释、子查询，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.tableSource);
            acceptChild(visitor, this.columns);
            acceptChild(visitor, this.comment);
            acceptChild(visitor, this.subQuery);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表来源、列清单、注释、子查询，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (tableSource != null) {
            children.add(tableSource);
        }
        children.addAll(this.columns);
        if (comment != null) {
            children.add(comment);
        }
        if (subQuery != null) {
            children.add(subQuery);
        }
        return children;
    }

    /** 构造 SQLAlterViewStatement 的副本，子查询、definer、表来源等使用各自的 clone 复制。 */
    public SQLAlterViewStatement clone() {
        SQLAlterViewStatement x = new SQLAlterViewStatement();

        x.force = force;
        if (subQuery != null) {
            x.setSubQuery(subQuery.clone());
        }
        x.ifNotExists = ifNotExists;

        x.algorithm = algorithm;
        if (definer != null) {
            x.setDefiner(definer.clone());
        }
        x.sqlSecurity = sqlSecurity;
        if (tableSource != null) {
            x.setTableSource(tableSource.clone());
        }
        for (SQLTableElement column : columns) {
            SQLTableElement column2 = column.clone();
            column2.setParent(x);
            x.columns.add(column2);
        }
        x.withCheckOption = withCheckOption;
        x.withCascaded = withCascaded;
        x.withLocal = withLocal;
        x.withReadOnly = withReadOnly;

        if (comment != null) {
            x.setComment(comment.clone());
        }

        return x;
    }

    /** 返回 DDLObjectType.VIEW 这一固定标识。 */
    @Override
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.VIEW;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 返回对象持有的 unsetOptions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getUnsetOptions() {
        return unsetOptions;
    }
}
