/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.ast.statement.SQLSelectOrderByItem;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 Z ORDER BY 语法节点，保存子项列表、sibings。 */
public final class SQLZOrderBy extends SQLObjectImpl implements SQLReplaceable {
    protected final List<SQLSelectOrderByItem> items = new ArrayList<SQLSelectOrderByItem>();

    // for postgres
    private boolean sibings;

    public SQLZOrderBy() {
    }

    public SQLZOrderBy(SQLExpr expr) {
        SQLSelectOrderByItem item = new SQLSelectOrderByItem(expr);
        addItem(item);
    }

    public SQLZOrderBy(SQLExpr expr, SQLOrderingSpecification type) {
        SQLSelectOrderByItem item = new SQLSelectOrderByItem(expr, type);
        addItem(item);
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLZOrderBy，使其能回溯所属语法结构。 */
    public void addItem(SQLSelectOrderByItem item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 复用同名重载，实际传入 new SQLSelectOrderByItem(item)。 */
    public void addItem(SQLExpr item) {
        addItem(new SQLSelectOrderByItem(item));
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getItems() {
        return this.items;
    }

    /** 读取 SQLZOrderBy 上保存的 sibings 标志。 */
    public boolean isSibings() {
        return this.sibings;
    }

    /** 将 sibings 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSibings(boolean sibings) {
        this.sibings = sibings;
    }

    /** 将当前 SQLZOrderBy 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            for (int i = 0; i < this.items.size(); i++) {
                final SQLSelectOrderByItem item = this.items.get(i);
                item.accept(v);
            }
        }

        v.endVisit(this);
    }

    /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLZOrderBy order = (SQLZOrderBy) o;

        if (sibings != order.sibings) {
            return false;
        }
        return items.equals(order.items);
    }

    /** 按子项列表组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = items.hashCode();
        result = 31 * result + (sibings ? 1 : 0);
        return result;
    }

    public void addItem(SQLExpr expr, SQLOrderingSpecification type) {
        SQLSelectOrderByItem item = createItem();
        item.setExpr(expr);
        item.setType(type);
        addItem(item);
    }

    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (SQLSelectOrderByItem item : items) {
            if (item.replace(expr, target)) {
                return true;
            }
        }

        return false;
    }

    /** 构造 SQLSelectOrderByItem 时会创建 SQLSelectOrderByItem。 */
    protected SQLSelectOrderByItem createItem() {
        return new SQLSelectOrderByItem();
    }

    /** 构造 SQLZOrderBy 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLZOrderBy clone() {
        SQLZOrderBy x = new SQLZOrderBy();

        for (SQLSelectOrderByItem item : items) {
            SQLSelectOrderByItem item1 = item.clone();
            item1.setParent(x);
            x.items.add(item1);
        }

        x.sibings = sibings;

        return x;
    }
}
