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
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 EXPR 语句节点，保存表达式。 */
public class SQLExprStatement extends SQLStatementImpl implements SQLReplaceable {
    private SQLExpr expr;

    public SQLExprStatement() {
    }

    public SQLExprStatement(SQLExpr expr) {
        this.setExpr(expr);
    }

    /** 将当前 SQLExprStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, expr);
        }
        visitor.endVisit(this);
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLExprStatement，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.expr = x;
    }

    /** 按原子节点引用定位可替换项，可更新表达式。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.expr == expr) {
            setExpr(target);
            return true;
        }
        return false;
    }

    /** 新建 SQLExprStatement，交给 cloneTo 复制节点内容后返回。 */
    public SQLExprStatement clone() {
        SQLExprStatement x = new SQLExprStatement();
        cloneTo(x);
        return x;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    protected void cloneTo(SQLExprStatement x) {
        super.cloneTo(x);
        if (x.getExpr() != null) {
            x.setExpr(x.getExpr().clone());
        }
    }
}
