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

/** 通用 SQL 的 PARTITION BY VALUE 语法节点。 */
public class SQLPartitionByValue extends SQLPartitionBy {
    /** 将当前 SQLPartitionByValue 交给 SQLASTVisitor。访问器要求继续时，依次访问列清单、storeIn、分区清单、subPartitionBy，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columns);
            acceptChild(visitor, storeIn);
            acceptChild(visitor, partitions);
            acceptChild(visitor, subPartitionBy);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLPartitionByValue 的副本，列节点使用各自的 clone 复制。 */
    public SQLPartitionByValue clone() {
        SQLPartitionByValue x = new SQLPartitionByValue();

        cloneTo(x);

        for (SQLExpr column : columns) {
            SQLExpr c2 = column.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }

        return x;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(SQLPartitionByValue x) {
        super.cloneTo(x);
    }

}
