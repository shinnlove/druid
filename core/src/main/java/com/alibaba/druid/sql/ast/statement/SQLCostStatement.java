package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 COST 语句节点，保存语句对象。 */
public class SQLCostStatement extends SQLStatementImpl {
    protected SQLStatement statement;

    /** 取得语句对象对应的 SQLStatement 子结构。 */
    public SQLStatement getStatement() {
        return statement;
    }

    /** 设置语句对象，并把传入子节点的父引用指向当前 SQLCostStatement，使其能回溯所属语法结构。 */
    public void setStatement(SQLStatement statement) {
        if (statement != null) {
            statement.setParent(this);
        }

        this.statement = statement;
    }

    /** 将当前 SQLCostStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问语句对象，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, statement);
        }
        visitor.endVisit(this);
    }
}
