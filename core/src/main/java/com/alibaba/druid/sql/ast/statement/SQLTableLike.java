package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 TABLE LIKE 语法节点，保存表节点、includeProperties、includeDistribution 等。 */
public class SQLTableLike extends SQLObjectImpl implements SQLTableElement {
    private SQLExprTableSource table;
    private boolean includeProperties;
    private boolean includeDistribution;
    private boolean excludeProperties;
    private boolean excludeDistribution;

    /** 将当前 SQLTableLike 交给 SQLASTVisitor。访问器要求继续时，依次访问表节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, table);
        }
        v.endVisit(this);
    }

    /** 构造 SQLTableLike 的副本，表节点使用各自的 clone 复制。 */
    public SQLTableLike clone() {
        SQLTableLike x = new SQLTableLike();
        if (table != null) {
            x.setTable(table.clone());
        }

        return x;
    }

    /** 取得表节点对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTable() {
        return table;
    }

    /** 设置表节点，并把传入子节点的父引用指向当前 SQLTableLike，使其能回溯所属语法结构。 */
    public void setTable(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.table = x;
    }

    /** 读取 SQLTableLike 上保存的 includeProperties 标志。 */
    public boolean isIncludeProperties() {
        return includeProperties;
    }

    /** 将 includeProperties 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIncludeProperties(boolean includeProperties) {
        this.includeProperties = includeProperties;
    }

    /** 读取 SQLTableLike 上保存的 excludeProperties 标志。 */
    public boolean isExcludeProperties() {
        return excludeProperties;
    }

    /** 将 excludeProperties 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExcludeProperties(boolean excludeProperties) {
        this.excludeProperties = excludeProperties;
    }

    /** 读取 SQLTableLike 上保存的 includeDistribution 标志。 */
    public boolean isIncludeDistribution() {
        return includeDistribution;
    }

    /** 将 includeDistribution 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIncludeDistribution(boolean includeDistribution) {
        this.includeDistribution = includeDistribution;
    }

    /** 读取 SQLTableLike 上保存的 excludeDistribution 标志。 */
    public boolean isExcludeDistribution() {
        return excludeDistribution;
    }

    /** 将 excludeDistribution 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExcludeDistribution(boolean excludeDistribution) {
        this.excludeDistribution = excludeDistribution;
    }
}
