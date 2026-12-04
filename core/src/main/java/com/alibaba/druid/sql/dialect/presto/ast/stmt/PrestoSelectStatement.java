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
package com.alibaba.druid.sql.dialect.presto.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/**
 * presto 方言的 SELECT 语句节点。
 *
 * presto 的 select语句
 * <p>
 * author zhangcanlong
 * date 2022/01/11
 */
public class PrestoSelectStatement extends SQLSelectStatement implements PrestoSQLStatement {
    /** 构造时将 presto 方言传给父类作为解析或输出上下文。 */
    public PrestoSelectStatement() {
        super(DbType.presto);
    }

    /** 构造时将 presto 方言传给父类作为解析或输出上下文。 */
    public PrestoSelectStatement(SQLSelect select) {
        super(select, DbType.presto);
    }

    /** 将通用访问器分派到 PrestoASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PrestoASTVisitor) {
            this.accept0((PrestoASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 沿用父类 accept0 的实现。 */
    public void accept0(PrestoASTVisitor visitor) {
        super.accept0(visitor);
    }
}
