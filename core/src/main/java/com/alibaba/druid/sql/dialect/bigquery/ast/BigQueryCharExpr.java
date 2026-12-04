package com.alibaba.druid.sql.dialect.bigquery.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.dialect.bigquery.visitor.BigQueryVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Collections;
import java.util.List;

/** bigquery 方言的 CHAR 表达式节点，保存 prefix、space、isAlias。 */
public class BigQueryCharExpr extends SQLCharExpr implements SQLExpr, BigQueryObject {
    private String prefix;
    private boolean space;
    private boolean isAlias;

    public BigQueryCharExpr() {
    }

    /** 以 prefix 不等于 null 为成立条件。 */
    public boolean hasPrefix() {
        return prefix != null;
    }

    /** 更新 prefix，同一字段也在 BigQueryCharExpr、clone 中使用。 */
    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    /** 返回 prefix 字段，同一属性也由 BigQueryCharExpr、clone 访问。 */
    public String getPrefix() {
        return prefix;
    }

    /** 读取 BigQueryCharExpr 上保存的 space 标志。 */
    public boolean isSpace() {
        return space;
    }

    /** 更新 space，同一字段也在 BigQueryCharExpr、clone 中使用。 */
    public void setSpace(boolean space) {
        this.space = space;
    }

    /** 读取 BigQueryCharExpr 上保存的 isAlias 标志。 */
    public boolean isAlias() {
        return isAlias;
    }

    /** 更新 isAlias，同一字段也在 BigQueryCharExpr、clone 中使用。 */
    public void setAlias(boolean alias) {
        isAlias = alias;
    }

    /** 以 text, prefix, false, false 委托给同类构造入口，复用其初始化逻辑。 */
    public BigQueryCharExpr(String text, String prefix) {
        this(text, prefix, false, false);
    }

    /** 初始化 BigQueryCharExpr，保存 prefix、文本、space 等。 */
    public BigQueryCharExpr(String text, String prefix, boolean space, boolean isAlias) {
        this.prefix = prefix;
        this.text = text;
        this.space = space;
        this.isAlias = isAlias;
    }

    /** 将当前 BigQueryCharExpr 交给 BigQueryVisitor，最后回调 endVisit。 */
    public void accept0(BigQueryVisitor v) {
        v.visit(this);
        v.endVisit(this);
    }

    /** 将通用访问器分派到 BigQueryVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof BigQueryVisitor) {
            this.accept0((BigQueryVisitor) v);
            return;
        }
        v.visit(this);
        v.endVisit(this);
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List<SQLObject> getChildren() {
        return Collections.emptyList();
    }

    /** 构造 BigQueryCharExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    @Override
    public BigQueryCharExpr clone() {
        BigQueryCharExpr clone = new BigQueryCharExpr();
        clone.setPrefix(this.prefix);
        clone.setText(this.text);
        clone.setSpace(this.space);
        clone.setAlias(this.isAlias);
        return clone;
    }
}
