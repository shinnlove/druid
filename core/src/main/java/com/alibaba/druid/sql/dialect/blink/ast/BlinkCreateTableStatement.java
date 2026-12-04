package com.alibaba.druid.sql.dialect.blink.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;

/** blink 方言的 CREATE TABLE 语句节点，保存 periodFor。 */
public class BlinkCreateTableStatement extends SQLCreateTableStatement {
    private SQLExpr periodFor;

    public BlinkCreateTableStatement() {
        dbType = DbType.blink;
    }

    /** 取得 periodFor 对应的 SQLExpr 子结构。 */
    public SQLExpr getPeriodFor() {
        return periodFor;
    }

    /** 设置 periodFor，并把传入子节点的父引用指向当前 BlinkCreateTableStatement，使其能回溯所属语法结构。 */
    public void setPeriodFor(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.periodFor = x;
    }
}
