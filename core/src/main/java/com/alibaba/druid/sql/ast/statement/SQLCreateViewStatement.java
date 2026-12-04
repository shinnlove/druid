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
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 CREATE VIEW 语句节点，保存 orReplace、force、临时对象标志等。 */
public class SQLCreateViewStatement extends SQLStatementImpl implements SQLCreateStatement {
    private boolean orReplace;
    private boolean force;
    private boolean temporary;
    // protected SQLName   name;
    protected SQLSelect subQuery;
    protected boolean ifNotExists;

    protected String algorithm;
    protected SQLName definer;
    protected String sqlSecurity;

    protected SQLExprTableSource tableSource;

    protected final List<SQLTableElement> columns = new ArrayList<SQLTableElement>();

    private boolean withCheckOption;
    private boolean withCascaded;
    private boolean withLocal;
    private boolean withReadOnly;
    private boolean global;

    private SQLLiteralExpr comment;

    private SQLVariantRefExpr returns; // odps
    private SQLTableDataType returnsDataType; // odps

    // clickhouse
    protected boolean onCluster;
    private SQLName to;

    // bigquery
    protected List<SQLAssignItem> options = new ArrayList<>();

    private SQLBlockStatement script;

    public SQLCreateViewStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLCreateViewStatement(DbType dbType) {
        super(dbType);
    }

    /** 读取全局标志，结果来自当前对象的 global 字段。 */
    public boolean isGlobal() {
        return global;
    }

