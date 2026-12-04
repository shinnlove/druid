package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLShowStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/**
 * mysql 方言的 SHOW METADATA LOCK 语法节点，保存模式名。
 *
 * version 1.0
 * Author zzy
 * Date 2019/10/8 20:08
 */
public class DrdsShowMetadataLock extends MySqlStatementImpl implements SQLShowStatement {
    private SQLName schemaName;

    /** 将当前 DrdsShowMetadataLock 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 取得模式名对应的 SQLName 子结构。 */
    public SQLName getSchemaName() {
        return schemaName;
    }

    /** 设置模式名，并把传入子节点的父引用指向当前 DrdsShowMetadataLock，使其能回溯所属语法结构。 */
    public void setSchemaName(SQLName schemaName) {
        schemaName.setParent(this);
        this.schemaName = schemaName;
    }

}
