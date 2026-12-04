package com.alibaba.druid.sql.dialect.dm.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.dm.visitor.DmASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** dm 方言的 DM SELECT 语句节点。 */
public class DmSelectStatement extends SQLSelectStatement {
    /** 构造时将 dm 方言传给父类作为解析或输出上下文。 */
    public DmSelectStatement() {
        super(DbType.dm);
    }

    /** 构造时将 dm 方言传给父类作为解析或输出上下文。 */
    public DmSelectStatement(SQLSelect select) {
        super(select, DbType.dm);
    }

    /** 将通用访问器分派到 DmASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof DmASTVisitor) {
            accept0((DmASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 DmSelectStatement 交给 DmASTVisitor。访问器要求继续时，依次访问查询节点，最后回调 endVisit。 */
    public void accept0(DmASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.select);
        }
        visitor.endVisit(this);
    }
}
