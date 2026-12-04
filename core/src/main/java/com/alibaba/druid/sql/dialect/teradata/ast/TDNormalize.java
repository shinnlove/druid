package com.alibaba.druid.sql.dialect.teradata.ast;

import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.dialect.teradata.visitor.TDASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** teradata 方言的 TD NORMALIZE 语法节点，保存 meets、overlaps、meetsFirst。 */
public class TDNormalize extends SQLObjectImpl implements TDObject {
    private boolean meets;
    private boolean overlaps;
    private boolean meetsFirst;

    /** 读取 TDNormalize 上保存的 meets 标志。 */
    public boolean isMeets() {
        return meets;
    }

    /** 将 meets 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMeets(boolean meets) {
        this.meets = meets;
    }

    /** 读取 TDNormalize 上保存的 overlaps 标志。 */
    public boolean isOverlaps() {
        return overlaps;
    }

    /** 将 overlaps 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOverlaps(boolean overlaps) {
        this.overlaps = overlaps;
    }

    /** 读取 TDNormalize 上保存的 meetsFirst 标志。 */
    public boolean isMeetsFirst() {
        return meetsFirst;
    }

    /** 将 meetsFirst 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMeetsFirst(boolean meetsFirst) {
        this.meetsFirst = meetsFirst;
    }

    /** 将通用访问器分派到 TDASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof TDASTVisitor) {
            accept0((TDASTVisitor) v);
        }
    }

    /** 将当前 TDNormalize 交给 TDASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(TDASTVisitor visitor) {
        if (visitor.visit(this)) {
            visitor.endVisit(this);
        }
    }
}
