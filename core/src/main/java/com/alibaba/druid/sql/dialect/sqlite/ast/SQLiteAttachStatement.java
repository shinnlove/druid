package com.alibaba.druid.sql.dialect.sqlite.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.sqlite.visitor.SQLiteASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** sqlite 方言的 ITE ATTACH 语句节点，保存数据库名、模式名。 */
public class SQLiteAttachStatement extends SQLStatementImpl {
    private SQLExpr database;
    private SQLName schemaName;

    /** 构造时将 sqlite 方言传给父类作为解析或输出上下文。 */
    public SQLiteAttachStatement() {
        super(DbType.sqlite);
    }

    /** 取得数据库名对应的 SQLExpr 子结构。 */
    public SQLExpr getDatabase() {
        return database;
    }

    /** 设置数据库名，并把传入子节点的父引用指向当前 SQLiteAttachStatement，使其能回溯所属语法结构。 */
    public void setDatabase(SQLExpr database) {
        if (database != null) {
            database.setParent(this);
        }
        this.database = database;
    }

    /** 取得模式名对应的 SQLName 子结构。 */
    public SQLName getSchemaName() {
        return schemaName;
    }

    /** 设置模式名，并把传入子节点的父引用指向当前 SQLiteAttachStatement，使其能回溯所属语法结构。 */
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

    /** 将当前 SQLiteAttachStatement 交给 SQLiteASTVisitor。访问器要求继续时，依次访问数据库名、模式名，最后回调 endVisit。 */
    protected void accept0(SQLiteASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, database);
            acceptChild(v, schemaName);
        }
        v.endVisit(this);
    }
}
