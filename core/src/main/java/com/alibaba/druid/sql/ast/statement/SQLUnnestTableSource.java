package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 UNNEST 表来源节点，保存子项列表、列清单、ordinality 等。 */
public class SQLUnnestTableSource extends SQLTableSourceImpl
        implements SQLReplaceable {
    private final List<SQLExpr> items = new ArrayList<SQLExpr>();
    protected List<SQLName> columns = new ArrayList<SQLName>();
    private boolean ordinality;
    private SQLExpr offset;
    // BigQuery: WITH OFFSET present (the offset field holds the optional alias, which may be null)
    private boolean withOffset;

    public SQLUnnestTableSource() {
    }

    public boolean isWithOffset() {
        return withOffset || offset != null;
    }

    /** 将 withOffset 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithOffset(boolean withOffset) {
        this.withOffset = withOffset;
    }

    /** 将当前 SQLUnnestTableSource 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表、列清单、偏移量，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, items);
            acceptChild(v, columns);
            acceptChild(v, offset);
            super.accept0(v);
        }
        v.endVisit(this);
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLUnnestTableSource，使其能回溯所属语法结构。 */
    public void addColumn(SQLName column) {
        column.setParent(this);
        this.columns.add(column);
    }

    /** 读取 SQLUnnestTableSource 上保存的 ordinality 标志。 */
    public boolean isOrdinality() {
        return ordinality;
    }

    /** 将 ordinality 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOrdinality(boolean ordinality) {
        this.ordinality = ordinality;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLUnnestTableSource，使其能回溯所属语法结构。 */
    public void addItem(SQLExpr item) {
        item.setParent(this);
        this.items.add(item);
    }

    /** 由 this.items.set 完成当前操作。 */
    public void setItem(int i, SQLExpr item) {
        this.items.set(i, item);
    }

    /** 取得偏移量对应的 SQLExpr 子结构。 */
    public SQLExpr getOffset() {
        return offset;
    }

    /** 设置偏移量，并把传入子节点的父引用指向当前 SQLUnnestTableSource，使其能回溯所属语法结构。 */
    public void setOffset(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.offset = x;
    }

    /** 构造 SQLUnnestTableSource 的副本，列节点使用各自的 clone 复制。 */
    public SQLUnnestTableSource clone() {
        SQLUnnestTableSource x = new SQLUnnestTableSource();

        for (SQLExpr item : items) {
            SQLExpr item2 = item.clone();
            item2.setParent(x);
            x.items.add(item2);
        }

        for (SQLName column : columns) {
            SQLName c2 = column.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }

        x.alias = alias;
        x.ordinality = ordinality;
        x.withOffset = withOffset;

        if (offset != null) {
            x.setOffset(offset);
        }

        return x;
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i) == expr) {
                target.setParent(this);
                items.set(i, target);
                return true;
            }
        }

        if (target instanceof SQLName) {
            SQLName targetName = (SQLName) target;
            for (int i = 0; i < columns.size(); i++) {
                if (columns.get(i) == expr) {
                    target.setParent(this);
                    columns.set(i, targetName);
                    return true;
                }
            }
        }
        return false;
    }
}
