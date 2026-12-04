package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLObjectImpl;

/** 通用 SQL 的 SELECT QUERY BASE 语法节点，保存 parenthesized。 */
public abstract class SQLSelectQueryBase extends SQLObjectImpl implements SQLSelectQuery {
    protected boolean parenthesized;

    /** 读取 SQLSelectQueryBase 上保存的 parenthesized 标志。 */
    @Override
    public boolean isParenthesized() {
        return parenthesized;
    }

    /** 更新 parenthesized，同一字段也在 cloneTo 中使用。 */
    @Override
    public void setParenthesized(boolean parenthesized) {
        this.parenthesized = parenthesized;
    }

    public abstract SQLSelectQueryBase clone();

    /** 由 x.setParenthesized 完成当前操作。 */
    protected void cloneTo(SQLSelectQueryBase x) {
        x.setParenthesized(this.parenthesized);
    }
}
