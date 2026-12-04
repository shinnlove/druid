package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLTableSourceImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ADHOC 表来源节点，保存定义节点。 */
public class SQLAdhocTableSource extends SQLTableSourceImpl {
    private SQLCreateTableStatement definition;

    public SQLAdhocTableSource(SQLCreateTableStatement definition) {
        setDefinition(definition);
    }

    /** 将当前 SQLAdhocTableSource 交给 SQLASTVisitor。访问器要求继续时，依次访问定义节点，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, definition);
            super.accept0(v);
        }
        v.endVisit(this);
    }

    /** 取得定义节点对应的 SQLCreateTableStatement 子结构。 */
    public SQLCreateTableStatement getDefinition() {
        return definition;
    }

    /** 设置定义节点，并把传入子节点的父引用指向当前 SQLAdhocTableSource，使其能回溯所属语法结构。 */
    public void setDefinition(SQLCreateTableStatement x) {
        if (x != null) {
            x.setParent(this);
        }
        this.definition = x;
    }
}
