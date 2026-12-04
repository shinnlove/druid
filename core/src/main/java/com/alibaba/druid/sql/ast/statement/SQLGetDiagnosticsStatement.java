package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 GET DIAGNOSTICS 语句节点，保存表达式。 */
public class SQLGetDiagnosticsStatement extends SQLStatementImpl implements SQLReplaceable {
    private SQLExpr expr;

    public SQLGetDiagnosticsStatement() {
    }

    public SQLGetDiagnosticsStatement(SQLExpr expr) {
        this.setExpr(expr);
    }

    /** 将当前 SQLGetDiagnosticsStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, expr);
        }
        visitor.endVisit(this);

    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLGetDiagnosticsStatement，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.expr = x;
    }

    /** 按原子节点引用定位可替换项，可更新表达式。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        setExpr(target);
        return this.expr == expr;
    }
}
