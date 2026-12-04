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
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 COMMIT 语句节点，保存 write、wait、immediate 等。 */
public class SQLCommitStatement extends SQLStatementImpl {
    // oracle
    private boolean write;
    private Boolean wait;
    private Boolean immediate;

    // mysql
    private boolean work;
    private Boolean chain;
    private Boolean release;

    // sql server
    private SQLExpr transactionName;
    private SQLExpr delayedDurability;

    public SQLCommitStatement() {
    }

    /** 构造 SQLCommitStatement 的副本，transactionName、delayedDurability 使用各自的 clone 复制。 */
    public SQLCommitStatement clone() {
        SQLCommitStatement x = new SQLCommitStatement();
        x.write = write;
        x.wait = wait;
        x.immediate = immediate;
        x.work = work;
        x.chain = chain;
        x.release = release;

        if (transactionName != null) {
            x.setTransactionName(transactionName.clone());
        }
        if (delayedDurability != null) {
            x.setDelayedDurability(delayedDurability.clone());
        }
        return x;
    }

    /** 将当前 SQLCommitStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (transactionName != null) {
                transactionName.accept(visitor);
            }

            if (delayedDurability != null) {
                delayedDurability.accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    // oracle
    /** 读取 SQLCommitStatement 上保存的 write 标志。 */
    public boolean isWrite() {
        return write;
    }

    /** 将 write 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWrite(boolean write) {
        this.write = write;
    }

    /** 读取 SQLCommitStatement 上保存的 wait 标志。 */
    public Boolean getWait() {
        return wait;
    }

    /** 将 wait 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWait(Boolean wait) {
        this.wait = wait;
    }

    /** 读取 SQLCommitStatement 上保存的 immediate 标志。 */
    public Boolean getImmediate() {
        return immediate;
    }

    /** 将 immediate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setImmediate(Boolean immediate) {
        this.immediate = immediate;
    }

    // mysql
    /** 读取 SQLCommitStatement 上保存的 chain 标志。 */
    public Boolean getChain() {
        return chain;
    }

    /** 将 chain 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setChain(Boolean chain) {
        this.chain = chain;
    }

    /** 读取 SQLCommitStatement 上保存的 release 标志。 */
    public Boolean getRelease() {
        return release;
    }

    /** 将 release 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRelease(Boolean release) {
        this.release = release;
    }

    /** 读取 SQLCommitStatement 上保存的 work 标志。 */
    public boolean isWork() {
        return work;
    }

    /** 将 work 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWork(boolean work) {
        this.work = work;
    }

    // sql server
    /** 取得 transactionName 对应的 SQLExpr 子结构。 */
    public SQLExpr getTransactionName() {
        return transactionName;
    }

    /** 设置 transactionName，并把传入子节点的父引用指向当前 SQLCommitStatement，使其能回溯所属语法结构。 */
    public void setTransactionName(SQLExpr transactionName) {
        if (transactionName != null) {
            transactionName.setParent(this);
        }
        this.transactionName = transactionName;
    }

    /** 取得 delayedDurability 对应的 SQLExpr 子结构。 */
    public SQLExpr getDelayedDurability() {
        return delayedDurability;
    }

    /** 设置 delayedDurability，并把传入子节点的父引用指向当前 SQLCommitStatement，使其能回溯所属语法结构。 */
    public void setDelayedDurability(SQLExpr delayedDurability) {
        if (delayedDurability != null) {
            delayedDurability.setParent(this);
        }
        this.delayedDurability = delayedDurability;
    }
}
