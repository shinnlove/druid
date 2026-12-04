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
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 COLUMN REFERENCE 语法节点，保存表节点、列清单、referenceMatch 等。 */
public class SQLColumnReference extends SQLConstraintImpl implements SQLColumnConstraint {
    private SQLName table;
    private List<SQLName> columns = new ArrayList<SQLName>();

    private SQLForeignKeyImpl.Match referenceMatch;
    protected SQLForeignKeyImpl.Option onUpdate;
    protected SQLForeignKeyImpl.Option onDelete;
    private boolean notEnforced;

    public SQLColumnReference() {
    }

    /** 将当前 SQLColumnReference 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
        }
        visitor.endVisit(this);
    }

    /** 取得表节点对应的 SQLName 子结构。 */
    public SQLName getTable() {
        return table;
    }

    /** 把传入的 SQLName 直接保存为表节点。 */
    public void setTable(SQLName table) {
        this.table = table;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 更新列清单，后续读取使用当前字段 columns。 */
    public void setColumns(List<SQLName> columns) {
        this.columns = columns;
    }

    /** 构造 SQLColumnReference 的副本，表节点、列节点使用各自的 clone 复制。 */
    public SQLColumnReference clone() {
        SQLColumnReference x = new SQLColumnReference();

        super.cloneTo(x);

        if (table != null) {
            x.setTable(table.clone());
        }

        for (SQLName column : columns) {
            SQLName columnCloned = column.clone();
            columnCloned.setParent(x);
            x.columns.add(columnCloned);
        }

        x.referenceMatch = referenceMatch;
        x.onUpdate = onUpdate;
        x.onDelete = onDelete;

        return x;
    }

    /** 取得 referenceMatch 对应的 SQLForeignKeyImpl.Match 子结构。 */
    public SQLForeignKeyImpl.Match getReferenceMatch() {
        return referenceMatch;
    }

    /** 把传入的 SQLForeignKeyImpl.Match 直接保存为 referenceMatch。 */
    public void setReferenceMatch(SQLForeignKeyImpl.Match referenceMatch) {
        this.referenceMatch = referenceMatch;
    }

    /** 取得 onUpdate 对应的 SQLForeignKeyImpl.Option 子结构。 */
    public SQLForeignKeyImpl.Option getOnUpdate() {
        return onUpdate;
    }

    /** 把传入的 SQLForeignKeyImpl.Option 直接保存为 onUpdate。 */
    public void setOnUpdate(SQLForeignKeyImpl.Option onUpdate) {
        this.onUpdate = onUpdate;
    }

    /** 取得 onDelete 对应的 SQLForeignKeyImpl.Option 子结构。 */
    public SQLForeignKeyImpl.Option getOnDelete() {
        return onDelete;
    }

    /** 把传入的 SQLForeignKeyImpl.Option 直接保存为 onDelete。 */
    public void setOnDelete(SQLForeignKeyImpl.Option onDelete) {
        this.onDelete = onDelete;
    }

    /** 读取 SQLColumnReference 上保存的 notEnforced 标志。 */
    public boolean isNotEnforced() {
        return notEnforced;
    }

    /** 将 notEnforced 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNotEnforced(boolean notEnforced) {
        this.notEnforced = notEnforced;
    }
}
