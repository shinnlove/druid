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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** 通用 SQL 的 BINARY OP EXPR GROUP 表达式节点，保存运算符、子项列表、数据库方言。 */
public class SQLBinaryOpExprGroup extends SQLExprImpl implements SQLReplaceable {
    private final SQLBinaryOperator operator;
    private final List<SQLExpr> items = new ArrayList<SQLExpr>();
    private DbType dbType;

    /** 初始化 SQLBinaryOpExprGroup，保存运算符。 */
    public SQLBinaryOpExprGroup(SQLBinaryOperator operator) {
        this.operator = operator;
    }

    /** 初始化 SQLBinaryOpExprGroup，保存运算符、数据库方言。 */
    public SQLBinaryOpExprGroup(SQLBinaryOperator operator, DbType dbType) {
        this.operator = operator;
        this.dbType = dbType;
    }

    /** 比较节点时使用运算符、子项列表。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLBinaryOpExprGroup that = (SQLBinaryOpExprGroup) o;

        if (operator != that.operator) {
            return false;
        }
        return items.equals(that.items);
    }

    /** 按运算符、子项列表组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = operator != null ? operator.hashCode() : 0;
        result = 31 * result + items.hashCode();
        return result;
    }

    /** 将当前 SQLBinaryOpExprGroup 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (int i = 0; i < this.items.size(); i++) {
                SQLExpr item = this.items.get(i);
                item.accept(visitor);
            }
        }

        visitor.endVisit(this);
    }

    /** 构造 SQLBinaryOpExprGroup 的副本，将当前实现选择保留的内容带入返回节点。 */
    @Override
    public SQLExpr clone() {
        SQLBinaryOpExprGroup x = new SQLBinaryOpExprGroup(operator);

        for (SQLExpr item : items) {
            SQLExpr item2 = item.clone();
            item2.setParent(this);
            x.items.add(item2);
        }

        return x;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List getChildren() {
        return items;
    }

    /** 复用同名重载，实际传入 items.size(), item。 */
    public void add(SQLExpr item) {
        add(items.size(), item);
    }

    /** 追加，并把传入子节点的父引用指向当前 SQLBinaryOpExprGroup，使其能回溯所属语法结构。 */
    public void add(int index, SQLExpr item) {
        if (item instanceof SQLBinaryOpExpr) {
            SQLBinaryOpExpr binaryOpExpr = (SQLBinaryOpExpr) item;
            if (binaryOpExpr.getOperator() == operator) {
                add(binaryOpExpr.getLeft());
                add(binaryOpExpr.getRight());
                return;
            }
        } else if (item instanceof SQLBinaryOpExprGroup) {
            SQLBinaryOpExprGroup group = (SQLBinaryOpExprGroup) item;
            if (group.operator == this.operator) {
                for (SQLExpr sqlExpr : group.getItems()) {
                    add(sqlExpr);
                }
                return;
            }
        }

        if (item != null) {
            item.setParent(this);
        }
        this.items.add(index, item);
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getItems() {
        return this.items;
    }

    /** 取得运算符对应的 SQLBinaryOperator 子结构。 */
    public SQLBinaryOperator getOperator() {
        return operator;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this, dbType);
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        boolean replaced = false;
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i) == expr) {
                if (target == null) {
                    items.remove(i);
                } else {
                    if (target instanceof SQLBinaryOpExpr && ((SQLBinaryOpExpr) target).getOperator() == operator) {
                        items.remove(i);
                        List<SQLExpr> list = SQLBinaryOpExpr.split(target, operator);
                        for (int j = 0; j < list.size(); j++) {
                            SQLExpr o = list.get(j);
                            o.setParent(this);
                            items.add(i + j, o);
                        }
                    } else {
                        target.setParent(this);
                        items.set(i, target);
                    }
                }
                replaced = true;
            }
        }

        if (items.size() == 1 && replaced) {
            SQLUtils.replaceInParent(this, items.get(0));
        }

        if (items.isEmpty()) {
            SQLUtils.replaceInParent(this, null);
        }

        return replaced;
    }

    public void optimize() {
        List<Integer> dupIndexList = null;

        Set<SQLExpr> itemSet = new LinkedHashSet<SQLExpr>();
        for (int i = 0; i < items.size(); i++) {
            if (!itemSet.add(items.get(i))) {
                if (dupIndexList == null) {
                    dupIndexList = new ArrayList<Integer>();
                }
                dupIndexList.add(i);
            }
        }

        if (dupIndexList != null) {
            for (int i = dupIndexList.size() - 1; i >= 0; i--) {
                int index = dupIndexList.get(i);
                items.remove(index);
            }
        }
    }
}
