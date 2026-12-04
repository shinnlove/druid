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
package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/**
 * postgresql 方言的 END TRANSACTION 语句节点。
 *
 * @author lizongbo
 * @see  <a href="https://www.postgresql.org/docs/current/sql-end.html">end语法</a>
 */
public class PGEndTransactionStatement extends SQLStatementImpl implements PGSQLStatement {
    /** 构造时将 postgresql 方言传给父类作为解析或输出上下文。 */
    public PGEndTransactionStatement() {
        super(DbType.postgresql);
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGEndTransactionStatement 交给 PGASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }
}
