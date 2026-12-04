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
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLReplaceable;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 MATCH AGAINST 表达式节点，保存列清单、against、searchModifier。 */
public class SQLMatchAgainstExpr extends SQLExprImpl implements SQLReplaceable {
    private List<SQLExpr> columns = new ArrayList<SQLExpr>();
    private SQLExpr against;
    private SearchModifier searchModifier;

    public SQLMatchAgainstExpr() {
    }

    /** 构造 SQLMatchAgainstExpr 的副本，列节点、against 使用各自的 clone 复制。 */
    public SQLMatchAgainstExpr clone() {
        SQLMatchAgainstExpr x = new SQLMatchAgainstExpr();
        for (SQLExpr column : columns) {
            SQLExpr column2 = column.clone();
            column2.setParent(x);
            x.columns.add(column2);
        }
        if (against != null) {
            x.setAgainst(against.clone());
        }
        x.searchModifier = searchModifier;
        return x;
    }

    /** 按原子节点引用定位可替换项，可更新 against、父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.against == expr) {
            setAgainst(target);
            return true;
        }

        for (int i = 0; i < columns.size(); i++) {
            if (columns.get(i) == expr) {
                target.setParent(this);
                columns.set(i, target);
                return true;
            }
        }

        return false;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getColumns() {
        return columns;
    }

    /** 更新列清单，后续读取使用当前字段 columns。 */
    public void setColumns(List<SQLExpr> columns) {
        this.columns = columns;
    }

    /** 取得 against 对应的 SQLExpr 子结构。 */
    public SQLExpr getAgainst() {
        return against;
    }

    /** 设置 against，并把传入子节点的父引用指向当前 SQLMatchAgainstExpr，使其能回溯所属语法结构。 */
    public void setAgainst(SQLExpr against) {
        if (against != null) {
            against.setParent(this);
        }
        this.against = against;
    }

    /** 取得 searchModifier 的 SearchModifier 表示，供解析后的节点读取使用。 */
    public SearchModifier getSearchModifier() {
        return searchModifier;
    }

    /** 用传入的 SearchModifier 替换当前 SearchModifier 属性引用。 */
    public void setSearchModifier(SearchModifier searchModifier) {
        this.searchModifier = searchModifier;
    }

    /**
     * 列举通用 SQL 节点的 SearchModifier 取值，包括 IN_BOOLEAN_MODE、IN_NATURAL_LANGUAGE_MODE、IN_NATURAL_LANGUAGE_MODE_WITH_QUERY_EXPANSION 等。
     */
    public static enum SearchModifier {
        IN_BOOLEAN_MODE("IN BOOLEAN MODE"),
        IN_NATURAL_LANGUAGE_MODE("IN NATURAL LANGUAGE MODE"),
        IN_NATURAL_LANGUAGE_MODE_WITH_QUERY_EXPANSION("IN NATURAL LANGUAGE MODE WITH QUERY EXPANSION"),
        WITH_QUERY_EXPANSION("WITH QUERY EXPANSION");

        public final String name;
        public final String nameLCase;

        /** 以 null 委托给同类构造入口，复用其初始化逻辑。 */
        SearchModifier() {
            this(null);
        }

        /** 初始化 SearchModifier，保存名称节点。 */
        SearchModifier(String name) {
            this.name = name;
            this.nameLCase = name == null ? null : name.toLowerCase();
        }
    }

    /** 将当前 SQLMatchAgainstExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            if (columns != null) {
                for (SQLExpr column : this.columns) {
                    if (column != null) {
                        column.accept(v);
                    }
                }
            }

            if (this.against != null) {
                against.accept(v);
            }
        }
        v.endVisit(this);
    }

    /** 以子节点列表形式暴露列清单、against，供外部统一遍历。 */
    @Override
    public List getChildren() {
        List<SQLObject> children = new ArrayList<SQLObject>();
        children.addAll(this.columns);
        children.add(this.against);
        return children;
    }

    /** 按 against、列清单、searchModifier 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((against == null) ? 0 : against.hashCode());
        result = prime * result + ((columns == null) ? 0 : columns.hashCode());
        result = prime * result + ((searchModifier == null) ? 0 : searchModifier.hashCode());
        return result;
    }

    /** 比较节点时使用 against、列清单、searchModifier。 */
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
        SQLMatchAgainstExpr other = (SQLMatchAgainstExpr) obj;
        if (against == null) {
            if (other.against != null) {
                return false;
            }
        } else if (!against.equals(other.against)) {
            return false;
        }
        if (columns == null) {
            if (other.columns != null) {
                return false;
            }
        } else if (!columns.equals(other.columns)) {
            return false;
        }
        if (searchModifier != other.searchModifier) {
            return false;
        }
        return true;
    }

}
