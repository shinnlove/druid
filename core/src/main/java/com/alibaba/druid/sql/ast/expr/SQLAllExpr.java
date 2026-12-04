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

import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 ALL 表达式节点，保存子查询。 */
public final class SQLAllExpr extends SQLExprImpl {
    public SQLSelect subQuery;

    public SQLAllExpr() {
    }

    public SQLAllExpr(SQLSelect select) {
        setSubQuery(select);
    }

    /** 构造 SQLAllExpr 的副本，子查询使用各自的 clone 复制。 */
    public SQLAllExpr clone() {
        SQLAllExpr x = new SQLAllExpr();
        if (subQuery != null) {
            x.setSubQuery(subQuery.clone());
        }
        return x;
    }

    /** 取得子查询对应的 SQLSelect 子结构。 */
    public SQLSelect getSubQuery() {
        return this.subQuery;
    }

    /** 设置子查询，并把传入子节点的父引用指向当前 SQLAllExpr，使其能回溯所属语法结构。 */
    public void setSubQuery(SQLSelect subQuery) {
        if (subQuery != null) {
            subQuery.setParent(this);
        }
        this.subQuery = subQuery;
    }

    /** 将当前 SQLAllExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.subQuery != null) {
                this.subQuery.accept(visitor);
            }
        }

        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露子查询，供外部统一遍历。 */
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.subQuery);
    }

    /** 按子查询组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((subQuery == null) ? 0 : subQuery.hashCode());
        return result;
    }

    /** 比较节点时使用子查询。 */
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
        SQLAllExpr other = (SQLAllExpr) obj;
        if (subQuery == null) {
            if (other.subQuery != null) {
                return false;
            }
        } else if (!subQuery.equals(other.subQuery)) {
            return false;
        }
        return true;
    }

}
