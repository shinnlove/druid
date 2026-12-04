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
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLExplainStatement;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** oracle 方言的 EXPLAIN 语句节点，保存 statementId、INTO 目标。 */
public class OracleExplainStatement extends SQLExplainStatement implements OracleStatement {
    private SQLExpr statementId;
    private SQLExpr into;

    /** 构造时将 oracle 方言传给父类作为解析或输出上下文。 */
    public OracleExplainStatement() {
        super(DbType.oracle);
    }

    /** 将当前 OracleExplainStatement 交给 OracleASTVisitor。访问器要求继续时，依次访问 statementId、INTO 目标、语句对象，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, statementId);
            acceptChild(visitor, into);
            acceptChild(visitor, statement);
        }
        visitor.endVisit(this);
    }

    /** 将通用访问器分派到 OracleASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        accept0((OracleASTVisitor) visitor);
    }

    /** 由 SQLUtils.toOracleString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toOracleString(this);
    }

    /** 取得 statementId 对应的 SQLExpr 子结构。 */
    public SQLExpr getStatementId() {
        return statementId;
    }

    /** 把传入的 SQLExpr 直接保存为 statementId。 */
    public void setStatementId(SQLExpr statementId) {
        this.statementId = statementId;
    }

    /** 取得 INTO 目标对应的 SQLExpr 子结构。 */
    public SQLExpr getInto() {
        return into;
    }

    /** 把传入的 SQLExpr 直接保存为 INTO 目标。 */
    public void setInto(SQLExpr into) {
        this.into = into;
    }

}
