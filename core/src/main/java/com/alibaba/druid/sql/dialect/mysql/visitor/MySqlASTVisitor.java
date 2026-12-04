/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License" ) {
        return true;
    }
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

import com.alibaba.druid.sql.ast.statement.SQLForeignKeyImpl;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.mysql.ast.*;
import com.alibaba.druid.sql.dialect.mysql.ast.clause.*;
import com.alibaba.druid.sql.dialect.mysql.ast.clause.MySqlCaseStatement.MySqlWhenStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.expr.*;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 mysql 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface MySqlASTVisitor extends SQLASTVisitor {
    /** 访问 MySqlTableIndex 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlTableIndex x) {
        return true;
    }

    /** 离开 MySqlTableIndex 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlTableIndex x) {
    }

    /** 访问 MySqlKey 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlKey x) {
        return true;
    }

    /** 离开 MySqlKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlKey x) {
    }

    /** 访问 MySqlPrimaryKey 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlPrimaryKey x) {
        return true;
    }

    /** 离开 MySqlPrimaryKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlPrimaryKey x) {
    }

    /** 访问 MySqlUnique 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlUnique x) {
        return true;
    }

    /** 离开 MySqlUnique 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlUnique x) {
    }

    /** 把 MysqlForeignKey 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(MysqlForeignKey x) {
        return visit((SQLForeignKeyImpl) x);
    }

    default void endVisit(MysqlForeignKey x) {
        endVisit((SQLForeignKeyImpl) x);
    }

    /** 离开 MySqlPrepareStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlPrepareStatement x) {
    }

    /** 访问 MySqlPrepareStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlPrepareStatement x) {
        return true;
    }

    /** 离开 MySqlExecuteStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlExecuteStatement x) {
    }

    /** 访问 MysqlDeallocatePrepareStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlDeallocatePrepareStatement x) {
        return true;
    }

    /** 离开 MysqlDeallocatePrepareStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlDeallocatePrepareStatement x) {
    }

    /** 访问 MySqlExecuteStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlExecuteStatement x) {
        return true;
    }

    /** 离开 MySqlDeleteStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlDeleteStatement x) {
    }

    /** 访问 MySqlDeleteStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlDeleteStatement x) {
        return true;
    }

    /** 离开 MySqlInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlInsertStatement x) {
    }

    /** 访问 MySqlInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlInsertStatement x) {
        return true;
    }

    /** 离开 MySqlLoadDataInFileStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlLoadDataInFileStatement x) {
    }

    /** 访问 MySqlLoadDataInFileStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlLoadDataInFileStatement x) {
        return true;
    }

    /** 离开 MySqlLoadXmlStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlLoadXmlStatement x) {
    }

    /** 访问 MySqlLoadXmlStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlLoadXmlStatement x) {
        return true;
    }

    /** 离开 MySqlShowWarningsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowWarningsStatement x) {
    }

    /** 访问 MySqlShowWarningsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowWarningsStatement x) {
        return true;
    }

    /** 离开 MySqlShowStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowStatusStatement x) {
    }

    /** 访问 MySqlShowStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowAuthorsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowAuthorsStatement x) {
    }

    /** 访问 MySqlShowAuthorsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowAuthorsStatement x) {
        return true;
    }

    /** 离开 MysqlShowHtcStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlShowHtcStatement x) {
    }

    /** 访问 MysqlShowHtcStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlShowHtcStatement x) {
        return true;
    }

    /** 离开 MysqlShowStcStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlShowStcStatement x) {
    }

    /** 访问 MysqlShowStcStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlShowStcStatement x) {
        return true;
    }

    /** 离开 CobarShowStatus 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(CobarShowStatus x) {
    }

    /** 访问 CobarShowStatus 后允许节点继续遍历其子项。 */
    default boolean visit(CobarShowStatus x) {
        return true;
    }

    /** 离开 DrdsShowDDLJobs 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsShowDDLJobs x) {
    }

    /** 访问 DrdsShowDDLJobs 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsShowDDLJobs x) {
        return true;
    }

    /** 离开 DrdsCancelDDLJob 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsCancelDDLJob x) {
    }

    /** 访问 DrdsCancelDDLJob 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsCancelDDLJob x) {
        return true;
    }

    /** 离开 DrdsRecoverDDLJob 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsRecoverDDLJob x) {
    }

    /** 访问 DrdsRecoverDDLJob 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsRecoverDDLJob x) {
        return true;
    }

    /** 离开 DrdsRollbackDDLJob 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsRollbackDDLJob x) {
    }

    /** 访问 DrdsRollbackDDLJob 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsRollbackDDLJob x) {
        return true;
    }

    /** 离开 DrdsRemoveDDLJob 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsRemoveDDLJob x) {
    }

    /** 访问 DrdsRemoveDDLJob 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsRemoveDDLJob x) {
        return true;
    }

    /** 离开 DrdsInspectDDLJobCache 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsInspectDDLJobCache x) {
    }

    /** 访问 DrdsInspectDDLJobCache 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsInspectDDLJobCache x) {
        return true;
    }

    /** 离开 DrdsClearDDLJobCache 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsClearDDLJobCache x) {
    }

    /** 访问 DrdsClearDDLJobCache 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsClearDDLJobCache x) {
        return true;
    }

    /** 离开 DrdsChangeDDLJob 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsChangeDDLJob x) {
    }

    /** 访问 DrdsChangeDDLJob 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsChangeDDLJob x) {
        return true;
    }

    /** 离开 DrdsBaselineStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsBaselineStatement x) {
    }

    /** 访问 DrdsBaselineStatement 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsBaselineStatement x) {
        return true;
    }

    /** 离开 DrdsShowGlobalIndex 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsShowGlobalIndex x) {
    }

    /** 访问 DrdsShowGlobalIndex 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsShowGlobalIndex x) {
        return true;
    }

    /** 离开 DrdsShowMetadataLock 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DrdsShowMetadataLock x) {
    }

    /** 访问 DrdsShowMetadataLock 后允许节点继续遍历其子项。 */
    default boolean visit(DrdsShowMetadataLock x) {
        return true;
    }

    /** 离开 MySqlBinlogStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlBinlogStatement x) {
    }

    /** 访问 MySqlBinlogStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlBinlogStatement x) {
        return true;
    }

    /** 离开 MySqlCreateUserStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCreateUserStatement x) {
    }

    /** 访问 MySqlCreateUserStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCreateUserStatement x) {
        return true;
    }

    /** 离开 MySqlCreateUserStatement.UserSpecification 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCreateUserStatement.UserSpecification x) {
    }

    /** 访问 MySqlCreateUserStatement.UserSpecification 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCreateUserStatement.UserSpecification x) {
        return true;
    }

    /** 离开 MySqlPartitionByKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlPartitionByKey x) {
    }

    /** 访问 MySqlPartitionByKey 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlPartitionByKey x) {
        return true;
    }

    /** 离开 MySqlUpdatePlanCacheStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlUpdatePlanCacheStatement x) {
    }

    /** 访问 MySqlUpdatePlanCacheStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlUpdatePlanCacheStatement x) {
        return true;
    }

    /** 离开 MySqlShowPlanCacheStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowPlanCacheStatusStatement x) {
    }

    /** 访问 MySqlShowPlanCacheStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowPlanCacheStatusStatement x) {
        return true;
    }

    /** 离开 MySqlClearPlanCacheStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlClearPlanCacheStatement x) {
    }

    /** 访问 MySqlClearPlanCacheStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlClearPlanCacheStatement x) {
        return true;
    }

    /** 离开 MySqlDisabledPlanCacheStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlDisabledPlanCacheStatement x) {
    }

    /** 访问 MySqlDisabledPlanCacheStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlDisabledPlanCacheStatement x) {
        return true;
    }

    /** 离开 MySqlExplainPlanCacheStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlExplainPlanCacheStatement x) {
    }

    /** 访问 MySqlExplainPlanCacheStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlExplainPlanCacheStatement x) {
        return true;
    }

    /** 把 MySqlSelectQueryBlock 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(MySqlSelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

    default void endVisit(MySqlSelectQueryBlock x) {
        endVisit((SQLSelectQueryBlock) x);
    }

    /** 访问 MySqlOutFileExpr 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlOutFileExpr x) {
        return true;
    }

    /** 离开 MySqlOutFileExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlOutFileExpr x) {
    }

    /** 访问 MySqlExplainStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlExplainStatement x) {
        return true;
    }

    /** 离开 MySqlExplainStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlExplainStatement x) {
    }

    /** 访问 MySqlUpdateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlUpdateStatement x) {
        return true;
    }

    /** 离开 MySqlUpdateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlUpdateStatement x) {
    }

    /** 访问 MySqlSetTransactionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlSetTransactionStatement x) {
        return true;
    }

    /** 离开 MySqlSetTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlSetTransactionStatement x) {
    }

    /** 访问 MySqlShowHMSMetaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowHMSMetaStatement x) {
        return true;
    }

    /** 离开 MySqlShowHMSMetaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowHMSMetaStatement x) {
    }

    /** 访问 MySqlShowBinaryLogsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowBinaryLogsStatement x) {
        return true;
    }

    /** 离开 MySqlShowBinaryLogsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowBinaryLogsStatement x) {
    }

    /** 访问 MySqlShowMasterLogsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowMasterLogsStatement x) {
        return true;
    }

    /** 离开 MySqlShowMasterLogsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowMasterLogsStatement x) {
    }

    /** 访问 MySqlShowCharacterSetStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowCharacterSetStatement x) {
        return true;
    }

    /** 离开 MySqlShowCharacterSetStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowCharacterSetStatement x) {
    }

    /** 访问 MySqlShowCollationStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowCollationStatement x) {
        return true;
    }

    /** 离开 MySqlShowCollationStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowCollationStatement x) {
    }

    /** 访问 MySqlShowBinLogEventsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowBinLogEventsStatement x) {
        return true;
    }

    /** 离开 MySqlShowBinLogEventsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowBinLogEventsStatement x) {
    }

    /** 访问 MySqlShowContributorsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowContributorsStatement x) {
        return true;
    }

    /** 离开 MySqlShowContributorsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowContributorsStatement x) {
    }

    /** 访问 MySqlShowCreateDatabaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowCreateDatabaseStatement x) {
        return true;
    }

    /** 离开 MySqlShowCreateDatabaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowCreateDatabaseStatement x) {
    }

    /** 访问 MySqlShowCreateEventStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowCreateEventStatement x) {
        return true;
    }

    /** 离开 MySqlShowCreateEventStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowCreateEventStatement x) {
    }

    /** 访问 MySqlShowCreateFunctionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowCreateFunctionStatement x) {
        return true;
    }

    /** 离开 MySqlShowCreateFunctionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowCreateFunctionStatement x) {
    }

    /** 访问 MySqlShowCreateProcedureStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowCreateProcedureStatement x) {
        return true;
    }

    /** 离开 MySqlShowCreateProcedureStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowCreateProcedureStatement x) {
    }

    /** 访问 MySqlShowCreateTriggerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowCreateTriggerStatement x) {
        return true;
    }

    /** 离开 MySqlShowCreateTriggerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowCreateTriggerStatement x) {
    }

    /** 访问 MySqlShowEngineStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowEngineStatement x) {
        return true;
    }

    /** 离开 MySqlShowEngineStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowEngineStatement x) {
    }

    /** 访问 MySqlShowEnginesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowEnginesStatement x) {
        return true;
    }

    /** 离开 MySqlShowEnginesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowEnginesStatement x) {
    }

    /** 访问 MySqlShowErrorsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowErrorsStatement x) {
        return true;
    }

    /** 离开 MySqlShowErrorsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowErrorsStatement x) {
    }

    /** 访问 MySqlShowEventsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowEventsStatement x) {
        return true;
    }

    /** 离开 MySqlShowEventsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowEventsStatement x) {
    }

    /** 访问 MySqlShowFunctionCodeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowFunctionCodeStatement x) {
        return true;
    }

    /** 离开 MySqlShowFunctionCodeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowFunctionCodeStatement x) {
    }

    /** 访问 MySqlShowFunctionStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowFunctionStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowFunctionStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowFunctionStatusStatement x) {
    }

    /** 访问 MySqlShowGrantsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowGrantsStatement x) {
        return true;
    }

    /** 离开 MySqlShowGrantsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowGrantsStatement x) {
    }

    /** 访问 MySqlUserName 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlUserName x) {
        return true;
    }

    /** 离开 MySqlUserName 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlUserName x) {
    }

    /** 访问 MySqlAlterDatabaseSetOption 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterDatabaseSetOption x) {
        return true;
    }

    /** 离开 MySqlAlterDatabaseSetOption 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterDatabaseSetOption x) {
    }

    /** 访问 MySqlAlterDatabaseKillJob 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterDatabaseKillJob x) {
        return true;
    }

    /** 离开 MySqlAlterDatabaseKillJob 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterDatabaseKillJob x) {
    }

    /** 访问 MySqlShowMasterStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowMasterStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowMasterStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowMasterStatusStatement x) {
    }

    /** 访问 MySqlShowOpenTablesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowOpenTablesStatement x) {
        return true;
    }

    /** 离开 MySqlShowOpenTablesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowOpenTablesStatement x) {
    }

    /** 访问 MySqlShowPluginsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowPluginsStatement x) {
        return true;
    }

    /** 离开 MySqlShowPluginsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowPluginsStatement x) {
    }

    /** 访问 MySqlShowPartitionsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowPartitionsStatement x) {
        return true;
    }

    /** 离开 MySqlShowPartitionsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowPartitionsStatement x) {
    }

    /** 访问 MySqlShowPrivilegesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowPrivilegesStatement x) {
        return true;
    }

    /** 离开 MySqlShowPrivilegesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowPrivilegesStatement x) {
    }

    /** 访问 MySqlShowProcedureCodeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowProcedureCodeStatement x) {
        return true;
    }

    /** 离开 MySqlShowProcedureCodeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowProcedureCodeStatement x) {
    }

    /** 访问 MySqlShowProcedureStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowProcedureStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowProcedureStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowProcedureStatusStatement x) {
    }

    /** 访问 MySqlShowProcessListStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowProcessListStatement x) {
        return true;
    }

    /** 离开 MySqlShowProcessListStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowProcessListStatement x) {
    }

    /** 访问 MySqlShowProfileStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowProfileStatement x) {
        return true;
    }

    /** 离开 MySqlShowProfileStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowProfileStatement x) {
    }

    /** 访问 MySqlShowProfilesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowProfilesStatement x) {
        return true;
    }

    /** 离开 MySqlShowProfilesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowProfilesStatement x) {
    }

    /** 访问 MySqlShowRelayLogEventsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowRelayLogEventsStatement x) {
        return true;
    }

    /** 离开 MySqlShowRelayLogEventsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowRelayLogEventsStatement x) {
    }

    /** 访问 MySqlShowSlaveHostsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowSlaveHostsStatement x) {
        return true;
    }

    /** 离开 MySqlShowSlaveHostsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowSlaveHostsStatement x) {
    }

    /** 访问 MySqlShowSequencesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowSequencesStatement x) {
        return true;
    }

    /** 离开 MySqlShowSequencesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowSequencesStatement x) {
    }

    /** 访问 MySqlShowSlaveStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowSlaveStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowSlaveStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowSlaveStatusStatement x) {
    }

    /** 访问 MySqlShowSlowStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowSlowStatement x) {
        return true;
    }

    /** 离开 MySqlShowSlowStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowSlowStatement x) {
    }

    /** 访问 MySqlShowTableStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowTableStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowTableStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowTableStatusStatement x) {
    }

    /** 访问 MySqlShowTriggersStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowTriggersStatement x) {
        return true;
    }

    /** 离开 MySqlShowTriggersStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowTriggersStatement x) {
    }

    /** 访问 MySqlShowTraceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowTraceStatement x) {
        return true;
    }

    /** 离开 MySqlShowTraceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowTraceStatement x) {
    }

    /** 访问 MySqlShowBroadcastsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowBroadcastsStatement x) {
        return true;
    }

    /** 离开 MySqlShowBroadcastsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowBroadcastsStatement x) {
    }

    /** 访问 MySqlShowRuleStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowRuleStatement x) {
        return true;
    }

    /** 离开 MySqlShowRuleStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowRuleStatement x) {
    }

    /** 访问 MySqlShowRuleStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowRuleStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowRuleStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowRuleStatusStatement x) {
    }

    /** 访问 MySqlShowDsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowDsStatement x) {
        return true;
    }

    /** 离开 MySqlShowDsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowDsStatement x) {
    }

    /** 访问 MySqlShowDdlStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowDdlStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowDdlStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowDdlStatusStatement x) {
    }

    /** 访问 MySqlShowTopologyStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowTopologyStatement x) {
        return true;
    }

    /** 离开 MySqlShowTopologyStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowTopologyStatement x) {
    }

    /** 访问 MySqlRenameTableStatement.Item 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlRenameTableStatement.Item x) {
        return true;
    }

    /** 离开 MySqlRenameTableStatement.Item 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlRenameTableStatement.Item x) {
    }

    /** 访问 MySqlRenameTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlRenameTableStatement x) {
        return true;
    }

    /** 离开 MySqlRenameTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlRenameTableStatement x) {
    }

    /** 访问 MysqlShowDbLockStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlShowDbLockStatement x) {
        return true;
    }

    /** 离开 MysqlShowDbLockStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlShowDbLockStatement x) {
    }

    /** 访问 MySqlShowDatabaseStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowDatabaseStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowDatabaseStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowDatabaseStatusStatement x) {
    }

    /** 访问 MySqlUseIndexHint 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlUseIndexHint x) {
        return true;
    }

    /** 离开 MySqlUseIndexHint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlUseIndexHint x) {
    }

    /** 访问 MySqlIgnoreIndexHint 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlIgnoreIndexHint x) {
        return true;
    }

    /** 离开 MySqlIgnoreIndexHint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlIgnoreIndexHint x) {
    }

    /** 访问 MySqlLockTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlLockTableStatement x) {
        return true;
    }

    /** 离开 MySqlLockTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlLockTableStatement x) {
    }

    /** 访问 MySqlLockTableStatement.Item 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlLockTableStatement.Item x) {
        return true;
    }

    /** 离开 MySqlLockTableStatement.Item 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlLockTableStatement.Item x) {
    }

    /** 访问 MySqlUnlockTablesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlUnlockTablesStatement x) {
        return true;
    }

    /** 离开 MySqlUnlockTablesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlUnlockTablesStatement x) {
    }

    /** 访问 MySqlForceIndexHint 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlForceIndexHint x) {
        return true;
    }

    /** 离开 MySqlForceIndexHint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlForceIndexHint x) {
    }

    /** 访问 MySqlAlterTableChangeColumn 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableChangeColumn x) {
        return true;
    }

    /** 离开 MySqlAlterTableChangeColumn 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableChangeColumn x) {
    }

    /** 访问 MySqlAlterTableOption 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableOption x) {
        return true;
    }

    /** 离开 MySqlAlterTableOption 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableOption x) {
    }

    /** 访问 MySqlCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCreateTableStatement x) {
        return true;
    }

    /** 离开 MySqlCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCreateTableStatement x) {
    }

    /** 访问 MySqlHelpStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlHelpStatement x) {
        return true;
    }

    /** 离开 MySqlHelpStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlHelpStatement x) {
    }

    /** 访问 MySqlCharExpr 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCharExpr x) {
        return true;
    }

    /** 离开 MySqlCharExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCharExpr x) {
    }

    /** 访问 MySqlAlterTableModifyColumn 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableModifyColumn x) {
        return true;
    }

    /** 离开 MySqlAlterTableModifyColumn 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableModifyColumn x) {
    }

    /** 访问 MySqlAlterTableDiscardTablespace 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableDiscardTablespace x) {
        return true;
    }

    /** 离开 MySqlAlterTableDiscardTablespace 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableDiscardTablespace x) {
    }

    /** 访问 MySqlAlterTableImportTablespace 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableImportTablespace x) {
        return true;
    }

    /** 离开 MySqlAlterTableImportTablespace 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableImportTablespace x) {
    }

    /** 访问 MySqlCreateTableStatement.TableSpaceOption 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCreateTableStatement.TableSpaceOption x) {
        return true;
    }

    /** 离开 MySqlCreateTableStatement.TableSpaceOption 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCreateTableStatement.TableSpaceOption x) {
    }

    /** 访问 MySqlAnalyzeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAnalyzeStatement x) {
        return true;
    }

    /** 离开 MySqlAnalyzeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAnalyzeStatement x) {
    }

    /** 访问 MySqlCreateExternalCatalogStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCreateExternalCatalogStatement x) {
        return true;
    }

    /** 离开 MySqlCreateExternalCatalogStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCreateExternalCatalogStatement x) {
    }

    /** 访问 MySqlAlterUserStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterUserStatement x) {
        return true;
    }

    /** 离开 MySqlAlterUserStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterUserStatement x) {
    }

    /** 访问 MySqlOptimizeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlOptimizeStatement x) {
        return true;
    }

    /** 离开 MySqlOptimizeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlOptimizeStatement x) {
    }

    /** 访问 MySqlHintStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlHintStatement x) {
        return true;
    }

    /** 离开 MySqlHintStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlHintStatement x) {
    }

    /** 访问 MySqlOrderingExpr 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlOrderingExpr x) {
        return true;
    }

    /** 离开 MySqlOrderingExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlOrderingExpr x) {
    }

    /** 访问 MySqlCaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCaseStatement x) {
        return true;
    }

    /** 离开 MySqlCaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCaseStatement x) {
    }

    /** 访问 MySqlDeclareStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlDeclareStatement x) {
        return true;
    }

    /** 离开 MySqlDeclareStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlDeclareStatement x) {
    }

    /** 访问 MySqlSelectIntoStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlSelectIntoStatement x) {
        return true;
    }

    /** 离开 MySqlSelectIntoStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlSelectIntoStatement x) {
    }

    /** 访问 MySqlWhenStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlWhenStatement x) {
        return true;
    }

    /** 离开 MySqlWhenStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlWhenStatement x) {
    }

    /** 访问 MySqlLeaveStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlLeaveStatement x) {
        return true;
    }

    /** 离开 MySqlLeaveStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlLeaveStatement x) {
    }

    /** 访问 MySqlIterateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlIterateStatement x) {
        return true;
    }

    /** 离开 MySqlIterateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlIterateStatement x) {
    }

    /** 访问 MySqlRepeatStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlRepeatStatement x) {
        return true;
    }

    /** 离开 MySqlRepeatStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlRepeatStatement x) {
    }

    /** 访问 MySqlCursorDeclareStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCursorDeclareStatement x) {
        return true;
    }

    /** 离开 MySqlCursorDeclareStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCursorDeclareStatement x) {
    }

    /** 访问 MySqlUpdateTableSource 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlUpdateTableSource x) {
        return true;
    }

    /** 离开 MySqlUpdateTableSource 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlUpdateTableSource x) {
    }

    /** 访问 MySqlAlterTableAlterColumn 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableAlterColumn x) {
        return true;
    }

    /** 离开 MySqlAlterTableAlterColumn 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableAlterColumn x) {
    }

    /** 访问 MySqlAlterTableForce 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableForce x) {
        return true;
    }

    /** 离开 MySqlAlterTableForce 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableForce x) {
    }

    /** 访问 MySqlAlterTableLock 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableLock x) {
        return true;
    }

    /** 离开 MySqlAlterTableLock 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableLock x) {
    }

    /** 访问 MySqlAlterTableAlgorithm 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableAlgorithm x) {
        return true;
    }

    /** 离开 MySqlAlterTableAlgorithm 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableAlgorithm x) {
    }

    /** 访问 MySqlAlterTableOrderBy 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableOrderBy x) {
        return true;
    }

    /** 离开 MySqlAlterTableOrderBy 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableOrderBy x) {
    }

    /** 访问 MySqlAlterTableValidation 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableValidation x) {
        return true;
    }

    /** 离开 MySqlAlterTableValidation 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableValidation x) {
    }

    /** 访问 MySqlSubPartitionByKey 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlSubPartitionByKey x) {
        return true;
    }

    /** 离开 MySqlSubPartitionByKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlSubPartitionByKey x) {
    }

    /** 访问 MySqlSubPartitionByList 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlSubPartitionByList x) {
        return true;
    }

    /** 离开 MySqlSubPartitionByList 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlSubPartitionByList x) {
    }

    /** 访问 MySqlDeclareHandlerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlDeclareHandlerStatement x) {
        return true;
    }

    /** 离开 MySqlDeclareHandlerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlDeclareHandlerStatement x) {
    }

    /** 访问 MySqlDeclareConditionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlDeclareConditionStatement x) {
        return true;
    }

    /** 离开 MySqlDeclareConditionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlDeclareConditionStatement x) {
    }

    /** 访问 MySqlFlushStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlFlushStatement x) {
        return true;
    }

    /** 离开 MySqlFlushStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlFlushStatement x) {
    }

    /** 访问 MySqlEventSchedule 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlEventSchedule x) {
        return true;
    }

    /** 离开 MySqlEventSchedule 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlEventSchedule x) {
    }

    /** 访问 MySqlCreateEventStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCreateEventStatement x) {
        return true;
    }

    /** 离开 MySqlCreateEventStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCreateEventStatement x) {
    }

    /** 访问 MySqlCreateAddLogFileGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCreateAddLogFileGroupStatement x) {
        return true;
    }

    /** 离开 MySqlCreateAddLogFileGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCreateAddLogFileGroupStatement x) {
    }

    /** 访问 MySqlCreateServerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCreateServerStatement x) {
        return true;
    }

    /** 离开 MySqlCreateServerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCreateServerStatement x) {
    }

    /** 访问 MySqlCreateTableSpaceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCreateTableSpaceStatement x) {
        return true;
    }

    /** 离开 MySqlCreateTableSpaceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCreateTableSpaceStatement x) {
    }

    /** 访问 MySqlAlterEventStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterEventStatement x) {
        return true;
    }

    /** 离开 MySqlAlterEventStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterEventStatement x) {
    }

    /** 访问 MySqlAlterLogFileGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterLogFileGroupStatement x) {
        return true;
    }

    /** 离开 MySqlAlterLogFileGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterLogFileGroupStatement x) {
    }

    /** 访问 MySqlAlterServerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterServerStatement x) {
        return true;
    }

    /** 离开 MySqlAlterServerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterServerStatement x) {
    }

    /** 访问 MySqlAlterTablespaceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTablespaceStatement x) {
        return true;
    }

    /** 离开 MySqlAlterTablespaceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTablespaceStatement x) {
    }

    /** 访问 MySqlChecksumTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlChecksumTableStatement x) {
        return true;
    }

    /** 离开 MySqlChecksumTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlChecksumTableStatement x) {
    }

    /** 访问 MySqlShowDatasourcesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowDatasourcesStatement x) {
        return true;
    }

    /** 离开 MySqlShowDatasourcesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowDatasourcesStatement x) {
    }

    /** 访问 MySqlShowNodeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowNodeStatement x) {
        return true;
    }

    /** 离开 MySqlShowNodeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowNodeStatement x) {
    }

    /** 访问 MySqlShowHelpStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowHelpStatement x) {
        return true;
    }

    /** 离开 MySqlShowHelpStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowHelpStatement x) {
    }

    /** 访问 MySqlFlashbackStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlFlashbackStatement x) {
        return true;
    }

    /** 离开 MySqlFlashbackStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlFlashbackStatement x) {
    }

    /** 访问 MySqlShowConfigStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowConfigStatement x) {
        return true;
    }

    /** 离开 MySqlShowConfigStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowConfigStatement x) {
    }

    /** 访问 MySqlShowPlanCacheStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowPlanCacheStatement x) {
        return true;
    }

    /** 离开 MySqlShowPlanCacheStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowPlanCacheStatement x) {
    }

    /** 访问 MySqlShowPhysicalProcesslistStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowPhysicalProcesslistStatement x) {
        return true;
    }

    /** 离开 MySqlShowPhysicalProcesslistStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowPhysicalProcesslistStatement x) {
    }

    /** 访问 MySqlRenameSequenceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlRenameSequenceStatement x) {
        return true;
    }

    /** 离开 MySqlRenameSequenceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlRenameSequenceStatement x) {
    }

    /** 访问 MySqlCheckTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlCheckTableStatement x) {
        return true;
    }

    /** 离开 MySqlCheckTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlCheckTableStatement x) {
    }

    /** 访问 MysqlCreateFullTextCharFilterStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlCreateFullTextCharFilterStatement x) {
        return true;
    }

    /** 离开 MysqlCreateFullTextCharFilterStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlCreateFullTextCharFilterStatement x) {
    }

    /** 访问 MysqlShowFullTextStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlShowFullTextStatement x) {
        return true;
    }

    /** 离开 MysqlShowFullTextStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlShowFullTextStatement x) {
    }

    /** 访问 MysqlShowCreateFullTextStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlShowCreateFullTextStatement x) {
        return true;
    }

    /** 离开 MysqlShowCreateFullTextStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlShowCreateFullTextStatement x) {
    }

    /** 访问 MysqlAlterFullTextStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlAlterFullTextStatement x) {
        return true;
    }

    /** 离开 MysqlAlterFullTextStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlAlterFullTextStatement x) {
    }

    /** 访问 MysqlDropFullTextStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlDropFullTextStatement x) {
        return true;
    }

    /** 离开 MysqlDropFullTextStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlDropFullTextStatement x) {
    }

    /** 访问 MysqlCreateFullTextTokenizerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlCreateFullTextTokenizerStatement x) {
        return true;
    }

    /** 离开 MysqlCreateFullTextTokenizerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlCreateFullTextTokenizerStatement x) {
    }

    /** 访问 MysqlCreateFullTextTokenFilterStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlCreateFullTextTokenFilterStatement x) {
        return true;
    }

    /** 离开 MysqlCreateFullTextTokenFilterStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlCreateFullTextTokenFilterStatement x) {
    }

    /** 访问 MysqlCreateFullTextAnalyzerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlCreateFullTextAnalyzerStatement x) {
        return true;
    }

    /** 离开 MysqlCreateFullTextAnalyzerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlCreateFullTextAnalyzerStatement x) {
    }

    /** 访问 MysqlCreateFullTextDictionaryStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlCreateFullTextDictionaryStatement x) {
        return true;
    }

    /** 离开 MysqlCreateFullTextDictionaryStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlCreateFullTextDictionaryStatement x) {
    }

    /** 访问 MySqlAlterTableAlterFullTextIndex 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlAlterTableAlterFullTextIndex x) {
        return true;
    }

    /** 离开 MySqlAlterTableAlterFullTextIndex 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlAlterTableAlterFullTextIndex x) {
    }

    /** 访问 MySqlExecuteForAdsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlExecuteForAdsStatement x) {
        return true;
    }

    /** 离开 MySqlExecuteForAdsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlExecuteForAdsStatement x) {
    }

    /** 访问 MySqlManageInstanceGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlManageInstanceGroupStatement x) {
        return true;
    }

    /** 离开 MySqlManageInstanceGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlManageInstanceGroupStatement x) {
    }

    /** 访问 MySqlRaftMemberChangeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlRaftMemberChangeStatement x) {
        return true;
    }

    /** 离开 MySqlRaftMemberChangeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlRaftMemberChangeStatement x) {
    }

    /** 访问 MySqlRaftLeaderTransferStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlRaftLeaderTransferStatement x) {
        return true;
    }

    /** 离开 MySqlRaftLeaderTransferStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlRaftLeaderTransferStatement x) {
    }

    /** 访问 MySqlMigrateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlMigrateStatement x) {
        return true;
    }

    /** 离开 MySqlMigrateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlMigrateStatement x) {
    }

    /** 访问 MySqlShowClusterNameStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowClusterNameStatement x) {
        return true;
    }

    /** 离开 MySqlShowClusterNameStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowClusterNameStatement x) {
    }

    /** 访问 MySqlShowJobStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowJobStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowJobStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowJobStatusStatement x) {
    }

    /** 访问 MySqlShowMigrateTaskStatusStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlShowMigrateTaskStatusStatement x) {
        return true;
    }

    /** 离开 MySqlShowMigrateTaskStatusStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlShowMigrateTaskStatusStatement x) {
    }

    /** 访问 MySqlSubPartitionByValue 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlSubPartitionByValue x) {
        return true;
    }

    /** 离开 MySqlSubPartitionByValue 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlSubPartitionByValue x) {
    }

    /** 访问 MySqlExtPartition 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlExtPartition x) {
        return true;
    }

    /** 离开 MySqlExtPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlExtPartition x) {
    }

    /** 访问 MySqlExtPartition.Item 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlExtPartition.Item x) {
        return true;
    }

    /** 离开 MySqlExtPartition.Item 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlExtPartition.Item x) {
    }

    /** 访问 MySqlJSONTableExpr 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlJSONTableExpr x) {
        return true;
    }

    /** 离开 MySqlJSONTableExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlJSONTableExpr x) {
    }

    /** 访问 MySqlJSONTableExpr.Column 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlJSONTableExpr.Column x) {
        return true;
    }

    /** 离开 MySqlJSONTableExpr.Column 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlJSONTableExpr.Column x) {
    }

    /** 访问 MysqlAlterTableAlterCheck 后允许节点继续遍历其子项。 */
    default boolean visit(MysqlAlterTableAlterCheck x) {
        return true;
    }

    /** 离开 MysqlAlterTableAlterCheck 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MysqlAlterTableAlterCheck x) {
    }

    /** 访问 MySqlXAStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlXAStatement x) {
        return true;
    }

    /** 离开 MySqlXAStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlXAStatement x) {
    }
    /** 访问 TidbSplitTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(TidbSplitTableStatement x) {
        return true;
    }

    /** 离开 TidbSplitTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(TidbSplitTableStatement x) {
    }

} //
