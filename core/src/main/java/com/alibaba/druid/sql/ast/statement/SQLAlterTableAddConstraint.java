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

/** 通用 SQL 的 ALTER TABLE ADD CONSTRAINT 语法节点，保存约束、withNoCheck、noInherit 等。 */
public class SQLAlterTableAddConstraint extends SQLObjectImpl implements SQLAlterTableItem {
    private SQLConstraint constraint;
    private boolean withNoCheck;

    private boolean noInherit;
    private boolean notValid;
    public SQLAlterTableAddConstraint() {
    }

    public SQLAlterTableAddConstraint(SQLConstraint constraint) {
        this.setConstraint(constraint);
    }

    /** 将当前 SQLAlterTableAddConstraint 交给 SQLASTVisitor。访问器要求继续时，依次访问约束，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, constraint);
        }
        visitor.endVisit(this);
    }

    /** 取得约束对应的 SQLConstraint 子结构。 */
    public SQLConstraint getConstraint() {
        return constraint;
    }

    /** 设置约束，并把传入子节点的父引用指向当前 SQLAlterTableAddConstraint，使其能回溯所属语法结构。 */
    public void setConstraint(SQLConstraint constraint) {
        if (constraint != null) {
            constraint.setParent(this);
        }
        this.constraint = constraint;
    }

    /** 读取 SQLAlterTableAddConstraint 上保存的 withNoCheck 标志。 */
    public boolean isWithNoCheck() {
        return withNoCheck;
    }

    /** 将 withNoCheck 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithNoCheck(boolean withNoCheck) {
        this.withNoCheck = withNoCheck;
    }

    /** 读取 SQLAlterTableAddConstraint 上保存的 noInherit 标志。 */
    public boolean isNoInherit() {
        return noInherit;
    }

    /** 将 noInherit 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoInherit(boolean noInherit) {
        this.noInherit = noInherit;
    }

    /** 读取 SQLAlterTableAddConstraint 上保存的 notValid 标志。 */
    public boolean isNotValid() {
        return notValid;
    }

    /** 将 notValid 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNotValid(boolean notValid) {
        this.notValid = notValid;
    }
}
