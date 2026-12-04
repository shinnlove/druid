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
import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.ast.statement.SQLErrorLoggingClause;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.dialect.oracle.ast.clause.OracleReturningClause;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 INSERT 语句节点，保存 returning、errorLogging、提示列表。 */
public class OracleInsertStatement extends SQLInsertStatement implements OracleStatement {
    private OracleReturningClause returning;
    private SQLErrorLoggingClause errorLogging;
    private List<SQLHint> hints = new ArrayList<SQLHint>();

    public OracleInsertStatement() {
        dbType = DbType.oracle;
    }

    /** 将当前节点内容复制到目标对象，returning、errorLogging、提示元素使用各自的 clone 复制。 */
    public void cloneTo(OracleInsertStatement x) {
        super.cloneTo(x);
        if (returning != null) {
            x.setReturning(returning.clone());
        }
        if (errorLogging != null) {
            x.setErrorLogging(errorLogging.clone());
        }
        for (SQLHint hint : hints) {
            SQLHint h2 = hint.clone();
            h2.setParent(x);
            x.hints.add(h2);
        }
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLHint> hints) {
        this.hints = hints;
    }

    /** 取得 returning 对应的 OracleReturningClause 子结构。 */
    public OracleReturningClause getReturning() {
        return returning;
    }

    /** 把传入的 OracleReturningClause 直接保存为 returning。 */
    public void setReturning(OracleReturningClause returning) {
        this.returning = returning;
    }

    /** 取得 errorLogging 对应的 SQLErrorLoggingClause 子结构。 */
    public SQLErrorLoggingClause getErrorLogging() {
        return errorLogging;
    }

    /** 把传入的 SQLErrorLoggingClause 直接保存为 errorLogging。 */
    public void setErrorLogging(SQLErrorLoggingClause errorLogging) {
        this.errorLogging = errorLogging;
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        this.accept0((OracleASTVisitor) visitor);
    }

    /** 将当前 OracleInsertStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问 returning、errorLogging，最后回调 endVisit。 */
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, getTableSource());
            this.acceptChild(visitor, getColumns());
            this.acceptChild(visitor, getValues());
            this.acceptChild(visitor, getQuery());
            this.acceptChild(visitor, returning);
            this.acceptChild(visitor, errorLogging);
        }

        visitor.endVisit(this);
    }

    /** 新建 OracleInsertStatement，交给 cloneTo 复制节点内容后返回。 */
    public OracleInsertStatement clone() {
        OracleInsertStatement x = new OracleInsertStatement();
        cloneTo(x);
        return x;
    }

    @Override
    public List<SQLCommentHint> getHeadHintsDirect() {
        return null;
    }
}
