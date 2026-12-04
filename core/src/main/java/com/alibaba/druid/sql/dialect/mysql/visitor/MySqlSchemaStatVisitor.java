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
package com.alibaba.druid.sql.dialect.mysql.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.expr.SQLListExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.mysql.ast.*;
import com.alibaba.druid.sql.dialect.mysql.ast.clause.*;
import com.alibaba.druid.sql.dialect.mysql.ast.clause.MySqlCaseStatement.MySqlWhenStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.expr.MySqlCharExpr;
import com.alibaba.druid.sql.dialect.mysql.ast.expr.MySqlOutFileExpr;
import com.alibaba.druid.sql.dialect.mysql.ast.expr.MySqlUserName;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.*;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlCreateTableStatement.TableSpaceOption;
import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import com.alibaba.druid.stat.TableStat.Mode;

/** 遍历 mysql 方言语法树，提取涉及的表、列或条件，供模式统计使用。 */
public class MySqlSchemaStatVisitor extends SchemaStatVisitor implements MySqlASTVisitor {
    /** 构造时将 mysql 方言传给父类作为解析或输出上下文。 */
    public MySqlSchemaStatVisitor() {
        super(DbType.mysql);
    }

    /** 通过父类构造入口传递 repository。 */
    public MySqlSchemaStatVisitor(SchemaRepository repository) {
        super(repository);
    }

    public boolean visit(SQLSelectStatement x) {
        if (repository != null
                && x.getParent() == null) {
            repository.resolve(x);
        }

        return true;
    }

    /** 读取保存在 DbType.mysql 的 DbType 值。 */
    @Override
    public DbType getDbType() {
        return DbType.mysql;
    }

    // DUAL
    /** 访问 MySqlDeleteStatement 时读取 FROM 子句中的数据来源、USING 子句、表来源等，由此处理该语法分支。 */
    public boolean visit(MySqlDeleteStatement x) {
        if (repository != null
                && x.getParent() == null) {
            repository.resolve(x);
        }

        SQLTableSource from = x.getFrom();
        if (from != null) {
            from.accept(this);
        }

        SQLTableSource using = x.getUsing();
        if (using != null) {
            using.accept(this);
        }

        SQLTableSource tableSource = x.getTableSource();
        tableSource.accept(this);

        if (tableSource instanceof SQLExprTableSource) {
            TableStat stat = this.getTableStat((SQLExprTableSource) tableSource);
            stat.incrementDeleteCount();
        }

        accept(x.getWhere());

        accept(x.getOrderBy());
        accept(x.getLimit());

        return false;
    }

    @Override
    public void endVisit(MySqlInsertStatement x) {
        setModeOrigin(x);
    }

