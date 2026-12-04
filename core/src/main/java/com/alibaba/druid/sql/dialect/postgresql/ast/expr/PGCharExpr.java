package com.alibaba.druid.sql.dialect.postgresql.ast.expr;

import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** postgresql 方言的 CHAR 表达式节点，保存 cSytle。 */
public class PGCharExpr extends SQLCharExpr implements PGExpr {
    private boolean cSytle;
    /** 将当前 PGCharExpr 交给 PGASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        } else {
            visitor.visit(this);
            visitor.endVisit(this);
        }
    }

    /** 读取 PGCharExpr 上保存的 cSytle 标志。 */
    public boolean isCSytle() {
        return cSytle;
    }

    /** 将 cSytle 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setCSytle(boolean cSytle) {
        this.cSytle = cSytle;
    }
}
