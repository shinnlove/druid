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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 CASE 语句节点，保存子项列表、valueExpr、elseStatements。 */
public class SQLCaseStatement extends SQLStatementImpl implements Serializable {
    private final List<Item> items = new ArrayList<Item>();
    private SQLExpr valueExpr;
    private List<SQLStatement> elseStatements = new ArrayList<SQLStatement>();

    public SQLCaseStatement() {
    }

    /** 取得 valueExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getValueExpr() {
        return this.valueExpr;
    }

    /** 设置 valueExpr，并把传入子节点的父引用指向当前 SQLCaseStatement，使其能回溯所属语法结构。 */
    public void setValueExpr(SQLExpr valueExpr) {
        if (valueExpr != null) {
            valueExpr.setParent(this);
        }
        this.valueExpr = valueExpr;
    }

    /** 返回对象持有的 elseStatements 集合，调用方取得的是同一个容器引用。 */
    public List<SQLStatement> getElseStatements() {
        return elseStatements;
    }

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<Item> getItems() {
        return this.items;
    }

    /** 追加子项，并把传入子节点的父引用指向当前 SQLCaseStatement，使其能回溯所属语法结构。 */
    public void addItem(Item item) {
        if (item != null) {
            item.setParent(this);
            this.items.add(item);
        }
    }

    /** 将当前 SQLCaseStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.valueExpr != null) {
                this.valueExpr.accept(visitor);
            }

            if (this.items != null) {
                for (Item item : this.items) {
                    if (item != null) {
                        item.accept(visitor);
                    }
                }
            }

            if (this.elseStatements != null) {
                for (SQLStatement item : this.elseStatements) {
                    if (item != null) {
                        item.accept(visitor);
                    }
                }
            }
        }
        visitor.endVisit(this);
    }

    /** 以子节点列表形式暴露 valueExpr、子项列表、elseStatements，供外部统一遍历。 */
    @Override
    public List<SQLObject> getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        if (valueExpr != null) {
            children.add(valueExpr);
        }
        children.addAll(this.items);
        children.addAll(this.elseStatements);
        return children;
    }

    /** 通用 SQL 的 ITEM 语法节点，保存 conditionExpr、语句对象。 */
    public static class Item extends SQLObjectImpl implements Serializable {
        private static final long serialVersionUID = 1L;
        private SQLExpr conditionExpr;
        private SQLStatement statement;

        public Item() {
        }

        public Item(SQLExpr conditionExpr, SQLStatement statement) {
            setConditionExpr(conditionExpr);
            setStatement(statement);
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

        /** 取得语句对象对应的 SQLStatement 子结构。 */
        public SQLStatement getStatement() {
            return this.statement;
        }

        /** 设置语句对象，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setStatement(SQLStatement statement) {
            if (statement != null) {
                statement.setParent(this);
            }
            this.statement = statement;
        }

        /** 将当前 Item 交给 SQLASTVisitor，最后回调 endVisit。 */
        protected void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                if (this.conditionExpr != null) {
                    this.conditionExpr.accept(visitor);
                }

                if (this.statement != null) {
                    this.statement.accept(visitor);
                }
            }
            visitor.endVisit(this);
        }

        /** 按 conditionExpr、语句对象组合哈希值，供基于哈希的集合使用。 */
        @Override
        public int hashCode() {
            final int prime = 31;
            int result = 1;
            result = prime * result + ((conditionExpr == null) ? 0 : conditionExpr.hashCode());
            result = prime * result + ((statement == null) ? 0 : statement.hashCode());
            return result;
        }

        /** 比较节点时使用 conditionExpr、语句对象。 */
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
            if (statement == null) {
                if (other.statement != null) {
                    return false;
                }
            } else if (!statement.equals(other.statement)) {
                return false;
            }
            return true;
        }

    }

    /** 比较节点时使用子项列表、valueExpr、elseStatements。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLCaseStatement that = (SQLCaseStatement) o;

        if (!items.equals(that.items)) {
            return false;
        }
        if (valueExpr != null ? !valueExpr.equals(that.valueExpr) : that.valueExpr != null) {
            return false;
        }
        return elseStatements != null ? elseStatements.equals(that.elseStatements) : that.elseStatements == null;
    }

    /** 按子项列表、valueExpr、elseStatements 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = items.hashCode();
        result = 31 * result + (valueExpr != null ? valueExpr.hashCode() : 0);
        result = 31 * result + (elseStatements != null ? elseStatements.hashCode() : 0);
        return result;
    }
}