    /** 访问 MySqlInsertStatement 时读取表来源、列清单、valuesList 列表等，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlInsertStatement x) {
        if (repository != null
                && x.getParent() == null) {
            repository.resolve(x);
        }

        setMode(x, Mode.Insert);

        TableStat stat = getTableStat(x.getTableSource());

        if (stat != null) {
            stat.incrementInsertCount();
        }

        accept(x.getColumns());
        accept(x.getValuesList());
        accept(x.getQuery());
        accept(x.getDuplicateKeyUpdate());

        return false;
    }

    /** 访问 MySqlTableIndex 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlTableIndex x) {
        return false;
    }

    /** 访问 MySqlKey 时读取列清单，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlKey x) {
        for (SQLObject item : x.getColumns()) {
            item.accept(this);
        }
        return false;
    }

    /** 访问 MySqlPrimaryKey 时读取列清单，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlPrimaryKey x) {
        for (SQLSelectOrderByItem item : x.getColumns()) {
            SQLExpr expr = item.getExpr();
            expr.accept(this);
        }
        return false;
    }

    /** 访问 SQLShowColumnsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(SQLShowColumnsStatement x) {
        return false;
    }

    /** 访问 MySqlShowDatabaseStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowDatabaseStatusStatement x) {
        return false;
    }

    /** 访问 MySqlCreateExternalCatalogStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(MySqlCreateExternalCatalogStatement x) {
        return true;
    }

    /** 访问 MySqlCreateUserStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlCreateUserStatement x) {
        return false;
    }

    /** 访问 MySqlPartitionByKey 时读取列清单，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlPartitionByKey x) {
        accept(x.getColumns());
        return false;
    }

    /** 访问 MySqlUpdatePlanCacheStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlUpdatePlanCacheStatement x) {
        return false;
    }

    /** 访问 MySqlShowPlanCacheStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowPlanCacheStatusStatement x) {
        return false;
    }

    /** 访问 MySqlClearPlanCacheStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlClearPlanCacheStatement x) {
        return false;
    }

    /** 访问 MySqlDisabledPlanCacheStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlDisabledPlanCacheStatement x) {
        return false;
    }

    /** 访问 MySqlAlterDatabaseSetOption 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterDatabaseSetOption x) {
        return false;
    }

    /** 访问 MySqlAlterDatabaseKillJob 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterDatabaseKillJob x) {
        return false;
    }

    /** 访问 MySqlExplainPlanCacheStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlExplainPlanCacheStatement x) {
        return false;
    }

    /** 访问 MySqlOutFileExpr 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlOutFileExpr x) {
        return false;
    }

    /** 访问 MySqlExplainStatement 时读取表名、列名、语句对象，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlExplainStatement x) {
        if (repository != null
                && x.getParent() == null) {
            repository.resolve(x);
        }

        SQLName tableName = x.getTableName();
        if (tableName != null) {
            getTableStat(tableName);

            SQLName columnName = x.getColumnName();
            if (columnName != null) {
                addColumn(tableName, columnName.getSimpleName());
            }
        }

        if (x.getStatement() != null) {
            accept(x.getStatement());
        }

        return false;
    }

    /** 访问 MySqlUpdateStatement 时读取 returning，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlUpdateStatement x) {
        visit((SQLUpdateStatement) x);
        for (SQLExpr item : x.getReturning()) {
            item.accept(this);
        }

        return false;
    }

    /** 访问 MySqlSetTransactionStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlSetTransactionStatement x) {
        return false;
    }

    /** 访问 MySqlShowHMSMetaStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowHMSMetaStatement x) {
        return false;
    }

    /** 访问 MySqlShowAuthorsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowAuthorsStatement x) {
        return false;
    }

    /** 访问 MySqlShowBinaryLogsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowBinaryLogsStatement x) {
        return false;
    }

    /** 访问 MySqlShowMasterLogsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowMasterLogsStatement x) {
        return false;
    }

    /** 访问 MySqlShowCollationStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowCollationStatement x) {
        return false;
    }

    /** 访问 MySqlShowBinLogEventsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowBinLogEventsStatement x) {
        return false;
    }

    /** 访问 MySqlShowCharacterSetStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowCharacterSetStatement x) {
        return false;
    }

    /** 访问 MySqlShowContributorsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowContributorsStatement x) {
        return false;
    }

    /** 访问 MySqlShowCreateDatabaseStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowCreateDatabaseStatement x) {
        return false;
    }

    /** 访问 MySqlShowCreateEventStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowCreateEventStatement x) {
        return false;
    }

    /** 访问 MySqlShowCreateFunctionStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowCreateFunctionStatement x) {
        return false;
    }

    /** 访问 MySqlShowCreateProcedureStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowCreateProcedureStatement x) {
        return false;
    }

    /** 访问 SQLShowCreateTableStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(SQLShowCreateTableStatement x) {
        return false;
    }

    /** 访问 MySqlShowCreateTriggerStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowCreateTriggerStatement x) {
        return false;
    }

    /** 访问 MySqlShowEngineStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowEngineStatement x) {
        return false;
    }

    /** 访问 MySqlShowEnginesStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowEnginesStatement x) {
        return false;
    }

    /** 访问 MySqlShowErrorsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowErrorsStatement x) {
        return false;
    }

    /** 访问 MySqlShowEventsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowEventsStatement x) {
        return false;
    }

    /** 访问 MySqlShowFunctionCodeStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowFunctionCodeStatement x) {
        return false;
    }

    /** 访问 MySqlShowFunctionStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowFunctionStatusStatement x) {
        return false;
    }

    /** 访问 MySqlShowGrantsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowGrantsStatement x) {
        return false;
    }

    /** 访问 MySqlUserName 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlUserName x) {
        return false;
    }

    /** 访问 MySqlShowMasterStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowMasterStatusStatement x) {
        return false;
    }

    /** 访问 MySqlShowOpenTablesStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowOpenTablesStatement x) {
        return false;
    }

    /** 访问 MySqlShowPluginsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowPluginsStatement x) {
        return false;
    }

    /** 访问 MySqlShowPartitionsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowPartitionsStatement x) {
        return false;
    }

    /** 访问 MySqlShowPrivilegesStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowPrivilegesStatement x) {
        return false;
    }

    /** 访问 MySqlShowProcedureCodeStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowProcedureCodeStatement x) {
        return false;
    }

    /** 访问 MySqlShowProcedureStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowProcedureStatusStatement x) {
        return false;
    }

    /** 访问 MySqlShowProcessListStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowProcessListStatement x) {
        return false;
    }

    /** 访问 MySqlShowProfileStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowProfileStatement x) {
        return false;
    }

    /** 访问 MySqlShowProfilesStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowProfilesStatement x) {
        return false;
    }

    /** 访问 MySqlShowRelayLogEventsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowRelayLogEventsStatement x) {
        return false;
    }

    /** 访问 MySqlShowRuleStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowRuleStatement x) {
        return false;
    }

    /** 访问 MySqlShowRuleStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowRuleStatusStatement x) {
        return false;
    }

    /** 访问 MySqlShowSlaveHostsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowSlaveHostsStatement x) {
        return false;
    }

    /** 访问 MySqlShowSequencesStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowSequencesStatement x) {
        return false;
    }

    /** 访问 MySqlShowSlowStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowSlowStatement x) {
        return false;
    }

    /** 访问 MySqlShowSlaveStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowSlaveStatusStatement x) {
        return false;
    }

    /** 访问 MySqlShowTableStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowTableStatusStatement x) {
        return false;
    }

    /** 访问 MysqlShowDbLockStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlShowDbLockStatement x) {
        return false;
    }

    /** 访问 MysqlShowHtcStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlShowHtcStatement x) {
        return false;
    }

    /** 访问 MysqlShowStcStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlShowStcStatement x) {
        return false;
    }

    /** 访问 MySqlShowTriggersStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowTriggersStatement x) {
        return false;
    }

    /** 访问 MySqlShowTraceStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowTraceStatement x) {
        return false;
    }

    /** 访问 MySqlShowBroadcastsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowBroadcastsStatement x) {
        return false;
    }

    /** 访问 MySqlShowDdlStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowDdlStatusStatement x) {
        return false;
    }

    /** 访问 MySqlShowDsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowDsStatement x) {
        return false;
    }

    /** 访问 MySqlShowTopologyStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowTopologyStatement x) {
        return false;
    }

    /** 访问 SQLShowVariantsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(SQLShowVariantsStatement x) {
        return false;
    }

    /** 访问 MySqlRenameTableStatement.Item 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlRenameTableStatement.Item x) {
        return false;
    }

    /** 访问 MySqlRenameTableStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlRenameTableStatement x) {
        return false;
    }

    /** 访问 MySqlUseIndexHint 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlUseIndexHint x) {
        return false;
    }

    /** 访问 MySqlIgnoreIndexHint 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlIgnoreIndexHint x) {
        return false;
    }

    /** 访问 MySqlLockTableStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlLockTableStatement x) {
        return false;
    }

    /** 访问 MySqlLockTableStatement.Item 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlLockTableStatement.Item x) {
        return false;
    }

    /** 访问 MySqlUnlockTablesStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlUnlockTablesStatement x) {
        return false;
    }

    /** 访问 MySqlForceIndexHint 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlForceIndexHint x) {
        return false;
    }

    /** 访问 MySqlAlterTableChangeColumn 时读取列名，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlAlterTableChangeColumn x) {
        SQLAlterTableStatement stmt = (SQLAlterTableStatement) x.getParent();

        SQLName table = stmt.getName();

        SQLName column = x.getColumnName();
        String columnName = column.toString();
        addColumn(table, columnName);
        return false;
    }

    /** 访问 MySqlAlterTableModifyColumn 时读取 newColumnDefinition，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlAlterTableModifyColumn x) {
        SQLAlterTableStatement stmt = (SQLAlterTableStatement) x.getParent();

        SQLName table = stmt.getName();

        SQLName column = x.getNewColumnDefinition().getName();
        String columnName = column.toString();
        addColumn(table, columnName);

        return false;
    }

    /** 访问 SQLAlterCharacter 后结束本层的自动下钻。 */
    @Override
    public boolean visit(SQLAlterCharacter x) {
        return false;
    }

