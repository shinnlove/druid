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
package com.alibaba.druid.sql.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 LIST 表达式节点，保存子项列表。 */
public class SQLListExpr extends SQLExprImpl implements SQLReplaceable {
    private final List<SQLExpr> items;

    public SQLListExpr() {
        items = new ArrayList<SQLExpr>();
    }

    public SQLListExpr(SQLExpr... items) {
        this.items = new ArrayList<SQLExpr>(items.length);
        for (SQLExpr item : items) {
            item.setParent(this);
            this.items.add(item);
        }
    }

    public SQLListExpr(List<SQLExpr> items) {
        this.items = new ArrayList<>(items.size());
        for (SQLExpr item : items) {
            item.setParent(this);
            this.items.add(item);
        }
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLListExpr，使其能回溯所属语法结构。 */
    public void addItem(SQLExpr item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 将当前 SQLListExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (int i = 0; i < items.size(); i++) {
                SQLExpr item = items.get(i);
                if (item != null) {
                    item.accept(visitor);
                }
            }
        }
        visitor.endVisit(this);
    }

    /** 按子项列表组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + items.hashCode();
        return result;
    }

    /** 比较节点时使用子项列表。 */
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
        SQLListExpr other = (SQLListExpr) obj;
        if (!items.equals(other.items)) {
            return false;
        }
        return true;
    }

    /** 构造 SQLListExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLListExpr clone() {
        SQLListExpr x = new SQLListExpr();
        for (SQLExpr item : items) {
            SQLExpr item2 = item.clone();
            item2.setParent(x);
            x.items.add(item2);
        }
        return x;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List getChildren() {
        return this.items;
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
        return false;
    }
}
