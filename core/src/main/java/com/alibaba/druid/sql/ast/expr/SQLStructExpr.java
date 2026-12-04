package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.SQLStructDataType;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 STRUCT 表达式节点，保存 SQL 数据类型、子项列表。 */
public class SQLStructExpr extends SQLExprImpl implements SQLReplaceable {
    private SQLStructDataType dataType;
    private final List<SQLAliasedExpr> items = new ArrayList<>();

    /** 取得 SQL 数据类型对应的 SQLStructDataType 子结构。 */
    public SQLStructDataType getDataType() {
        return dataType;
    }

    /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 SQLStructExpr，使其能回溯所属语法结构。 */
    public void setDataType(SQLStructDataType x) {
        x.setParent(this);
        this.dataType = x;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLStructExpr，使其能回溯所属语法结构。 */
    public void addItem(SQLAliasedExpr item) {
        item.setParent(this);
        items.add(item);
    }

    /** 通过 items.add 更新内部集合，本次使用  new SQLAliasedExpr(item, alias)。 */
    public void addItem(SQLExpr item, String alias) {
        items.add(
                new SQLAliasedExpr(item, alias));
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAliasedExpr> getItems() {
        return items;
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    /** 将当前 SQLStructExpr 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, items);
        }
        v.endVisit(this);
    }

    /** 新建 SQLStructExpr，交给 cloneTo 复制节点内容后返回。 */
    @Override
    public SQLStructExpr clone() {
        SQLStructExpr x = new SQLStructExpr();
       cloneTo(x);
        return x;
    }

    /** 将当前节点内容复制到目标对象，SQL 数据类型使用各自的 clone 复制。 */
    protected void cloneTo(SQLStructExpr x) {
        if (this.dataType != null) {
            x.dataType = this.dataType.clone();
        }
        for (SQLAliasedExpr item : items) {
            x.addItem(item.clone());
        }
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i) == expr) {
                target.setParent(this);
                items.set(i, (SQLAliasedExpr) target);
                return true;
            }
        }
        return false;
    }
}