    /** 访问 MySqlAlterTableOption 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTableOption x) {
        return false;
    }

    /** 访问 MySqlCreateTableStatement 时读取选项、withSelect，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlCreateTableStatement x) {
        if (repository != null
                && x.getParent() == null) {
            repository.resolve(x);
        }

        boolean val = super.visit((SQLCreateTableStatement) x);

        SQLExpr union = x.getOption("union");
        if (union instanceof SQLListExpr) {
            for (SQLExpr item : ((SQLListExpr) union).getItems()) {
                if (item instanceof SQLName) {
                    getTableStatWithUnwrap(item);
                }
            }
        }
        if (x.getWithSelect() instanceof SQLSelectStatement) {
            visit((SQLSelectStatement) x.getWithSelect());
        }

        return val;
    }

    /** 访问 MySqlHelpStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlHelpStatement x) {
        return false;
    }

    /** 访问 MySqlCharExpr 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlCharExpr x) {
        return false;
    }

    /** 访问 MySqlUnique 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlUnique x) {
        return false;
    }

    /** 访问 MySqlAlterTableDiscardTablespace 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTableDiscardTablespace x) {
        return false;
    }

    /** 访问 MySqlAlterTableImportTablespace 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTableImportTablespace x) {
        return false;
    }

    /** 访问 TableSpaceOption 后结束本层的自动下钻。 */
    @Override
    public boolean visit(TableSpaceOption x) {
        return false;
    }

