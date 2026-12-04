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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 CLONE TABLE 语句节点，保存 FROM 子句中的数据来源、分区清单、to 等。 */
public class SQLCloneTableStatement extends SQLStatementImpl {
    protected SQLExprTableSource from;

    protected List<SQLAssignItem> partitions = new ArrayList<>();

    protected SQLExprTableSource to;

    protected boolean ifExistsOverwrite;
    protected boolean ifExistsIgnore;

    public SQLCloneTableStatement() {
    }

    public SQLCloneTableStatement(SQLExpr to) {
        this.setTo(to);
    }

    /** 取得 to 对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getTo() {
        return to;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 SQLCloneTableStatement，使其能回溯所属语法结构。 */
    public void setTo(SQLExprTableSource to) {
        if (to != null) {
            to.setParent(this);
        }
        this.to = to;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(to)。 */
    public void setTo(SQLExpr to) {
        this.setTo(new SQLExprTableSource(to));
    }

    /** 返回对象持有的 partitions 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getPartitions() {
        return partitions;
    }

    /** 根据运行时类型分别处理 SQLName，对应分支可在此方法中定位。 */
    public SQLName getToName() {
        if (to == null) {
            return null;
        }

        SQLExpr expr = to.expr;

        if (expr instanceof SQLName) {
            return (SQLName) expr;
        }

        return null;
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLExprTableSource 子结构。 */
    public SQLExprTableSource getFrom() {
        return from;
    }

    /** 设置 FROM 子句中的数据来源，并把传入子节点的父引用指向当前 SQLCloneTableStatement，使其能回溯所属语法结构。 */
    public void setFrom(SQLExprTableSource x) {
        if (x != null) {
            x.setParent(this);
        }
        this.from = x;
    }

    /** 复用同名重载，实际传入 new SQLExprTableSource(x)。 */
    public void setFrom(SQLName x) {
        this.setFrom(new SQLExprTableSource(x));
    }

    /** 读取 SQLCloneTableStatement 上保存的 ifExistsOverwrite 标志。 */
    public boolean isIfExistsOverwrite() {
        return ifExistsOverwrite;
    }

    /** 将 ifExistsOverwrite 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIfExistsOverwrite(boolean ifExistsOverwrite) {
        this.ifExistsOverwrite = ifExistsOverwrite;
    }

    /** 读取 SQLCloneTableStatement 上保存的 ifExistsIgnore 标志。 */
    public boolean isIfExistsIgnore() {
        return ifExistsIgnore;
    }

    /** 将 ifExistsIgnore 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setIfExistsIgnore(boolean ifExistsIgnore) {
        this.ifExistsIgnore = ifExistsIgnore;
    }

    /** 将当前 SQLCloneTableStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 FROM 子句中的数据来源、to，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, from);
            acceptChild(visitor, to);
        }
        visitor.endVisit(this);
    }

}
