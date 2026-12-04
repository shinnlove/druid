package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 ALTER TABLE ALGORITHM 语法节点，保存 algorithmType。 */
public class MySqlAlterTableAlgorithm extends MySqlObjectImpl implements SQLAlterTableItem {
    private SQLExpr algorithmType;

    /** 将当前 MySqlAlterTableAlgorithm 交给 MySqlASTVisitor。访问器要求继续时，依次访问 algorithmType，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, algorithmType);
        }
        visitor.endVisit(this);
    }

    /** 取得 algorithmType 对应的 SQLExpr 子结构。 */
    public SQLExpr getAlgorithmType() {
        return algorithmType;
    }

    /** 把传入的 SQLExpr 直接保存为 algorithmType。 */
    public void setAlgorithmType(SQLExpr algorithmType) {
        this.algorithmType = algorithmType;
    }
}
