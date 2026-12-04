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

/** 通用 SQL 的 PARTITION BY LIST 语法节点，保存类型标记。 */
public class SQLPartitionByList extends SQLPartitionBy {
    protected PartitionByListType type;
    /** 将当前 SQLPartitionByList 交给 SQLASTVisitor。访问器要求继续时，依次访问列清单、partitionsCount 计数、subPartitionBy，最后回调 endVisit。 */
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

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public PartitionByListType getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(PartitionByListType type) {
        this.type = type;
    }

    /** 构造 SQLPartitionByList 的副本，列节点使用各自的 clone 复制。 */
    public SQLPartitionByList clone() {
        SQLPartitionByList x = new SQLPartitionByList();

        this.cloneTo(x);

        for (SQLExpr column : columns) {
            SQLExpr c2 = column.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }

        return x;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(SQLPartitionByList x) {
        super.cloneTo(x);
    }
    /** 列举通用 SQL 节点的 PartitionByListType 取值，包括 LIST_EXPRESSION、LIST_COLUMNS。 */
    public enum PartitionByListType {
        LIST_EXPRESSION,
        LIST_COLUMNS,
    }
}
