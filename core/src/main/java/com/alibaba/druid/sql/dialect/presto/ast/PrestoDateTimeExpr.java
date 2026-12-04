package com.alibaba.druid.sql.dialect.presto.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.oracle.ast.expr.OracleDatetimeExpr;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** presto 方言的 DATE TIME 表达式节点。 */
public class PrestoDateTimeExpr extends OracleDatetimeExpr implements PrestoObject {
    /** 通过父类构造入口传递 expr, timeZone。 */
    public PrestoDateTimeExpr(SQLExpr expr, SQLExpr timeZone) {
        super(expr, timeZone);
    }

    /** 将当前 PrestoDateTimeExpr 交给 PrestoASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    public void accept0(PrestoASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, getExpr());
            acceptChild(visitor, getTimeZone());
        }
        visitor.endVisit(this);
    }

    /** 将通用访问器分派到 PrestoASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PrestoASTVisitor) {
            accept0((PrestoASTVisitor) visitor);
        }
    }
}
