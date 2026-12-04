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

import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 RECORD DATA TYPE 语法节点，保存列清单。 */
public class SQLRecordDataType extends SQLDataTypeImpl implements SQLDataType {
    private final List<SQLColumnDefinition> columns = new ArrayList<SQLColumnDefinition>();

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLColumnDefinition> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLRecordDataType，使其能回溯所属语法结构。 */
    public void addColumn(SQLColumnDefinition column) {
        column.setParent(this);
        this.columns.add(column);
    }

    /** 构造 SQLRecordDataType 的副本，c 使用各自的 clone 复制。 */
    public SQLRecordDataType clone() {
        SQLRecordDataType x = new SQLRecordDataType();
        cloneTo(x);

        for (SQLColumnDefinition c : columns) {
            SQLColumnDefinition c2 = c.clone();
            c2.setParent(x);
            x.columns.add(c2);
        }

        return x;
    }

    /** 将当前 SQLRecordDataType 交给 SQLASTVisitor。访问器要求继续时，依次访问列清单，最后回调 endVisit。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.columns);
        }

        visitor.endVisit(this);
    }
}
