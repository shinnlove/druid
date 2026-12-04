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

/**
 * 通用 SQL 的 GROUPING SET 表达式节点，保存参数列表、hasPrefixComma。
 *
 * AST node for the {@code GROUPING SETS(...)} expression inside a
 * {@code GROUP BY} clause.
 *
 * <p>{@link #hasPrefixComma} records whether the source SQL had a comma
 * immediately before this expression when it appears as a non-first sibling
 * in a {@code GROUP BY} item list. The flag participates in {@link #equals},
 * {@link #hashCode}, and {@link #clone}; two instances that differ only in
 * this flag are considered not equal so AST diff tools can distinguish
 * {@code GROUP BY x, GROUPING SETS (...)} from
 * {@code GROUP BY x GROUPING SETS (...)}.
 */
public class SQLGroupingSetExpr extends SQLExprImpl implements SQLReplaceable {
    private final List<SQLExpr> parameters = new ArrayList<SQLExpr>();
    /**
     * {@code true} when the source SQL had a comma immediately before this
     * {@code GROUPING SETS} sibling in a {@code GROUP BY} clause. Default
     * {@code true} preserves the historically dominant emit shape
     * ({@code GROUP BY x, GROUPING SETS (...)}) for AST consumers that build
     * clauses programmatically without setting this flag.
     */
    private boolean hasPrefixComma = true;

    /** 构造 SQLGroupingSetExpr 的副本，p 使用各自的 clone 复制。 */
    public SQLGroupingSetExpr clone() {
        SQLGroupingSetExpr x = new SQLGroupingSetExpr();
        for (SQLExpr p : parameters) {
            SQLExpr p2 = p.clone();
            p2.setParent(x);
            x.parameters.add(p2);
        }
        x.hasPrefixComma = this.hasPrefixComma;
        return x;
    }

    /** 读取 SQLGroupingSetExpr 上保存的 hasPrefixComma 标志。 */
    public boolean isHasPrefixComma() {
        return hasPrefixComma;
    }

    /** 更新 hasPrefixComma，同一字段也在 clone 中使用。 */
    public void setHasPrefixComma(boolean hasPrefixComma) {
        this.hasPrefixComma = hasPrefixComma;
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getParameters() {
        return parameters;
    }

    /** 追加参数，并把传入子节点的父引用指向当前 SQLGroupingSetExpr，使其能回溯所属语法结构。 */
    public void addParameter(SQLExpr parameter) {
        if (parameter != null) {
            parameter.setParent(this);
        }
        this.parameters.add(parameter);
    }

    /** 将当前 SQLGroupingSetExpr 交给 SQLASTVisitor。访问器要求继续时，依次访问参数列表，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, parameters);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    @Override
    public List getChildren() {
        return this.parameters;
    }

    /** 按参数列表组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + parameters.hashCode();
        result = prime * result + (hasPrefixComma ? 1 : 0);
        return result;
    }

    /** 比较节点时使用参数列表、hasPrefixComma。 */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof SQLGroupingSetExpr)) {
            return false;
        }
        SQLGroupingSetExpr other = (SQLGroupingSetExpr) obj;
        if (!parameters.equals(other.parameters)) {
            return false;
        }
        if (hasPrefixComma != other.hasPrefixComma) {
            return false;
        }
        return true;
    }

    /** 按原子节点引用定位可替换项，可更新父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        for (int i = 0; i < parameters.size(); i++) {
            if (parameters.get(i) == expr) {
                target.setParent(this);
                parameters.set(i, target);
                return true;
            }
        }
        return false;
    }
}
