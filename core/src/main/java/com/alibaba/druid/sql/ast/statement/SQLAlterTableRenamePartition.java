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
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 ALTER TABLE RENAME PARTITION 语法节点，保存 IF NOT EXISTS 标志、分区定义、to。 */
public class SQLAlterTableRenamePartition extends SQLObjectImpl implements SQLAlterTableItem {
    private boolean ifNotExists;

    private final List<SQLAssignItem> partition = new ArrayList<SQLAssignItem>(4);
    private final List<SQLAssignItem> to = new ArrayList<SQLAssignItem>(4);

    /** 返回对象持有的 partition 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartition() {
        return partition;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 返回对象持有的 to 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getTo() {
        return to;
    }

    /** 将当前 SQLAlterTableRenamePartition 交给 SQLASTVisitor。访问器要求继续时，依次访问分区定义、to，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, partition);
            acceptChild(visitor, to);
        }
        visitor.endVisit(this);
    }
}
