package com.alibaba.druid.sql.dialect.dm.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.dialect.dm.visitor.DmASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** dm 方言的 DM INSERT 语句节点。 */
public class DmInsertStatement extends SQLInsertStatement {
    public DmInsertStatement() {
        dbType = DbType.dm;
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

    /** 将当前 DmInsertStatement 交给 DmASTVisitor。访问器要求继续时，依次访问表来源、列清单、valuesList 列表、查询主体，最后回调 endVisit。 */
    public void accept0(DmASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.tableSource);
            acceptChild(visitor, this.columns);
            acceptChild(visitor, this.valuesList);
            acceptChild(visitor, this.query);
        }
        visitor.endVisit(this);
    }
}
