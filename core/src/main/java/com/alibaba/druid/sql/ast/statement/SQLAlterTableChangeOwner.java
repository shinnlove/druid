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

/** 通用 SQL 的 ALTER TABLE CHANGE OWNER 语法节点，保存分区定义、限定名的所属对象。 */
public class SQLAlterTableChangeOwner extends SQLObjectImpl implements SQLAlterTableItem {
    private final List<SQLAssignItem> partition = new ArrayList<SQLAssignItem>(4);
    private SQLName owner;

    /** 返回对象持有的 partition 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartition() {
        return partition;
    }

    /** 将当前 SQLAlterTableChangeOwner 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 取得限定名的所属对象对应的 SQLName 子结构。 */
    public SQLName getOwner() {
        return owner;
    }

    /** 设置限定名的所属对象，并把传入子节点的父引用指向当前 SQLAlterTableChangeOwner，使其能回溯所属语法结构。 */
    public void setOwner(SQLName x) {
        if (x != null) {
            x.setParent(this);
        }
        this.owner = x;
    }
}