    /** 访问 MySqlAlterTableAlterColumn 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTableAlterColumn x) {
        return false;
    }

    /** 访问 MySqlAlterTableForce 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTableForce x) {
        return false;
    }

    /** 访问 MySqlAlterTableLock 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTableLock x) {
        return false;
    }

    /** 访问 MySqlAlterTableOrderBy 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTableOrderBy x) {
        return false;
    }

    /** 访问 MySqlAlterTableValidation 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTableValidation x) {
        return false;
    }

    /** 访问 MySqlCaseStatement 时读取 whenList 列表，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlCaseStatement x) {
        accept(x.getWhenList());
        return false;
    }

    /** 访问 MySqlSelectIntoStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlSelectIntoStatement x) {
        return false;
    }

    /** 访问 MySqlWhenStatement 时读取语句列表，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlWhenStatement x) {
        accept(x.getStatements());
        return false;
    }

    /** 访问 MySqlLeaveStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlLeaveStatement x) {
        return false;
    }

    /** 访问 MySqlIterateStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlIterateStatement x) {
        return false;
    }

    /** 访问 MySqlRepeatStatement 时读取语句列表，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlRepeatStatement x) {
        accept(x.getStatements());
        return false;
    }

    /** 访问 MySqlCursorDeclareStatement 时读取查询节点，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlCursorDeclareStatement x) {
        accept(x.getSelect());
        return false;
    }

    /** 访问 MySqlUpdateTableSource 时读取 update，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlUpdateTableSource x) {
        if (x.getUpdate() != null) {
            return this.visit(x.getUpdate());
        }
        return false;
    }

    /** 访问 MySqlSubPartitionByKey 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlSubPartitionByKey x) {
        return false;
    }

    /** 访问 MySqlSubPartitionByList 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlSubPartitionByList x) {
        return false;
    }

    /** 访问 MySqlDeclareHandlerStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlDeclareHandlerStatement x) {
        return false;
    }

    /** 访问 MySqlDeclareConditionStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlDeclareConditionStatement x) {
        return false;
    }

    /** 访问 MySqlFlushStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlFlushStatement x) {
        return false;
    }

    /** 访问 MySqlEventSchedule 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlEventSchedule x) {
        return false;
    }

    /** 访问 MySqlCreateEventStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlCreateEventStatement x) {
        return false;
    }

    /** 访问 MySqlCreateAddLogFileGroupStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlCreateAddLogFileGroupStatement x) {
        return false;
    }

    /** 访问 MySqlCreateServerStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlCreateServerStatement x) {
        return false;
    }

    /** 访问 MySqlCreateTableSpaceStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlCreateTableSpaceStatement x) {
        return false;
    }

    /** 访问 MySqlAlterEventStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterEventStatement x) {
        return false;
    }

    /** 访问 MySqlAlterLogFileGroupStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterLogFileGroupStatement x) {
        return false;
    }

    /** 访问 MySqlAlterServerStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterServerStatement x) {
        return false;
    }

    /** 访问 MySqlAlterTablespaceStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTablespaceStatement x) {
        return false;
    }

    /** 访问 MySqlChecksumTableStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(MySqlChecksumTableStatement x) {
        return true;
    }

    /** 访问 MySqlShowDatasourcesStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowDatasourcesStatement x) {
        return false;
    }

    /** 访问 MySqlShowNodeStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowNodeStatement x) {
        return false;
    }

    /** 访问 MySqlShowHelpStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowHelpStatement x) {
        return false;
    }

    /** 访问 MySqlFlashbackStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlFlashbackStatement x) {
        return false;
    }

    /** 访问 MySqlShowConfigStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowConfigStatement x) {
        return false;
    }

    /** 访问 MySqlShowPlanCacheStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowPlanCacheStatement x) {
        return false;
    }

    /** 访问 MySqlShowPhysicalProcesslistStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowPhysicalProcesslistStatement x) {
        return false;
    }

    /** 访问 MySqlRenameSequenceStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlRenameSequenceStatement x) {
        return false;
    }

    /** 访问 MySqlCheckTableStatement 时读取 tables，由此处理该语法分支。 */
    @Override
    public boolean visit(MySqlCheckTableStatement x) {
        for (SQLExprTableSource tableSource : x.getTables()) {
            tableSource.accept(this);
        }
        return false;
    }

