package com.alibaba.druid.sql.dialect.sqlite.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.sqlite.visitor.SQLiteASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** sqlite 方言的 ITE REINDEX 语句节点，保存名称节点。 */
public class SQLiteReindexStatement extends SQLStatementImpl {
    private SQLName name;

    /** 构造时将 sqlite 方言传给父类作为解析或输出上下文。 */
    public SQLiteReindexStatement() {
        super(DbType.sqlite);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLiteReindexStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 将通用访问器分派到 SQLiteASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof SQLiteASTVisitor) {
            accept0((SQLiteASTVisitor) v);
        }
    }

    /** 将当前 SQLiteReindexStatement 交给 SQLiteASTVisitor。访问器要求继续时，依次访问名称节点，最后回调 endVisit。 */
    protected void accept0(SQLiteASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, name);
        }
        v.endVisit(this);
    }
}
