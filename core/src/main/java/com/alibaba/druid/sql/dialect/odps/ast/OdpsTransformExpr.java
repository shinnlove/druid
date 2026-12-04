package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.ast.statement.SQLExternalRecordFormat;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** odps 方言的 TRANSFORM 表达式节点，保存 inputRowFormat、inputColumns、outputColumns 等。 */
public class OdpsTransformExpr extends SQLExprImpl implements OdpsObject {
    private SQLExternalRecordFormat inputRowFormat;
    private final List<SQLExpr> inputColumns = new ArrayList<>();
    private final List<SQLColumnDefinition> outputColumns = new ArrayList<>();
    private SQLExpr using;
    private final List<SQLExpr> resources = new ArrayList<>();
    private SQLExternalRecordFormat outputRowFormat;

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        accept0((OdpsASTVisitor) v);
    }

    /** 将当前 OdpsTransformExpr 交给 OdpsASTVisitor。访问器要求继续时，依次访问 inputColumns、outputColumns，最后回调 endVisit。 */
    @Override
    public void accept0(OdpsASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, inputColumns);
            acceptChild(v, outputColumns);
        }
        v.endVisit(this);
    }

    @Override
    public SQLExpr clone() {
        return null;
    }

    /** 取得 inputRowFormat 对应的 SQLExternalRecordFormat 子结构。 */
    public SQLExternalRecordFormat getInputRowFormat() {
        return inputRowFormat;
    }

    /** 把传入的 SQLExternalRecordFormat 直接保存为 inputRowFormat。 */
    public void setInputRowFormat(SQLExternalRecordFormat inputRowFormat) {
        this.inputRowFormat = inputRowFormat;
    }

    /** 返回对象持有的 inputColumns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getInputColumns() {
        return inputColumns;
    }

    /** 返回对象持有的 outputColumns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLColumnDefinition> getOutputColumns() {
        return outputColumns;
    }

    /** 取得 USING 子句对应的 SQLExpr 子结构。 */
    public SQLExpr getUsing() {
        return using;
    }

    /** 把传入的 SQLExpr 直接保存为 USING 子句。 */
    public void setUsing(SQLExpr using) {
        this.using = using;
    }

    /** 取得 outputRowFormat 对应的 SQLExternalRecordFormat 子结构。 */
    public SQLExternalRecordFormat getOutputRowFormat() {
        return outputRowFormat;
    }

    /** 把传入的 SQLExternalRecordFormat 直接保存为 outputRowFormat。 */
    public void setOutputRowFormat(SQLExternalRecordFormat outputRowFormat) {
        this.outputRowFormat = outputRowFormat;
    }

    /** 返回对象持有的 resources 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getResources() {
        return resources;
    }
}
