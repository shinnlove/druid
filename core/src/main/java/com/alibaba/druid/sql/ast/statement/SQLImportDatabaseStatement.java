package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 IMPORT DATABASE 语句节点，保存 db、status。 */
public class SQLImportDatabaseStatement extends SQLStatementImpl {
    private SQLName db;
    private SQLName status;

    /** 取得 db 对应的 SQLName 子结构。 */
    public SQLName getDb() {
        return db;
    }

    /** 把传入的 SQLName 直接保存为 db。 */
    public void setDb(SQLName db) {
        this.db = db;
    }

    /** 取得 status 对应的 SQLName 子结构。 */
    public SQLName getStatus() {
        return status;
    }

    /** 把传入的 SQLName 直接保存为 status。 */
    public void setStatus(SQLName status) {
        this.status = status;
    }

    /** 将当前 SQLImportDatabaseStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 db、status，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, db);
            acceptChild(v, status);
        }
        v.endVisit(this);
    }
}
