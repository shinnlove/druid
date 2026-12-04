package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/**
 * mysql 方言的 ALTER TABLE LOCK 语法节点，保存 lockType。
 *
 * version 1.0
 * Author zzy
 * Date 2019-06-03 15:50
 */
public class MySqlAlterTableLock extends MySqlObjectImpl implements SQLAlterTableItem {
    private SQLExpr lockType;

    /** 将当前 MySqlAlterTableLock 交给 MySqlASTVisitor。访问器要求继续时，依次访问 lockType，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, lockType);
        }
        visitor.endVisit(this);
    }

    /** 取得 lockType 对应的 SQLExpr 子结构。 */
    public SQLExpr getLockType() {
        return lockType;
    }

    /** 把传入的 SQLExpr 直接保存为 lockType。 */
    public void setLockType(SQLExpr lockType) {
        this.lockType = lockType;
    }
}
