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

import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PARTITION BY 语法节点，保存 subPartitionBy、partitionsCount 计数、linear 等。 */
public abstract class SQLPartitionBy extends SQLObjectImpl {
    protected SQLSubPartitionBy subPartitionBy;
    protected SQLExpr partitionsCount;
    protected boolean linear;
    protected List<SQLPartition> partitions = new ArrayList<>();
    protected List<SQLName> storeIn = new ArrayList<SQLName>();
    protected List<SQLExpr> columns = new ArrayList<SQLExpr>();
    protected Boolean auto;
    protected Boolean logical;

    protected SQLIntegerExpr lifeCycle;

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLPartition> getPartitions() {
        return partitions;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLPartitionBy，使其能回溯所属语法结构。 */
    public void addPartition(SQLPartition partition) {
        if (partition != null) {
            partition.setParent(this);
        }
        this.partitions.add(partition);
    }

    /** 取得 subPartitionBy 对应的 SQLSubPartitionBy 子结构。 */
    public SQLSubPartitionBy getSubPartitionBy() {
        return subPartitionBy;
    }

    /** 设置 subPartitionBy，并把传入子节点的父引用指向当前 SQLPartitionBy，使其能回溯所属语法结构。 */
    public void setSubPartitionBy(SQLSubPartitionBy subPartitionBy) {
        if (subPartitionBy != null) {
            subPartitionBy.setParent(this);
        }
        this.subPartitionBy = subPartitionBy;
    }

    /** 取得 partitionsCount 计数对应的 SQLExpr 子结构。 */
    public SQLExpr getPartitionsCount() {
        return partitionsCount;
    }

    /** 设置 partitionsCount 计数，并把传入子节点的父引用指向当前 SQLPartitionBy，使其能回溯所属语法结构。 */
    public void setPartitionsCount(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.partitionsCount = x;
    }

    /** 将传入配置转换为 new SQLIntegerExpr(partitionsCount) 后写入 partitionsCount。 */
    public void setPartitionsCount(int partitionsCount) {
        this.partitionsCount = new SQLIntegerExpr(partitionsCount);
    }

    /** 读取 SQLPartitionBy 上保存的 linear 标志。 */
    public boolean isLinear() {
        return linear;
    }

    /** 将 linear 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLinear(boolean linear) {
        this.linear = linear;
    }

    /** 返回对象持有的 storeIn 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getStoreIn() {
        return storeIn;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLPartitionBy，使其能回溯所属语法结构。 */
    public void addColumn(SQLExpr column) {
        if (column != null) {
            column.setParent(this);
        }
        this.columns.add(column);
    }

    /** 读取 SQLPartitionBy 上保存的 auto 标志。 */
    public Boolean getAuto() {
        return this.auto;
    }

    /** 将 auto 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAuto(Boolean auto) {
        this.auto = auto;
    }

    /** 读取 SQLPartitionBy 上保存的 logical 标志。 */
    public Boolean getLogical() {
        return logical;
    }

    /** 将 logical 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLogical(Boolean logical) {
        this.logical = logical;
    }

    /** 将当前节点内容复制到目标对象，subPartitionBy、partitionsCount 计数、p 等使用各自的 clone 复制。 */
    public void cloneTo(SQLPartitionBy x) {
        if (subPartitionBy != null) {
            x.setSubPartitionBy(subPartitionBy.clone());
        }
        if (partitionsCount != null) {
            x.setPartitionsCount(partitionsCount.clone());
        }
        x.linear = linear;
        for (SQLPartition p : partitions) {
            SQLPartition p2 = p.clone();
            p2.setParent(x);
            x.partitions.add(p2);
        }
        for (SQLName name : storeIn) {
            SQLName name2 = name.clone();
            name2.setParent(x);
            x.storeIn.add(name2);
        }

        x.lifeCycle = lifeCycle;
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public boolean isPartitionByColumn(long columnNameHashCode64) {
        for (SQLExpr column : columns) {
            if (column instanceof SQLIdentifierExpr
                    && ((SQLIdentifierExpr) column)
                    .nameHashCode64() == columnNameHashCode64) {
                return true;
            }
        }

        if (subPartitionBy != null) {
            return subPartitionBy.isPartitionByColumn(columnNameHashCode64);
        }
        return false;
    }

    /** 取得 lifeCycle 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getLifeCycle() {
        return lifeCycle;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 lifeCycle。 */
    public void setLifeCycle(SQLIntegerExpr x) {
        this.lifeCycle = x;
    }

    public abstract SQLPartitionBy clone();
}
