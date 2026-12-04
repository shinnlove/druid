package com.alibaba.druid.sql.dialect.sqlserver.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerStatement;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** sqlserver 方言的 SERVER THROW 语句节点，保存 errorNumber、message、state。 */
public class SQLServerThrowStatement extends SQLStatementImpl implements SQLServerStatement {
    private SQLExpr errorNumber;
    private SQLExpr message;
    private SQLExpr state;

    /** 构造时将 sqlserver 方言传给父类作为解析或输出上下文。 */
    public SQLServerThrowStatement() {
        super(DbType.sqlserver);
    }

    /** 取得 errorNumber 对应的 SQLExpr 子结构。 */
    public SQLExpr getErrorNumber() {
        return errorNumber;
    }

    /** 设置 errorNumber，并把传入子节点的父引用指向当前 SQLServerThrowStatement，使其能回溯所属语法结构。 */
    public void setErrorNumber(SQLExpr errorNumber) {
        if (errorNumber != null) {
            errorNumber.setParent(this);
        }
        this.errorNumber = errorNumber;
    }

    /** 取得 message 对应的 SQLExpr 子结构。 */
    public SQLExpr getMessage() {
        return message;
    }

    /** 设置 message，并把传入子节点的父引用指向当前 SQLServerThrowStatement，使其能回溯所属语法结构。 */
    public void setMessage(SQLExpr message) {
        if (message != null) {
            message.setParent(this);
        }
        this.message = message;
    }

    /** 取得 state 对应的 SQLExpr 子结构。 */
    public SQLExpr getState() {
        return state;
    }

    /** 设置 state，并把传入子节点的父引用指向当前 SQLServerThrowStatement，使其能回溯所属语法结构。 */
    public void setState(SQLExpr state) {
        if (state != null) {
            state.setParent(this);
        }
        this.state = state;
    }

    /** 将通用访问器分派到 SQLServerASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof SQLServerASTVisitor) {
            accept0((SQLServerASTVisitor) visitor);
        }
    }

    /** 将当前 SQLServerThrowStatement 交给 SQLServerASTVisitor。访问器要求继续时，依次访问 errorNumber、message、state，最后回调 endVisit。 */
    @Override
    public void accept0(SQLServerASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, errorNumber);
            acceptChild(visitor, message);
            acceptChild(visitor, state);
        }
        visitor.endVisit(this);
    }
}
