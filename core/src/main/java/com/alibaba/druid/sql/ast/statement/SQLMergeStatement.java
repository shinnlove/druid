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

/** 通用 SQL 的 MERGE 语句节点，保存提示列表、INTO 目标、USING 子句等。 */
public class SQLMergeStatement extends SQLStatementImpl {
    private final List<SQLHint> hints = new ArrayList<>();

    private SQLTableSource into;
    private SQLTableSource using;
    private SQLExpr on;
    private List<When> whens = new ArrayList<>();
    private SQLErrorLoggingClause errorLoggingClause;

    /** 将当前 SQLMergeStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 INTO 目标、USING 子句、ON 条件、whens 等，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, into);
            acceptChild(visitor, using);
            acceptChild(visitor, on);
            acceptChild(visitor, whens);
            acceptChild(visitor, errorLoggingClause);
        }
        visitor.endVisit(this);
    }

    /** 由 into.getAlias 完成返回值计算。 */
    public String getAlias() {
        return into.getAlias();
    }

    /** 取得 INTO 目标对应的 SQLTableSource 子结构。 */
    public SQLTableSource getInto() {
        return into;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(into)。 */
    public void setInto(SQLName into) {
        this.setInto(new SQLExprTableSource(into));
    }

    /** 设置 INTO 目标，并把传入子节点的父引用指向当前 SQLMergeStatement，使其能回溯所属语法结构。 */
    public void setInto(SQLTableSource into) {
        if (into != null) {
            into.setParent(this);
        }
        this.into = into;
    }

    /** 取得 USING 子句对应的 SQLTableSource 子结构。 */
    public SQLTableSource getUsing() {
        return using;
    }

    /** 设置 USING 子句，并把传入子节点的父引用指向当前 SQLMergeStatement，使其能回溯所属语法结构。 */
    public void setUsing(SQLTableSource using) {
        if (using != null) {
            using.setParent(this);
        }
        this.using = using;
    }

    /** 取得 ON 条件对应的 SQLExpr 子结构。 */
    public SQLExpr getOn() {
        return on;
    }

    /** 设置 ON 条件，并把传入子节点的父引用指向当前 SQLMergeStatement，使其能回溯所属语法结构。 */
    public void setOn(SQLExpr on) {
        if (on != null) {
            on.setParent(this);
        }
        this.on = on;
    }

    /** 追加 WHEN 条件，并把传入子节点的父引用指向当前 SQLMergeStatement，使其能回溯所属语法结构。 */
    public void addWhen(When when) {
        when.setParent(this);
        this.whens.add(when);
    }

    /** 返回对象持有的 whens 集合，调用方取得的是同一个容器引用。 */
    public List<When> getWhens() {
        return whens;
    }

    /** 取得 errorLoggingClause 对应的 SQLErrorLoggingClause 子结构。 */
    public SQLErrorLoggingClause getErrorLoggingClause() {
        return errorLoggingClause;
    }

    /** 把传入的 SQLErrorLoggingClause 直接保存为 errorLoggingClause。 */
    public void setErrorLoggingClause(SQLErrorLoggingClause errorLoggingClause) {
        this.errorLoggingClause = errorLoggingClause;
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLHint> getHints() {
        return hints;
    }

    /** 通用 SQL 的 WHEN UPDATE 语法节点，保存子项列表。 */
    public static class WhenUpdate extends When {
        private final List<SQLUpdateSetItem> items = new ArrayList<>();
        /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
        public List<SQLUpdateSetItem> getItems() {
            return items;
        }

        public WhenUpdate() {
        }

        /** 通过父类构造入口传递 not, by, where。 */
        public WhenUpdate(boolean not, SQLName by, SQLExpr where) {
            super(not, by, where);
        }

        /** 追加子项，并把传入子节点的父引用指向当前 WhenUpdate，使其能回溯所属语法结构。 */
        public void addItem(SQLUpdateSetItem item) {
            if (item != null) {
                item.setParent(this);
            }
            this.items.add(item);
        }

        public SQLUpdateSetItem findItemByColumn(SQLExpr column) {
            if (column == null) {
                return null;
            }
            for (SQLUpdateSetItem item : items) {
                if (item.getColumn().equals(column)) {
                    return item;
                }
            }
            return null;
        }

        /** 将当前 WhenUpdate 交给 SQLASTVisitor。访问器要求继续时，依次访问 by、子项列表、WHERE 筛选条件，最后回调 endVisit。 */
        @Override
        public void accept0(SQLASTVisitor v) {
            if (v.visit(this)) {
                acceptChild(v, by);
                acceptChild(v, items);
                acceptChild(v, where);
            }
            v.endVisit(this);
        }

        /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
        protected void cloneTo(WhenUpdate x) {
            super.cloneTo(x);
            for (SQLUpdateSetItem item : items) {
                x.addItem(item.clone());
            }
        }

        /** 新建 WhenUpdate，交给 cloneTo 复制节点内容后返回。 */
        public WhenUpdate cloneTo() {
            WhenUpdate x = new WhenUpdate();
            cloneTo(x);
            return x;
        }

        /** 按原子节点引用定位可替换项，可更新父节点。 */
        @Override
        public boolean replace(SQLExpr expr, SQLExpr target) {
            boolean isSuccess = false;
            if (expr instanceof SQLUpdateSetItem && target instanceof SQLUpdateSetItem) {
                for (int i = 0; i < items.size(); i++) {
                    if (items.get(i) == expr) {
                        target.setParent(this);
                        items.set(i, (SQLUpdateSetItem) target);
                        isSuccess = true;
                    }
                }
            }
            return isSuccess || super.replace(expr, target);
        }
    }

    /** 通用 SQL 的 WHEN INSERT 语法节点，保存 insertRow、列清单、值列表。 */
    public static class WhenInsert extends When {
        private boolean insertRow;
        private List<SQLExpr> columns = new ArrayList<SQLExpr>();
        private List<SQLExpr> values = new ArrayList<SQLExpr>();

        public WhenInsert() {
        }

        /** 通过父类构造入口传递 not, by, where。 */
        public WhenInsert(boolean not, SQLName by, SQLExpr where) {
            super(not, by, where);
        }

        /** 将当前 WhenInsert 交给 SQLASTVisitor。访问器要求继续时，依次访问 by、WHERE 筛选条件、列清单、值列表，最后回调 endVisit。 */
        @Override
        public void accept0(SQLASTVisitor v) {
            if (v.visit(this)) {
                acceptChild(v, by);
                acceptChild(v, where);
                acceptChild(v, columns);
                acceptChild(v, values);
            }
            v.endVisit(this);
        }

        /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
        public List<SQLExpr> getColumns() {
            return columns;
        }

        /** 追加列节点，并把传入子节点的父引用指向当前 WhenInsert，使其能回溯所属语法结构。 */
        public void addColumn(SQLExpr column) {
            column.setParent(this);
            columns.add(column);
        }

        /** 追加值，并把传入子节点的父引用指向当前 WhenInsert，使其能回溯所属语法结构。 */
        public void addValue(SQLExpr value) {
            value.setParent(this);
            values.add(value);
        }

        /** 更新列清单，后续读取使用当前字段 columns。 */
        public void setColumns(List<SQLExpr> columns) {
            this.columns = columns;
        }

        /** 读取 WhenInsert 上保存的 insertRow 标志。 */
        public boolean isInsertRow() {
            return insertRow;
        }

        /** 将 insertRow 标志保存在当前语法节点上，供访问该节点时读取。 */
        public void setInsertRow(boolean insertRow) {
            this.insertRow = insertRow;
        }

        /** 返回对象持有的 values 集合，调用方取得的是同一个容器引用。 */
        public List<SQLExpr> getValues() {
            return values;
        }

        /** 更新值列表，后续读取使用当前字段 values。 */
        public void setValues(List<SQLExpr> values) {
            this.values = values;
        }

        /** 将当前节点内容复制到目标对象，列节点、值使用各自的 clone 复制。 */
        protected void cloneTo(WhenInsert x) {
            super.cloneTo(x);
            for (SQLExpr column : columns) {
                x.addColumn(column.clone());
            }
            for (SQLExpr value : values) {
                x.addValue(value.clone());
            }
        }

        /** 新建 WhenInsert，交给 cloneTo 复制节点内容后返回。 */
        public WhenInsert cloneTo() {
            WhenInsert x = new WhenInsert();
            cloneTo(x);
            return x;
        }

        /** 按原子节点引用定位可替换项，可更新父节点。 */
        @Override
        public boolean replace(SQLExpr expr, SQLExpr target) {
            boolean isSuccess = false;
            for (int i = 0; i < columns.size(); i++) {
                if (columns.get(i) == expr) {
                    target.setParent(this);
                    columns.set(i, target);
                    isSuccess = true;
                }
            }

            for (int i = 0; i < values.size(); i++) {
                if (values.get(i) == expr) {
                    target.setParent(this);
                    values.set(i, target);
                    isSuccess = true;
                }
            }
            return isSuccess || super.replace(expr, target);
        }
    }

    /** 通用 SQL 的 WHEN DO NOTHING 语法节点。 */
    public static class WhenDoNothing extends When {
        public WhenDoNothing() {
        }

        /** 通过父类构造入口传递 not, by, where。 */
        public WhenDoNothing(boolean not, SQLName by, SQLExpr where) {
            super(not, by, where);
        }

        /** 将当前 WhenDoNothing 交给 SQLASTVisitor。访问器要求继续时，依次访问 by、WHERE 筛选条件，最后回调 endVisit。 */
        @Override
        protected void accept0(SQLASTVisitor v) {
            if (v.visit(this)) {
                acceptChild(v, by);
                acceptChild(v, where);
            }
            v.endVisit(this);
        }

        /** 新建 WhenDoNothing，交给 cloneTo 复制节点内容后返回。 */
        public WhenDoNothing cloneTo() {
            WhenDoNothing x = new WhenDoNothing();
            cloneTo(x);
            return x;
        }
    }

    /** 通用 SQL 的 WHEN DELETE 语法节点。 */
    public static class WhenDelete extends When {
        public WhenDelete() {
        }

        /** 通过父类构造入口传递 not, by, where。 */
        public WhenDelete(boolean not, SQLName by, SQLExpr where) {
            super(not, by, where);
        }

        /** 将当前 WhenDelete 交给 SQLASTVisitor。访问器要求继续时，依次访问 by、WHERE 筛选条件，最后回调 endVisit。 */
        @Override
        protected void accept0(SQLASTVisitor v) {
            if (v.visit(this)) {
                acceptChild(v, by);
                acceptChild(v, where);
            }
            v.endVisit(this);
        }

        /** 新建 WhenDelete，交给 cloneTo 复制节点内容后返回。 */
        public WhenDelete cloneTo() {
            WhenDelete x = new WhenDelete();
            cloneTo(x);
            return x;
        }
    }

    /** 通用 SQL 的 WHEN 语法节点，保存否定标志、by、WHERE 筛选条件。 */
    public abstract static class When extends SQLObjectImpl implements SQLReplaceable {
        protected boolean not;
        protected SQLName by;
        protected SQLExpr where;

        public When() {
        }

        /** 初始化 When，保存否定标志、by、WHERE 筛选条件。 */
        public When(boolean not, SQLName by, SQLExpr where) {
            this.not = not;
            if (by != null) {
                by.setParent(this);
            }
            this.by = by;
            if (where != null) {
                where.setParent(this);
            }
            this.where = where;
        }

        /** 将当前节点内容复制到目标对象，by、WHERE 筛选条件使用各自的 clone 复制。 */
        protected void cloneTo(When x) {
            x.not = this.not;
            if (by != null) {
                x.setBy(by.clone());
            }
            if (where != null) {
                x.setWhere(where.clone());
            }
        }

        /** 读取否定标志，结果来自当前对象的 not 字段。 */
        public boolean isNot() {
            return not;
        }

        /** 更新否定标志，后续读取使用当前字段 not。 */
        public void setNot(boolean not) {
            this.not = not;
        }

        /** 取得 by 对应的 SQLName 子结构。 */
        public SQLName getBy() {
            return by;
        }

        /** 设置 by，并把传入子节点的父引用指向当前 When，使其能回溯所属语法结构。 */
        public void setBy(SQLName x) {
            if (x != null) {
                x.setParent(this);
            }
            this.by = x;
        }

        /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
        public SQLExpr getWhere() {
            return where;
        }

        /** 设置 WHERE 筛选条件，并把传入子节点的父引用指向当前 When，使其能回溯所属语法结构。 */
        public void setWhere(SQLExpr x) {
            if (x != null) {
                x.setParent(this);
            }
            this.where = x;
        }

        /** 按原子节点引用定位可替换项，可更新父节点。 */
        public boolean replace(SQLExpr expr, SQLExpr target) {
            if (this.where == expr) {
                target.setParent(this);
                this.where = target;
                return true;
            }
            return false;
        }
    }
}
