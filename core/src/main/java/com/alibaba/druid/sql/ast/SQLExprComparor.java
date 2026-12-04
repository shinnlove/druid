package com.alibaba.druid.sql.ast;

import java.util.Comparator;

/** 通用 SQL 的 EXPR COMPAROR 表达式节点。 */
public class SQLExprComparor implements Comparator<SQLExpr> {
    public static final SQLExprComparor instance = new SQLExprComparor();

    @Override
    public int compare(SQLExpr a, SQLExpr b) {
        return compareTo(a, b);
    }

    /** 根据运行时类型分别处理 Comparable，对应分支可在此方法中定位。 */
    public static int compareTo(SQLExpr a, SQLExpr b) {
        if (a == null && b == null) {
            return 0;
        }

        if (a == null) {
            return -1;
        }

        if (b == null) {
            return 1;
        }

        if (a.getClass() == b.getClass() && a instanceof Comparable) {
            return ((Comparable) a).compareTo(b);
        }

        return a.getClass().getName().compareTo(b.getClass().getName());
    }

}
