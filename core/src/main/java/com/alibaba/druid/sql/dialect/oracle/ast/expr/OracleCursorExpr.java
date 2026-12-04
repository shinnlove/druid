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
package com.alibaba.druid.sql.dialect.oracle.ast.expr;

import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** oracle 方言的 CURSOR 表达式节点，保存查询主体。 */
public class OracleCursorExpr extends SQLExprImpl implements OracleExpr {
    private SQLSelect query;

    public OracleCursorExpr() {
    }

    /** 构造 OracleCursorExpr 的副本，查询主体使用各自的 clone 复制。 */
    public OracleCursorExpr clone() {
        OracleCursorExpr x = new OracleCursorExpr();
        if (query != null) {
            x.setQuery(query.clone());
        }
        return x;
    }

    public OracleCursorExpr(SQLSelect query) {
        setQuery(query);
    }

    /** 取得查询主体对应的 SQLSelect 子结构。 */
    public SQLSelect getQuery() {
        return query;
    }

    /** 把传入的 SQLSelect 直接保存为查询主体。 */
    public void setQuery(SQLSelect query) {
        this.query = query;
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        this.accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleCursorExpr 交给 OracleASTVisitor。访问器要求继续时，依次访问查询主体，最后回调 endVisit。 */
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, query);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露查询主体，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>singletonList(this.query);
    }

    /** 按查询主体组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((query == null) ? 0 : query.hashCode());
        return result;
    }

    /** 比较节点时使用查询主体。 */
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
        OracleCursorExpr other = (OracleCursorExpr) obj;
        if (query == null) {
            if (other.query != null) {
                return false;
            }
        } else if (!query.equals(other.query)) {
            return false;
        }
        return true;
    }

}
