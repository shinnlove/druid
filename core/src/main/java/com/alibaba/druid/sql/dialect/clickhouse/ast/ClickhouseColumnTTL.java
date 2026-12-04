package com.alibaba.druid.sql.dialect.clickhouse.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.clickhouse.visitor.CKASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** clickhouse 方言的 COLUMN TTL 语法节点，保存表达式。 */
public class ClickhouseColumnTTL extends ClickhouseColumnConstraint{
    private SQLExpr expr;

    public ClickhouseColumnTTL() {
        super();
    }
    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 把传入的 SQLExpr 直接保存为表达式。 */
    public void setExpr(SQLExpr expr) {
        this.expr = expr;
    }

    /** 将当前 ClickhouseColumnTTL 交给 SQLASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof CKASTVisitor) {
            CKASTVisitor vv = (CKASTVisitor) v;
            if (vv.visit(this)) {
                acceptChild(vv, expr);
            }
            vv.endVisit(this);
        }
    }

    /** 构造 ClickhouseColumnTTL 的副本，表达式使用各自的 clone 复制。 */
    public ClickhouseColumnTTL clone() {
        ClickhouseColumnTTL clickhouseColumnTTL = new ClickhouseColumnTTL();
        super.cloneTo(clickhouseColumnTTL);
        clickhouseColumnTTL.setExpr(expr.clone());
        return clickhouseColumnTTL;
    }
}
