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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 RAFT LEADER TRANSFER 语句节点，保存 shard、FROM 子句中的数据来源、to 等。 */
public class MySqlRaftLeaderTransferStatement extends MySqlStatementImpl {
    private SQLCharExpr shard;
    private SQLCharExpr from;
    private SQLCharExpr to;
    private SQLIntegerExpr timeout;

    /**
     * 将当前 MySqlRaftLeaderTransferStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 shard、FROM 子句中的数据来源、to、timeout，最后回调 endVisit。
     */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, shard);
            acceptChild(visitor, from);
            acceptChild(visitor, to);
            acceptChild(visitor, timeout);
        }
        visitor.endVisit(this);
    }

    /** 取得 shard 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getShard() {
        return shard;
    }

    /** 把传入的 SQLCharExpr 直接保存为 shard。 */
    public void setShard(SQLCharExpr shard) {
        this.shard = shard;
    }

    /** 取得 FROM 子句中的数据来源对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getFrom() {
        return from;
    }

    /** 把传入的 SQLCharExpr 直接保存为 FROM 子句中的数据来源。 */
    public void setFrom(SQLCharExpr from) {
        this.from = from;
    }

    /** 取得 to 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getTo() {
        return to;
    }

    /** 把传入的 SQLCharExpr 直接保存为 to。 */
    public void setTo(SQLCharExpr to) {
        this.to = to;
    }

    /** 取得 timeout 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getTimeout() {
        return timeout;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 timeout。 */
    public void setTimeout(SQLIntegerExpr timeout) {
        this.timeout = timeout;
    }
}
