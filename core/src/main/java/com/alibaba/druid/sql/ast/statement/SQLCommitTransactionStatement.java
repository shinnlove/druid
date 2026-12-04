package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 COMMIT TRANSACTION 语句节点。 */
public class SQLCommitTransactionStatement extends SQLStatementImpl {
    /** 将当前 SQLCommitTransactionStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }
}
