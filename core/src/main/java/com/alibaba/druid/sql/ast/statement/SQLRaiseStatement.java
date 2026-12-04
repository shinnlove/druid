package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 RAISE 语句节点，保存 message。 */
public class SQLRaiseStatement extends SQLStatementImpl {
    private SQLExpr message;

    /** 取得 message 对应的 SQLExpr 子结构。 */
    public SQLExpr getMessage() {
        return message;
    }

    /** 把传入的 SQLExpr 直接保存为 message。 */
    public void setMessage(SQLExpr message) {
        this.message = message;
    }

    /** 将当前 SQLRaiseStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 message，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, message);
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 message，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        if (message != null) {
            return Collections.<SQLObject>singletonList(message);
        }
        return Collections.emptyList();
    }
}
