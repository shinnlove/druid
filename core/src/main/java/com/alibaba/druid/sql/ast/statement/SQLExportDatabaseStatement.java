package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 EXPORT DATABASE 语句节点，保存 db、realtime。 */
public class SQLExportDatabaseStatement extends SQLStatementImpl {
    private SQLName db;
    private boolean realtime;

    /** 取得 db 对应的 SQLName 子结构。 */
    public SQLName getDb() {
        return db;
    }

    /** 把传入的 SQLName 直接保存为 db。 */
    public void setDb(SQLName db) {
        this.db = db;
    }

    /** 读取 SQLExportDatabaseStatement 上保存的 realtime 标志。 */
    public boolean isRealtime() {
        return realtime;
    }

    /** 将 realtime 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRealtime(boolean realtime) {
        this.realtime = realtime;
    }

    /** 将当前 SQLExportDatabaseStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 db，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, db);
        }
        v.endVisit(this);
    }
}
