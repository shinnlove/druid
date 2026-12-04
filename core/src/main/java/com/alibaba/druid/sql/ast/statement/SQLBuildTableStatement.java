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
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 BUILD TABLE 语句节点，保存表节点、version、withSplit 等。 */
public class SQLBuildTableStatement extends SQLStatementImpl {
    private SQLName table;
    private SQLIntegerExpr version;
    private boolean withSplit;
    private boolean force;

    /** 将当前 SQLBuildTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问表节点、version，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.table);
            acceptChild(visitor, this.version);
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

    /** 取得 version 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getVersion() {
        return version;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 version。 */
    public void setVersion(SQLIntegerExpr version) {
        this.version = version;
    }

    /** 读取 SQLBuildTableStatement 上保存的 withSplit 标志。 */
    public boolean isWithSplit() {
        return withSplit;
    }

    /** 将 withSplit 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithSplit(boolean withSplit) {
        this.withSplit = withSplit;
    }

    /** 读取 SQLBuildTableStatement 上保存的 force 标志。 */
    public boolean isForce() {
        return force;
    }

    /** 将 force 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForce(boolean force) {
        this.force = force;
    }
}
