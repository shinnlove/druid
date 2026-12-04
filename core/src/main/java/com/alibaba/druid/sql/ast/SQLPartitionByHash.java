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

/** 通用 SQL 的 PARTITION BY HASH 语法节点，保存键列或键值、唯一性约束。 */
public class SQLPartitionByHash extends SQLPartitionBy {
    // for aliyun ads
    protected boolean key;
    protected boolean unique;

    /** 读取键列或键值，结果来自当前对象的 key 字段。 */
    public boolean isKey() {
        return key;
    }

    /** 更新键列或键值，后续读取使用当前字段 key。 */
    public void setKey(boolean key) {
        this.key = key;
    }

    /** 读取唯一性约束，结果来自当前对象的 unique 字段。 */
    public boolean isUnique() {
        return unique;
    }

    /** 更新唯一性约束，后续读取使用当前字段 unique。 */
    public void setUnique(boolean unique) {
        this.unique = unique;
    }

    /** 将当前 SQLPartitionByHash 交给 SQLASTVisitor。访问器要求继续时，依次访问列清单、partitionsCount 计数、subPartitionBy，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columns);
            acceptChild(visitor, partitionsCount);
            acceptChild(visitor, getPartitions());
            acceptChild(visitor, subPartitionBy);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLPartitionByHash 的副本，列节点使用各自的 clone 复制。 */
    public SQLPartitionByHash clone() {
        SQLPartitionByHash x = new SQLPartitionByHash();

        cloneTo(x);

        x.key = key;
        x.unique = unique;

        for (SQLExpr column : columns) {
            SQLExpr c2 = column.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }

        return x;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(SQLPartitionByHash x) {
        super.cloneTo(x);
    }

}
