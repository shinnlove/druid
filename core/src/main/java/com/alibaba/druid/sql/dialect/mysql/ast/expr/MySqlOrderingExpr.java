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
package com.alibaba.druid.sql.dialect.mysql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLOrderingSpecification;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.Collections;
import java.util.List;

/** mysql 方言的 ORDERING 表达式节点，保存表达式、类型标记。 */
public class MySqlOrderingExpr extends MySqlExprImpl implements MySqlExpr, SQLReplaceable {
    protected SQLExpr expr;
    protected SQLOrderingSpecification type;

    public MySqlOrderingExpr() {
    }

    /** 初始化 MySqlOrderingExpr，保存类型标记。 */
    public MySqlOrderingExpr(SQLExpr expr, SQLOrderingSpecification type) {
        super();
        setExpr(expr);
        this.type = type;
    }

    /** 构造 MySqlOrderingExpr 的副本，表达式使用各自的 clone 复制。 */
    public MySqlOrderingExpr clone() {
        MySqlOrderingExpr x = new MySqlOrderingExpr();
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        x.type = type;
        return x;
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

    /** 将当前 MySqlOrderingExpr 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor mysqlVisitor) {
        if (mysqlVisitor.visit(this)) {
            if (expr != null) {
                expr.accept(mysqlVisitor);
            }
        }

        mysqlVisitor.endVisit(this);
    }

    /** 以子节点列表形式暴露表达式，供外部统一遍历。 */
    @Override
    public List getChildren() {
        return Collections.singletonList(this.expr);
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 MySqlOrderingExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 取得类型标记对应的 SQLOrderingSpecification 子结构。 */
    public SQLOrderingSpecification getType() {
        return type;
    }

    /** 把传入的 SQLOrderingSpecification 直接保存为类型标记。 */
    public void setType(SQLOrderingSpecification type) {
        this.type = type;
    }

    /** 比较节点时使用表达式、类型标记。 */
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
        MySqlOrderingExpr other = (MySqlOrderingExpr) obj;
        if (expr != other.expr) {
            return false;
        }
        if (type == null) {
            if (other.type != null) {
                return false;
            }
        } else if (!type.equals(other.type)) {
            return false;
        }
        return true;
    }

    /** 按表达式、类型标记组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((expr == null) ? 0 : expr.hashCode());
        result = prime * result + ((type == null) ? 0 : type.hashCode());
        return result;
    }

}
