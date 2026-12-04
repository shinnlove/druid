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
package com.alibaba.druid.sql.dialect.db2.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.db2.ast.DB2Object;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2CreateTableStatement;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2SelectQueryBlock;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2ValuesStatement;
import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;

/** 遍历 db2 方言语法树，提取涉及的表、列或条件，供模式统计使用。 */
public class DB2SchemaStatVisitor extends SchemaStatVisitor implements DB2ASTVisitor {
    /** 构造时将 db2 方言传给父类作为解析或输出上下文。 */
    public DB2SchemaStatVisitor() {
        super(DbType.db2);
    }

    /** 通过父类构造入口传递 repository。 */
    public DB2SchemaStatVisitor(SchemaRepository repository) {
        super(repository);
    }

    /** 复用同名重载，实际传入 (SQLSelectQueryBlock) x。 */
    @Override
    public boolean visit(DB2SelectQueryBlock x) {
        return this.visit((SQLSelectQueryBlock) x);
    }

    /** 结束 DB2SelectQueryBlock 的访问，将收尾处理交给父访问器。 */
    @Override
    public void endVisit(DB2SelectQueryBlock x) {
        super.endVisit((SQLSelectQueryBlock) x);
    }

    /** 访问 DB2ValuesStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(DB2ValuesStatement x) {
        return false;
    }

    /** 把 DB2CreateTableStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    @Override
    public boolean visit(DB2CreateTableStatement x) {
        return visit((SQLCreateTableStatement) x);
    }

    /** 离开 DB2CreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(DB2CreateTableStatement x) {
    }

    protected boolean isPseudoColumn(long hash64) {
        return hash64 == DB2Object.Constants.CURRENT_DATE
                || hash64 == DB2Object.Constants.CURRENT_DATE2
                || hash64 == DB2Object.Constants.CURRENT_TIME
                || hash64 == DB2Object.Constants.CURRENT_SCHEMA;
    }
}
