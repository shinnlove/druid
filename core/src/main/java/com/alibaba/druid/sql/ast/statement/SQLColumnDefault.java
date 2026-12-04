package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 COLUMN DEFAULT 语法节点，保存默认表达式。 */
public class SQLColumnDefault extends SQLConstraintImpl implements SQLColumnConstraint, SQLReplaceable {
    private SQLExpr defaultExpr;

    /** 将当前 SQLColumnDefault 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
            acceptChild(visitor, this.getDefaultExpr());
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLColumnDefault 的副本，默认表达式使用各自的 clone 复制。 */
    public SQLColumnDefault clone() {
        SQLColumnDefault x = new SQLColumnDefault();

        super.cloneTo(x);

        if (defaultExpr != null) {
            x.setDefaultExpr(defaultExpr.clone());
        }

        return x;
    }

    /** 把传入的 SQLExpr 直接保存为默认表达式。 */
    public void setDefaultExpr(SQLExpr defaultExpr) {
        this.defaultExpr = defaultExpr;
    }

    /** 取得默认表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getDefaultExpr() {
        return defaultExpr;
    }

    /** 按原子节点引用定位可替换项，可更新默认表达式、名称节点、注释。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.defaultExpr == expr) {
            setDefaultExpr(target);
            return true;
        }

        if (getName() == expr) {
            setName((SQLName) target);
            return true;
        }

        if (getComment() == expr) {
            setComment(target);
            return true;
        }
        return false;
    }
}
