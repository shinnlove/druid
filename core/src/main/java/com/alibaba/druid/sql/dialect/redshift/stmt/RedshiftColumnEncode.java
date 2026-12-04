package com.alibaba.druid.sql.dialect.redshift.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.redshift.visitor.RedshiftASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** redshift 方言的 COLUMN ENCODE 语法节点，保存表达式。 */
public class RedshiftColumnEncode extends RedshiftColumnConstraint {
    private SQLExpr expr;
    public RedshiftColumnEncode() {
        super();
    }
    /** 读取表达式，结果来自当前对象的 expr 字段。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 更新表达式，后续读取使用当前字段 expr。 */
    public void setExpr(SQLExpr expr) {
        this.expr = expr;
    }
    /** 将当前 RedshiftColumnEncode 交给 SQLASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof RedshiftASTVisitor) {
            RedshiftASTVisitor vv = (RedshiftASTVisitor) v;
            if (vv.visit(this)) {
                acceptChild(vv, expr);
            }
            vv.endVisit(this);
        }
    }

    /** 构造 RedshiftColumnEncode 的副本，表达式使用各自的 clone 复制。 */
    @Override
    public RedshiftColumnEncode clone() {
        RedshiftColumnEncode redshiftColumnEncode = new RedshiftColumnEncode();
        super.cloneTo(redshiftColumnEncode);
        redshiftColumnEncode.setExpr(expr.clone());
        return redshiftColumnEncode;
    }
}
