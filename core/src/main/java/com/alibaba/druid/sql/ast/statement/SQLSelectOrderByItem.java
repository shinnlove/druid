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

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.List;

/** 通用 SQL 的 SELECT ORDER BY ITEM 语法节点，保存表达式、排序规则、opclass 等。 */
public final class SQLSelectOrderByItem extends SQLExprImpl implements SQLReplaceable {
    protected SQLExpr expr;
    protected String collate;
    protected SQLExpr opclass;

    protected SQLOrderingSpecification type;
    protected NullsOrderType nullsOrderType;

    protected transient SQLSelectItem resolvedSelectItem;

    public SQLSelectOrderByItem() {
    }

    public SQLSelectOrderByItem(SQLExpr expr) {
        this.setExpr(expr);
    }

    /** 初始化 SQLSelectOrderByItem，保存类型标记。 */
    public SQLSelectOrderByItem(SQLExpr expr, SQLOrderingSpecification type) {
        this.setExpr(expr);
        this.type = type;
    }

    /** 取得表达式对应的 SQLExpr 子结构。 */
    public SQLExpr getExpr() {
        return this.expr;
    }

    /** 设置表达式，并把传入子节点的父引用指向当前 SQLSelectOrderByItem，使其能回溯所属语法结构。 */
    public void setExpr(SQLExpr expr) {
        if (expr != null) {
            expr.setParent(this);
        }
        this.expr = expr;
    }

    /** 读取排序规则，结果来自当前对象的 collate 字段。 */
    public String getCollate() {
        return collate;
    }

    /** 更新排序规则，后续读取使用当前字段 collate。 */
    public void setCollate(String collate) {
        this.collate = collate;
    }

    /** 取得 opclass 对应的 SQLExpr 子结构。 */
    public SQLExpr getOpclass() {
        return opclass;
    }

    /** 把传入的 SQLExpr 直接保存为 opclass。 */
    public void setOpclass(SQLExpr opclass) {
        this.opclass = opclass;
    }

    /** 取得类型标记对应的 SQLOrderingSpecification 子结构。 */
    public SQLOrderingSpecification getType() {
        return this.type;
    }

    /** 把传入的 SQLOrderingSpecification 直接保存为类型标记。 */
    public void setType(SQLOrderingSpecification type) {
        this.type = type;
    }

    /** 取得 nullsOrderType 的 NullsOrderType 表示，供解析后的节点读取使用。 */
    public NullsOrderType getNullsOrderType() {
        return this.nullsOrderType;
    }

    /** 用传入的 NullsOrderType 替换当前 NullsOrderType 属性引用。 */
    public void setNullsOrderType(NullsOrderType nullsOrderType) {
        this.nullsOrderType = nullsOrderType;
    }

    /** 将当前 SQLSelectOrderByItem 交给 SQLASTVisitor，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            if (expr != null) {
                expr.accept(v);
            }
        }

        v.endVisit(this);
    }

    /** 按排序规则、表达式、类型标记组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((collate == null) ? 0 : collate.hashCode());
        result = prime * result + ((expr == null) ? 0 : expr.hashCode());
        result = prime * result + ((type == null) ? 0 : type.hashCode());
        return result;
    }

    /** 比较节点时使用排序规则、表达式、类型标记。 */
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
        SQLSelectOrderByItem other = (SQLSelectOrderByItem) obj;
        if (collate == null) {
            if (other.collate != null) {
                return false;
            }
        } else if (!collate.equals(other.collate)) {
            return false;
        }
        if (expr == null) {
            if (other.expr != null) {
                return false;
            }
        } else if (!expr.equals(other.expr)) {
            return false;
        }
        if (type != other.type) {
            return false;
        }
        return true;
    }

    /** 按原子节点引用定位可替换项，可更新表达式。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (this.expr == expr) {
            if (target instanceof SQLIntegerExpr && parent instanceof SQLOrderBy) {
                ((SQLOrderBy) parent).getItems().remove(this);
            }
            this.setExpr(target);
            return true;
        }
        return false;
    }

    /** 列举通用 SQL 节点的 NullsOrderType 取值，包括 NullsFirst、NullsLast。 */
    public static enum NullsOrderType {
        NullsFirst, NullsLast;

        public String toFormalString() {
            if (NullsFirst.equals(this)) {
                return "NULLS FIRST";
            }

            if (NullsLast.equals(this)) {
                return "NULLS LAST";
            }

            throw new IllegalArgumentException();
        }
    }

    /** 构造 SQLSelectOrderByItem 的副本，表达式使用各自的 clone 复制。 */
    public SQLSelectOrderByItem clone() {
        SQLSelectOrderByItem x = new SQLSelectOrderByItem();
        if (expr != null) {
            x.setExpr(expr.clone());
        }
        x.collate = collate;
        x.type = type;
        x.nullsOrderType = nullsOrderType;
        return x;
    }

    /** 取得 resolvedSelectItem 对应的 SQLSelectItem 子结构。 */
    public SQLSelectItem getResolvedSelectItem() {
        return resolvedSelectItem;
    }

    /** 把传入的 SQLSelectItem 直接保存为 resolvedSelectItem。 */
    public void setResolvedSelectItem(SQLSelectItem resolvedSelectItem) {
        this.resolvedSelectItem = resolvedSelectItem;
    }

    /** 根据运行时类型分别处理 SQLCreateTableStatement、SQLSelectQueryBlock，对应分支可在此方法中定位。 */
    public boolean isClusterBy() {
        if (parent instanceof SQLCreateTableStatement) {
            List<SQLSelectOrderByItem> clusteredBy = ((SQLCreateTableStatement) parent).getClusteredBy();
            return clusteredBy.indexOf(this) != -1;
        }

        if (parent instanceof SQLSelectQueryBlock) {
            List<SQLSelectOrderByItem> clusterBy = ((SQLSelectQueryBlock) parent).getClusterByDirect();
            return clusterBy != null && clusterBy.indexOf(this) != -1;
        }

        return false;
    }

    /** 根据运行时类型分别处理 SQLCreateTableStatement、SQLSelectQueryBlock，对应分支可在此方法中定位。 */
    public boolean isSortBy() {
        if (parent instanceof SQLCreateTableStatement) {
            List<SQLSelectOrderByItem> sortedBy = ((SQLCreateTableStatement) parent).getSortedBy();
            return sortedBy.indexOf(this) != -1;
        }

        if (parent instanceof SQLSelectQueryBlock) {
            List<SQLSelectOrderByItem> sortedBy = ((SQLSelectQueryBlock) parent).getSortByDirect();
            return sortedBy != null && sortedBy.indexOf(this) != -1;
        }

        return false;
    }

    /** 根据运行时类型分别处理 SQLSelectQueryBlock，对应分支可在此方法中定位。 */
    public boolean isDistributeBy() {
        if (parent instanceof SQLSelectQueryBlock) {
            List<SQLSelectOrderByItem> distributeBy = ((SQLSelectQueryBlock) parent).getDistributeBy();
            return distributeBy.indexOf(this) != -1;
        }

        return false;
    }
}
