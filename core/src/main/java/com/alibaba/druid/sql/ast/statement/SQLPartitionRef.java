package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOperator;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PARTITION REF 语法节点，保存子项列表。 */
public class SQLPartitionRef extends SQLObjectImpl {
    private List<Item> items = new ArrayList<Item>();

    /** 将当前 SQLPartitionRef 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, items);
        }
        v.endVisit(this);
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<Item> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLPartitionRef，使其能回溯所属语法结构。 */
    public void addItem(Item item) {
        item.setParent(this);
        items.add(item);
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLPartitionRef，使其能回溯所属语法结构。 */
    public void addItem(SQLIdentifierExpr name, SQLExpr value) {
        Item item = new Item();
        item.setColumnName(name);
        item.setValue(value);
        item.setParent(this);
        this.items.add(item);
    }

    /** 通用 SQL 的 ITEM 语法节点，保存列名、值、运算符。 */
    public static class Item extends SQLObjectImpl {
        private SQLIdentifierExpr columnName;
        private SQLExpr value;
        private SQLBinaryOperator operator;

        public Item() {
        }

        public Item(SQLIdentifierExpr columnName) {
            setColumnName(columnName);
        }

        @Override
        protected void accept0(SQLASTVisitor v) {
        }

        /** 取得列名对应的 SQLIdentifierExpr 子结构。 */
        public SQLIdentifierExpr getColumnName() {
            return columnName;
        }

        /** 设置列名，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setColumnName(SQLIdentifierExpr x) {
            if (x != null) {
                x.setParent(this);
            }
            this.columnName = x;
        }

        /** 取得值对应的 SQLExpr 子结构。 */
        public SQLExpr getValue() {
            return value;
        }

        /** 设置值，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setValue(SQLExpr x) {
            if (x != null) {
                x.setParent(this);
            }
            this.value = x;
        }

        /** 取得运算符对应的 SQLBinaryOperator 子结构。 */
        public SQLBinaryOperator getOperator() {
            return operator;
        }

        /** 把传入的 SQLBinaryOperator 直接保存为运算符。 */
        public void setOperator(SQLBinaryOperator operator) {
            this.operator = operator;
        }
    }
}
