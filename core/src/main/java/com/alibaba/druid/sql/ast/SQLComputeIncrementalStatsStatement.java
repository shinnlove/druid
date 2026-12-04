package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 COMPUTE INCREMENTAL STATS 语句节点，保存名称节点、分区定义。 */
public class SQLComputeIncrementalStatsStatement extends SQLStatementImpl {
    private SQLExpr name;
    private SQLExpr partition;

    /** 取得名称节点对应的 SQLExpr 子结构。 */
    public SQLExpr getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLComputeIncrementalStatsStatement，使其能回溯所属语法结构。 */
    public void setName(SQLExpr name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得分区定义对应的 SQLExpr 子结构。 */
    public SQLExpr getPartition() {
        return partition;
    }

    /** 设置分区定义，并把传入子节点的父引用指向当前 SQLComputeIncrementalStatsStatement，使其能回溯所属语法结构。 */
    public void setPartition(SQLExpr partition) {
        if (partition != null) {
            partition.setParent(this);
        }
        this.partition = partition;
    }

    /** 将当前 SQLComputeIncrementalStatsStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、分区定义，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, name);
            acceptChild(v, partition);
        }
        v.endVisit(this);
    }
}
