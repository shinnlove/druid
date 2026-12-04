package com.alibaba.druid.sql.dialect.doris.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.dialect.doris.visitor.DorisASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** doris 方言的 EXPR 表达式节点，保存 tablets、repeatable。 */
public class DorisExprTableSource extends SQLExprTableSource implements DorisObject {
    protected List<SQLExpr> tablets;
    protected SQLExpr repeatable;

    /** 追加 tablet，并把传入子节点的父引用指向当前 DorisExprTableSource，使其能回溯所属语法结构。 */
    public void addTablet(SQLExpr tablet) {
        if (tablets == null) {
            tablets = new ArrayList<>(2);
        }

        if (tablet != null) {
            tablet.setParent(this);
            tablets.add(tablet);
        }
    }

    public List<SQLExpr> getTablets() {
        if (tablets == null) {
            tablets = new ArrayList<>(2);
        }
        return tablets;
    }

    /** 取得 repeatable 对应的 SQLExpr 子结构。 */
    public SQLExpr getRepeatable() {
        return repeatable;
    }

    /** 设置 repeatable，并把传入子节点的父引用指向当前 DorisExprTableSource，使其能回溯所属语法结构。 */
    public void setRepeatable(SQLExpr repeatable) {
        if (repeatable != null) {
            repeatable.setParent(this);
        }
        this.repeatable = repeatable;
    }

    /** 将通用访问器分派到 DorisASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof DorisASTVisitor) {
            accept0((DorisASTVisitor) v);
        } else {
            super.accept0(v);
        }
    }

    /** 将当前 DorisExprTableSource 交给 DorisASTVisitor。访问器要求继续时，依次访问 tablets、repeatable。 */
    @Override
    public void accept0(DorisASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.tablets);
            acceptChild(visitor, this.repeatable);
        }
    }
}
