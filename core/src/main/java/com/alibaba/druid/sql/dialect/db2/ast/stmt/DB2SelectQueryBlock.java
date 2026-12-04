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
package com.alibaba.druid.sql.dialect.db2.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.db2.ast.DB2Object;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2ASTVisitor;
import com.alibaba.druid.sql.dialect.db2.visitor.DB2OutputVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** db2 方言的 SELECT QUERY BLOCK 语法节点，保存 isolation、lockRequest、forReadOnly 等。 */
public class DB2SelectQueryBlock extends SQLSelectQueryBlock implements DB2Object {
    private Isolation isolation;

    private LockRequest lockRequest;

    private boolean forReadOnly;

    private SQLExpr optimizeFor;

    /** 将通用访问器分派到 DB2ASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof DB2ASTVisitor) {
            accept0((DB2ASTVisitor) visitor);
            return;
        }

        super.accept0(visitor);
    }

    /**
     * 将当前 DB2SelectQueryBlock 交给 DB2ASTVisitor。访问器要求继续时，依次访问投影列清单、FROM 子句中的数据来源、WHERE 筛选条件、GROUP BY 分组子句，最后回调 endVisit。
     */
    @Override
    public void accept0(DB2ASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.selectList);
            acceptChild(visitor, this.from);
            acceptChild(visitor, this.where);
            acceptChild(visitor, this.groupBy);
            acceptChild(visitor, this.getFirst());
        }
        visitor.endVisit(this);
    }

    public DB2SelectQueryBlock() {
        dbType = DbType.db2;
    }

    /** 取得 isolation 的 Isolation 表示，供解析后的节点读取使用。 */
    public Isolation getIsolation() {
        return isolation;
    }

    /** 用传入的 Isolation 替换当前 Isolation 属性引用。 */
    public void setIsolation(Isolation isolation) {
        this.isolation = isolation;
    }

    /** 取得 lockRequest 的 LockRequest 表示，供解析后的节点读取使用。 */
    public LockRequest getLockRequest() {
        return lockRequest;
    }

    /** 用传入的 LockRequest 替换当前 LockRequest 属性引用。 */
    public void setLockRequest(LockRequest lockRequest) {
        this.lockRequest = lockRequest;
    }

    /** 读取 DB2SelectQueryBlock 上保存的 forReadOnly 标志。 */
    public boolean isForReadOnly() {
        return forReadOnly;
    }

    /** 将 forReadOnly 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForReadOnly(boolean forReadOnly) {
        this.forReadOnly = forReadOnly;
    }

    /** 取得 optimizeFor 对应的 SQLExpr 子结构。 */
    public SQLExpr getOptimizeFor() {
        return optimizeFor;
    }

    /** 把传入的 SQLExpr 直接保存为 optimizeFor。 */
    public void setOptimizeFor(SQLExpr optimizeFor) {
        this.optimizeFor = optimizeFor;
    }

    /** 列举 db2 方言节点的 Isolation 取值，包括 RR、RS、CS 等。 */
    public static enum Isolation {
        RR, RS, CS, UR
    }

    /** 列举 db2 方言节点的 LockRequest 取值，包括 SHARE、UPDATE、EXCLUSIVE。 */
    public static enum LockRequest {
        SHARE, UPDATE, EXCLUSIVE;
    }

    /** 此实现没有提供该操作，调用 limit 会抛出 UnsupportedOperationException。 */
    public void limit(int rowCount, int offset) {
        if (offset <= 0) {
            setFirst(new SQLIntegerExpr(rowCount));
        } else {
            throw new UnsupportedOperationException("not support offset");
        }
    }

    /** 由 this.accept 完成当前操作。 */
    public void output(StringBuilder buf) {
        this.accept(
                new DB2OutputVisitor(buf)
        );
    }
}
