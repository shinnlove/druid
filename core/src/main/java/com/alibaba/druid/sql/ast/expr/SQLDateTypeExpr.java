package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLDataType;

/** 通用 SQL 的 DATE TYPE 表达式节点。 */
public abstract class SQLDateTypeExpr extends SQLTypeExpr {
    /** 通过父类构造入口传递 sqlDataType。 */
    public SQLDateTypeExpr(SQLDataType sqlDataType) {
        super(sqlDataType);
    }

    @Override
    public abstract Object getValue();

    @Override
    public abstract SQLTypeExpr clone();
}
