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
package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/**
 * 通用 SQL 的 ARGUMENT 语法节点，保存类型标记、表达式。
 *
 * Created by wenshao on 29/05/2017.
 */
public class SQLArgument extends SQLObjectImpl {
    private SQLParameter.ParameterType type;
    private SQLExpr expr;

    /** 将当前 SQLArgument 交给 SQLASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, expr);
        }

        visitor.endVisit(this);
    }

    /** 构造 SQLArgument 的副本，表达式使用各自的 clone 复制。 */
    public SQLArgument clone() {
        SQLArgument x = new SQLArgument();

        x.type = type;

        if (expr != null) {
            x.setExpr(expr.clone());
        }

        return x;
    }

    /** 取得类型标记对应的 SQLParameter.ParameterType 子结构。 */
    public SQLParameter.ParameterType getType() {
        return type;
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 把传入的 SQLParameter.ParameterType 直接保存为类型标记。 */
    public void setType(SQLParameter.ParameterType type) {
        this.type = type;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLArgument，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.expr = x;
    }
}
