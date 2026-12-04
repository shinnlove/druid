package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 LEAVE 语句节点。 */
public class SQLLeaveStatement extends SQLStatementImpl {
    /** 将当前 SQLLeaveStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }
}
