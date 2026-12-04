package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 PATTERN 表达式节点，保存 prefix、表达式、suffix。 */
public class SQLPatternExpr extends SQLExprImpl {
    private String prefix;
    private SQLExpr expr;
    private String suffix;

    public SQLPatternExpr() {
        this.prefix = "{{";
        this.suffix = "}}";
    }

    /** 初始化 SQLPatternExpr，保存表达式。 */
    public SQLPatternExpr(SQLExpr expr) {
        this.prefix = "{{";
        this.suffix = "}}";
        this.expr = expr;
    }

    /** 返回 prefix 字段，同一属性也由 SQLPatternExpr 访问。 */
    public String getPrefix() {
        return prefix;
    }

    /** 更新 prefix，同一字段也在 SQLPatternExpr 中使用。 */
    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    /** 返回 suffix 字段，同一属性也由 SQLPatternExpr 访问。 */
    public String getSuffix() {
        return suffix;
    }

    /** 更新 suffix，同一字段也在 SQLPatternExpr 中使用。 */
    public void setSuffix(String suffix) {
        this.suffix = suffix;
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return expr;
    }

    /** 把传入的 SQLExpr 直接保存为表达式。 */
    public void setExpr(SQLExpr expr) {
        this.expr = expr;
    }

    /** 比较节点时使用 prefix、suffix、表达式。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        SQLPatternExpr other = (SQLPatternExpr) obj;
        if (!prefix.equals(other.prefix)) {
            return false;
        }
        if (!suffix.equals(other.suffix)) {
            return false;
        }
        return expr.equals(other.expr);
    }

    /** 按表达式、prefix、suffix 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((expr == null) ? 0 : expr.hashCode())
                + prefix.hashCode() + suffix.hashCode();
        return result;
    }

    /** 根据运行时类型分别处理 SQLASTOutputVisitor，对应分支可在此方法中定位。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v instanceof SQLASTOutputVisitor) {
            SQLASTOutputVisitor visitor = (SQLASTOutputVisitor) v;
            visitor.print(prefix);
            visitor.print(" ");
            expr.accept(visitor);
            visitor.print(" ");
            visitor.print(suffix);
        }
    }

    /** 构造 SQLPatternExpr 的副本，表达式使用各自的 clone 复制。 */
    @Override
    public SQLExpr clone() {
        SQLPatternExpr x = new SQLPatternExpr();
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        x.prefix = prefix;
        x.suffix = suffix;
        return x;
    }
}
