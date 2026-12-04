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
package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLAllColumnExpr;
import com.alibaba.druid.sql.ast.statement.SQLDeleteStatement;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** postgresql 方言的 DELETE 语句节点，保存 returning。 */
public class PGDeleteStatement extends SQLDeleteStatement implements PGSQLStatement {
    private SQLExpr returning;

    /** 构造时将 postgresql 方言传给父类作为解析或输出上下文。 */
    public PGDeleteStatement() {
        super(DbType.postgresql);
    }

    /** 以 returning 不等于 null 为成立条件。 */
    public boolean isReturning() {
        return returning != null;
    }

    public void setReturning(boolean returning) {
        if (returning && this.returning == null) {
            setReturning(new SQLAllColumnExpr());
        } else if (!returning) {
            this.returning = null;
        }
    }

    /** 取得 returning 对应的 SQLExpr 子结构。 */
    public SQLExpr getReturning() {
        return returning;
    }

    /** 设置 returning，并把传入子节点的父引用指向当前 PGDeleteStatement，使其能回溯所属语法结构。 */
    public void setReturning(SQLExpr returning) {
        if (returning != null) {
            returning.setParent(this);
        }
        this.returning = returning;
    }

    public String getAlias() {
        if (tableSource == null) {
            return null;
        }
        return tableSource.getAlias();
    }

    /** 复用同名重载，实际传入 alias。 */
    public void setAlias(String alias) {
        this.tableSource.setAlias(alias);
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 PGDeleteStatement 交给 PGASTVisitor。访问器要求继续时，依次访问 with、表来源、USING 子句、WHERE 筛选条件等，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, with);
            acceptChild(visitor, tableSource);
            acceptChild(visitor, using);
            acceptChild(visitor, where);
            acceptChild(visitor, returning);
        }

        visitor.endVisit(this);
    }

    /** 构造 PGDeleteStatement 的副本，returning 使用各自的 clone 复制。 */
    public PGDeleteStatement clone() {
        PGDeleteStatement x = new PGDeleteStatement();
        cloneTo(x);

        if (returning != null) {
            x.setReturning(returning.clone());
        }

        return x;
    }
}
