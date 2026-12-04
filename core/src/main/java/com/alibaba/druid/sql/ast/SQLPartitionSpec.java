package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PARTITION SPEC 语法节点，保存子项列表。 */
public class SQLPartitionSpec extends SQLObjectImpl implements Cloneable {
    private List<Item> items = new ArrayList<Item>();

    /** 将当前 SQLPartitionSpec 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, items);
        }
        v.endVisit(this);
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLPartitionSpec，使其能回溯所属语法结构。 */
    public void addItem(Item item) {
        item.setParent(this);
        items.add(item);
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<Item> getItems() {
        return items;
    }

    /** 构造 SQLPartitionSpec 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLPartitionSpec clone() {
        SQLPartitionSpec x = new SQLPartitionSpec();

        for (Item item : items) {
            x.addItem(item.clone());
        }

        return x;
    }

    /** 通用 SQL 的 ITEM 语法节点，保存列节点、值。 */
    public static class Item extends SQLObjectImpl implements Cloneable {
        private SQLName column;
        private SQLExpr value;

        /** 将当前 Item 交给 SQLASTVisitor。访问器要求继续时，依次访问列节点、值，最后回调 endVisit。 */
        @Override
        protected void accept0(SQLASTVisitor v) {
            if (v.visit(this)) {
                acceptChild(v, column);
                acceptChild(v, value);
            }
            v.endVisit(this);
        }

        /** 构造 Item 的副本，列节点、值使用各自的 clone 复制。 */
        public Item clone() {
            Item x = new Item();

            if (column != null) {
                x.setColumn(column.clone());
            }

            if (value != null) {
                x.setValue(value.clone());
            }

            return x;
        }

        /** 取得列节点对应的 SQLName 子结构。 */
        public SQLName getColumn() {
            return column;
        }

        /** 把传入的 SQLName 直接保存为列节点。 */
        public void setColumn(SQLName column) {
            this.column = column;
        }

        /** 取得值对应的 SQLExpr 子结构。 */
        public SQLExpr getValue() {
            return value;
        }

        /** 把传入的 SQLExpr 直接保存为值。 */
        public void setValue(SQLExpr value) {
            this.value = value;
        }
    }
}
