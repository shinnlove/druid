package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 UNION DATA TYPE 语法节点，保存子项列表。 */
public class SQLUnionDataType extends SQLDataTypeImpl {
    private final List<SQLDataType> items = new ArrayList<SQLDataType>();

    @Override
    public String getName() {
        return "UNIONTYPE";
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLDataType> getItems() {
        return items;
    }

    /** 追加，并把传入子节点的父引用指向当前 SQLUnionDataType，使其能回溯所属语法结构。 */
    public void add(SQLDataType item) {
        if (item != null) {
            item.setParent(this);
        }
        items.add(item);
    }

    /** 将当前 SQLUnionDataType 交给 SQLASTVisitor。访问器要求继续时，依次访问子项列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, items);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLUnionDataType 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLUnionDataType clone() {
        SQLUnionDataType x = new SQLUnionDataType();

        for (SQLDataType item : items) {
            x.add(item.clone());
        }

        return x;
    }
}
