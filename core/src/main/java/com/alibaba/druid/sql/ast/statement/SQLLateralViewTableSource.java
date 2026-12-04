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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 LATERAL VIEW 表来源节点，保存表来源、outer、方法标识等。 */
public class SQLLateralViewTableSource extends SQLTableSourceImpl {
    private SQLTableSource tableSource;
    private boolean outer;

    private SQLMethodInvokeExpr method;

    private List<SQLName> columns = new ArrayList<SQLName>(2);

    private SQLExpr on; // odps

    public SQLLateralViewTableSource() {
    }

    /** 将当前 SQLLateralViewTableSource 交给 SQLASTVisitor。访问器要求继续时，依次访问表来源、方法标识、列清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSource);
            acceptChild(visitor, method);
            acceptChild(visitor, columns);
            super.accept0(visitor);
        }
        visitor.endVisit(this);
    }

    /** 取得表来源对应的 SQLTableSource 子结构。 */
    public SQLTableSource getTableSource() {
        return tableSource;
    }

    /** 设置表来源，并把传入子节点的父引用指向当前 SQLLateralViewTableSource，使其能回溯所属语法结构。 */
    public void setTableSource(SQLTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSource = tableSource;
    }

    /** 取得方法标识对应的 SQLMethodInvokeExpr 子结构。 */
    public SQLMethodInvokeExpr getMethod() {
        return method;
    }

    /** 设置方法标识，并把传入子节点的父引用指向当前 SQLLateralViewTableSource，使其能回溯所属语法结构。 */
    public void setMethod(SQLMethodInvokeExpr method) {
        if (method != null) {
            method.setParent(this);
        }
        this.method = method;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 更新列清单，后续读取使用当前字段 columns。 */
    public void setColumns(List<SQLName> columns) {
        this.columns = columns;
    }

    public SQLTableSource findTableSource(long alias_hash) {
        long hash = this.aliasHashCode64();
        if (hash != 0 && hash == alias_hash) {
            return this;
        }

        for (SQLName column : columns) {
            if (column.nameHashCode64() == alias_hash) {
                return this;
            }
        }

        if (tableSource != null) {
            return tableSource.findTableSource(alias_hash);
        }

        return null;
    }

    public SQLTableSource findTableSourceWithColumn(long columnNameHash, String columnName, int option) {
        for (SQLName column : columns) {
            if (column.nameHashCode64() == columnNameHash) {
                return this;
            }
        }

        if (tableSource != null) {
            return tableSource.findTableSourceWithColumn(columnNameHash, columnName, option);
        }
        return null;
    }

    /** 构造 SQLLateralViewTableSource 的副本，表来源、方法标识、列节点等使用各自的 clone 复制。 */
    @Override
    public SQLLateralViewTableSource clone() {
        SQLLateralViewTableSource x = new SQLLateralViewTableSource();

        x.setAlias(this.alias);
        x.outer = outer;

        if (this.tableSource != null) {
            x.setTableSource(this.tableSource.clone());
        }

        if (this.method != null) {
            x.setMethod(this.method.clone());
        }

        for (SQLName column : this.columns) {
            SQLName e2 = column.clone();
            e2.setParent(x);
            x.getColumns().add(e2);
        }

        if (this.flashback != null) {
            x.setFlashback(this.flashback.clone());
        }

        if (this.hints != null) {
            for (SQLHint e : this.hints) {
                SQLHint e2 = e.clone();
                e2.setParent(x);
                x.getHints().add(e2);
            }
        }

        return x;
    }

    /** 读取 SQLLateralViewTableSource 上保存的 outer 标志。 */
    public boolean isOuter() {
        return outer;
    }

    /** 将 outer 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOuter(boolean outer) {
        this.outer = outer;
    }

    /** 取得 ON 条件对应的 SQLExpr 子结构。 */
    public SQLExpr getOn() {
        return on;
    }

    /** 把传入的 SQLExpr 直接保存为 ON 条件。 */
    public void setOn(SQLExpr on) {
        this.on = on;
    }
}
