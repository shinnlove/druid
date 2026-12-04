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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 WITH SUBQUERY 语法节点，保存 recursive、entries。 */
public class SQLWithSubqueryClause extends SQLObjectImpl {
    private Boolean recursive;
    private final List<Entry> entries = new ArrayList<Entry>();

    /** 将当前节点内容复制到目标对象，entry 使用各自的 clone 复制。 */
    protected void cloneTo(SQLWithSubqueryClause x) {
        super.cloneTo(x);
        x.recursive = recursive;

        for (Entry entry : entries) {
            Entry entry2 = entry.clone();
            entry2.setParent(x);
            x.entries.add(entry2);
        }
    }

    /** 新建 SQLWithSubqueryClause，交给 cloneTo 复制节点内容后返回。 */
    public SQLWithSubqueryClause clone() {
        SQLWithSubqueryClause x = new SQLWithSubqueryClause();
        cloneTo(x);
        return x;
    }

    /** 返回对象持有的 entries 集合，调用方取得的是同一个容器引用。 */
    public List<Entry> getEntries() {
        return entries;
    }

    public Entry findEntry(String alias) {
        if (alias == null) {
            return null;
        }
        for (Entry entry : entries) {
            if (alias.equals(entry.getAlias())) {
                return entry;
            }
        }
        return null;
    }

    /** 追加 entry，并把传入子节点的父引用指向当前 SQLWithSubqueryClause，使其能回溯所属语法结构。 */
    public void addEntry(Entry entry) {
        if (entry != null) {
            entry.setParent(this);
        }
        this.entries.add(entry);
    }

    /** 读取 SQLWithSubqueryClause 上保存的 recursive 标志。 */
    public Boolean getRecursive() {
        return recursive;
    }

    /** 将 recursive 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRecursive(Boolean recursive) {
        this.recursive = recursive;
    }

    /** 将当前 SQLWithSubqueryClause 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (int i = 0; i < entries.size(); i++) {
                Entry entry = entries.get(i);
                if (entry != null) {
                    entry.accept(visitor);
                }
            }
        }
        visitor.endVisit(this);
    }

    /** 通用 SQL 的 ENTRY 语法节点，保存列清单、子查询、returningStatement 等。 */
    public static class Entry extends SQLTableSourceImpl implements SQLReplaceable {
        protected final List<SQLName> columns = new ArrayList<SQLName>();
        protected SQLSelect subQuery;
        protected SQLStatement returningStatement;
        protected SQLExpr expr;
        protected boolean prefixAlias;
        // PostgreSQL CTE materialization hint: TRUE = MATERIALIZED, FALSE = NOT MATERIALIZED, null = unspecified
        protected Boolean materialized;

        public Entry() {
        }

        public Entry(String alias, SQLSelect select) {
            this.setAlias(alias);
            this.setSubQuery(select);
        }

        public Entry(String alias, SQLExpr expr) {
            this.setAlias(alias);
            this.setExpr(expr);
        }

        /** 将当前节点内容复制到目标对象，列节点、子查询、returningStatement 使用各自的 clone 复制。 */
        public void cloneTo(Entry x) {
            for (SQLName column : columns) {
                SQLName column2 = column.clone();
                column2.setParent(x);
                x.columns.add(column2);
            }

            if (subQuery != null) {
                x.setSubQuery(subQuery.clone());
            }

            if (returningStatement != null) {
                setReturningStatement(returningStatement.clone());
            }

            x.alias = alias;
            x.expr = expr;
            x.prefixAlias = prefixAlias;
            x.materialized = materialized;
        }

        /** 读取 Entry 上保存的 materialized 标志。 */
        public Boolean getMaterialized() {
            return materialized;
        }

        /** 将 materialized 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setMaterialized(Boolean materialized) {
            this.materialized = materialized;
        }

        public SQLObject resolveColumn(long columnNameHash) {
            if (subQuery != null) {
                SQLSelectQueryBlock queryBlock = subQuery.getQueryBlock();
                if (queryBlock != null) {
                    return queryBlock.findSelectItem(columnNameHash);
                }
            }
            return null;
        }

        /** 按原子节点引用定位可替换项，可更新 flashback、父节点。 */
        @Override
        public boolean replace(SQLExpr expr, SQLExpr target) {
            if (flashback == expr) {
                setFlashback(target);
                return true;
            }

            for (int i = 0; i < columns.size(); i++) {
                if (columns.get(i) == expr) {
                    target.setParent(this);
                    columns.set(i, (SQLName) expr);
                    return true;
                }
            }
            return false;
        }

