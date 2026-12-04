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
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 RAFT MEMBER CHANGE 语句节点，保存 shard、host、status 等。 */
public class MySqlRaftMemberChangeStatement extends MySqlStatementImpl {
    private SQLCharExpr shard;
    private SQLCharExpr host;
    private SQLCharExpr status;
    private boolean force;
    private boolean noLeader;

    /** 将当前 MySqlRaftMemberChangeStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 shard、host、status，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, shard);
            acceptChild(visitor, host);
            acceptChild(visitor, status);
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

    /** 取得 host 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getHost() {
        return host;
    }

    /** 把传入的 SQLCharExpr 直接保存为 host。 */
    public void setHost(SQLCharExpr host) {
        this.host = host;
    }

    /** 取得 status 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getStatus() {
        return status;
    }

    /** 把传入的 SQLCharExpr 直接保存为 status。 */
    public void setStatus(SQLCharExpr status) {
        this.status = status;
    }

    /** 读取 MySqlRaftMemberChangeStatement 上保存的 force 标志。 */
    public boolean isForce() {
        return force;
    }

    /** 将 force 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForce(boolean force) {
        this.force = force;
    }

    /** 读取 MySqlRaftMemberChangeStatement 上保存的 noLeader 标志。 */
    public boolean isNoLeader() {
        return noLeader;
    }

    /** 将 noLeader 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setNoLeader(boolean noLeader) {
        this.noLeader = noLeader;
    }
}
