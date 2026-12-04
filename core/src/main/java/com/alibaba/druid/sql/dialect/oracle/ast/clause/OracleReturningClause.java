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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleSQLObjectImpl;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** oracle 方言的 RETURNING 语法节点，保存子项列表、值列表。 */
public class OracleReturningClause extends OracleSQLObjectImpl implements SQLReplaceable {
    private List<SQLExpr> items = new ArrayList<SQLExpr>();
    private List<SQLExpr> values = new ArrayList<SQLExpr>();

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getItems() {
        return items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 OracleReturningClause，使其能回溯所属语法结构。 */
    public void addItem(SQLExpr item) {
        if (item != null) {
            item.setParent(this);
        }
        this.items.add(item);
    }

    /** 返回对象持有的 values 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getValues() {
        return values;
    }

    /** 追加值，并把传入子节点的父引用指向当前 OracleReturningClause，使其能回溯所属语法结构。 */
    public void addValue(SQLExpr value) {
        if (value != null) {
            value.setParent(this);
        }
        this.values.add(value);
    }

    /** 将当前 OracleReturningClause 交给 OracleASTVisitor。访问器要求继续时，依次访问子项列表、值列表，最后回调 endVisit。 */
    @Override
    public void accept0(OracleASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, items);
            acceptChild(visitor, values);
        }
        visitor.endVisit(this);
    }

    /** 构造 OracleReturningClause 的副本，v 使用各自的 clone 复制。 */
    @Override
    public OracleReturningClause clone() {
        OracleReturningClause x = new OracleReturningClause();

        for (SQLExpr item : items) {
            SQLExpr item2 = item.clone();
            item2.setParent(x);
            x.items.add(item2);
        }

        for (SQLExpr v : values) {
            SQLExpr v2 = v.clone();
            v2.setParent(x);
            x.values.add(v2);
        }

        return x;
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i) == expr) {
                target.setParent(this);
                items.set(i, target);
                return true;
            }
        }

        for (int i = values.size() - 1; i >= 0; i--) {
            if (values.get(i) == expr) {
                target.setParent(this);
                values.set(i, target);
                return true;
            }
        }

        return false;
    }
}
