package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 CURRENT USER 表达式节点。 */
public class SQLCurrentUserExpr extends SQLExprImpl {
    public SQLCurrentUserExpr() {
    }

    /** 将当前 SQLCurrentUserExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        v.visit(this);
        v.endVisit(this);
    }

    /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
    @Override
    public boolean equals(Object o) {
        if (o == null) {
            return false;
        }

        if (this == o) {
            return true;
        }

        return getClass() == o.getClass();
    }

    @Override
    public int hashCode() {
        return 0;
    }

    /** 构造 SQLCurrentUserExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLCurrentUserExpr clone() {
        return new SQLCurrentUserExpr();
    }
}
