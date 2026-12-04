package com.alibaba.druid.sql.dialect.gaussdb.ast;

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.dialect.gaussdb.visitor.GaussDbASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** gaussdb 方言的 DISTRIBUTE BY 语法节点，保存 subPartitionBy、distributions、storeIn 等。 */
public class GaussDbDistributeBy extends GaussDbObjectImpl {
    protected SQLSubPartitionBy subPartitionBy;
    protected List<SQLPartition> distributions = new ArrayList<>();
    protected List<SQLName> storeIn = new ArrayList<SQLName>();
    protected List<SQLExpr> columns = new ArrayList<SQLExpr>();
    protected SQLName type;

    protected SQLIntegerExpr lifeCycle;

    /** 返回对象持有的 distributions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLPartition> getDistributions() {
        return distributions;
    }

    /** 把传入的 SQLName 直接保存为类型标记。 */
    public void setType(SQLName type) {
        this.type = type;
    }

    /** 取得类型标记对应的 SQLName 子结构。 */
    public SQLName getType() {
        return type;
    }

    /** 追加 distribution，并把传入子节点的父引用指向当前 GaussDbDistributeBy，使其能回溯所属语法结构。 */
    public void addDistribution(SQLPartitionSingle distribution) {
        if (distribution != null) {
            distribution.setParent(this);
        }
        this.distributions.add(distribution);
    }

    /** 取得 subPartitionBy 对应的 SQLSubPartitionBy 子结构。 */
    public SQLSubPartitionBy getSubPartitionBy() {
        return subPartitionBy;
    }

    /** 设置 subPartitionBy，并把传入子节点的父引用指向当前 GaussDbDistributeBy，使其能回溯所属语法结构。 */
    public void setSubPartitionBy(SQLSubPartitionBy subPartitionBy) {
        if (subPartitionBy != null) {
            subPartitionBy.setParent(this);
        }
        this.subPartitionBy = subPartitionBy;
    }

    /** 返回对象持有的 storeIn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getStoreIn() {
        return storeIn;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 GaussDbDistributeBy，使其能回溯所属语法结构。 */
    public void addColumn(SQLExpr column) {
        if (column != null) {
            column.setParent(this);
        }
        this.columns.add(column);
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public boolean isDistributionColumn(long columnNameHashCode64) {
        for (SQLExpr column : columns) {
            if (column instanceof SQLIdentifierExpr
                    && ((SQLIdentifierExpr) column)
                    .nameHashCode64() == columnNameHashCode64) {
                return true;
            }
        }

        if (subPartitionBy != null) {
            return subPartitionBy.isPartitionByColumn(columnNameHashCode64);
        }
        return false;
    }

    /** 取得 lifeCycle 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getLifeCycle() {
        return lifeCycle;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 lifeCycle。 */
    public void setLifeCycle(SQLIntegerExpr x) {
        this.lifeCycle = x;
    }

    /** 将当前 GaussDbDistributeBy 交给 SQLASTVisitor。访问器要求继续时，依次访问列清单、distributions、storeIn、lifeCycle 等。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof GaussDbASTVisitor) {
            GaussDbASTVisitor vv = (GaussDbASTVisitor) v;
            if (vv.visit(this)) {
                acceptChild(v, this.columns);
                acceptChild(v, this.distributions);
                acceptChild(v, this.storeIn);
                acceptChild(v, this.lifeCycle);
                acceptChild(v, this.type);
                acceptChild(v, this.subPartitionBy);
            }
        }
    }
}
