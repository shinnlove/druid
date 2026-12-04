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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 PURGE LOGS 语句节点，保存 binary、master、all 等。 */
public class SQLPurgeLogsStatement extends SQLStatementImpl implements SQLDropStatement {
    private boolean binary;
    private boolean master;
    private boolean all;

    private SQLExpr to;
    private SQLExpr before;

    public SQLPurgeLogsStatement() {
    }

    /** 通过父类构造入口传递 dbType。 */
    public SQLPurgeLogsStatement(DbType dbType) {
        super(dbType);
    }

    /** 将当前 SQLPurgeLogsStatement 交给 SQLASTVisitor。访问器要求继续时，依次访问 to、before，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, to);
            acceptChild(visitor, before);
        }
        visitor.endVisit(this);
    }

    /** 取得 to 对应的 SQLExpr 子结构。 */
    public SQLExpr getTo() {
        return to;
    }

    /** 设置 to，并把传入子节点的父引用指向当前 SQLPurgeLogsStatement，使其能回溯所属语法结构。 */
    public void setTo(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.to = x;
    }

    /** 取得 before 对应的 SQLExpr 子结构。 */
    public SQLExpr getBefore() {
        return before;
    }

    /** 设置 before，并把传入子节点的父引用指向当前 SQLPurgeLogsStatement，使其能回溯所属语法结构。 */
    public void setBefore(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.before = x;
    }

    /** 读取 SQLPurgeLogsStatement 上保存的 binary 标志。 */
    public boolean isBinary() {
        return binary;
    }

    /** 将 binary 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setBinary(boolean binary) {
        this.binary = binary;
    }

    /** 读取 SQLPurgeLogsStatement 上保存的 master 标志。 */
    public boolean isMaster() {
        return master;
    }

    /** 将 master 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setMaster(boolean master) {
        this.master = master;
    }

    /** 读取 SQLPurgeLogsStatement 上保存的 all 标志。 */
    public boolean isAll() {
        return all;
    }

    /** 将 all 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAll(boolean all) {
        this.all = all;
    }
}