        /** 新建 Entry，交给 cloneTo 复制节点内容后返回。 */
        public Entry clone() {
            Entry x = new Entry();
            cloneTo(x);
            return x;
        }

        /** 取得表达式对应的 SQLExpr 子结构。 */
        public SQLExpr getExpr() {
            return expr;
        }

        /** 把传入的 SQLExpr 直接保存为表达式。 */
        public void setExpr(SQLExpr expr) {
            this.expr = expr;
        }

        /** 将当前 Entry 交给 SQLASTVisitor，最后回调 endVisit。 */
        @Override
        protected void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                for (int i = 0; i < columns.size(); i++) {
                    SQLExpr column = columns.get(i);
                    if (column != null) {
                        column.accept(visitor);
                    }
                }

                if (subQuery != null) {
                    subQuery.accept(visitor);
                }

                if (returningStatement != null) {
                    returningStatement.accept(visitor);
                }

                if (expr != null) {
                    expr.accept(visitor);
                }
            }
            visitor.endVisit(this);
        }

        /** 取得子查询对应的 SQLSelect 子结构。 */
        public SQLSelect getSubQuery() {
            return subQuery;
        }

        /** 设置子查询，并把传入子节点的父引用指向当前 Entry，使其能回溯所属语法结构。 */
        public void setSubQuery(SQLSelect subQuery) {
            if (subQuery != null) {
                subQuery.setParent(this);
            }
            this.subQuery = subQuery;
        }

        /** 取得 returningStatement 对应的 SQLStatement 子结构。 */
        public SQLStatement getReturningStatement() {
            return returningStatement;
        }

        /** 设置 returningStatement，并把传入子节点的父引用指向当前 Entry，使其能回溯所属语法结构。 */
        public void setReturningStatement(SQLStatement returningStatement) {
            if (returningStatement != null) {
                returningStatement.setParent(this);
            }
            this.returningStatement = returningStatement;
        }

        /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
        public List<SQLName> getColumns() {
            return columns;
        }

        public SQLTableSource findTableSourceWithColumn(long columnNameHash, String columnName, int option) {
            for (SQLName column : columns) {
                if (column.nameHashCode64() == columnNameHash) {
                    return this;
                }
            }

            if (subQuery != null) {
                SQLSelectQueryBlock queryBlock = subQuery.getFirstQueryBlock();
                if (queryBlock != null) {
                    if (queryBlock.findSelectItem(columnNameHash) != null) {
                        return this;
                    }
                }
            }
            return null;
        }

        /** 读取 Entry 上保存的 prefixAlias 标志。 */
        public boolean isPrefixAlias() {
            return prefixAlias;
        }

        /** 将 prefixAlias 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setPrefixAlias(boolean prefixAlias) {
            this.prefixAlias = prefixAlias;
        }

        /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (o == null || getClass() != o.getClass()) {
                return false;
            }
            if (!super.equals(o)) {
                return false;
            }

            Entry entry = (Entry) o;

            if (!columns.equals(entry.columns)) {
                return false;
            }
            if (subQuery != null ? !subQuery.equals(entry.subQuery) : entry.subQuery != null) {
                return false;
            }
            return returningStatement != null ? returningStatement.equals(entry.returningStatement) : entry.returningStatement == null;
        }

        /** 按列清单、子查询、returningStatement 组合哈希值，供基于哈希的集合使用。 */
        @Override
        public int hashCode() {
            int result = super.hashCode();
            result = 31 * result + (columns != null ? columns.hashCode() : 0);
            result = 31 * result + (subQuery != null ? subQuery.hashCode() : 0);
            result = 31 * result + (returningStatement != null ? returningStatement.hashCode() : 0);
            return result;
        }
    }

    public Entry findEntry(long alias_hash) {
        if (alias_hash == 0) {
            return null;
        }

        for (Entry entry : entries) {
            if (entry.aliasHashCode64() == alias_hash) {
                return entry;
            }
        }

        return null;
    }

    /** 比较节点时使用 recursive、entries。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLWithSubqueryClause that = (SQLWithSubqueryClause) o;

        if (recursive != null ? !recursive.equals(that.recursive) : that.recursive != null) {
            return false;
        }
        return entries.equals(that.entries);
    }

    /** 按 recursive、entries 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = recursive != null ? recursive.hashCode() : 0;
        result = 31 * result + entries.hashCode();
        return result;
    }
}
