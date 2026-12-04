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

import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 PARTITION BY RANGE 语法节点，保存 interval、isColumns、startWith 等。 */
public class SQLPartitionByRange extends SQLPartitionBy {
    protected SQLExpr interval;
    protected boolean isColumns;
    protected SQLExpr startWith;
    protected SQLIntegerExpr expireAfter;
    protected SQLIntegerExpr preAllocate;
    protected SQLExpr pivotDateExpr;
    protected boolean disableSchedule;

    public SQLPartitionByRange() {
    }

    /** 取得 interval 对应的 SQLExpr 子结构。 */
    public SQLExpr getInterval() {
        return interval;
    }

    /** 设置 interval，并把传入子节点的父引用指向当前 SQLPartitionByRange，使其能回溯所属语法结构。 */
    public void setInterval(SQLExpr interval) {
        if (interval != null) {
            interval.setParent(this);
        }

        this.interval = interval;
    }

    /** 取得 startWith 对应的 SQLExpr 子结构。 */
    public SQLExpr getStartWith() {
        return this.startWith;
    }

    /** 设置 startWith，并把传入子节点的父引用指向当前 SQLPartitionByRange，使其能回溯所属语法结构。 */
    public void setStartWith(final SQLExpr startWith) {
        if (startWith != null) {
            startWith.setParent(this);
        }

        this.startWith = startWith;
    }

    /** 取得 expireAfter 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getExpireAfter() {
        return this.expireAfter;
    }

    /** 设置 expireAfter，并把传入子节点的父引用指向当前 SQLPartitionByRange，使其能回溯所属语法结构。 */
    public void setExpireAfter(final SQLIntegerExpr expireAfter) {
        if (expireAfter != null) {
            expireAfter.setParent(this);
        }
        this.expireAfter = expireAfter;
    }

    /** 取得 preAllocate 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getPreAllocate() {
        return this.preAllocate;
    }

    /** 设置 preAllocate，并把传入子节点的父引用指向当前 SQLPartitionByRange，使其能回溯所属语法结构。 */
    public void setPreAllocate(final SQLIntegerExpr preAllocate) {
        if (preAllocate != null) {
            preAllocate.setParent(this);
        }
        this.preAllocate = preAllocate;
    }

    /** 取得 pivotDateExpr 对应的 SQLExpr 子结构。 */
    public SQLExpr getPivotDateExpr() {
        return this.pivotDateExpr;
    }

    /** 设置 pivotDateExpr，并把传入子节点的父引用指向当前 SQLPartitionByRange，使其能回溯所属语法结构。 */
    public void setPivotDateExpr(final SQLExpr pivotDateExpr) {
        if (pivotDateExpr != null) {
            pivotDateExpr.setParent(this);
        }
        this.pivotDateExpr = pivotDateExpr;
    }

    /** 将当前 SQLPartitionByRange 交给 SQLASTVisitor。访问器要求继续时，依次访问列清单、interval、expireAfter、preAllocate 等，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columns);
            acceptChild(visitor, interval);
            acceptChild(visitor, expireAfter);
            acceptChild(visitor, preAllocate);
            acceptChild(visitor, pivotDateExpr);
            acceptChild(visitor, columns);
            acceptChild(visitor, storeIn);
            acceptChild(visitor, partitions);
            acceptChild(visitor, subPartitionBy);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLPartitionByRange 的副本，interval、startWith、expireAfter 等使用各自的 clone 复制。 */
    public SQLPartitionByRange clone() {
        SQLPartitionByRange x = new SQLPartitionByRange();

        this.cloneTo(x);

        if (interval != null) {
            x.setInterval(interval.clone());
        }

        if (startWith != null) {
            x.setStartWith(startWith.clone());
        }

        if (expireAfter != null) {
            x.setExpireAfter(expireAfter.clone());
        }

        for (SQLExpr column : columns) {
            SQLExpr c2 = column.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }

        x.setColumns(this.isColumns);
        x.setDisableSchedule(this.disableSchedule);

        return x;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(SQLPartitionByRange x) {
        super.cloneTo(x);
    }

    /** 读取 SQLPartitionByRange 上保存的 isColumns 标志。 */
    public boolean isColumns() {
        return isColumns;
    }

    /** 更新 isColumns，同一字段也在 clone 中使用。 */
    public void setColumns(boolean columns) {
        isColumns = columns;
    }

    /** 读取 SQLPartitionByRange 上保存的 disableSchedule 标志。 */
    public boolean isDisableSchedule() {
        return this.disableSchedule;
    }

    /** 更新 disableSchedule，同一字段也在 clone 中使用。 */
    public void setDisableSchedule(final boolean disableSchedule) {
        this.disableSchedule = disableSchedule;
    }
}
