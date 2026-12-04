package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Objects;

/** 通用 SQL 的 ALIASED 表达式节点，保存表达式、别名。 */
public class SQLAliasedExpr extends SQLExprImpl implements SQLReplaceable {
    protected SQLExpr expr;
    protected String alias;

    /** 以 null, null 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLAliasedExpr() {
        this(null, null);
    }

    /** 以 expr, null 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLAliasedExpr(SQLExpr expr) {
        this(expr, null);
    }

    /** 初始化 SQLAliasedExpr，保存别名。 */
    public SQLAliasedExpr(SQLExpr expr, String alias) {
        this.setExpr(expr);
        this.alias = alias;
    }

    /** 将当前 SQLAliasedExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            if (expr != null) {
                expr.accept(v);
            }
        }
        v.endVisit(this);
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return this.expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLAliasedExpr，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 按原子节点引用定位可替换项，可更新表达式。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.expr == expr) {
            setExpr(target);
            return true;
        }

        return false;
    }

    /** 按 SQLIdentifierExpr、SQLPropertyExpr 等对象类型分派，相关处理可继续读 getAlias。 */
    public String computeAlias() {
        String alias = this.getAlias();
        if (alias == null) {
            if (expr instanceof SQLIdentifierExpr) {
                alias = ((SQLIdentifierExpr) expr).getName();
            } else if (expr instanceof SQLPropertyExpr) {
                alias = ((SQLPropertyExpr) expr).getName();
            }
        }

        return SQLUtils.normalize(alias);
    }

    public SQLDataType computeDataType() {
        if (expr == null) {
            return null;
        }

        return expr.computeDataType();
    }

    /** 读取别名，结果来自当前对象的 alias 字段。 */
    public String getAlias() {
        return this.alias;
    }

    /** 返回 String 实例，供调用方继续使用。 */
    public String getAlias2() {
        if (this.alias == null || this.alias.length() == 0) {
            return alias;
        }

        char first = alias.charAt(0);
        if (first == '"' || first == '\'') {
            char[] chars = new char[alias.length() - 2];
            int len = 0;
            for (int i = 1; i < alias.length() - 1; ++i) {
                char ch = alias.charAt(i);
                if (ch == '\\') {
                    ++i;
                    ch = alias.charAt(i);
                }
                chars[len++] = ch;
            }
            return new String(chars, 0, len);
        }

        return alias;
    }

    /** 更新别名，后续读取使用当前字段 alias。 */
    public void setAlias(String alias) {
        this.alias = alias;
    }

    /** 新建 SQLAliasedExpr，交给 cloneTo 复制节点内容后返回。 */
    public SQLAliasedExpr clone() {
        SQLAliasedExpr x = new SQLAliasedExpr();
        cloneTo(x);
        return x;
    }

    /** 将当前节点内容复制到目标对象，表达式使用各自的 clone 复制。 */
    protected void cloneTo(SQLAliasedExpr x) {
        super.cloneTo(x);
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        x.setAlias(alias);
    }

    /** 比较节点时使用表达式、别名。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLAliasedExpr that = (SQLAliasedExpr) o;

        if (!Objects.equals(expr, that.expr)) {
            return false;
        }
        return Objects.equals(alias, that.alias);
    }

    /** 按表达式、别名组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = expr != null ? expr.hashCode() : 0;
        result = 31 * result + (alias != null ? alias.hashCode() : 0);
        return result;
    }
}
