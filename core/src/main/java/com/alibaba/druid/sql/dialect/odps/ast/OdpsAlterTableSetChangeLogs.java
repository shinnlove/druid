package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

/** odps 方言的 ALTER TABLE SET CHANGE LOGS 语法节点，保存值。 */
public class OdpsAlterTableSetChangeLogs extends OdpsObjectImpl
        implements SQLAlterTableItem {
    private SQLExpr value;

    /** 将当前 OdpsAlterTableSetChangeLogs 交给 OdpsASTVisitor。访问器要求继续时，依次访问值，最后回调 endVisit。 */
    @Override
    public void accept0(OdpsASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, value);
        }
        v.endVisit(this);
    }

    /** 取得值对应的 SQLExpr 子结构。 */
    public SQLExpr getValue() {
        return value;
    }

    /** 设置值，并把传入子节点的父引用指向当前 OdpsAlterTableSetChangeLogs，使其能回溯所属语法结构。 */
    public void setValue(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.value = x;
    }
}
