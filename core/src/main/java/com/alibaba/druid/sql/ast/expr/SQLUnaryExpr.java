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
package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 UNARY 表达式节点，保存表达式、运算符。 */
public class SQLUnaryExpr extends SQLExprImpl implements Serializable, SQLReplaceable {
    private static final long serialVersionUID = 1L;
    private SQLExpr expr;
    private SQLUnaryOperator operator;

    public SQLUnaryExpr() {
    }

    /** 初始化 SQLUnaryExpr，保存运算符。 */
    public SQLUnaryExpr(SQLUnaryOperator operator, SQLExpr expr) {
        this.operator = operator;
        this.setExpr(expr);
    }

    /** 构造 SQLUnaryExpr 的副本，表达式使用各自的 clone 复制。 */
    public SQLUnaryExpr clone() {
        SQLUnaryExpr x = new SQLUnaryExpr();
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        x.operator = operator;
        x.parenthesized = parenthesized;
        return x;
    }

    /** 取得运算符对应的 SQLUnaryOperator 子结构。 */
    public SQLUnaryOperator getOperator() {
        return operator;
    }

    /** 把传入的 SQLUnaryOperator 直接保存为运算符。 */
    public void setOperator(SQLUnaryOperator operator) {
        this.operator = operator;
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return this.expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLUnaryExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 将当前 SQLUnaryExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.expr != null) {
                this.expr.accept(visitor);
            }
        }

        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表达式，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.expr);
    }

    /** 按表达式、运算符组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((expr == null) ? 0 : expr.hashCode());
        result = prime * result + ((operator == null) ? 0 : operator.hashCode());
        return result;
    }

    /** 比较节点时使用表达式、运算符。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        SQLUnaryExpr other = (SQLUnaryExpr) obj;
        if (expr == null) {
            if (other.expr != null) {
                return false;
            }
        } else if (!expr.equals(other.expr)) {
            return false;
        }
        if (operator != other.operator) {
            return false;
        }
        return true;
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

    public SQLDataType computeDataType() {
        switch (operator) {
            case Plus:
            case Negative:
            case Compl:
            case Not:
                return expr.computeDataType();
            default:
                return null;
        }
    }
}
