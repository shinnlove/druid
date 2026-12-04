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

/** 通用 SQL 的 ALTER TABLE RENAME CONSTRAINT 语法节点，保存约束、to。 */
public class SQLAlterTableRenameConstraint extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLName constraint;
    private SQLName to;

    public SQLAlterTableRenameConstraint() {
    }

    /** 将当前 SQLAlterTableRenameConstraint 交给 SQLASTVisitor。访问器要求继续时，依次访问约束、to，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, constraint);
            acceptChild(visitor, to);
        }
        visitor.endVisit(this);
    }
    /** 取得约束对应的 SQLName 子结构。 */
    public SQLName getConstraint() {
        return constraint;
    }

    /** 设置约束，并把传入子节点的父引用指向当前 SQLAlterTableRenameConstraint，使其能回溯所属语法结构。 */
    public void setConstraint(SQLName constraint) {
        if (constraint != null) {
            constraint.setParent(this);
        }
        this.constraint = constraint;
    }

    /** 取得 to 对应的 SQLName 子结构。 */
    public SQLName getTo() {
        return to;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 SQLAlterTableRenameConstraint，使其能回溯所属语法结构。 */
    public void setTo(SQLName to) {
        if (to != null) {
            to.setParent(this);
        }
        this.to = to;
    }

}
