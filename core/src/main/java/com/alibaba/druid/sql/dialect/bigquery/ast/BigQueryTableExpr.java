package com.alibaba.druid.sql.dialect.bigquery.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.bigquery.visitor.BigQueryVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** bigquery 方言的 TABLE 表达式节点，保存名称节点。 */
public class BigQueryTableExpr extends SQLExprImpl implements BigQueryObject {
    private SQLName name;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 BigQueryTableExpr，使其能回溯所属语法结构。 */
    public void setName(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.name = x;
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    /** 将通用访问器分派到 BigQueryVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof BigQueryVisitor) {
            accept0((BigQueryVisitor) v);
        }
    }

    /** 将当前 BigQueryTableExpr 交给 BigQueryVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    public void accept0(BigQueryVisitor v) {
        if (v.visit(this)) {
            acceptChild(v);
        }
        v.endVisit(this);
    }

    @Override
    public SQLExpr clone() {
        return null;
    }

    /** 复用同名重载，实际传入 v, name。 */
    public void acceptChild(SQLASTVisitor v) {
        acceptChild(v, name);
    }
}
