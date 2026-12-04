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

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER TABLE DISCARD PARTITION 语法节点，保存分区清单、tablespace。 */
public class SQLAlterTableDiscardPartition extends SQLObjectImpl implements SQLAlterTableItem {
    private final List<SQLName> partitions = new ArrayList<SQLName>(4);

    private boolean tablespace;

    public SQLAlterTableDiscardPartition() {
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getPartitions() {
        return partitions;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLAlterTableDiscardPartition，使其能回溯所属语法结构。 */
    public void addPartition(SQLName partition) {
        if (partition != null) {
            partition.setParent(this);
        }
        this.partitions.add(partition);
    }

    /** 将当前 SQLAlterTableDiscardPartition 交给 SQLASTVisitor。访问器要求继续时，依次访问分区清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, partitions);
        }
        visitor.endVisit(this);
    }

    /** 读取 SQLAlterTableDiscardPartition 上保存的 tablespace 标志。 */
    public boolean isTablespace() {
        return tablespace;
    }

    /** 将 tablespace 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setTablespace(boolean tablespace) {
        this.tablespace = tablespace;
    }
}
