package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 PARTITION BATCH 语法节点，保存起始位置、结束位置、every。 */
public class SQLPartitionBatch extends SQLPartition {
    private SQLExpr start;
    private SQLExpr end;
    private SQLExpr every;

    /** 取得起始位置对应的 SQLExpr 子结构。 */
    public SQLExpr getStart() {
        return start;
    }

    /** 把传入的 SQLExpr 直接保存为起始位置。 */
    public void setStart(SQLExpr start) {
        this.start = start;
    }

    /** 取得结束位置对应的 SQLExpr 子结构。 */
    public SQLExpr getEnd() {
        return end;
    }

    /** 把传入的 SQLExpr 直接保存为结束位置。 */
    public void setEnd(SQLExpr end) {
        this.end = end;
    }

    /** 取得 every 对应的 SQLExpr 子结构。 */
    public SQLExpr getEvery() {
        return every;
    }

    /** 把传入的 SQLExpr 直接保存为 every。 */
    public void setEvery(SQLExpr every) {
        this.every = every;
    }

    /** 将当前 SQLPartitionBatch 交给 SQLASTVisitor。访问器要求继续时，依次访问起始位置、结束位置、every，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, start);
            acceptChild(v, end);
            acceptChild(v, every);
        }
        v.endVisit(this);
    }
    /** 构造 SQLPartitionBatch 的副本，将当前实现选择保留的内容带入返回节点。 */
    @Override
    public SQLPartitionBatch clone() {
        SQLPartitionBatch sqlPartitionBatch = new SQLPartitionBatch();
        sqlPartitionBatch.setStart(start);
        sqlPartitionBatch.setEnd(end);
        sqlPartitionBatch.setEvery(every);
        sqlPartitionBatch.setParent(parent);
        return sqlPartitionBatch;
    }
}
