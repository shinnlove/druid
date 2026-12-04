package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 DUMP 语句节点，保存 overwrite、INTO 目标、查询节点。 */
public class SQLDumpStatement extends SQLStatementImpl {
    private boolean overwrite;
    private SQLExprTableSource into;
    private SQLSelect select;

    public SQLDumpStatement() {
    }

    /** 取得查询节点对应的 SQLSelect 子结构。 */
    public SQLSelect getSelect() {
        return select;
    }

    /** 设置查询节点，并把传入子节点的父引用指向当前 SQLDumpStatement，使其能回溯所属语法结构。 */
    public void setSelect(SQLSelect x) {
        if (x != null) {
            x.setParent(this);
        }

        this.select = x;
    }

    /** 取得 INTO 目标对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getInto() {
        return into;
    }

    public void setInto(SQLExpr x) {
        if (x == null) {
            return;
        }

        setInto(new SQLExprTableSource(x));
    }

    /** 设置 INTO 目标，并把传入子节点的父引用指向当前 SQLDumpStatement，使其能回溯所属语法结构。 */
    public void setInto(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }

        this.into = x;
    }

    /** 读取 SQLDumpStatement 上保存的 overwrite 标志。 */
    public boolean isOverwrite() {
        return overwrite;
    }

    /** 将 overwrite 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
    }

    /** 将当前 SQLDumpStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (into != null) {
                into.accept(visitor);
            }

            if (select != null) {
                select.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }
}
