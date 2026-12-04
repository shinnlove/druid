package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** postgresql 方言的 CONNECT TO 语句节点，保存目标节点。 */
public class PGConnectToStatement extends SQLStatementImpl implements PGSQLStatement {
    private SQLName target;

    /** 构造时将 postgresql 方言传给父类作为解析或输出上下文。 */
    public PGConnectToStatement() {
        super(DbType.postgresql);
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            this.accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGConnectToStatement 交给 PGASTVisitor。访问器要求继续时，依次访问目标节点，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, target);
        }
        v.endVisit(this);
    }

    /** 取得目标节点对应的 SQLName 子结构。 */
    public SQLName getTarget() {
        return target;
    }

    /** 设置目标节点，并把传入子节点的父引用指向当前 PGConnectToStatement，使其能回溯所属语法结构。 */
    public void setTarget(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.target = x;
    }
}
