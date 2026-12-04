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

/** 通用 SQL 的 ALTER TABLE ADD COLUMN 语法节点，保存列清单、firstColumn、afterColumn 等。 */
public class SQLAlterTableAddColumn extends SQLObjectImpl implements SQLAlterTableItem {
    private final List<SQLColumnDefinition> columns = new ArrayList<SQLColumnDefinition>();

    // for mysql
    private SQLName firstColumn;
    private SQLName afterColumn;
    private boolean first;
    private Boolean restrict;
    private boolean cascade;
    private boolean ifNotExists;

    public SQLAlterTableAddColumn() {
    }

    /** 将当前 SQLAlterTableAddColumn 交给 SQLASTVisitor。访问器要求继续时，依次访问列清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columns);
        }
        visitor.endVisit(this);
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLColumnDefinition> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLAlterTableAddColumn，使其能回溯所属语法结构。 */
    public void addColumn(SQLColumnDefinition column) {
        if (column != null) {
            column.setParent(this);
        }
        this.columns.add(column);
    }

    /** 取得 firstColumn 对应的 SQLName 子结构。 */
    public SQLName getFirstColumn() {
        return firstColumn;
    }

    /** 把传入的 SQLName 直接保存为 firstColumn。 */
    public void setFirstColumn(SQLName first) {
        this.firstColumn = first;
    }

    /** 读取 SQLAlterTableAddColumn 上保存的 first 标志。 */
    public boolean isFirst() {
        return first;
    }

    /** 将 first 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFirst(boolean first) {
        this.first = first;
    }

    /** 取得 afterColumn 对应的 SQLName 子结构。 */
    public SQLName getAfterColumn() {
        return afterColumn;
    }

    /** 把传入的 SQLName 直接保存为 afterColumn。 */
    public void setAfterColumn(SQLName after) {
        this.afterColumn = after;
    }

    /** 读取 SQLAlterTableAddColumn 上保存的 restrict 标志。 */
    public Boolean getRestrict() {
        return restrict;
    }

    public boolean isRestrict() {
        if (restrict == null) {
            return !cascade;
        }
        return restrict;
    }

    /** 将 restrict 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRestrict(boolean restrict) {
        this.restrict = restrict;
    }

    /** 读取级联标志，结果来自当前对象的 cascade 字段。 */
    public boolean isCascade() {
        return cascade;
    }

    /** 更新级联标志，后续读取使用当前字段 cascade。 */
    public void setCascade(boolean cascade) {
        this.cascade = cascade;
    }
}