    /** 访问 MysqlCreateFullTextCharFilterStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlCreateFullTextCharFilterStatement x) {
        return false;
    }

    /** 访问 MysqlShowFullTextStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlShowFullTextStatement x) {
        return false;
    }

    /** 访问 MysqlShowCreateFullTextStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlShowCreateFullTextStatement x) {
        return false;
    }

    /** 访问 MysqlAlterFullTextStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlAlterFullTextStatement x) {
        return false;
    }

    /** 访问 MysqlDropFullTextStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlDropFullTextStatement x) {
        return false;
    }

    /** 访问 MysqlCreateFullTextTokenizerStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlCreateFullTextTokenizerStatement x) {
        return false;
    }

    /** 访问 MysqlCreateFullTextTokenFilterStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlCreateFullTextTokenFilterStatement x) {
        return false;
    }

    /** 访问 MysqlCreateFullTextAnalyzerStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlCreateFullTextAnalyzerStatement x) {
        return false;
    }

    /** 访问 MysqlCreateFullTextDictionaryStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MysqlCreateFullTextDictionaryStatement x) {
        return false;
    }

    /** 访问 MySqlAlterTableAlterFullTextIndex 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlAlterTableAlterFullTextIndex x) {
        return false;
    }

    /** 访问 MySqlExecuteForAdsStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlExecuteForAdsStatement x) {
        return false;
    }

    /** 访问 MySqlManageInstanceGroupStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlManageInstanceGroupStatement x) {
        return false;
    }

    /** 访问 MySqlRaftMemberChangeStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlRaftMemberChangeStatement x) {
        return false;
    }

    /** 访问 MySqlRaftLeaderTransferStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlRaftLeaderTransferStatement x) {
        return false;
    }

    /** 访问 MySqlMigrateStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlMigrateStatement x) {
        return false;
    }

    /** 访问 MySqlShowClusterNameStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowClusterNameStatement x) {
        return false;
    }

    /** 访问 MySqlShowJobStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowJobStatusStatement x) {
        return false;
    }

    /** 访问 MySqlShowMigrateTaskStatusStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlShowMigrateTaskStatusStatement x) {
        return false;
    }

    /** 访问 MySqlSubPartitionByValue 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlSubPartitionByValue x) {
        return false;
    }

    /** 访问 MySqlExtPartition 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(MySqlExtPartition x) {
        return true;
    }

    /** 访问 MySqlExtPartition.Item 后结束本层的自动下钻。 */
    @Override
    public boolean visit(MySqlExtPartition.Item x) {
        return false;
    }
}
