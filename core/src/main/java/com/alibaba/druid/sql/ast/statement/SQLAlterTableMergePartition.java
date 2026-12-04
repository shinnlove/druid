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

import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.ast.SQLPartitionSpec;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER TABLE MERGE PARTITION 语法节点，保存分区清单、IF EXISTS 标志、overwritePartition 等。 */
public class SQLAlterTableMergePartition extends SQLObjectImpl implements SQLAlterTableItem {
    private final List<SQLPartitionSpec> partitions = new ArrayList<SQLPartitionSpec>(4);
    private boolean ifExists;
    private SQLPartitionSpec overwritePartition;
    private boolean purge;

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLPartitionSpec> getPartitions() {
        return partitions;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLAlterTableMergePartition，使其能回溯所属语法结构。 */
    public void addPartition(SQLPartitionSpec x) {
        if (x != null) {
            x.setParent(this);
        }
        this.partitions.add(x);
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 将当前 SQLAlterTableMergePartition 交给 SQLASTVisitor。访问器要求继续时，依次访问分区清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, partitions);
        }
        visitor.endVisit(this);
    }

    /** 取得 overwritePartition 对应的 SQLPartitionSpec 子结构。 */
    public SQLPartitionSpec getOverwritePartition() {
        return overwritePartition;
    }

    /** 设置 overwritePartition，并把传入子节点的父引用指向当前 SQLAlterTableMergePartition，使其能回溯所属语法结构。 */
    public void setOverwritePartition(SQLPartitionSpec x) {
        if (x != null) {
            x.setParent(this);
        }
        this.overwritePartition = x;
    }

    /** 读取 SQLAlterTableMergePartition 上保存的 purge 标志。 */
    public boolean isPurge() {
        return purge;
    }

    /** 将 purge 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setPurge(boolean purge) {
        this.purge = purge;
    }
}
