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
package com.alibaba.druid.sql.dialect.oracle.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.ast.statement.SQLDeleteStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.clause.OracleReturningClause;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 DELETE 语句节点，保存提示列表、returning。 */
public class OracleDeleteStatement extends SQLDeleteStatement {
    private final List<SQLHint> hints = new ArrayList<SQLHint>();
    private OracleReturningClause returning;

    /** 构造时将 oracle 方言传给父类作为解析或输出上下文。 */
    public OracleDeleteStatement() {
        super(DbType.oracle);
    }

    /** 取得 returning 对应的 OracleReturningClause 子结构。 */
    public OracleReturningClause getReturning() {
        return returning;
    }

    /** 把传入的 OracleReturningClause 直接保存为 returning。 */
    public void setReturning(OracleReturningClause returning) {
        this.returning = returning;
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLHint> getHints() {
        return this.hints;
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleDeleteStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问提示列表、表来源、returning，最后回调 endVisit。 */
    protected void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.hints);
            acceptChild(visitor, this.tableSource);
            acceptChild(visitor, this.getWhere());
            acceptChild(visitor, returning);
        }

        visitor.endVisit(this);
    }

    /** 构造 OracleDeleteStatement 的副本，提示元素、returning 使用各自的 clone 复制。 */
    public OracleDeleteStatement clone() {
        OracleDeleteStatement x = new OracleDeleteStatement();
        cloneTo(x);

        for (SQLHint hint : hints) {
            SQLHint hint2 = hint.clone();
            hint2.setParent(x);
            x.hints.add(hint2);
        }
        if (returning != null) {
            x.setReturning(returning.clone());
        }

        return x;
    }

}
