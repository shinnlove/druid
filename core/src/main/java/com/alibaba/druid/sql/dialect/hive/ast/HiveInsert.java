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
package com.alibaba.druid.sql.dialect.hive.ast;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** hive 方言的 INSERT 语法节点。 */
public class HiveInsert extends SQLInsertInto {
    public HiveInsert() {
        partitions = new ArrayList<SQLAssignItem>();
    }

    /** 更新分区清单，后续读取使用当前字段 partitions。 */
    public void setPartitions(List<SQLAssignItem> partitions) {
        this.partitions = partitions;
    }

    /** 新建 SQLInsertInto，交给 cloneTo 复制节点内容后返回。 */
    @Override
    public SQLInsertInto clone() {
        HiveInsert x = new HiveInsert();
        cloneTo(x);
        return x;
    }

    /** 取得表来源对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTableSource() {
        return tableSource;
    }

    /** 设置表来源，并把传入子节点的父引用指向当前 HiveInsert，使其能回溯所属语法结构。 */
    public void setTableSource(SQLExprTableSource tableSource) {
        if (tableSource != null) {
            tableSource.setParent(this);
        }
        this.tableSource = tableSource;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(tableName)。 */
    public void setTableSource(SQLName tableName) {
        this.setTableSource(new SQLExprTableSource(tableName));
    }

    /** 取得查询主体对应的 SQLSelect 子结构。 */
    public SQLSelect getQuery() {
        return query;
    }

    /** 设置查询主体，并把传入子节点的父引用指向当前 HiveInsert，使其能回溯所属语法结构。 */
    public void setQuery(SQLSelect query) {
        if (query != null) {
            query.setParent(this);
        }
        this.query = query;
    }

    /** 返回对象持有的 valuesList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLInsertStatement.ValuesClause> getValuesList() {
        return valuesList;
    }

    /** 追加 valueCause，并把传入子节点的父引用指向当前 HiveInsert，使其能回溯所属语法结构。 */
    public void addValueCause(SQLInsertStatement.ValuesClause valueClause) {
        if (valueClause != null) {
            valueClause.setParent(this);
        }
        valuesList.add(valueClause);
    }

    /** 将通用访问器分派到 HiveASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof HiveASTVisitor) {
            accept0((HiveASTVisitor) visitor);
        } else {
            acceptChild(visitor, tableSource);
            acceptChild(visitor, partitions);
            acceptChild(visitor, valuesList);
            acceptChild(visitor, query);
        }
    }

    /** 将当前 HiveInsert 交给 HiveASTVisitor。访问器要求继续时，依次访问表来源、分区清单、valuesList 列表、查询主体，最后回调 endVisit。 */
    protected void accept0(HiveASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tableSource);
            acceptChild(visitor, partitions);
            acceptChild(visitor, valuesList);
            acceptChild(visitor, query);
        }
        visitor.endVisit(this);
    }
}
