package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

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
/** 通用 SQL 的 OVER 语法节点，保存分区子句、ORDER BY 排序子句、distributeBy 等。 */
public class SQLOver extends SQLObjectImpl implements SQLReplaceable {
    protected final List<SQLExpr> partitionBy = new ArrayList<SQLExpr>();
    protected SQLOrderBy orderBy;
    protected SQLOrderBy distributeBy;
    protected SQLOrderBy sortBy;
    protected SQLOrderBy clusterBy;

    // for db2
    protected SQLName of;

    protected WindowingType windowingType;

    protected boolean windowingPreceding;
    protected boolean windowingFollowing;

    protected SQLExpr windowingBetweenBegin;
    protected WindowingBound windowingBetweenBeginBound;

    protected SQLExpr windowingBetweenEnd;
    protected WindowingBound windowingBetweenEndBound;

    protected boolean excludeCurrentRow;

    public SQLOver() {
    }

    public SQLOver(SQLOrderBy orderBy) {
        this.setOrderBy(orderBy);
    }

    /** 将当前 SQLOver 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (partitionBy != null) {
                for (SQLExpr item : partitionBy) {
                    if (item != null) {
                        item.accept(visitor);
                    }
                }
            }

            if (orderBy != null) {
                orderBy.accept(visitor);
            }

            if (distributeBy != null) {
                distributeBy.accept(visitor);
            }

            if (sortBy != null) {
                sortBy.accept(visitor);
            }

            if (clusterBy != null) {
                clusterBy.accept(visitor);
            }

            if (of != null) {
                of.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBy() {
        return orderBy;
    }

    /** 设置 ORDER BY 排序子句，并把传入子节点的父引用指向当前 SQLOver，使其能回溯所属语法结构。 */
    public void setOrderBy(SQLOrderBy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.orderBy = x;
    }

    /** 取得 clusterBy 对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getClusterBy() {
        return clusterBy;
    }

    /** 设置 clusterBy，并把传入子节点的父引用指向当前 SQLOver，使其能回溯所属语法结构。 */
    public void setClusterBy(SQLOrderBy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.clusterBy = x;
    }

    /** 取得 distributeBy 对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getDistributeBy() {
        return distributeBy;
    }

    /** 设置 distributeBy，并把传入子节点的父引用指向当前 SQLOver，使其能回溯所属语法结构。 */
    public void setDistributeBy(SQLOrderBy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.distributeBy = x;
    }

    /** 取得 sortBy 对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getSortBy() {
        return sortBy;
    }

    /** 设置 sortBy，并把传入子节点的父引用指向当前 SQLOver，使其能回溯所属语法结构。 */
    public void setSortBy(SQLOrderBy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.sortBy = x;
    }

    /** 取得 of 对应的 SQLName 子结构。 */
    public SQLName getOf() {
        return of;
    }

    /** 设置 of，并把传入子节点的父引用指向当前 SQLOver，使其能回溯所属语法结构。 */
    public void setOf(SQLName of) {
        if (of != null) {
            of.setParent(this);
        }
        this.of = of;
    }

    /** 返回对象持有的 partitionBy 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getPartitionBy() {
        return partitionBy;
    }

    /** 取得 windowingType 的 WindowingType 表示，供解析后的节点读取使用。 */
    public WindowingType getWindowingType() {
        return windowingType;
    }

    /** 用传入的 WindowingType 替换当前 WindowingType 属性引用。 */
    public void setWindowingType(WindowingType windowingType) {
        this.windowingType = windowingType;
    }

    /** 读取 SQLOver 上保存的 windowingPreceding 标志。 */
    public boolean isWindowingPreceding() {
        return windowingPreceding;
    }

    /** 将 windowingPreceding 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWindowingPreceding(boolean windowingPreceding) {
        this.windowingPreceding = windowingPreceding;
    }

    /** 取得 windowingBetweenBegin 对应的 SQLExpr 子结构。 */
    public SQLExpr getWindowingBetweenBegin() {
        return windowingBetweenBegin;
    }

