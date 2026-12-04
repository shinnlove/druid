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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.SQLObjectImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER TABLE ADD PARTITION 语法节点，保存 IF NOT EXISTS 标志、分区清单、分区数等。 */
public class SQLAlterTableAddPartition extends SQLObjectImpl implements SQLAlterTableItem {
    private boolean ifNotExists;
    private final List<SQLObject> partitions = new ArrayList<SQLObject>(4);
    private SQLExpr partitionCount;
    private SQLExpr location; // hive

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLObject> getPartitions() {
        return partitions;
    }

    /** 追加分区定义，并把传入子节点的父引用指向当前 SQLAlterTableAddPartition，使其能回溯所属语法结构。 */
    public void addPartition(SQLObject x) {
        if (x != null) {
            x.setParent(this);
        }
        this.partitions.add(x);
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 取得分区数对应的 SQLExpr 子结构。 */
    public SQLExpr getPartitionCount() {
        return partitionCount;
    }

    /** 设置分区数，并把传入子节点的父引用指向当前 SQLAlterTableAddPartition，使其能回溯所属语法结构。 */
    public void setPartitionCount(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.partitionCount = x;
    }

    /** 取得 location 对应的 SQLExpr 子结构。 */
    public SQLExpr getLocation() {
        return location;
    }

    /** 设置 location，并把传入子节点的父引用指向当前 SQLAlterTableAddPartition，使其能回溯所属语法结构。 */
    public void setLocation(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.location = x;
    }

    /** 将当前 SQLAlterTableAddPartition 交给 SQLASTVisitor。访问器要求继续时，依次访问分区清单、分区数、location，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, partitions);
            acceptChild(visitor, partitionCount);
            acceptChild(visitor, location);
        }
        visitor.endVisit(this);
    }
}
