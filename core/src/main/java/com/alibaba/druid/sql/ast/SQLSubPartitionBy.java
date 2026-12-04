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
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 SUB PARTITION BY 语法节点，保存 subPartitionsCount 计数、linear、选项集合等。 */
public abstract class SQLSubPartitionBy extends SQLObjectImpl {
    protected SQLExpr subPartitionsCount;
    protected boolean linear;
    protected List<SQLAssignItem> options = new ArrayList<SQLAssignItem>();
    protected List<SQLSubPartition> subPartitionTemplate = new ArrayList<SQLSubPartition>();

    protected SQLIntegerExpr lifecycle;

    /** 取得 subPartitionsCount 计数对应的 SQLExpr 子结构。 */
    public SQLExpr getSubPartitionsCount() {
        return subPartitionsCount;
    }

    /** 设置 subPartitionsCount 计数，并把传入子节点的父引用指向当前 SQLSubPartitionBy，使其能回溯所属语法结构。 */
    public void setSubPartitionsCount(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }

        this.subPartitionsCount = x;
    }

    /** 读取 SQLSubPartitionBy 上保存的 linear 标志。 */
    public boolean isLinear() {
        return linear;
    }

    /** 将 linear 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setLinear(boolean linear) {
        this.linear = linear;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 返回对象持有的 subPartitionTemplate 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSubPartition> getSubPartitionTemplate() {
        return subPartitionTemplate;
    }

    /** 将当前节点内容复制到目标对象，subPartitionsCount 计数、选项、p 使用各自的 clone 复制。 */
    public void cloneTo(SQLSubPartitionBy x) {
        if (subPartitionsCount != null) {
            x.setSubPartitionsCount(subPartitionsCount.clone());
        }
        x.linear = linear;
        for (SQLAssignItem option : options) {
            SQLAssignItem option2 = option.clone();
            option2.setParent(x);
            x.options.add(option2);
        }

        for (SQLSubPartition p : subPartitionTemplate) {
            SQLSubPartition p2 = p.clone();
            p2.setParent(x);
            x.subPartitionTemplate.add(p2);
        }

        x.lifecycle = lifecycle;
    }

    /** 取得 lifecycle 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getLifecycle() {
        return lifecycle;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 lifecycle。 */
    public void setLifecycle(SQLIntegerExpr lifecycle) {
        this.lifecycle = lifecycle;
    }

    public boolean isPartitionByColumn(long columnNameHashCode64) {
        return false;
    }

    public abstract SQLSubPartitionBy clone();
}
