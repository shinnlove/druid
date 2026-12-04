package com.alibaba.druid.sql.dialect.sqlite.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.sqlite.visitor.SQLiteASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** sqlite 方言的 ITE DETACH 语句节点，保存模式名。 */
public class SQLiteDetachStatement extends SQLStatementImpl {
    private SQLName schemaName;

    /** 构造时将 sqlite 方言传给父类作为解析或输出上下文。 */
    public SQLiteDetachStatement() {
        super(DbType.sqlite);
    }

    /** 取得模式名对应的 SQLName 子结构。 */
    public SQLName getSchemaName() {
        return schemaName;
    }

    /** 设置模式名，并把传入子节点的父引用指向当前 SQLiteDetachStatement，使其能回溯所属语法结构。 */
    public void setSchemaName(SQLName schemaName) {
        if (schemaName != null) {
            schemaName.setParent(this);
        }
        this.schemaName = schemaName;
    }

    /** 将通用访问器分派到 SQLiteASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof SQLiteASTVisitor) {
            accept0((SQLiteASTVisitor) v);
        }
    }

    /** 将当前 SQLiteDetachStatement 交给 SQLiteASTVisitor。访问器要求继续时，依次访问模式名，最后回调 endVisit。 */
    protected void accept0(SQLiteASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, schemaName);
        }
        v.endVisit(this);
    }
}
