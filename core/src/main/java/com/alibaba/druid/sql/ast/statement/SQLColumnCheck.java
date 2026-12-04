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

/** 通用 SQL 的 COLUMN CHECK 语法节点，保存表达式、enforced。 */
public class SQLColumnCheck extends SQLConstraintImpl implements SQLColumnConstraint, SQLReplaceable {
    private SQLExpr expr;
    protected Boolean enforced;

    public SQLColumnCheck() {
    }

    public SQLColumnCheck(SQLExpr expr) {
        this.setExpr(expr);
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLColumnCheck，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 读取 SQLColumnCheck 上保存的 enforced 标志。 */
    public Boolean getEnforced() {
        return enforced;
    }

    /** 将 enforced 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnforced(Boolean enforced) {
        this.enforced = enforced;
    }

    /** 将当前 SQLColumnCheck 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
            acceptChild(visitor, this.getExpr());
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLColumnCheck 的副本，表达式使用各自的 clone 复制。 */
    public SQLColumnCheck clone() {
        SQLColumnCheck x = new SQLColumnCheck();

        super.cloneTo(x);

        if (expr != null) {
            x.setExpr(expr.clone());
        }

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
}
