package com.alibaba.druid.sql.dialect.clickhouse.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLColumnConstraint;
import com.alibaba.druid.sql.ast.statement.SQLConstraintImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** clickhouse 方言的 COLUMN CONSTRAINT 语法节点。 */
public class ClickhouseColumnConstraint extends SQLConstraintImpl implements SQLColumnConstraint {
    public ClickhouseColumnConstraint() {
        dbType = DbType.clickhouse;
    }
    @Override
    protected void accept0(SQLASTVisitor v) {}

    /** 新建 ClickhouseColumnConstraint，交给 cloneTo 复制节点内容后返回。 */
    @Override
    public ClickhouseColumnConstraint clone() {
        ClickhouseColumnConstraint clickhouseColumnConstraint = new ClickhouseColumnConstraint();
        cloneTo(clickhouseColumnConstraint);
        return clickhouseColumnConstraint;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(ClickhouseColumnConstraint x) {
        super.cloneTo(x);
        x.dbType = dbType;
    }
}
