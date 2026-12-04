package com.alibaba.druid.sql.dialect.bigquery.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLAliasedExpr;
import com.alibaba.druid.sql.ast.statement.SQLExecuteImmediateStatement;
import com.alibaba.druid.sql.dialect.bigquery.visitor.BigQueryVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** bigquery 方言的 EXECUTE IMMEDIATE 语句节点，保存 USING 子句。 */
public class BigQueryExecuteImmediateStatement
        extends SQLExecuteImmediateStatement {
    private final List<SQLAliasedExpr> using = new ArrayList<>();

    /** 返回对象持有的 using 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAliasedExpr> getUsing() {
        return using;
    }

    /** 追加 USING 子句，并把传入子节点的父引用指向当前 BigQueryExecuteImmediateStatement，使其能回溯所属语法结构。 */
    public void addUsing(SQLExpr x) {
        x.setParent(this);
        using.add(new SQLAliasedExpr(x));
    }

    /** 追加 USING 子句，并把传入子节点的父引用指向当前 BigQueryExecuteImmediateStatement，使其能回溯所属语法结构。 */
    public void addUsing(SQLExpr x, String alias) {
        x.setParent(this);
        using.add(new SQLAliasedExpr(x, alias));
    }

    /** 将通用访问器分派到 BigQueryVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof BigQueryVisitor) {
            accept0((BigQueryVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 BigQueryExecuteImmediateStatement 交给 BigQueryVisitor，子节点的遍历由 acceptChild 负责。 */
    public void accept0(BigQueryVisitor v) {
        if (v.visit(this)) {
            acceptChild(v);
        }
    }

    /** 依次把 USING 子句交给访问器，在当前节点内保持子项的遍历顺序。 */
    protected void acceptChild(SQLASTVisitor v) {
        super.acceptChild(v);
        acceptChild(v, using);
    }

    /** 新建 BigQueryExecuteImmediateStatement，交给 cloneTo 复制节点内容后返回。 */
    protected BigQueryExecuteImmediateStatement cloneTo(BigQueryExecuteImmediateStatement x) {
        super.cloneTo(x);
        for (SQLAliasedExpr item : using) {
            SQLAliasedExpr item2 = item.clone();
            item2.setParent(x);
            x.using.add(item2);
        }
        return x;
    }

    /** 新建 BigQueryExecuteImmediateStatement，交给 cloneTo 复制节点内容后返回。 */
    public BigQueryExecuteImmediateStatement clone() {
        BigQueryExecuteImmediateStatement x = new BigQueryExecuteImmediateStatement();
        cloneTo(x);
        return x;
    }
}