    /** 把传入的 SQLExpr 直接保存为 windowingBetweenBegin。 */
    public void setWindowingBetweenBegin(SQLExpr windowingBetweenBegin) {
        this.windowingBetweenBegin = windowingBetweenBegin;
    }

    /** 取得 windowingBetweenEnd 对应的 SQLExpr 子结构。 */
    public SQLExpr getWindowingBetweenEnd() {
        return windowingBetweenEnd;
    }

    /** 把传入的 SQLExpr 直接保存为 windowingBetweenEnd。 */
    public void setWindowingBetweenEnd(SQLExpr windowingBetweenEnd) {
        this.windowingBetweenEnd = windowingBetweenEnd;
    }

    /** 以 windowingBetweenEndBound 等于 WindowingBound.PRECEDING 为成立条件。 */
    public boolean isWindowingBetweenEndPreceding() {
        return windowingBetweenEndBound == WindowingBound.PRECEDING;
    }

    /** 以 windowingBetweenEndBound 等于 WindowingBound.FOLLOWING 为成立条件。 */
    public boolean isWindowingBetweenEndFollowing() {
        return windowingBetweenEndBound == WindowingBound.FOLLOWING;
    }

    /** 取得 windowingBetweenBeginBound 的 WindowingBound 表示，供解析后的节点读取使用。 */
    public WindowingBound getWindowingBetweenBeginBound() {
        return windowingBetweenBeginBound;
    }

    /** 用传入的 WindowingBound 替换当前 WindowingBetweenBeginBound 属性引用。 */
    public void setWindowingBetweenBeginBound(WindowingBound windowingBetweenBeginBound) {
        this.windowingBetweenBeginBound = windowingBetweenBeginBound;
    }

    /** 取得 windowingBetweenEndBound 的 WindowingBound 表示，供解析后的节点读取使用。 */
    public WindowingBound getWindowingBetweenEndBound() {
        return windowingBetweenEndBound;
    }

    /** 用传入的 WindowingBound 替换当前 WindowingBetweenEndBound 属性引用。 */
    public void setWindowingBetweenEndBound(WindowingBound windowingBetweenEndBound) {
        this.windowingBetweenEndBound = windowingBetweenEndBound;
    }

    /** 读取 SQLOver 上保存的 excludeCurrentRow 标志。 */
    public boolean isExcludeCurrentRow() {
        return excludeCurrentRow;
    }

