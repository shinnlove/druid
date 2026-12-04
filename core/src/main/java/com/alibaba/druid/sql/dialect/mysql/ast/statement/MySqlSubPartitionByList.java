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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLSubPartitionBy;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObject;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 SUB PARTITION BY LIST 语法节点，保存键清单、列清单。 */
public class MySqlSubPartitionByList extends SQLSubPartitionBy implements MySqlObject {
    private List<SQLExpr> keys = new ArrayList<SQLExpr>();

    private List<SQLColumnDefinition> columns = new ArrayList<SQLColumnDefinition>();

    /** 将通用访问器分派到 MySqlASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof MySqlASTVisitor) {
            accept0((MySqlASTVisitor) visitor);
        } else {
            throw new IllegalArgumentException("not support visitor type : " + visitor.getClass().getName());
        }
    }

    /** 将当前 MySqlSubPartitionByList 交给 MySqlASTVisitor。访问器要求继续时，依次访问键清单、列清单、subPartitionsCount 计数，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, keys);
            acceptChild(visitor, columns);
            acceptChild(visitor, subPartitionsCount);
        }
        visitor.endVisit(this);
    }

    /** 返回对象持有的 keys 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getKeys() {
        return keys;
    }

    /** 追加键列或键值，并把传入子节点的父引用指向当前 MySqlSubPartitionByList，使其能回溯所属语法结构。 */
    public void addKey(SQLExpr key) {
        if (key != null) {
            key.setParent(this);
        }
        this.keys.add(key);
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLColumnDefinition> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 MySqlSubPartitionByList，使其能回溯所属语法结构。 */
    public void addColumn(SQLColumnDefinition column) {
        if (column != null) {
            column.setParent(this);
        }
        this.columns.add(column);
    }

    /** 将当前节点内容复制到目标对象，键列或键值、列节点使用各自的 clone 复制。 */
    public void cloneTo(MySqlSubPartitionByList x) {
        super.cloneTo(x);
        for (SQLExpr key : keys) {
            SQLExpr k2 = key.clone();
            k2.setParent(x);
            x.keys.add(k2);
        }
        for (SQLColumnDefinition column : columns) {
            SQLColumnDefinition c2 = column.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }
    }

    /** 新建 MySqlSubPartitionByList，交给 cloneTo 复制节点内容后返回。 */
    public MySqlSubPartitionByList clone() {
        MySqlSubPartitionByList x = new MySqlSubPartitionByList();
        cloneTo(x);
        return x;
    }
}
