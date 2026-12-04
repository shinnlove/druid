package com.alibaba.druid.sql.dialect.clickhouse.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLOrderBy;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLCreateMaterializedViewStatement;
import com.alibaba.druid.sql.dialect.clickhouse.visitor.CKASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** clickhouse 方言的 CK CREATE MATERIALIZED VIEW 语句节点，保存 onCluster、存储引擎、ckPartitionBy 等。 */
public class CKCreateMaterializedViewStatement extends SQLCreateMaterializedViewStatement {
    private String onCluster;
    private SQLExpr engine;
    private SQLExpr ckPartitionBy;
    private SQLExpr primaryKey;
    private SQLOrderBy orderBy;
    private final List<SQLAssignItem> settings = new ArrayList<SQLAssignItem>();
    private boolean populate;

    public CKCreateMaterializedViewStatement() {
        super.dbType = DbType.clickhouse;
    }

    public String getOnCluster() {
        return onCluster;
    }

    /** 将 onCluster 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnCluster(String onCluster) {
        this.onCluster = onCluster;
    }

    /** 取得存储引擎对应的 SQLExpr 子结构。 */
    public SQLExpr getEngine() {
        return engine;
    }

    /** 设置存储引擎，并把传入子节点的父引用指向当前 CKCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setEngine(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.engine = x;
    }

    /** 取得 ckPartitionBy 对应的 SQLExpr 子结构。 */
    public SQLExpr getCkPartitionBy() {
        return ckPartitionBy;
    }

    /** 设置 ckPartitionBy，并把传入子节点的父引用指向当前 CKCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setCkPartitionBy(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.ckPartitionBy = x;
    }

    /** 取得 primaryKey 对应的 SQLExpr 子结构。 */
    public SQLExpr getPrimaryKey() {
        return primaryKey;
    }

    /** 设置 primaryKey，并把传入子节点的父引用指向当前 CKCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setPrimaryKey(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.primaryKey = x;
    }

    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBy() {
        return orderBy;
    }

    /** 设置 ORDER BY 排序子句，并把传入子节点的父引用指向当前 CKCreateMaterializedViewStatement，使其能回溯所属语法结构。 */
    public void setOrderBy(SQLOrderBy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.orderBy = x;
    }

    /** 返回对象持有的 settings 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getSettings() {
        return settings;
    }

    /** 读取 CKCreateMaterializedViewStatement 上保存的 populate 标志。 */
    public boolean isPopulate() {
        return populate;
    }

    /** 将 populate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPopulate(boolean populate) {
        this.populate = populate;
    }

    /**
     * 将当前 CKCreateMaterializedViewStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问存储引擎、ckPartitionBy、primaryKey、ORDER BY 排序子句等，最后回调 endVisit。
     */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof CKASTVisitor) {
            CKASTVisitor ckVisitor = (CKASTVisitor) visitor;
            if (ckVisitor.visit(this)) {
                acceptChild(visitor, getName());
                acceptChild(visitor, getTo());
                acceptChild(visitor, engine);
                acceptChild(visitor, ckPartitionBy);
                acceptChild(visitor, primaryKey);
                acceptChild(visitor, orderBy);
                acceptChild(visitor, settings);
                acceptChild(visitor, getQuery());
            }
            ckVisitor.endVisit(this);
        } else {
            super.accept0(visitor);
        }
    }
}