    /** 将 excludeCurrentRow 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setExcludeCurrentRow(boolean excludeCurrentRow) {
        this.excludeCurrentRow = excludeCurrentRow;
    }

    /** 先核对比较对象的类型，再按本对象保存的属性判定相等。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLOver sqlOver = (SQLOver) o;

        if (windowingPreceding != sqlOver.windowingPreceding) {
            return false;
        }
        if (windowingFollowing != sqlOver.windowingFollowing) {
            return false;
        }
        if (!partitionBy.equals(sqlOver.partitionBy)) {
            return false;
        }
        if (orderBy != null ? !orderBy.equals(sqlOver.orderBy) : sqlOver.orderBy != null) {
            return false;
        }
        if (of != null ? !of.equals(sqlOver.of) : sqlOver.of != null) {
            return false;
        }
        if (windowingType != sqlOver.windowingType) {
            return false;
        }
        if (windowingBetweenBegin != null ? !windowingBetweenBegin.equals(sqlOver.windowingBetweenBegin) : sqlOver.windowingBetweenBegin != null) {
            return false;
        }
        if (windowingBetweenBeginBound != sqlOver.windowingBetweenBeginBound) {
            return false;
        }
        if (windowingBetweenEnd != null ? !windowingBetweenEnd.equals(sqlOver.windowingBetweenEnd) : sqlOver.windowingBetweenEnd != null) {
            return false;
        }
        return windowingBetweenEndBound == sqlOver.windowingBetweenEndBound;
    }

    /** 按分区子句、ORDER BY 排序子句、of 等组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = partitionBy != null ? partitionBy.hashCode() : 0;
        result = 31 * result + (orderBy != null ? orderBy.hashCode() : 0);
        result = 31 * result + (of != null ? of.hashCode() : 0);
        result = 31 * result + (windowingType != null ? windowingType.hashCode() : 0);
        result = 31 * result + (windowingPreceding ? 1 : 0);
        result = 31 * result + (windowingFollowing ? 1 : 0);
        result = 31 * result + (windowingBetweenBegin != null ? windowingBetweenBegin.hashCode() : 0);
        result = 31 * result + (windowingBetweenBeginBound != null ? windowingBetweenBeginBound.hashCode() : 0);
        result = 31 * result + (windowingBetweenEnd != null ? windowingBetweenEnd.hashCode() : 0);
        result = 31 * result + (windowingBetweenEndBound != null ? windowingBetweenEndBound.hashCode() : 0);
        return result;
    }

    /** 将当前节点内容复制到目标对象，ORDER BY 排序子句、of、windowingBetweenBegin 等使用各自的 clone 复制。 */
    public void cloneTo(SQLOver x) {
        for (SQLExpr item : partitionBy) {
            SQLExpr item1 = item.clone();
            item1.setParent(x);
            x.partitionBy.add(item1);
        }

        if (orderBy != null) {
            x.setOrderBy(orderBy.clone());
        }

        if (of != null) {
            x.setOf(of.clone());
        }

        x.windowingType = windowingType;
        x.windowingPreceding = windowingPreceding;
        x.windowingFollowing = windowingFollowing;

        if (windowingBetweenBegin != null) {
            x.setWindowingBetweenBegin(windowingBetweenBegin.clone());
        }
        x.windowingBetweenBeginBound = windowingBetweenBeginBound;
        x.windowingBetweenEndBound = windowingBetweenEndBound;

        if (windowingBetweenEnd != null) {
            x.setWindowingBetweenEnd(windowingBetweenEnd.clone());
        }
    }

    /** 新建 SQLOver，交给 cloneTo 复制节点内容后返回。 */
    public SQLOver clone() {
        SQLOver x = new SQLOver();
        cloneTo(x);
        return x;
    }

    /** 按原子节点引用定位可替换项，可更新 windowingBetweenBegin、windowingBetweenEnd、父节点。 */
    @Override
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (windowingBetweenBegin == expr) {
            setWindowingBetweenBegin(target);
            return true;
        }

        if (windowingBetweenEnd == expr) {
            setWindowingBetweenEnd(target);
            return true;
        }

        for (int i = 0; i < partitionBy.size(); i++) {
            if (partitionBy.get(i) == expr) {
                partitionBy.set(i, target);
                target.setParent(this);
            }
        }

        return false;
    }

    /** 列举通用 SQL 节点的 WindowingType 取值，包括 ROWS、RANGE。 */
    public static enum WindowingType {
        ROWS("ROWS"), RANGE("RANGE");

        public final String name;
        public final String nameLCase;

        /** 初始化 WindowingType，保存名称节点。 */
        private WindowingType(String name) {
            this.name = name;
            this.nameLCase = name.toLowerCase();
        }
    }

    /** 列举通用 SQL 节点的 WindowingBound 取值，包括 UNBOUNDED_PRECEDING、PRECEDING、CURRENT_ROW 等。 */
    public static enum WindowingBound {
        UNBOUNDED_PRECEDING("UNBOUNDED PRECEDING"),
        PRECEDING("PRECEDING"),
        CURRENT_ROW("CURRENT ROW"),
        FOLLOWING("FOLLOWING"),
        UNBOUNDED_FOLLOWING("UNBOUNDED FOLLOWING");

        public final String name;
        public final String nameLCase;

        /** 初始化 WindowingBound，保存名称节点。 */
        private WindowingBound(String name) {
            this.name = name;
            this.nameLCase = name.toLowerCase();
        }
    }
}
