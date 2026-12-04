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
package com.alibaba.druid.sql.dialect.odps.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveSchemaStatVisitor;
import com.alibaba.druid.sql.dialect.odps.ast.*;
import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.stat.TableStat;

import java.util.List;

/** 遍历 odps 方言语法树，提取涉及的表、列或条件，供模式统计使用。 */
public class OdpsSchemaStatVisitor extends HiveSchemaStatVisitor implements OdpsASTVisitor {
    /** 构造时将 odps 方言传给父类作为解析或输出上下文。 */
    public OdpsSchemaStatVisitor() {
        super(DbType.odps);
    }

    /** 通过父类构造入口传递 repository。 */
    public OdpsSchemaStatVisitor(SchemaRepository repository) {
        super(repository);
    }

    /** 访问 OdpsSetLabelStatement 时读取表节点，由此处理该语法分支。 */
    @Override
    public boolean visit(OdpsSetLabelStatement x) {
        if (x.getTable() != null) {
            x.getTable().accept(this);
        }
        return false;
    }

    /** 访问 OdpsAddUserStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(OdpsAddUserStatement x) {
        return false;
    }

    /** 访问 OdpsRemoveUserStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(OdpsRemoveUserStatement x) {
        return false;
    }

    /** 访问 OdpsAlterTableSetChangeLogs 后结束本层的自动下钻。 */
    @Override
    public boolean visit(OdpsAlterTableSetChangeLogs x) {
        return false;
    }

    /** 访问 OdpsAddTableStatement 时读取表节点、分区清单，由此处理该语法分支。 */
    @Override
    public boolean visit(OdpsAddTableStatement x) {
        SQLExprTableSource table = x.getTable();
        TableStat stat = getTableStatWithUnwrap(table.getExpr());
        if (stat != null) {
            stat.incrementAddCount();
        }

        resolvePartitions(table, x.getPartitions());

        return false;
    }

    /** 访问 OdpsUnloadStatement 时读取 FROM 子句中的数据来源、分区清单，由此处理该语法分支。 */
    @Override
    public boolean visit(OdpsUnloadStatement x) {
        SQLExprTableSource table = (SQLExprTableSource) x.getFrom();
        TableStat stat = getTableStatWithUnwrap(table.getExpr());
        if (stat != null) {
            stat.incrementSelectCount();
        }

        resolvePartitions(table, x.getPartitions());

        return false;
    }

    /** 访问 OdpsCountStatement 时读取表节点、分区清单，由此处理该语法分支。 */
    @Override
    public boolean visit(OdpsCountStatement x) {
        SQLExprTableSource table = x.getTable();
        TableStat stat = getTableStatWithUnwrap(table.getExpr());
        if (stat != null) {
            stat.incrementSelectCount();
        }

        resolvePartitions(table, x.getPartitions());

        return false;
    }

    /** 访问 OdpsExstoreStatement 时读取表节点、分区清单，由此处理该语法分支。 */
    @Override
    public boolean visit(OdpsExstoreStatement x) {
        SQLExprTableSource table = x.getTable();
        TableStat stat = getTableStatWithUnwrap(table.getExpr());
        if (stat != null) {
            stat.incrementSelectCount();
        }

        resolvePartitions(table, x.getPartitions());

        return false;
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    private void resolvePartitions(SQLExprTableSource table, List<SQLAssignItem> parttions) {
        for (SQLAssignItem partition : parttions) {
            SQLExpr target = partition.getTarget();
            if (target instanceof SQLIdentifierExpr) {
                SQLIdentifierExpr columnName = (SQLIdentifierExpr) target;
                columnName.setResolvedTableSource(table);
                columnName.accept(this);
            }
        }
    }

    /** 把 OdpsSelectQueryBlock 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    public boolean visit(OdpsSelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }
}
