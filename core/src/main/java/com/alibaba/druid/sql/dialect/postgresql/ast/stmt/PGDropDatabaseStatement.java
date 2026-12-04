/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLDropCatalogStatement;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** postgresql 方言的 DROP DATABASE 语句节点，保存 usingWith、force。 */
public class PGDropDatabaseStatement extends SQLDropCatalogStatement implements PGSQLStatement {
    private boolean usingWith;
    private boolean force;

    /** 通过父类构造入口传递 dbType。 */
    public PGDropDatabaseStatement(DbType dbType) {
        super(dbType);
    }

    /** 读取 PGDropDatabaseStatement 上保存的 usingWith 标志。 */
    public boolean isUsingWith() {
        return usingWith;
    }

    /** 将 usingWith 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setUsingWith(boolean usingWith) {
        this.usingWith = usingWith;
    }

    /** 读取 PGDropDatabaseStatement 上保存的 force 标志。 */
    public boolean isForce() { return force; }

    /** 将 force 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForce(boolean force) { this.force = force; }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGDropDatabaseStatement 交给 PGASTVisitor，子节点的遍历由 acceptChild 负责，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.getName());
        }
        visitor.endVisit(this);
    }
}
