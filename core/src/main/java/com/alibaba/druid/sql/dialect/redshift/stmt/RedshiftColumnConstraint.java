package com.alibaba.druid.sql.dialect.redshift.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLColumnConstraint;
import com.alibaba.druid.sql.ast.statement.SQLConstraintImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** redshift 方言的 COLUMN CONSTRAINT 语法节点。 */
public class RedshiftColumnConstraint extends SQLConstraintImpl implements SQLColumnConstraint {
    public RedshiftColumnConstraint() {
        dbType = DbType.redshift;
    }
    @Override
    protected void accept0(SQLASTVisitor v) {}

    /** 新建 RedshiftColumnConstraint，交给 cloneTo 复制节点内容后返回。 */
    @Override
    public RedshiftColumnConstraint clone() {
        RedshiftColumnConstraint redshiftColumnConstraint = new RedshiftColumnConstraint();
        cloneTo(redshiftColumnConstraint);
        return redshiftColumnConstraint;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(RedshiftColumnConstraint x) {
        super.cloneTo(x);
        x.dbType = dbType;
    }
}
