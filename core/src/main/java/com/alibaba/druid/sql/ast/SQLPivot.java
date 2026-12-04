package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.statement.SQLSelectItem;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PIVOT 语法节点，保存 xml、子项列表、pivotFor 等。 */
public class SQLPivot extends SQLObjectImpl {
    protected boolean xml;
    protected final List<SQLSelectItem> items = new ArrayList<SQLSelectItem>();
    protected final List<SQLExpr> pivotFor = new ArrayList<>();
    protected final List<SQLSelectItem> pivotIn = new ArrayList<>();

    /** 返回对象持有的 pivotFor 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPivotFor() {
        return pivotFor;
    }

    /** 返回对象持有的 pivotIn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectItem> getPivotIn() {
        return pivotIn;
    }

    /** 将当前 SQLPivot 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表、pivotFor、pivotIn，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, this.items);
            acceptChild(v, this.pivotFor);
            acceptChild(v, this.pivotIn);
        }
        v.endVisit(this);
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectItem> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLPivot，使其能回溯所属语法结构。 */
    public void addItem(SQLSelectItem item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 读取 SQLPivot 上保存的 xml 标志。 */
    public boolean isXml() {
        return xml;
    }

    /** 更新 xml，同一字段也在 clone 中使用。 */
    public void setXml(boolean xml) {
        this.xml = xml;
    }

    /** 构造 SQLPivot 的副本，将当前实现选择保留的内容带入返回节点。 */
    @Override
    public SQLPivot clone() {
        SQLPivot x = new SQLPivot();

        x.setXml(this.xml);

        for (SQLSelectItem e : this.items) {
            SQLSelectItem e2 = e.clone();
            e2.setParent(x);
            x.getItems().add(e2);
        }

        for (SQLExpr e : this.pivotFor) {
            SQLExpr e2 = e.clone();
            e2.setParent(x);
            x.getPivotFor().add(e2);
        }

        for (SQLSelectItem e : this.pivotIn) {
            SQLSelectItem e2 = e.clone();
            e2.setParent(x);
            x.getPivotIn().add(e2);
        }

        return x;
    }
}