    /** 更新全局标志，后续读取使用当前字段 global。 */
    public void setGlobal(boolean global) {
        this.global = global;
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

    /** 读取 SQLCreateViewStatement 上保存的 orReplace 标志。 */
    public boolean isOrReplace() {
        return orReplace;
    }

    /** 将 orReplace 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrReplace(boolean orReplace) {
        this.orReplace = orReplace;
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

    /** 设置表来源，并把传入子节点的父引用指向当前 SQLCreateViewStatement，使其能回溯所属语法结构。 */
    public void setTableSource(SQLExprTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSource = tableSource;
    }

    /** 读取 SQLCreateViewStatement 上保存的 withCheckOption 标志。 */
    public boolean isWithCheckOption() {
        return withCheckOption;
    }

    /** 将 withCheckOption 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithCheckOption(boolean withCheckOption) {
        this.withCheckOption = withCheckOption;
    }

    /** 读取 SQLCreateViewStatement 上保存的 withCascaded 标志。 */
    public boolean isWithCascaded() {
        return withCascaded;
    }

    /** 将 withCascaded 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithCascaded(boolean withCascaded) {
        this.withCascaded = withCascaded;
    }

    /** 读取 SQLCreateViewStatement 上保存的 withLocal 标志。 */
    public boolean isWithLocal() {
        return withLocal;
    }

    /** 将 withLocal 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithLocal(boolean withLocal) {
        this.withLocal = withLocal;
    }

    /** 读取 SQLCreateViewStatement 上保存的 withReadOnly 标志。 */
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

    /** 设置子查询，并把传入子节点的父引用指向当前 SQLCreateViewStatement，使其能回溯所属语法结构。 */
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

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLCreateViewStatement，使其能回溯所属语法结构。 */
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

    /** 设置注释，并把传入子节点的父引用指向当前 SQLCreateViewStatement，使其能回溯所属语法结构。 */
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

    /** 设置 definer，并把传入子节点的父引用指向当前 SQLCreateViewStatement，使其能回溯所属语法结构。 */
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

    /** 读取 SQLCreateViewStatement 上保存的 force 标志。 */
    public boolean isForce() {
        return force;
    }

    /** 将 force 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForce(boolean force) {
        this.force = force;
    }

    /** 读取临时对象标志，结果来自当前对象的 temporary 字段。 */
    public boolean isTemporary() {
        return temporary;
    }

    /** 更新临时对象标志，后续读取使用当前字段 temporary。 */
    public void setTemporary(boolean temporary) {
        this.temporary = temporary;
    }

    /** 将当前 SQLCreateViewStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (tableSource != null) {
                tableSource.accept(visitor);
            }

            for (int i = 0; i < columns.size(); i++) {
                final SQLTableElement column = columns.get(i);
                if (column != null) {
                    column.accept(visitor);
                }
            }

            if (comment != null) {
                comment.accept(visitor);
            }

            if (subQuery != null) {
                subQuery.accept(visitor);
            }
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

    /** 列举通用 SQL 节点的 Level 取值，包括 CASCADED、LOCAL。 */
    public static enum Level {
        CASCADED, LOCAL
    }

    /** 通用 SQL 的 COLUMN 语法节点，保存表达式、注释。 */
    public static class Column extends SQLObjectImpl {
        private SQLExpr expr;
        private SQLCharExpr comment;

        /** 取得表达式对应的 SQLExpr 子结构。 */
        public SQLExpr getExpr() {
            return expr;
        }

        /** 设置表达式，并把传入子节点的父引用指向当前 Column，使其能回溯所属语法结构。 */
        public void setExpr(SQLExpr expr) {
            if (expr != null) {
                expr.setParent(this);
            }
            this.expr = expr;
        }

        /** 取得注释对应的 SQLCharExpr 子结构。 */
        public SQLCharExpr getComment() {
            return comment;
        }

        /** 设置注释，并把传入子节点的父引用指向当前 Column，使其能回溯所属语法结构。 */
        public void setComment(SQLCharExpr comment) {
            if (comment != null) {
                comment.setParent(this);
            }
            this.comment = comment;
        }

        /** 将当前 Column 交给 SQLASTVisitor。访问器要求继续时，依次访问表达式、注释。 */
        @Override
        protected void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, expr);
                acceptChild(visitor, comment);
            }
        }
    }

    /** 读取 SQLCreateViewStatement 上保存的 onCluster 标志。 */
    public boolean isOnCluster() {
        return onCluster;
    }

    /** 将 onCluster 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnCluster(boolean onCluster) {
        this.onCluster = onCluster;
    }

    /** 取得 to 对应的 SQLName 子结构。 */
    public SQLName getTo() {
        return to;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 SQLCreateViewStatement，使其能回溯所属语法结构。 */
    public void setTo(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.to = x;
    }

    /** 取得返回类型对应的 SQLVariantRefExpr 子结构。 */
    public SQLVariantRefExpr getReturns() {
        return returns;
    }

    /** 设置返回类型，并把传入子节点的父引用指向当前 SQLCreateViewStatement，使其能回溯所属语法结构。 */
    public void setReturns(SQLVariantRefExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.returns = x;
    }

    /** 取得 returnsDataType 对应的 SQLTableDataType 子结构。 */
    public SQLTableDataType getReturnsDataType() {
        return returnsDataType;
    }

    /** 设置 returnsDataType，并把传入子节点的父引用指向当前 SQLCreateViewStatement，使其能回溯所属语法结构。 */
    public void
    setReturnsDataType(SQLTableDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.returnsDataType = x;
    }

    /** 取得 script 对应的 SQLBlockStatement 子结构。 */
    public SQLBlockStatement getScript() {
        return script;
    }

    /** 设置 script，并把传入子节点的父引用指向当前 SQLCreateViewStatement，使其能回溯所属语法结构。 */
    public void setScript(SQLBlockStatement x) {
        if (x != null) {
            x.setParent(this);
        }
        this.script = x;
    }

    /** 返回 DDLObjectType.VIEW 这一固定标识。 */
    public DDLObjectType getDDLObjectType() {
        return DDLObjectType.VIEW;
    }

    /** 构造 SQLCreateViewStatement 的副本，子查询、definer、表来源等使用各自的 clone 复制。 */
    public SQLCreateViewStatement clone() {
        SQLCreateViewStatement x = new SQLCreateViewStatement();

        x.orReplace = orReplace;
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
        x.global = global;

        if (comment != null) {
            x.setComment(comment.clone());
        }

        x.onCluster = onCluster;
        if (x.to != null) {
            to = x.to.clone();
        }

        if (x.returns != null) {
            returns = x.returns.clone();
        }

        if (x.returnsDataType != null) {
            returnsDataType = x.returnsDataType.clone();
        }

        return x;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }
}
