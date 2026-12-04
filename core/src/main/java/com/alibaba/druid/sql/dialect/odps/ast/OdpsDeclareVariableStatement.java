package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

/** odps 方言的 DECLARE VARIABLE 语句节点，保存 variant、SQL 数据类型、initValue。 */
public class OdpsDeclareVariableStatement extends OdpsStatementImpl {
    private String variant;
    private SQLDataType dataType;
    private SQLExpr initValue;

    public OdpsDeclareVariableStatement() {
    }

    /** 初始化 OdpsDeclareVariableStatement，保存 variant、initValue。 */
    public OdpsDeclareVariableStatement(String variant, SQLExpr initValue) {
        this.variant = variant;
        this.initValue = initValue;
    }

    /** 将当前 OdpsDeclareVariableStatement 交给 OdpsASTVisitor。访问器要求继续时，依次访问 SQL 数据类型、initValue，最后回调 endVisit。 */
    @Override
    protected void accept0(OdpsASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, dataType);
            acceptChild(v, initValue);
        }
        v.endVisit(this);
    }

    /** 返回 variant 字段，同一属性也由 OdpsDeclareVariableStatement 访问。 */
    public String getVariant() {
        return variant;
    }

    /** 更新 variant，同一字段也在 OdpsDeclareVariableStatement 中使用。 */
    public void setVariant(String variant) {
        this.variant = variant;
    }

    /** 取得 initValue 对应的 SQLExpr 子结构。 */
    public SQLExpr getInitValue() {
        return initValue;
    }

    /** 设置 initValue，并把传入子节点的父引用指向当前 OdpsDeclareVariableStatement，使其能回溯所属语法结构。 */
    public void setInitValue(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.initValue = x;
    }

    /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
    public SQLDataType getDataType() {
        return dataType;
    }

    /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 OdpsDeclareVariableStatement，使其能回溯所属语法结构。 */
    public void setDataType(SQLDataType x) {
        if (x != null) {
            x.setParent(this);
        }
        this.dataType = x;
    }
}
