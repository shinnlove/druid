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

/** 通用 SQL 的 ALTER TABLE ATTACH PARTITION 语法节点，保存 partitionName、defaultFlag。 */
public class SQLAlterTableAttachPartition extends SQLObjectImpl implements SQLAlterTableItem {
    protected SQLName partitionName;

    protected boolean defaultFlag;

    /** 取得 partitionName 对应的 SQLName 子结构。 */
    public SQLName getPartitionName() {
        return partitionName;
    }

    /** 把传入的 SQLName 直接保存为 partitionName。 */
    public void setPartitionName(SQLName partitionName) {
        this.partitionName = partitionName;
    }

    /** 读取 SQLAlterTableAttachPartition 上保存的 defaultFlag 标志。 */
    public boolean isDefaultFlag() {
        return defaultFlag;
    }

    /** 将 defaultFlag 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDefaultFlag(boolean defaultFlag) {
        this.defaultFlag = defaultFlag;
    }

    /** 将当前 SQLAlterTableAttachPartition 交给 SQLASTVisitor。访问器要求继续时，依次访问 partitionName，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.partitionName);
        }
        visitor.endVisit(this);
    }
}
