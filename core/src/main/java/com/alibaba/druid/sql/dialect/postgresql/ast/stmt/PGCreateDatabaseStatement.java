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
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.postgresql.ast.expr.PGAttrExpr;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** postgresql 方言的 CREATE DATABASE 语句节点，保存名称节点、haveWith、stats。 */
public class PGCreateDatabaseStatement extends SQLStatementImpl implements PGSQLStatement, SQLCreateStatement {
    private SQLName name;
    private boolean haveWith;
    private List<PGAttrExpr> stats = new ArrayList<>();

    /** 通过父类构造入口传递 dbType。 */
    public PGCreateDatabaseStatement(DbType dbType) {
        super(dbType);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    @Override
    public SQLName getName() { return this.name; }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName dbName) { this.name = dbName; }

    /** 读取 PGCreateDatabaseStatement 上保存的 haveWith 标志。 */
    public boolean isHaveWith() { return haveWith; }

    /** 将 haveWith 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHaveWith(boolean haveWith) { this.haveWith = haveWith; }

    /** 返回对象持有的 stats 集合，调用方取得的是同一个容器引用。 */
    public List<PGAttrExpr> getStats() { return stats; }

    /** 将 stats 切换为传入的集合引用，元素沿用调用方传入的实例。 */
    public void setStats(List<PGAttrExpr> stats) { this.stats = stats; }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGCreateDatabaseStatement 交给 PGASTVisitor。访问器要求继续时，依次访问名称节点、stats，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, this.name);
            acceptChild(visitor, this.stats);
        }

        visitor.endVisit(this);
    }
}
