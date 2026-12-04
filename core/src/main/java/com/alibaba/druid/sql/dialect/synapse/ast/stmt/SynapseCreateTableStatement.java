package com.alibaba.druid.sql.dialect.synapse.ast.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.synapse.visitor.SynapseASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** synapse 方言的 CREATE TABLE 语句节点，保存 distribution、clusteredIndexColumns、isDistributionHash。 */
public class SynapseCreateTableStatement extends SQLCreateTableStatement {
    private SQLExpr distribution;
    private List<SQLExpr> clusteredIndexColumns = new ArrayList<>();
    private boolean isDistributionHash;

    public SynapseCreateTableStatement() {
        super();
    }

    /** 将通用访问器分派到 SynapseASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof SynapseASTVisitor) {
            accept0((SynapseASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 SynapseCreateTableStatement 交给 SynapseASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    protected void accept0(SynapseASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, getTableSource());
            acceptChild(visitor, getTableElementList());
            acceptChild(visitor, getInherits());
            acceptChild(visitor, getSelect());
        }
        visitor.endVisit(this);
    }

    /** 取得 distribution 对应的 SQLExpr 子结构。 */
    public SQLExpr getDistribution() {
        return distribution;
    }

    /** 把传入的 SQLExpr 直接保存为 distribution。 */
    public void setDistribution(SQLExpr distribution) {
        this.distribution = distribution;
    }

    /** 返回对象持有的 clusteredIndexColumns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getClusteredIndexColumns() {
        return clusteredIndexColumns;
    }

    /** 将 clusteredIndexColumns 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setClusteredIndexColumns(List<SQLExpr> clusteredIndexColumns) {
        this.clusteredIndexColumns = clusteredIndexColumns;
    }

    /** 读取 SynapseCreateTableStatement 上保存的 isDistributionHash 标志。 */
    public boolean isDistributionHash() {
        return isDistributionHash;
    }

    /** 将 isDistributionHash 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDistributionHash(boolean distributionHash) {
        isDistributionHash = distributionHash;
    }
}
