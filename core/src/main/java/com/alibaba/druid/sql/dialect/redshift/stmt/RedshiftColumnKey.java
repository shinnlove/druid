package com.alibaba.druid.sql.dialect.redshift.stmt;

import com.alibaba.druid.sql.dialect.redshift.visitor.RedshiftASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** redshift 方言的 COLUMN KEY 语法节点，保存 isDistKey、isSortKey。 */
public class RedshiftColumnKey extends RedshiftColumnConstraint {
    private boolean isDistKey;
    private boolean isSortKey;

    /** 读取 RedshiftColumnKey 上保存的 isDistKey 标志。 */
    public boolean isDistKey() {
        return isDistKey;
    }

    /** 将 isDistKey 标志写入当前 RedshiftColumnKey 实例。 */
    public void setDistKey(boolean distKey) {
        isDistKey = distKey;
    }

    /** 读取 RedshiftColumnKey 上保存的 isSortKey 标志。 */
    public boolean isSortKey() {
        return isSortKey;
    }

    /** 将 isSortKey 标志写入当前 RedshiftColumnKey 实例。 */
    public void setSortKey(boolean sortKey) {
        isSortKey = sortKey;
    }

    /** 根据运行时类型分别处理 RedshiftASTVisitor，对应分支可在此方法中定位。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof RedshiftASTVisitor) {
            ((RedshiftASTVisitor) v).visit(this);
            ((RedshiftASTVisitor) v).endVisit(this);
        }
    }
}
