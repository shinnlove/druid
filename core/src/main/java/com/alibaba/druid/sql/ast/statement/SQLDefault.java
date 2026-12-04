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
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 DEFAULT 语法节点，保存表达式、列节点、withValues。 */
public class SQLDefault extends SQLConstraintImpl implements SQLTableElement, SQLTableConstraint, SQLReplaceable {
    private SQLExpr expr;
    private SQLExpr column;
    private boolean withValues;

    public SQLDefault() {
    }

    public SQLDefault(SQLExpr expr, SQLExpr column) {
        this.setExpr(expr);
        this.setColumn(column);
    }

    /** 取得列节点对应的 SQLExpr 子结构。 */
    public SQLExpr getColumn() {
        return column;
    }

    /** 把传入的 SQLExpr 直接保存为列节点。 */
    public void setColumn(SQLExpr column) {
        this.column = column;
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLDefault，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.expr = x;
    }

    /** 将当前 SQLDefault 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (getName() != null) {
                getName().accept(visitor);
            }

            if (expr != null) {
                expr.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 将当前节点内容复制到目标对象，表达式、列节点使用各自的 clone 复制。 */
    public void cloneTo(SQLDefault x) {
        super.cloneTo(x);

        if (expr != null) {
            x.setExpr(expr.clone());
        }

        if (column != null) {
            x.setColumn(column.clone());
        }

        x.setWithValues(x.isWithValues());
    }

    /** 新建 SQLDefault，交给 cloneTo 复制节点内容后返回。 */
    public SQLDefault clone() {
        SQLDefault x = new SQLDefault();
        cloneTo(x);
        return x;
    }

    /** 按原子节点引用定位可替换项，可更新表达式、名称节点、注释。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.expr == expr) {
            setExpr(target);
            return true;
        }

        if (getName() == expr) {
            setName((SQLName) target);
            return true;
        }

        if (getComment() == expr) {
            setComment(target);
            return true;
        }
        return false;
    }

    /** 读取 SQLDefault 上保存的 withValues 标志。 */
    public boolean isWithValues() {
        return withValues;
    }

    /** 将 withValues 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithValues(boolean withValues) {
        this.withValues = withValues;
    }
}
