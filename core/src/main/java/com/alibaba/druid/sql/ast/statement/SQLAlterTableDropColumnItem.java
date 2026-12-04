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

/** 通用 SQL 的 ALTER TABLE DROP COLUMN ITEM 语法节点，保存 IF EXISTS 标志、列清单、restrict 等。 */
public class SQLAlterTableDropColumnItem extends SQLObjectImpl implements SQLAlterTableItem {
    private boolean ifExists;
    private List<SQLName> columns = new ArrayList<SQLName>();

    private boolean restrict;
    private boolean cascade;

    public SQLAlterTableDropColumnItem() {
    }

    /** 将当前 SQLAlterTableDropColumnItem 交给 SQLASTVisitor。访问器要求继续时，依次访问列清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, columns);
        }
        visitor.endVisit(this);
    }

    /** 读取 IF EXISTS 标志，结果来自当前对象的 ifExists 字段。 */
    public boolean isIfExists() {
        return ifExists;
    }

    /** 更新 IF EXISTS 标志，后续读取使用当前字段 ifExists。 */
    public void setIfExists(boolean ifExists) {
        this.ifExists = ifExists;
    }

    /** 返回对象持有的 columns 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getColumns() {
        return columns;
    }

    /** 追加列节点，并把传入子节点的父引用指向当前 SQLAlterTableDropColumnItem，使其能回溯所属语法结构。 */
    public void addColumn(SQLName column) {
        if (column != null) {
            column.setParent(this);
        }
        this.columns.add(column);
    }

    /** 读取 SQLAlterTableDropColumnItem 上保存的 restrict 标志。 */
    public boolean isRestrict() {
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
