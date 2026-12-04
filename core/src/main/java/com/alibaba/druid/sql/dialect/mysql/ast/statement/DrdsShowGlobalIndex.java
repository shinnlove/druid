package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLShowStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/**
 * mysql 方言的 SHOW GLOBAL INDEX 语法节点，保存表名。
 *
 * version 1.0
 * Author zzy
 * Date 2019/10/8 20:06
 */
public class DrdsShowGlobalIndex extends MySqlStatementImpl implements SQLShowStatement {
    private SQLName tableName;

    /** 将当前 DrdsShowGlobalIndex 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 取得表名对应的 SQLName 子结构。 */
    public SQLName getTableName() {
        return tableName;
    }

    /** 设置表名，并把传入子节点的父引用指向当前 DrdsShowGlobalIndex，使其能回溯所属语法结构。 */
    public void setTableName(SQLName tableName) {
        tableName.setParent(this);
        this.tableName = tableName;
    }

}
