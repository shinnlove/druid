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

/** 通用 SQL 的 ALTER TABLE DETACH PARTITION 语法节点，保存 partitionName、concurrently、finalize。 */
public class SQLAlterTableDetachPartition extends SQLObjectImpl implements SQLAlterTableItem {
    protected SQLName partitionName;

    protected boolean concurrently;
    protected boolean finalize;

    /** 取得 partitionName 对应的 SQLName 子结构。 */
    public SQLName getPartitionName() {
        return partitionName;
    }

    /** 把传入的 SQLName 直接保存为 partitionName。 */
    public void setPartitionName(SQLName partitionName) {
        this.partitionName = partitionName;
    }

    /** 读取 SQLAlterTableDetachPartition 上保存的 concurrently 标志。 */
    public boolean isConcurrently() {
        return concurrently;
    }

    /** 将 concurrently 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setConcurrently(boolean concurrently) {
        this.concurrently = concurrently;
    }

    /** 读取 SQLAlterTableDetachPartition 上保存的 finalize 标志。 */
    public boolean isFinalize() {
        return finalize;
    }

    /** 将 finalize 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFinalize(boolean finalize) {
        this.finalize = finalize;
    }

    /** 将当前 SQLAlterTableDetachPartition 交给 SQLASTVisitor。访问器要求继续时，依次访问 partitionName，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.partitionName);
        }
        visitor.endVisit(this);
    }
}
