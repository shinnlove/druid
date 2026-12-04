package com.alibaba.druid.sql.dialect.redshift.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.redshift.visitor.RedshiftASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** redshift 方言的 SORT KEY 语法节点，保存 compound、interleaved、auto 等。 */
public class RedshiftSortKey extends RedshiftObjectImpl {
    private boolean compound;
    private boolean interleaved;
    private boolean auto;
    private List<SQLExpr> columns;

    public RedshiftSortKey() {
        compound = false;
        interleaved = false;
        auto = false;
        columns = new ArrayList<>();
    }

    /** 读取 RedshiftSortKey 上保存的 compound 标志。 */
    public boolean isCompound() {
        return compound;
    }

    /** 将 compound 标志写入当前 RedshiftSortKey 实例。 */
    public void setCompound(boolean compound) {
        this.compound = compound;
    }

    /** 读取 RedshiftSortKey 上保存的 interleaved 标志。 */
    public boolean isInterleaved() {
        return interleaved;
    }

    /** 将 interleaved 标志写入当前 RedshiftSortKey 实例。 */
    public void setInterleaved(boolean interleaved) {
        this.interleaved = interleaved;
    }

    /** 读取 RedshiftSortKey 上保存的 auto 标志。 */
    public boolean isAuto() {
        return auto;
    }

    /** 将 auto 标志写入当前 RedshiftSortKey 实例。 */
    public void setAuto(boolean auto) {
        this.auto = auto;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 RedshiftSortKey，使其能回溯所属语法结构。 */
    public void addColumn(SQLExpr sqlExpr) {
        if (sqlExpr != null) {
            sqlExpr.setParent(this);
            columns.add(sqlExpr);
        }
    }

    /** 将通用访问器分派到 RedshiftASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof RedshiftASTVisitor) {
            accept0((RedshiftASTVisitor) v);
        }
    }

    /** 将当前 RedshiftSortKey 交给 RedshiftASTVisitor。访问器要求继续时，依次访问列清单，最后回调 endVisit。 */
    @Override
    public void accept0(RedshiftASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columns);
            visitor.endVisit(this);
        }
    }
}
