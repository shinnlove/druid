package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.statement.SQLSelectItem;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 UNPIVOT 语法节点，保存 nullsIncludeType、子项列表、pivotFor 等。 */
public class SQLUnpivot extends SQLObjectImpl {
    protected NullsIncludeType nullsIncludeType;
    protected List<SQLExpr> items = new ArrayList<>();
    protected final List<SQLExpr> pivotFor = new ArrayList<>();
    protected final List<SQLSelectItem> pivotIn = new ArrayList<>();

    /** 将当前 SQLUnpivot 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表、pivotFor、pivotIn，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, this.items);
            acceptChild(v, this.pivotFor);
            acceptChild(v, this.pivotIn);
        }
        v.endVisit(this);
    }

    /** 取得 nullsIncludeType 的 NullsIncludeType 表示，供解析后的节点读取使用。 */
    public NullsIncludeType getNullsIncludeType() {
        return nullsIncludeType;
    }

    /** 用传入的 NullsIncludeType 替换当前 NullsIncludeType 属性引用。 */
    public void setNullsIncludeType(NullsIncludeType nullsIncludeType) {
        this.nullsIncludeType = nullsIncludeType;
    }

    /** 返回对象持有的 pivotFor 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPivotFor() {
        return pivotFor;
    }

    /** 返回对象持有的 pivotIn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectItem> getPivotIn() {
        return pivotIn;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getItems() {
        return this.items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLUnpivot，使其能回溯所属语法结构。 */
    public void addItem(SQLExpr item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 构造 SQLUnpivot 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLUnpivot clone() {
        SQLUnpivot x = new SQLUnpivot();

        x.setNullsIncludeType(nullsIncludeType);

        for (SQLExpr e : this.items) {
            SQLExpr e2 = e.clone();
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

    /** 列举通用 SQL 节点的 NullsIncludeType 取值，包括 INCLUDE_NULLS、EXCLUDE_NULLS。 */
    public static enum NullsIncludeType {
        INCLUDE_NULLS, EXCLUDE_NULLS;

        public static String toString(SQLUnpivot.NullsIncludeType type, boolean ucase) {
            if (INCLUDE_NULLS.equals(type)) {
                return ucase ? "INCLUDE NULLS" : "include nulls";
            }
            if (EXCLUDE_NULLS.equals(type)) {
                return ucase ? "EXCLUDE NULLS" : "exclude nulls";
            }

            throw new IllegalArgumentException();
        }
    }
}
