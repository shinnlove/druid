package com.alibaba.druid.sql.dialect.presto.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLColumnConstraint;
import com.alibaba.druid.sql.ast.statement.SQLConstraintImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** presto 方言的 COLUMN CONSTRAINT 语法节点。 */
public class PrestoColumnConstraint extends SQLConstraintImpl implements SQLColumnConstraint {
    public PrestoColumnConstraint() {
        dbType = DbType.presto;
    }
    @Override
    protected void accept0(SQLASTVisitor v) {}

    /** 新建 PrestoColumnConstraint，交给 cloneTo 复制节点内容后返回。 */
    @Override
    public PrestoColumnConstraint clone() {
        PrestoColumnConstraint prestoColumnConstraint = new PrestoColumnConstraint();
        cloneTo(prestoColumnConstraint);
        return prestoColumnConstraint;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(PrestoColumnConstraint x) {
        super.cloneTo(x);
        x.dbType = dbType;
    }
}
