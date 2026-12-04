package com.alibaba.druid.sql.dialect.bigquery.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.dialect.bigquery.visitor.BigQueryVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** bigquery 方言的 ASSERT 语句节点，保存表达式、as。 */
public class BigQueryAssertStatement extends SQLStatementImpl implements BigQueryObject{
    private SQLExpr expr;
    private SQLCharExpr as;

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 BigQueryAssertStatement，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.expr = x;
    }

    /** 取得 as 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getAs() {
        return as;
    }

    /** 设置 as，并把传入子节点的父引用指向当前 BigQueryAssertStatement，使其能回溯所属语法结构。 */
    public void setAs(SQLCharExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.as = x;
    }

    /** 将通用访问器分派到 BigQueryVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof BigQueryVisitor) {
            accept0((BigQueryVisitor) v);
        }
    }

    /** 将当前 BigQueryAssertStatement 交给 BigQueryVisitor。访问器要求继续时，依次访问表达式、as，最后回调 endVisit。 */
    @Override
    public void accept0(BigQueryVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, expr);
            acceptChild(v, as);
        }
        v.endVisit(this);
    }
}
