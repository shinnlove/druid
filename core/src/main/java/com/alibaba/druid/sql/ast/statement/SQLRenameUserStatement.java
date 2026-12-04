package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 RENAME USER 语句节点，保存名称节点、to。 */
public class SQLRenameUserStatement extends SQLStatementImpl {
    private SQLName name;
    private SQLName to;

    public SQLRenameUserStatement() {
        dbType = DbType.mysql;
    }

    /** 将当前 SQLRenameUserStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、to，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, name);
            acceptChild(v, to);
        }
        v.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 取得 to 对应的 SQLName 子结构。 */
    public SQLName getTo() {
        return to;
    }

    /** 把传入的 SQLName 直接保存为 to。 */
    public void setTo(SQLName to) {
        this.to = to;
    }
}
