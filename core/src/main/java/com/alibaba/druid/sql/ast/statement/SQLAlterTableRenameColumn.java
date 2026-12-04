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

/** 通用 SQL 的 ALTER TABLE RENAME COLUMN 语法节点，保存列节点、to。 */
public class SQLAlterTableRenameColumn extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLName column;
    private SQLName to;

    public SQLAlterTableRenameColumn() {
    }

    /** 将当前 SQLAlterTableRenameColumn 交给 SQLASTVisitor。访问器要求继续时，依次访问列节点、to，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, column);
            acceptChild(visitor, to);
        }
        visitor.endVisit(this);
    }

    /** 取得列节点对应的 SQLName 子结构。 */
    public SQLName getColumn() {
        return column;
    }

    /** 设置列节点，并把传入子节点的父引用指向当前 SQLAlterTableRenameColumn，使其能回溯所属语法结构。 */
    public void setColumn(SQLName column) {
        if (column != null) {
            column.setParent(this);
        }
        this.column = column;
    }

    /** 取得 to 对应的 SQLName 子结构。 */
    public SQLName getTo() {
        return to;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 SQLAlterTableRenameColumn，使其能回溯所属语法结构。 */
    public void setTo(SQLName to) {
        if (to != null) {
            to.setParent(this);
        }
        this.to = to;
    }

}
