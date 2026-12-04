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
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 CASE 表达式节点，保存子项列表、valueExpr、ELSE 表达式。 */
public class SQLCaseExpr extends SQLExprImpl implements SQLReplaceable, Serializable {
    private static final long serialVersionUID = 1L;
    private final List<Item> items = new ArrayList<Item>();
    private SQLExpr valueExpr;
    private SQLExpr elseExpr;

    public SQLCaseExpr() {
    }

    /** 取得 valueExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getValueExpr() {
        return this.valueExpr;
    }

    /** 设置 valueExpr，并把传入子节点的父引用指向当前 SQLCaseExpr，使其能回溯所属语法结构。 */
    public void setValueExpr(SQLExpr valueExpr) {
        if (valueExpr != null) {
            valueExpr.setParent(this);
        }
        this.valueExpr = valueExpr;
    }

    /** 取得 ELSE 表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getElseExpr() {
        return this.elseExpr;
    }

    /** 设置 ELSE 表达式，并把传入子节点的父引用指向当前 SQLCaseExpr，使其能回溯所属语法结构。 */
    public void setElseExpr(SQLExpr elseExpr) {
        if (elseExpr != null) {
            elseExpr.setParent(this);
        }
        this.elseExpr = elseExpr;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<Item> getItems() {
        return this.items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLCaseExpr，使其能回溯所属语法结构。 */
    public void addItem(Item item) {
        if (item != null) {
            item.setParent(this);
            this.items.add(item);
        }
    }

    /** 复用同名重载，实际传入 new Item(condition, value)。 */
    public void addItem(SQLExpr condition, SQLExpr value) {
        this.addItem(new Item(condition, value));
    }

    /** 将当前 SQLCaseExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (valueExpr != null) {
                valueExpr.accept(visitor);
            }

            for (Item item : this.items) {
                if (item != null) {
                    item.accept(visitor);
                }
            }

            if (elseExpr != null) {
                elseExpr.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 valueExpr、子项列表、ELSE 表达式，供外部统一遍历。 */
    @Override
    public List getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (valueExpr != null) {
            children.add(this.valueExpr);
        }
        children.addAll(this.items);
        if (elseExpr != null) {
            children.add(this.elseExpr);
        }
        return children;
    }

    /** 按原子节点引用定位可替换项，可更新 valueExpr、ELSE 表达式。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (valueExpr == expr) {
            setValueExpr(target);
            return true;
        }

        if (elseExpr == expr) {
            setElseExpr(target);
            return true;
        }

        return false;
    }

    /** 通用 SQL 的 ITEM 语法节点，保存 conditionExpr、valueExpr。 */
    public static class Item extends SQLObjectImpl implements SQLReplaceable, Serializable {
        private static final long serialVersionUID = 1L;
        private SQLExpr conditionExpr;
        private SQLExpr valueExpr;

        public Item() {
        }

        public Item(SQLExpr conditionExpr, SQLExpr valueExpr) {
            setConditionExpr(conditionExpr);
            setValueExpr(valueExpr);
        }

        /** 取得 conditionExpr 对应的 SQLExpr 子结构。 */
        public SQLExpr getConditionExpr() {
            return this.conditionExpr;
        }

        /** 设置 conditionExpr，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setConditionExpr(SQLExpr conditionExpr) {
            if (conditionExpr != null) {
                conditionExpr.setParent(this);
            }
            this.conditionExpr = conditionExpr;
        }

        /** 取得 valueExpr 对应的 SQLExpr 子结构。 */
        public SQLExpr getValueExpr() {
            return this.valueExpr;
        }

        /** 设置 valueExpr，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setValueExpr(SQLExpr valueExpr) {
            if (valueExpr != null) {
                valueExpr.setParent(this);
            }
            this.valueExpr = valueExpr;
        }

        /** 将当前 Item 交给 SQLASTVisitor，最后回调 endVisit。 */
        protected void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                if (this.conditionExpr != null) {
                    this.conditionExpr.accept(visitor);
                }

                if (valueExpr != null) {
                    valueExpr.accept(visitor);
                }
            }
            visitor.endVisit(this);
        }

        /** 按 conditionExpr、valueExpr 组合哈希值，供基于哈希的集合使用。 */
        @Override
        public int hashCode() {
            final int prime = 31;
            int result = 1;
            result = prime * result + ((conditionExpr == null) ? 0 : conditionExpr.hashCode());
            result = prime * result + ((valueExpr == null) ? 0 : valueExpr.hashCode());
            return result;
        }

        /** 比较节点时使用 conditionExpr、valueExpr。 */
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
            Item other = (Item) obj;
            if (conditionExpr == null) {
                if (other.conditionExpr != null) {
                    return false;
                }
            } else if (!conditionExpr.equals(other.conditionExpr)) {
                return false;
            }
            if (valueExpr == null) {
                if (other.valueExpr != null) {
                    return false;
                }
            } else if (!valueExpr.equals(other.valueExpr)) {
                return false;
            }
            return true;
        }

        /** 构造 Item 的副本，conditionExpr、valueExpr 使用各自的 clone 复制。 */
        public Item clone() {
            Item x = new Item();
            if (conditionExpr != null) {
                x.setConditionExpr(conditionExpr.clone());
            }
            if (valueExpr != null) {
                x.setValueExpr(valueExpr.clone());
            }
            return x;
        }

        /** 按原子节点引用定位可替换项，可更新 valueExpr、conditionExpr。 */
        @Override
        public boolean replace(SQLExpr expr, SQLExpr target) {
            if (valueExpr == expr) {
                setValueExpr(target);
                return true;
            }

            if (conditionExpr == expr) {
                setConditionExpr(target);
                return true;
            }

            return false;
        }
    }

    /** 按 ELSE 表达式、子项列表、valueExpr 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((elseExpr == null) ? 0 : elseExpr.hashCode());
        result = prime * result + items.hashCode();
        result = prime * result + ((valueExpr == null) ? 0 : valueExpr.hashCode());
        return result;
    }

    /** 比较节点时使用 ELSE 表达式、子项列表、valueExpr。 */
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
        SQLCaseExpr other = (SQLCaseExpr) obj;
        if (elseExpr == null) {
            if (other.elseExpr != null) {
                return false;
            }
        } else if (!elseExpr.equals(other.elseExpr)) {
            return false;
        }
        if (!items.equals(other.items)) {
            return false;
        }
        if (valueExpr == null) {
            if (other.valueExpr != null) {
                return false;
            }
        } else if (!valueExpr.equals(other.valueExpr)) {
            return false;
        }
        return true;
    }

    /** 构造 SQLCaseExpr 的副本，valueExpr、ELSE 表达式使用各自的 clone 复制。 */
    public SQLCaseExpr clone() {
        SQLCaseExpr x = new SQLCaseExpr();

        for (Item item : items) {
            x.addItem(item.clone());
        }

        if (valueExpr != null) {
            x.setValueExpr(valueExpr.clone());
        }

        if (elseExpr != null) {
            x.setElseExpr(elseExpr.clone());
        }

        return x;
    }

    public SQLDataType computeDataType() {
        for (Item item : items) {
            SQLExpr expr = item.getValueExpr();
            if (expr != null) {
                SQLDataType dataType = expr.computeDataType();
                if (dataType != null) {
                    return dataType;
                }
            }
        }

        if (elseExpr != null) {
            return elseExpr.computeDataType();
        }

        return null;
    }

    /** 由 SQLUtils.toSQLString 完成返回值计算。 */
    public String toString() {
        return SQLUtils.toSQLString(this, (DbType) null);
    }
}
