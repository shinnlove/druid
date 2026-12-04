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
package com.alibaba.druid.sql.dialect.oracle.ast.clause;

import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectOrderByItem;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 SEARCH 语法节点，保存类型标记、子项列表、orderingColumn。 */
public class SearchClause extends OracleSQLObjectImpl {
    /** 列举 oracle 方言节点的 Type 取值，包括 DEPTH、BREADTH。 */
    public static enum Type {
        DEPTH, BREADTH
    }

    private Type type;

    private final List<SQLSelectOrderByItem> items = new ArrayList<SQLSelectOrderByItem>();

    private SQLIdentifierExpr orderingColumn;

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public Type getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(Type type) {
        this.type = type;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSelectOrderByItem> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SearchClause，使其能回溯所属语法结构。 */
    public void addItem(SQLSelectOrderByItem item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 取得 orderingColumn 对应的 SQLIdentifierExpr 子结构。 */
    public SQLIdentifierExpr getOrderingColumn() {
        return orderingColumn;
    }

    /** 设置 orderingColumn，并把传入子节点的父引用指向当前 SearchClause，使其能回溯所属语法结构。 */
    public void setOrderingColumn(SQLIdentifierExpr orderingColumn) {
        if (orderingColumn != null) {
            orderingColumn.setParent(this);
        }
        this.orderingColumn = orderingColumn;
    }

    /** 将当前 SearchClause 交给 OracleASTVisitor。访问器要求继续时，依次访问子项列表、orderingColumn，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, items);
            acceptChild(visitor, orderingColumn);
        }
        visitor.endVisit(this);
    }

    /** 构造 SearchClause 的副本，orderingColumn 使用各自的 clone 复制。 */
    public SearchClause clone() {
        SearchClause x = new SearchClause();

        x.type = type;

        for (SQLSelectOrderByItem item : items) {
            SQLSelectOrderByItem item2 = item.clone();
            item2.setParent(x);
            x.items.add(item2);
        }

        if (orderingColumn != null) {
            x.setOrderingColumn(orderingColumn.clone());
        }

        return x;
    }
}
