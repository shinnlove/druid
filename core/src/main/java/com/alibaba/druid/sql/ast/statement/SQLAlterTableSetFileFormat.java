package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ALTER TABLE SET FILE FORMAT 语法节点，保存值。 */
public class SQLAlterTableSetFileFormat extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLExpr value;

    /** 将当前 SQLAlterTableSetFileFormat 交给 SQLASTVisitor。访问器要求继续时，依次访问值，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, value);
        }
        v.endVisit(this);
    }

    /** 取得值对应的 SQLExpr 子结构。 */
    public SQLExpr getValue() {
        return value;
    }

    /** 设置值，并把传入子节点的父引用指向当前 SQLAlterTableSetFileFormat，使其能回溯所属语法结构。 */
    public void setValue(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.value = x;
    }
}
