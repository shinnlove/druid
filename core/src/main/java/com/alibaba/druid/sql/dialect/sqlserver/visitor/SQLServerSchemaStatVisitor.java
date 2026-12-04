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
package com.alibaba.druid.sql.dialect.sqlserver.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerOutput;
import com.alibaba.druid.sql.dialect.sqlserver.ast.expr.SQLServerObjectReferenceExpr;
import com.alibaba.druid.sql.dialect.sqlserver.ast.stmt.*;
import com.alibaba.druid.sql.dialect.sqlserver.ast.stmt.SQLServerExecStatement.SQLServerParameter;
import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;

/** 遍历 sqlserver 方言语法树，提取涉及的表、列或条件，供模式统计使用。 */
public class SQLServerSchemaStatVisitor extends SchemaStatVisitor implements SQLServerASTVisitor {
    /** 构造时将 sqlserver 方言传给父类作为解析或输出上下文。 */
    public SQLServerSchemaStatVisitor() {
        super(DbType.sqlserver);
    }

    /** 通过父类构造入口传递 repository。 */
    public SQLServerSchemaStatVisitor(SchemaRepository repository) {
        super(repository);
    }

    /** 访问 SQLServerObjectReferenceExpr 后结束本层的自动下钻。 */
    @Override
    public boolean visit(SQLServerObjectReferenceExpr x) {
        return false;
    }

    /** 访问 SQLServerUpdateStatement 时读取表名、子项列表、FROM 子句中的数据来源等，由此处理该语法分支。 */
    @Override
    public boolean visit(SQLServerUpdateStatement x) {
        TableStat stat = getTableStat(x.getTableName());
        stat.incrementUpdateCount();

        accept(x.getItems());
        accept(x.getFrom());
        accept(x.getWhere());

        return false;
    }

    /** 访问 SQLServerExecStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(SQLServerExecStatement x) {
        return false;
    }

    /** 访问 SQLServerSetTransactionIsolationLevelStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(SQLServerSetTransactionIsolationLevelStatement x) {
        return false;
    }

    /** 访问 SQLServerOutput 后结束本层的自动下钻。 */
    @Override
    public boolean visit(SQLServerOutput x) {
        return false;
    }

    /** 访问 SQLServerRollbackStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(SQLServerRollbackStatement x) {
        return true;
    }

    /** 访问 SQLServerWaitForStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(SQLServerWaitForStatement x) {
        return true;
    }

    /** 访问 SQLServerParameter 后结束本层的自动下钻。 */
    @Override
    public boolean visit(SQLServerParameter x) {
        return false;
    }
}
