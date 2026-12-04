package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Objects;

/** 通用 SQL 的 AT TIME ZONE 表达式节点，保存表达式、timeZone。 */
public class SQLAtTimeZoneExpr extends SQLExprImpl {
    private SQLExpr expr;
    private SQLExpr timeZone;

    public SQLAtTimeZoneExpr() {
    }

    /** 初始化 SQLAtTimeZoneExpr，保存表达式、timeZone。 */
    public SQLAtTimeZoneExpr(SQLExpr expr, SQLExpr timeZone) {
        this.expr = expr;
        this.timeZone = timeZone;
    }

    /** 将当前 SQLAtTimeZoneExpr 交给 SQLASTVisitor。访问器要求继续时，依次访问表达式、timeZone，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, expr);
            acceptChild(visitor, timeZone);
        }
        visitor.endVisit(this);
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLAtTimeZoneExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 取得 timeZone 对应的 SQLExpr 子结构。 */
    public SQLExpr getTimeZone() {
        return timeZone;
    }

    /** 设置 timeZone，并把传入子节点的父引用指向当前 SQLAtTimeZoneExpr，使其能回溯所属语法结构。 */
    public void setTimeZone(SQLExpr timeZone) {
        if (timeZone != null) {
            timeZone.setParent(this);
        }
        this.timeZone = timeZone;
    }

    /** 构造 SQLAtTimeZoneExpr 的副本，表达式、timeZone 使用各自的 clone 复制。 */
    public SQLAtTimeZoneExpr clone() {
        SQLAtTimeZoneExpr x = new SQLAtTimeZoneExpr();

        if (expr != null) {
            x.setExpr(expr.clone());
        }

        if (timeZone != null) {
            x.setTimeZone(timeZone.clone());
        }

        return x;
    }

    /** 比较节点时使用表达式、timeZone。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLAtTimeZoneExpr that = (SQLAtTimeZoneExpr) o;
        return Objects.equals(expr, that.expr) && Objects.equals(timeZone, that.timeZone);
    }

    /** 按本方法选取的相等性字段组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = Objects.hashCode(expr);
        result = 31 * result + Objects.hashCode(timeZone);
        return result;
    }
}
