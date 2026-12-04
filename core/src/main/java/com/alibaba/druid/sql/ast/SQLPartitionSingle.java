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

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 PARTITION SINGLE 语法节点，保存名称节点、subPartitionsCount 计数、subPartitions 等。 */
public class SQLPartitionSingle extends SQLPartition {
    protected SQLName name;

    protected SQLExpr subPartitionsCount;
    protected List<SQLSubPartition> subPartitions = new ArrayList<>();

    protected SQLPartitionValue values;
    protected SQLName tablespace;
    protected SQLExpr locality;

    /** 取得 locality 对应的 SQLExpr 子结构。 */
    public SQLExpr getLocality() {
        return locality;
    }

    /** 设置 locality，并把传入子节点的父引用指向当前 SQLPartitionSingle，使其能回溯所属语法结构。 */
    public void setLocality(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.locality = x;
    }

    /** 取得 tablespace 对应的 SQLName 子结构。 */
    public SQLName getTablespace() {
        return tablespace;
    }

    /** 把传入的 SQLName 直接保存为 tablespace。 */
    public void setTablespace(SQLName tablespace) {
        this.tablespace = tablespace;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLPartitionSingle，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 subPartitionsCount 计数对应的 SQLExpr 子结构。 */
    public SQLExpr getSubPartitionsCount() {
        return subPartitionsCount;
    }

    /** 设置 subPartitionsCount 计数，并把传入子节点的父引用指向当前 SQLPartitionSingle，使其能回溯所属语法结构。 */
    public void setSubPartitionsCount(SQLExpr subPartitionsCount) {
        if (subPartitionsCount != null) {
            subPartitionsCount.setParent(this);
        }
        this.subPartitionsCount = subPartitionsCount;
    }

    /** 取得值列表对应的 SQLPartitionValue 子结构。 */
    public SQLPartitionValue getValues() {
        return values;
    }

    /** 设置值列表，并把传入子节点的父引用指向当前 SQLPartitionSingle，使其能回溯所属语法结构。 */
    public void setValues(SQLPartitionValue values) {
        if (values != null) {
            values.setParent(this);
        }
        this.values = values;
    }

    /** 返回对象持有的 subPartitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLSubPartition> getSubPartitions() {
        return subPartitions;
    }

    /** 追加 subPartition，并把传入子节点的父引用指向当前 SQLPartitionSingle，使其能回溯所属语法结构。 */
    public void addSubPartition(SQLSubPartition partition) {
        if (partition != null) {
            partition.setParent(this);
        }
        this.subPartitions.add(partition);
    }

    /**
     * 将当前 SQLPartitionSingle 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、值列表、subPartitionsCount 计数、subPartitions 等，最后回调 endVisit。
     */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, values);
            acceptChild(visitor, subPartitionsCount);
            acceptChild(visitor, subPartitions);
            acceptChild(visitor, tablespace);
            acceptChild(visitor, locality);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLPartitionSingle 的副本，名称节点、subPartitionsCount 计数、p 等使用各自的 clone 复制。 */
    @Override
    public SQLPartitionSingle clone() {
        SQLPartitionSingle x = new SQLPartitionSingle();

        if (name != null) {
            x.setName(name.clone());
        }

        if (subPartitionsCount != null) {
            x.setSubPartitionsCount(subPartitionsCount.clone());
        }

        for (SQLSubPartition p : subPartitions) {
            SQLSubPartition p2 = p.clone();
            p2.setParent(x);
            x.subPartitions.add(p2);
        }

        if (values != null) {
            x.setValues(values.clone());
        }

        if (locality != null) {
            x.setLocality(locality.clone());
        }

        if (tablespace != null) {
            x.setTablespace(tablespace.clone());
        }
        return x;
    }
}
