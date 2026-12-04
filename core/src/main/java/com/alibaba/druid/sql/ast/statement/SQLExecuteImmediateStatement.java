package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 EXECUTE IMMEDIATE 语句节点，保存 dynamicSql、INTO 目标。 */
public abstract class SQLExecuteImmediateStatement extends SQLStatementImpl {
    protected SQLExpr dynamicSql;

    protected final List<SQLExpr> into = new ArrayList<>();

    /** 取得 dynamicSql 对应的 SQLExpr 子结构。 */
    public SQLExpr getDynamicSql() {
        return dynamicSql;
    }

    /** 设置 dynamicSql，并把传入子节点的父引用指向当前 SQLExecuteImmediateStatement，使其能回溯所属语法结构。 */
    public void setDynamicSql(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.dynamicSql = x;
    }

    /** 复用同名重载，实际传入 new SQLCharExpr(dynamicSql)。 */
    public void setDynamicSql(String dynamicSql) {
        this.setDynamicSql(new SQLCharExpr(dynamicSql));
    }

    /** 返回对象持有的 into 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getInto() {
        return into;
    }

    /** 依次把 dynamicSql、INTO 目标交给访问器，在当前节点内保持子项的遍历顺序。 */
    protected void acceptChild(SQLASTVisitor v) {
        acceptChild(v, dynamicSql);
        acceptChild(v, into);
    }

    /** 将当前节点内容复制到目标对象，dynamicSql 使用各自的 clone 复制。 */
    protected void cloneTo(SQLExecuteImmediateStatement x) {
        super.cloneTo(x);
        if (dynamicSql != null) {
            x.setDynamicSql(dynamicSql.clone());
        }
        for (SQLExpr e : into) {
            SQLExpr e2 = e.clone();
            e2.setParent(x);
            x.into.add(e2);
        }
    }

    /** 将当前 SQLExecuteImmediateStatement 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v);
        }
        v.endVisit(this);
    }
}
