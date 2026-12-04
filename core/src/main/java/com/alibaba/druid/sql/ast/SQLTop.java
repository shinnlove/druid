package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 TOP 语法节点，保存表达式、percent、withTies 等。 */
public class SQLTop extends SQLObjectImpl implements SQLReplaceable {
    private SQLExpr expr;
    private boolean percent;
    private boolean withTies;
    private boolean parentheses;

    public SQLTop() {}
    public SQLTop(SQLExpr expr) {
        this.setExpr(expr);
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLTop，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 复用同名重载，实际传入 new SQLIntegerExpr(expr)。 */
    public void setExpr(int expr) {
        this.setExpr(new SQLIntegerExpr(expr));
    }

    /** 读取 SQLTop 上保存的 percent 标志。 */
    public boolean isPercent() {
        return percent;
    }

    /** 将 percent 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPercent(boolean percent) {
        this.percent = percent;
    }

    /** 读取 SQLTop 上保存的 withTies 标志。 */
    public boolean isWithTies() {
        return withTies;
    }

    /** 将 withTies 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithTies(boolean withTies) {
        this.withTies = withTies;
    }

    /** 读取 SQLTop 上保存的 parentheses 标志。 */
    public boolean isParentheses() {
        return parentheses;
    }

    /** 将 parentheses 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setParentheses(boolean parentheses) {
        this.parentheses = parentheses;
    }

    /** 构造 SQLTop 的副本，表达式使用各自的 clone 复制。 */
    public SQLTop clone() {
        SQLTop x = new SQLTop();
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        x.withTies = withTies;
        x.percent = percent;
        x.parentheses = parentheses;
        return x;
    }

    /** 将当前 SQLTop 交给 SQLASTVisitor。访问器要求继续时，依次访问表达式，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, this.expr);
        }
        v.endVisit(this);
    }

    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (expr == this.expr) {
            this.expr = target;
        }
        return false;
    }
}
