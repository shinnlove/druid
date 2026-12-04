package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 REFRESH TABLE 语句节点，保存名称节点、分区清单。 */
public class SQLRefreshTableStatement extends SQLStatementImpl {
    private SQLExpr name;
    private List<SQLAssignItem> partitions;
    public SQLRefreshTableStatement() {
        partitions = new ArrayList<>();
    }
    /** 将当前 SQLRefreshTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、分区清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, partitions);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLExpr 子结构。 */
    public SQLExpr getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLRefreshTableStatement，使其能回溯所属语法结构。 */
    public void setName(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }

    /** 更新分区清单，后续读取使用当前字段 partitions。 */
    public void setPartitions(List<SQLAssignItem> partitions) {
        this.partitions = partitions;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLRefreshTableStatement，使其能回溯所属语法结构。 */
    public void addPartition(SQLAssignItem partition) {
        if (partition != null) {
            partition.setParent(this);
        }
        this.partitions.add(partition);
    }
}
