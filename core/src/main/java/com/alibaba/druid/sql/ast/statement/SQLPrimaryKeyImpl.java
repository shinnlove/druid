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

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 PRIMARY KEY 语法节点，保存 disableNovalidate、clustered、notEnforced。 */
public class SQLPrimaryKeyImpl extends SQLUnique implements SQLPrimaryKey, SQLTableConstraint {
    protected boolean disableNovalidate;
    protected boolean clustered; // sql server
    protected boolean notEnforced; // bigquery

    public SQLPrimaryKeyImpl() {
    }

    /** 将当前 SQLPrimaryKeyImpl 交给 SQLASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
            acceptChild(visitor, this.getColumns());
        }
        visitor.endVisit(this);
    }

    /** 新建 SQLPrimaryKeyImpl，交给 cloneTo 复制节点内容后返回。 */
    public SQLPrimaryKeyImpl clone() {
        SQLPrimaryKeyImpl x = new SQLPrimaryKeyImpl();
        cloneTo(x);
        return x;
    }

    /** 新建 void，交给 cloneTo 复制节点内容后返回。 */
    public void cloneTo(SQLPrimaryKeyImpl x) {
        super.cloneTo(x);
        x.disableNovalidate = disableNovalidate;
        x.clustered = clustered;
    }

    /** 读取 SQLPrimaryKeyImpl 上保存的 disableNovalidate 标志。 */
    public boolean isDisableNovalidate() {
        return disableNovalidate;
    }

    /** 将 disableNovalidate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDisableNovalidate(boolean disableNovalidate) {
        this.disableNovalidate = disableNovalidate;
    }

    /** 读取 SQLPrimaryKeyImpl 上保存的 clustered 标志。 */
    public boolean isClustered() {
        return clustered;
    }

    /** 将 clustered 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setClustered(boolean clustered) {
        this.clustered = clustered;
    }

    /** 读取 SQLPrimaryKeyImpl 上保存的 notEnforced 标志。 */
    public boolean isNotEnforced() {
        return notEnforced;
    }

    /** 将 notEnforced 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNotEnforced(boolean notEnforced) {
        this.notEnforced = notEnforced;
    }
}
