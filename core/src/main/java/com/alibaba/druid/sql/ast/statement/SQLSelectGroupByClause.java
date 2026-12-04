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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.sql.ast.SQLCommentHint;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.ast.expr.SQLBinaryOpExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SELECT GROUP BY 语法节点，保存子项列表、HAVING 分组条件、withRollUp 等。 */
public class SQLSelectGroupByClause extends SQLObjectImpl implements SQLReplaceable {
    private final List<SQLExpr> items = new ArrayList<SQLExpr>();
    private SQLExpr having;
    private boolean withRollUp;
    private boolean withCube;

    private boolean distinct;
    private boolean paren;

    public SQLSelectGroupByClause() {
    }

    /** 将当前 SQLSelectGroupByClause 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (int i = 0; i < this.items.size(); i++) {
                SQLExpr item = items.get(i);
                if (item != null) {
                    item.accept(visitor);
                }
            }

            if (having != null) {
                having.accept(visitor);
            }
        }

        visitor.endVisit(this);
    }

    /** 读取去重标志，结果来自当前对象的 distinct 字段。 */
    public boolean isDistinct() {
        return distinct;
    }

    /** 更新去重标志，后续读取使用当前字段 distinct。 */
    public void setDistinct(boolean distinct) {
        this.distinct = distinct;
    }

    /** 读取 SQLSelectGroupByClause 上保存的 withRollUp 标志。 */
    public boolean isWithRollUp() {
        return withRollUp;
    }

    /** 将 withRollUp 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithRollUp(boolean withRollUp) {
        this.withRollUp = withRollUp;
    }

    /** 读取 SQLSelectGroupByClause 上保存的 withCube 标志。 */
    public boolean isWithCube() {
        return withCube;
    }

    /** 将 withCube 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithCube(boolean withCube) {
        this.withCube = withCube;
    }

    /** 取得 HAVING 分组条件对应的 SQLExpr 子结构。 */
    public SQLExpr getHaving() {
        return this.having;
    }

    /** 设置 HAVING 分组条件，并把传入子节点的父引用指向当前 SQLSelectGroupByClause，使其能回溯所属语法结构。 */
    public void setHaving(SQLExpr having) {
        if (having != null) {
            having.setParent(this);
        }

        this.having = having;
    }

    public void addHaving(SQLExpr condition) {
        if (condition == null) {
            return;
        }

        if (having == null) {
            having = condition;
        } else {
            having = SQLBinaryOpExpr.and(having, condition);
        }
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getItems() {
        return this.items;
    }

    /** 设置子项，并把传入子节点的父引用指向当前 SQLSelectGroupByClause，使其能回溯所属语法结构。 */
    public void setItem(int index, SQLExpr expr) {
        expr.setParent(this);
        this.items.set(index, expr);
    }

    /** 由 this.items.contains 完成返回值计算。 */
    public boolean containsItem(SQLExpr item) {
        return this.items.contains(item);
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLSelectGroupByClause，使其能回溯所属语法结构。 */
    public void addItem(SQLExpr sqlExpr) {
        if (sqlExpr != null) {
            sqlExpr.setParent(this);
            this.items.add(sqlExpr);
        }
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLSelectGroupByClause，使其能回溯所属语法结构。 */
    public void addItem(int index, SQLExpr sqlExpr) {
        if (sqlExpr != null) {
            sqlExpr.setParent(this);
            this.items.add(index, sqlExpr);
        }
    }

    /** 构造 SQLSelectGroupByClause 的副本，HAVING 分组条件、提示元素使用各自的 clone 复制。 */
    public SQLSelectGroupByClause clone() {
        SQLSelectGroupByClause x = new SQLSelectGroupByClause();
        for (SQLExpr item : items) {
            SQLExpr item2 = item.clone();
            item2.setParent(x);
            x.items.add(item2);
        }
        if (having != null) {
            x.setHaving(having.clone());
        }
        x.withRollUp = withRollUp;
        x.withCube = withCube;
        x.distinct = distinct;
        x.paren = paren;
        if (hint != null) {
            x.setHint(hint.clone());
        }
        return x;
    }

    /** 按原子节点引用定位可替换项，可更新 HAVING 分组条件。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (expr == having) {
            setHaving(target);
            return true;
        }

        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i) == expr) {
                if (target instanceof SQLIntegerExpr) {
                    items.remove(i);
                } else {
                    items.set(i, target);
                }
                return true;
            }
        }
        return false;
    }

    /** 取得提示元素对应的 SQLCommentHint 子结构。 */
    public SQLCommentHint getHint() {
        return hint;
    }

    /** 把传入的 SQLCommentHint 直接保存为提示元素。 */
    public void setHint(SQLCommentHint hint) {
        this.hint = hint;
    }

    /** 读取 SQLSelectGroupByClause 上保存的 paren 标志。 */
    public boolean isParen() {
        return paren;
    }

    /** 将 paren 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setParen(boolean paren) {
        this.paren = paren;
    }

    /** 比较节点时使用 withRollUp、withCube、去重标志等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLSelectGroupByClause that = (SQLSelectGroupByClause) o;

        if (withRollUp != that.withRollUp) {
            return false;
        }
        if (withCube != that.withCube) {
            return false;
        }
        if (distinct != that.distinct) {
            return false;
        }
        if (paren != that.paren) {
            return false;
        }
        if (items != null ? !items.equals(that.items) : that.items != null) {
            return false;
        }
        if (having != null ? !having.equals(that.having) : that.having != null) {
            return false;
        }
        return hint != null ? hint.equals(that.hint) : that.hint == null;
    }

    /** 按子项列表、HAVING 分组条件、提示元素组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = items != null ? items.hashCode() : 0;
        result = 31 * result + (having != null ? having.hashCode() : 0);
        result = 31 * result + (withRollUp ? 1 : 0);
        result = 31 * result + (withCube ? 1 : 0);
        result = 31 * result + (distinct ? 1 : 0);
        result = 31 * result + (paren ? 1 : 0);
        result = 31 * result + (hint != null ? hint.hashCode() : 0);
        return result;
    }
}
