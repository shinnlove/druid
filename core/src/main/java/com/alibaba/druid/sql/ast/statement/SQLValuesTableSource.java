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
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLListExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用 SQL 的 VALUES 表来源节点，保存 parenthesized、值列表、列清单。
 *
 * Created by wenshao on 23/02/2017.
 */
public class SQLValuesTableSource extends SQLTableSourceImpl implements SQLSelectQuery, SQLReplaceable {
    private boolean parenthesized;
    private List<SQLListExpr> values = new ArrayList<SQLListExpr>();
    private List<SQLName> columns = new ArrayList<SQLName>();

    public SQLValuesTableSource() {
    }

    /** 返回对象持有的 values 集合，调用方取得的是同一个容器引用。 */
    public List<SQLListExpr> getValues() {
        return values;
    }

    /** 追加值，并把传入子节点的父引用指向当前 SQLValuesTableSource，使其能回溯所属语法结构。 */
    public void addValue(SQLListExpr row) {
        if (row == null) {
            return;
        }

        row.setParent(this);
        values.add(row);
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLValuesTableSource，使其能回溯所属语法结构。 */
    public void addColumn(SQLName column) {
        column.setParent(this);
        columns.add(column);
    }

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(column)。 */
    public void addColumn(String column) {
        addColumn(new SQLIdentifierExpr(column));
    }

    /** 将当前 SQLValuesTableSource 交给 SQLASTVisitor。访问器要求继续时，依次访问值列表、列清单，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, values);
            acceptChild(visitor, columns);
            super.accept0(visitor);
        }
        visitor.endVisit(this);
    }

    /** 读取 SQLValuesTableSource 上保存的 parenthesized 标志。 */
    @Override
    public boolean isParenthesized() {
        return parenthesized;
    }

    /** 将 parenthesized 标志保存在当前语法节点上，供访问该节点时读取。 */
    @Override
    public void setParenthesized(boolean paren) {
        this.parenthesized = paren;
    }

    /** 构造 SQLValuesTableSource 的副本，flashback 使用各自的 clone 复制。 */
    @Override
    public SQLValuesTableSource clone() {
        SQLValuesTableSource x = new SQLValuesTableSource();

        x.setAlias(this.alias);

        for (SQLListExpr e : this.values) {
            SQLListExpr e2 = e.clone();
            e2.setParent(x);
            x.getValues().add(e2);
        }

        for (SQLName e : this.columns) {
            SQLName e2 = e.clone();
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

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = 0; i < values.size(); i++) {
            if (values.get(i) == expr) {
                target.setParent(this);
                values.set(i, (SQLListExpr) expr);
                return true;
            }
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
}
