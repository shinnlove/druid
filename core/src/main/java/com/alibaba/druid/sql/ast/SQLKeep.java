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
package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 KEEP 语法节点，保存 denseRank、ORDER BY 排序子句。 */
public final class SQLKeep extends SQLObjectImpl {
    protected DenseRank denseRank;

    protected SQLOrderBy orderBy;

    /** 将当前 SQLKeep 交给 SQLASTVisitor。访问器要求继续时，依次访问 ORDER BY 排序子句，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.orderBy);
        }
        visitor.endVisit(this);
    }

    /** 取得 denseRank 的 DenseRank 表示，供解析后的节点读取使用。 */
    public DenseRank getDenseRank() {
        return denseRank;
    }

    /** 用传入的 DenseRank 替换当前 DenseRank 属性引用。 */
    public void setDenseRank(DenseRank denseRank) {
        this.denseRank = denseRank;
    }

    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBy() {
        return orderBy;
    }

    /** 设置 ORDER BY 排序子句，并把传入子节点的父引用指向当前 SQLKeep，使其能回溯所属语法结构。 */
    public void setOrderBy(SQLOrderBy orderBy) {
        if (orderBy != null) {
            orderBy.setParent(this);
        }
        this.orderBy = orderBy;
    }

    /** 构造 SQLKeep 的副本，ORDER BY 排序子句使用各自的 clone 复制。 */
    public SQLKeep clone() {
        SQLKeep x = new SQLKeep();

        x.denseRank = denseRank;

        if (orderBy != null) {
            x.setOrderBy(orderBy.clone());
        }

        return x;
    }

    /** 列举通用 SQL 节点的 DenseRank 取值，包括 FIRST、LAST。 */
    public static enum DenseRank {
        FIRST,
        LAST
    }
}
