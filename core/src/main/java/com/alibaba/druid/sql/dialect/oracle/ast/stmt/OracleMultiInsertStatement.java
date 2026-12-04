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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.ast.statement.SQLErrorLoggingClause;
import com.alibaba.druid.sql.ast.statement.SQLInsertInto;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObject;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.ast.clause.OracleReturningClause;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 MULTI INSERT 语句节点，保存子查询、选项、entries 等。 */
public class OracleMultiInsertStatement extends OracleStatementImpl {
    /** 列举 oracle 方言节点的 Option 取值，包括 ALL、FIRST。 */
    public static enum Option {
        ALL, FIRST
    }

    private SQLSelect subQuery;
    private Option option;
    private List<Entry> entries = new ArrayList<Entry>();
    private List<SQLHint> hints = new ArrayList<SQLHint>(1);

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLHint> hints) {
        this.hints = hints;
    }

    /** 返回对象持有的 entries 集合，调用方取得的是同一个容器引用。 */
    public List<Entry> getEntries() {
        return entries;
    }

    /** 追加 entry，并把传入子节点的父引用指向当前 OracleMultiInsertStatement，使其能回溯所属语法结构。 */
    public void addEntry(Entry entry) {
        if (entry != null) {
            entry.setParent(this);
        }
        this.entries.add(entry);
    }

    /** 读取选项，结果来自当前对象的 option 字段。 */
    public Option getOption() {
        return option;
    }

    /** 更新选项，后续读取使用当前字段 option。 */
    public void setOption(Option option) {
        this.option = option;
    }

    /** 取得子查询对应的 SQLSelect 子结构。 */
    public SQLSelect getSubQuery() {
        return subQuery;
    }

    /** 把传入的 SQLSelect 直接保存为子查询。 */
    public void setSubQuery(SQLSelect subQuery) {
        this.subQuery = subQuery;
    }

    /** 将当前 OracleMultiInsertStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问 entries、子查询，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.entries);
            acceptChild(visitor, this.subQuery);
        }
        visitor.endVisit(this);
    }

    /** oracle 方言语法树中的 Entry 契约，用作语法节点的类型标记。 */
    public static interface Entry extends OracleSQLObject {
    }

    /** oracle 方言的 CONDITIONAL INSERT 语法节点，保存子项列表、elseItem。 */
    public static class ConditionalInsertClause extends OracleSQLObjectImpl implements Entry {
        private List<ConditionalInsertClauseItem> items = new ArrayList<ConditionalInsertClauseItem>();
        private InsertIntoClause elseItem;

        /** 取得 elseItem 的 InsertIntoClause 表示，供解析后的节点读取使用。 */
        public InsertIntoClause getElseItem() {
            return elseItem;
        }

        /** 用传入的 InsertIntoClause 替换当前 ElseItem 属性引用。 */
        public void setElseItem(InsertIntoClause elseItem) {
            this.elseItem = elseItem;
        }

        /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
        public List<ConditionalInsertClauseItem> getItems() {
            return items;
        }

        /** 追加子项，并把传入子节点的父引用指向当前 ConditionalInsertClause，使其能回溯所属语法结构。 */
        public void addItem(ConditionalInsertClauseItem item) {
            if (item != null) {
                item.setParent(this);
            }
            this.items.add(item);
        }

        /** 将当前 ConditionalInsertClause 交给 OracleASTVisitor。访问器要求继续时，依次访问子项列表、elseItem，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, items);
                acceptChild(visitor, elseItem);
            }
            visitor.endVisit(this);
        }

    }

    /** oracle 方言的 CONDITIONAL INSERT CLAUSE ITEM 语法节点，保存 WHEN 条件、THEN 分支。 */
    public static class ConditionalInsertClauseItem extends OracleSQLObjectImpl {
        private SQLExpr when;
        private InsertIntoClause then;

        /** 取得 WHEN 条件对应的 SQLExpr 子结构。 */
        public SQLExpr getWhen() {
            return when;
        }

        /** 把传入的 SQLExpr 直接保存为 WHEN 条件。 */
        public void setWhen(SQLExpr when) {
            this.when = when;
        }

        /** 读取 THEN 分支，结果来自当前对象的 then 字段。 */
        public InsertIntoClause getThen() {
            return then;
        }

        /** 更新 THEN 分支，后续读取使用当前字段 then。 */
        public void setThen(InsertIntoClause then) {
            this.then = then;
        }

        /** 将当前 ConditionalInsertClauseItem 交给 OracleASTVisitor。访问器要求继续时，依次访问 WHEN 条件、THEN 分支，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, when);
                acceptChild(visitor, then);
            }
            visitor.endVisit(this);
        }

    }

    /** oracle 方言的 INSERT INTO 语法节点，保存 returning、errorLogging。 */
    public static class InsertIntoClause extends SQLInsertInto implements OracleSQLObject, Entry {
        private OracleReturningClause returning;
        private SQLErrorLoggingClause errorLogging;

        public InsertIntoClause() {
        }

        /** 取得 returning 对应的 OracleReturningClause 子结构。 */
        public OracleReturningClause getReturning() {
            return returning;
        }

        /** 把传入的 OracleReturningClause 直接保存为 returning。 */
        public void setReturning(OracleReturningClause returning) {
            this.returning = returning;
        }

        /** 取得 errorLogging 对应的 SQLErrorLoggingClause 子结构。 */
        public SQLErrorLoggingClause getErrorLogging() {
            return errorLogging;
        }

        /** 把传入的 SQLErrorLoggingClause 直接保存为 errorLogging。 */
        public void setErrorLogging(SQLErrorLoggingClause errorLogging) {
            this.errorLogging = errorLogging;
        }

        /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
        @Override
        protected void accept0(SQLASTVisitor visitor) {
            this.accept0((OracleASTVisitor) visitor);
        }

        /** 将当前 InsertIntoClause 交给 OracleASTVisitor。访问器要求继续时，依次访问表来源、列清单、valuesList 列表、查询主体等，最后回调 endVisit。 */
        @Override
        public void accept0(OracleASTVisitor visitor) {
            if (visitor.visit(this)) {
                this.acceptChild(visitor, tableSource);
                this.acceptChild(visitor, columns);
                this.acceptChild(visitor, valuesList);
                this.acceptChild(visitor, query);
                this.acceptChild(visitor, returning);
                this.acceptChild(visitor, errorLogging);
            }

            visitor.endVisit(this);
        }

        /** 将当前节点内容复制到目标对象，returning、errorLogging 使用各自的 clone 复制。 */
        public void cloneTo(InsertIntoClause x) {
            super.cloneTo(x);
            if (returning != null) {
                x.setReturning(returning.clone());
            }
            if (errorLogging != null) {
                x.setErrorLogging(errorLogging.clone());
            }
        }

        /** 新建 InsertIntoClause，交给 cloneTo 复制节点内容后返回。 */
        public InsertIntoClause clone() {
            InsertIntoClause x = new InsertIntoClause();
            cloneTo(x);
            return x;
        }
    }
}
