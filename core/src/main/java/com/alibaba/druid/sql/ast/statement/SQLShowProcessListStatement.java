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
import com.alibaba.druid.sql.ast.SQLLimit;
import com.alibaba.druid.sql.ast.SQLOrderBy;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 SHOW PROCESS LIST 语句节点，保存 mpp、WHERE 筛选条件、ORDER BY 排序子句等。 */
public class SQLShowProcessListStatement extends SQLStatementImpl implements SQLShowStatement {
    protected boolean mpp;
    private SQLExpr where;
    private SQLOrderBy orderBy;
    private SQLLimit limit;
    private boolean full;

    /** 读取 SQLShowProcessListStatement 上保存的 mpp 标志。 */
    public boolean isMpp() {
        return mpp;
    }

    /** 将 mpp 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMpp(boolean mpp) {
        this.mpp = mpp;
    }

    /** 读取 SQLShowProcessListStatement 上保存的 full 标志。 */
    public boolean isFull() {
        return full;
    }

    /** 将 full 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFull(boolean full) {
        this.full = full;
    }

    /**
     * 将当前 SQLShowProcessListStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 WHERE 筛选条件、ORDER BY 排序子句、LIMIT 结果集范围，最后回调 endVisit。
     */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, where);
            acceptChild(visitor, orderBy);
            acceptChild(visitor, limit);
        }
        visitor.endVisit(this);
    }

    /** 取得 WHERE 筛选条件对应的 SQLExpr 子结构。 */
    public SQLExpr getWhere() {
        return where;
    }

    /** 设置 WHERE 筛选条件，并把传入子节点的父引用指向当前 SQLShowProcessListStatement，使其能回溯所属语法结构。 */
    public void setWhere(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.where = x;
    }

    /** 取得 ORDER BY 排序子句对应的 SQLOrderBy 子结构。 */
    public SQLOrderBy getOrderBy() {
        return orderBy;
    }

    /** 设置 ORDER BY 排序子句，并把传入子节点的父引用指向当前 SQLShowProcessListStatement，使其能回溯所属语法结构。 */
    public void setOrderBy(SQLOrderBy x) {
        if (x != null) {
            x.setParent(this);
        }
        this.orderBy = x;
    }

    /** 取得 LIMIT 结果集范围对应的 SQLLimit 子结构。 */
    public SQLLimit getLimit() {
        return limit;
    }

    /** 设置 LIMIT 结果集范围，并把传入子节点的父引用指向当前 SQLShowProcessListStatement，使其能回溯所属语法结构。 */
    public void setLimit(SQLLimit x) {
        if (x != null) {
            x.setParent(this);
        }
        this.limit = x;
    }
}
