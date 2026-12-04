/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License") {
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
package com.alibaba.druid.sql.dialect.oracle.visitor;

import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleDataTypeIntervalDay;
import com.alibaba.druid.sql.dialect.oracle.ast.OracleDataTypeIntervalYear;
import com.alibaba.druid.sql.dialect.oracle.ast.clause.*;
import com.alibaba.druid.sql.dialect.oracle.ast.expr.*;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.*;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleMultiInsertStatement.ConditionalInsertClause;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleMultiInsertStatement.ConditionalInsertClauseItem;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleMultiInsertStatement.InsertIntoClause;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 oracle 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface OracleASTVisitor extends SQLASTVisitor {
    /** 离开 OracleAnalytic 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAnalytic x) {
    }

    /** 离开 OracleAnalyticWindowing 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAnalyticWindowing x) {
    }

    default void endVisit(OracleDeleteStatement x) {
        endVisit((SQLDeleteStatement) x);
    }

    /** 离开 OracleIntervalExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleIntervalExpr x) {
    }

    /** 离开 OracleOuterExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleOuterExpr x) {
    }

    /** 离开 OracleSelectJoin 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleSelectJoin x) {
    }

    /** 离开 OracleSelectRestriction.CheckOption 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleSelectRestriction.CheckOption x) {
    }

    /** 离开 OracleSelectRestriction.ReadOnly 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleSelectRestriction.ReadOnly x) {
    }

    /** 离开 OracleSelectSubqueryTableSource 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleSelectSubqueryTableSource x) {
    }

    /** 离开 OracleUpdateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleUpdateStatement x) {
    }

    /** 访问 OracleAnalytic 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAnalytic x) {
        return true;
    }

    /** 访问 OracleAnalyticWindowing 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAnalyticWindowing x) {
        return true;
    }

    /** 把 OracleDeleteStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OracleDeleteStatement x) {
        return visit((SQLDeleteStatement) x);
    }

    /** 访问 OracleIntervalExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleIntervalExpr x) {
        return true;
    }

    /** 访问 OracleOuterExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleOuterExpr x) {
        return true;
    }

    /** 访问 OracleSelectJoin 后允许节点继续遍历其子项。 */
    default boolean visit(OracleSelectJoin x) {
        return true;
    }

    /** 访问 OracleSelectRestriction.CheckOption 后允许节点继续遍历其子项。 */
    default boolean visit(OracleSelectRestriction.CheckOption x) {
        return true;
    }

    /** 访问 OracleSelectRestriction.ReadOnly 后允许节点继续遍历其子项。 */
    default boolean visit(OracleSelectRestriction.ReadOnly x) {
        return true;
    }

    /** 访问 OracleSelectSubqueryTableSource 后允许节点继续遍历其子项。 */
    default boolean visit(OracleSelectSubqueryTableSource x) {
        return true;
    }

    /** 把 OracleUpdateStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OracleUpdateStatement x) {
        return visit((SQLUpdateStatement) x);
    }

    /** 访问 SampleClause 后允许节点继续遍历其子项。 */
    default boolean visit(SampleClause x) {
        return true;
    }

    /** 离开 SampleClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SampleClause x) {
    }

    /** 访问 OracleSelectTableReference 后允许节点继续遍历其子项。 */
    default boolean visit(OracleSelectTableReference x) {
        return true;
    }

    /** 离开 OracleSelectTableReference 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleSelectTableReference x) {
    }

    /** 访问 PartitionExtensionClause 后允许节点继续遍历其子项。 */
    default boolean visit(PartitionExtensionClause x) {
        return true;
    }

    /** 离开 PartitionExtensionClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PartitionExtensionClause x) {
    }

    /** 访问 OracleWithSubqueryEntry 后允许节点继续遍历其子项。 */
    default boolean visit(OracleWithSubqueryEntry x) {
        return true;
    }

    /** 离开 OracleWithSubqueryEntry 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleWithSubqueryEntry x) {
    }

    /** 访问 SearchClause 后允许节点继续遍历其子项。 */
    default boolean visit(SearchClause x) {
        return true;
    }

    /** 离开 SearchClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SearchClause x) {
    }

    /** 访问 CycleClause 后允许节点继续遍历其子项。 */
    default boolean visit(CycleClause x) {
        return true;
    }

    /** 离开 CycleClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(CycleClause x) {
    }

    /** 访问 OracleBinaryFloatExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleBinaryFloatExpr x) {
        return true;
    }

    /** 离开 OracleBinaryFloatExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleBinaryFloatExpr x) {
    }

    /** 访问 OracleBinaryDoubleExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleBinaryDoubleExpr x) {
        return true;
    }

    /** 离开 OracleBinaryDoubleExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleBinaryDoubleExpr x) {
    }

    /** 访问 OracleCursorExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleCursorExpr x) {
        return true;
    }

    /** 离开 OracleCursorExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleCursorExpr x) {
    }

    /** 访问 OracleIsSetExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleIsSetExpr x) {
        return true;
    }

    /** 离开 OracleIsSetExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleIsSetExpr x) {
    }

    /** 访问 ModelClause.ReturnRowsClause 后允许节点继续遍历其子项。 */
    default boolean visit(ModelClause.ReturnRowsClause x) {
        return true;
    }

    /** 离开 ModelClause.ReturnRowsClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ModelClause.ReturnRowsClause x) {
    }

    /** 访问 ModelClause.MainModelClause 后允许节点继续遍历其子项。 */
    default boolean visit(ModelClause.MainModelClause x) {
        return true;
    }

    /** 离开 ModelClause.MainModelClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ModelClause.MainModelClause x) {
    }

    /** 访问 ModelClause.ModelColumnClause 后允许节点继续遍历其子项。 */
    default boolean visit(ModelClause.ModelColumnClause x) {
        return true;
    }

    /** 离开 ModelClause.ModelColumnClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ModelClause.ModelColumnClause x) {
    }

    /** 访问 ModelClause.QueryPartitionClause 后允许节点继续遍历其子项。 */
    default boolean visit(ModelClause.QueryPartitionClause x) {
        return true;
    }

    /** 离开 ModelClause.QueryPartitionClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ModelClause.QueryPartitionClause x) {
    }

    /** 访问 ModelClause.ModelColumn 后允许节点继续遍历其子项。 */
    default boolean visit(ModelClause.ModelColumn x) {
        return true;
    }

    /** 离开 ModelClause.ModelColumn 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ModelClause.ModelColumn x) {
    }

    /** 访问 ModelClause.ModelRulesClause 后允许节点继续遍历其子项。 */
    default boolean visit(ModelClause.ModelRulesClause x) {
        return true;
    }

    /** 离开 ModelClause.ModelRulesClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ModelClause.ModelRulesClause x) {
    }

    /** 访问 ModelClause.CellAssignmentItem 后允许节点继续遍历其子项。 */
    default boolean visit(ModelClause.CellAssignmentItem x) {
        return true;
    }

    /** 离开 ModelClause.CellAssignmentItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ModelClause.CellAssignmentItem x) {
    }

    /** 访问 ModelClause.CellAssignment 后允许节点继续遍历其子项。 */
    default boolean visit(ModelClause.CellAssignment x) {
        return true;
    }

    /** 离开 ModelClause.CellAssignment 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ModelClause.CellAssignment x) {
    }

    /** 访问 ModelClause 后允许节点继续遍历其子项。 */
    default boolean visit(ModelClause x) {
        return true;
    }

    /** 离开 ModelClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ModelClause x) {
    }

    /** 访问 OracleReturningClause 后允许节点继续遍历其子项。 */
    default boolean visit(OracleReturningClause x) {
        return true;
    }

    /** 离开 OracleReturningClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleReturningClause x) {
    }

    /** 把 OracleInsertStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OracleInsertStatement x) {
        return visit((SQLInsertStatement) x);
    }

    default void endVisit(OracleInsertStatement x) {
        endVisit((SQLInsertStatement) x);
    }

    /** 访问 InsertIntoClause 后允许节点继续遍历其子项。 */
    default boolean visit(InsertIntoClause x) {
        return true;
    }

    /** 离开 InsertIntoClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(InsertIntoClause x) {
    }

    /** 访问 OracleMultiInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleMultiInsertStatement x) {
        return true;
    }

    /** 离开 OracleMultiInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleMultiInsertStatement x) {
    }

    /** 访问 ConditionalInsertClause 后允许节点继续遍历其子项。 */
    default boolean visit(ConditionalInsertClause x) {
        return true;
    }

    /** 离开 ConditionalInsertClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ConditionalInsertClause x) {
    }

    /** 访问 ConditionalInsertClauseItem 后允许节点继续遍历其子项。 */
    default boolean visit(ConditionalInsertClauseItem x) {
        return true;
    }

    /** 离开 ConditionalInsertClauseItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ConditionalInsertClauseItem x) {
    }

    /** 把 OracleSelectQueryBlock 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OracleSelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

    default void endVisit(OracleSelectQueryBlock x) {
        endVisit((SQLSelectQueryBlock) x);
    }

    /** 访问 OracleLockTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleLockTableStatement x) {
        return true;
    }

    /** 离开 OracleLockTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleLockTableStatement x) {
    }

    /** 访问 OracleAlterSessionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterSessionStatement x) {
        return true;
    }

    /** 离开 OracleAlterSessionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterSessionStatement x) {
    }

    /** 访问 OracleDatetimeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleDatetimeExpr x) {
        return true;
    }

    /** 离开 OracleDatetimeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleDatetimeExpr x) {
    }

    /** 访问 OracleSysdateExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleSysdateExpr x) {
        return true;
    }

    /** 离开 OracleSysdateExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleSysdateExpr x) {
    }

    /** 访问 OracleArgumentExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleArgumentExpr x) {
        return true;
    }

    /** 离开 OracleArgumentExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleArgumentExpr x) {
    }

    /** 访问 OracleSetTransactionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleSetTransactionStatement x) {
        return true;
    }

    /** 离开 OracleSetTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleSetTransactionStatement x) {
    }

    /** 访问 OracleExplainStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleExplainStatement x) {
        return true;
    }

    /** 离开 OracleExplainStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleExplainStatement x) {
    }

    /** 访问 OracleAlterTableDropPartition 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableDropPartition x) {
        return true;
    }

    /** 离开 OracleAlterTableDropPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableDropPartition x) {
    }

    /** 访问 OracleAlterTableTruncatePartition 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableTruncatePartition x) {
        return true;
    }

    /** 离开 OracleAlterTableTruncatePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableTruncatePartition x) {
    }

    /** 访问 OracleAlterTableSplitPartition.TableSpaceItem 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableSplitPartition.TableSpaceItem x) {
        return true;
    }

    /** 离开 OracleAlterTableSplitPartition.TableSpaceItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableSplitPartition.TableSpaceItem x) {
    }

    /** 访问 OracleAlterTableSplitPartition.UpdateIndexesClause 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableSplitPartition.UpdateIndexesClause x) {
        return true;
    }

    /** 离开 OracleAlterTableSplitPartition.UpdateIndexesClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableSplitPartition.UpdateIndexesClause x) {
    }

    /** 访问 OracleAlterTableSplitPartition.NestedTablePartitionSpec 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableSplitPartition.NestedTablePartitionSpec x) {
        return true;
    }

    /** 离开 OracleAlterTableSplitPartition.NestedTablePartitionSpec 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableSplitPartition.NestedTablePartitionSpec x) {
    }

    /** 访问 OracleAlterTableSplitPartition 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableSplitPartition x) {
        return true;
    }

    /** 离开 OracleAlterTableSplitPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableSplitPartition x) {
    }

    /** 访问 OracleAlterTableModify 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableModify x) {
        return true;
    }

    /** 离开 OracleAlterTableModify 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableModify x) {
    }

    /** 把 OracleCreateIndexStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OracleCreateIndexStatement x) {
        return visit((SQLCreateIndexStatement) x);
    }

    default void endVisit(OracleCreateIndexStatement x) {
        endVisit((SQLCreateIndexStatement) x);
    }

    /** 访问 OracleForStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleForStatement x) {
        return true;
    }

    /** 离开 OracleForStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleForStatement x) {
    }

    /** 访问 OracleRangeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleRangeExpr x) {
        return true;
    }

    /** 离开 OracleRangeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleRangeExpr x) {
    }

    /** 访问 OraclePrimaryKey 后允许节点继续遍历其子项。 */
    default boolean visit(OraclePrimaryKey x) {
        return true;
    }

    /** 离开 OraclePrimaryKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OraclePrimaryKey x) {
    }

    /** 把 OracleCreateTableStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OracleCreateTableStatement x) {
        return visit((SQLCreateTableStatement) x);
    }

    default void endVisit(OracleCreateTableStatement x) {
        endVisit((SQLCreateTableStatement) x);
    }

    /** 访问 OracleStorageClause 后允许节点继续遍历其子项。 */
    default boolean visit(OracleStorageClause x) {
        return true;
    }

    /** 离开 OracleStorageClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleStorageClause x) {
    }

    /** 访问 OracleGotoStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleGotoStatement x) {
        return true;
    }

    /** 离开 OracleGotoStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleGotoStatement x) {
    }

    /** 访问 OracleLabelStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleLabelStatement x) {
        return true;
    }

    /** 离开 OracleLabelStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleLabelStatement x) {
    }

    /** 访问 OracleAlterTriggerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTriggerStatement x) {
        return true;
    }

    /** 离开 OracleAlterTriggerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTriggerStatement x) {
    }

    /** 访问 OracleAlterSynonymStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterSynonymStatement x) {
        return true;
    }

    /** 离开 OracleAlterSynonymStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterSynonymStatement x) {
    }

    /** 访问 OracleAlterViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterViewStatement x) {
        return true;
    }

    /** 离开 OracleAlterViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterViewStatement x) {
    }

    /** 访问 OracleAlterTableMoveTablespace 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableMoveTablespace x) {
        return true;
    }

    /** 离开 OracleAlterTableMoveTablespace 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableMoveTablespace x) {
    }

    /** 访问 OracleAlterTableRowMovement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableRowMovement x) {
        return true;
    }

    /** 离开 OracleAlterTableRowMovement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableRowMovement x) {
    }

    /** 访问 OracleAlterTableShrinkSpace 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTableShrinkSpace x) {
        return true;
    }

    /** 离开 OracleAlterTableShrinkSpace 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTableShrinkSpace x) {
    }

    /** 访问 OracleAlterSummaryStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterSummaryStatement x) {
        return true;
    }

    /** 离开 OracleAlterSummaryStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterSummaryStatement x) {
    }

    /** 访问 OracleFileSpecification 后允许节点继续遍历其子项。 */
    default boolean visit(OracleFileSpecification x) {
        return true;
    }

    /** 离开 OracleFileSpecification 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleFileSpecification x) {
    }

    /** 访问 OracleAlterTablespaceAddDataFile 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTablespaceAddDataFile x) {
        return true;
    }

    /** 离开 OracleAlterTablespaceAddDataFile 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTablespaceAddDataFile x) {
    }

    /** 访问 OracleAlterTablespaceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterTablespaceStatement x) {
        return true;
    }

    /** 离开 OracleAlterTablespaceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterTablespaceStatement x) {
    }

    /** 访问 OracleExitStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleExitStatement x) {
        return true;
    }

    /** 离开 OracleExitStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleExitStatement x) {
    }

    /** 访问 OracleContinueStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleContinueStatement x) {
        return true;
    }

    /** 离开 OracleContinueStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleContinueStatement x) {
    }

    /** 访问 OracleRaiseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleRaiseStatement x) {
        return true;
    }

    /** 离开 OracleRaiseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleRaiseStatement x) {
    }

    /** 访问 OracleCreateDatabaseDbLinkStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleCreateDatabaseDbLinkStatement x) {
        return true;
    }

    /** 离开 OracleCreateDatabaseDbLinkStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleCreateDatabaseDbLinkStatement x) {
    }

    /** 访问 OracleDropDbLinkStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleDropDbLinkStatement x) {
        return true;
    }

    /** 离开 OracleDropDbLinkStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleDropDbLinkStatement x) {
    }

    /** 访问 OracleDataTypeIntervalYear 后允许节点继续遍历其子项。 */
    default boolean visit(OracleDataTypeIntervalYear x) {
        return true;
    }

    /** 离开 OracleDataTypeIntervalYear 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleDataTypeIntervalYear x) {
    }

    /** 访问 OracleDataTypeIntervalDay 后允许节点继续遍历其子项。 */
    default boolean visit(OracleDataTypeIntervalDay x) {
        return true;
    }

    /** 离开 OracleDataTypeIntervalDay 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleDataTypeIntervalDay x) {
    }

    /** 访问 OracleUsingIndexClause 后允许节点继续遍历其子项。 */
    default boolean visit(OracleUsingIndexClause x) {
        return true;
    }

    /** 离开 OracleUsingIndexClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleUsingIndexClause x) {
    }

    /** 访问 OracleLobStorageClause 后允许节点继续遍历其子项。 */
    default boolean visit(OracleLobStorageClause x) {
        return true;
    }

    /** 离开 OracleLobStorageClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleLobStorageClause x) {
    }

    /** 把 OracleUnique 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OracleUnique x) {
        return visit((SQLUnique) x);
    }

    default void endVisit(OracleUnique x) {
        endVisit((SQLUnique) x);
    }

    /** 把 OracleForeignKey 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OracleForeignKey x) {
        return visit((SQLForeignKeyImpl) x);
    }

    default void endVisit(OracleForeignKey x) {
        endVisit((SQLForeignKeyImpl) x);
    }

    /** 把 OracleCheck 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OracleCheck x) {
        return visit((SQLCheck) x);
    }

    default void endVisit(OracleCheck x) {
        endVisit((SQLCheck) x);
    }

    /** 访问 OracleSupplementalIdKey 后允许节点继续遍历其子项。 */
    default boolean visit(OracleSupplementalIdKey x) {
        return true;
    }

    /** 离开 OracleSupplementalIdKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleSupplementalIdKey x) {
    }

    /** 访问 OracleSupplementalLogGrp 后允许节点继续遍历其子项。 */
    default boolean visit(OracleSupplementalLogGrp x) {
        return true;
    }

    /** 离开 OracleSupplementalLogGrp 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleSupplementalLogGrp x) {
    }

    /** 访问 OracleCreateTableStatement.Organization 后允许节点继续遍历其子项。 */
    default boolean visit(OracleCreateTableStatement.Organization x) {
        return true;
    }

    /** 离开 OracleCreateTableStatement.Organization 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleCreateTableStatement.Organization x) {
    }

    /** 访问 OracleCreateTableStatement.OIDIndex 后允许节点继续遍历其子项。 */
    default boolean visit(OracleCreateTableStatement.OIDIndex x) {
        return true;
    }

    /** 离开 OracleCreateTableStatement.OIDIndex 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleCreateTableStatement.OIDIndex x) {
    }

    /** 访问 OracleCreatePackageStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleCreatePackageStatement x) {
        return true;
    }

    /** 离开 OracleCreatePackageStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleCreatePackageStatement x) {
    }

    /** 访问 OracleExecuteImmediateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleExecuteImmediateStatement x) {
        return true;
    }

    /** 离开 OracleExecuteImmediateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleExecuteImmediateStatement x) {
    }

    /** 访问 OracleTreatExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleTreatExpr x) {
        return true;
    }

    /** 离开 OracleTreatExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleTreatExpr x) {
    }

    /** 访问 OracleCreateSynonymStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleCreateSynonymStatement x) {
        return true;
    }

    /** 离开 OracleCreateSynonymStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleCreateSynonymStatement x) {
    }

    /** 访问 OracleCreateTypeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleCreateTypeStatement x) {
        return true;
    }

    /** 离开 OracleCreateTypeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleCreateTypeStatement x) {
    }

    /** 访问 OraclePipeRowStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OraclePipeRowStatement x) {
        return true;
    }

    /** 离开 OraclePipeRowStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OraclePipeRowStatement x) {
    }

    /** 访问 OracleIsOfTypeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OracleIsOfTypeExpr x) {
        return true;
    }

    /** 离开 OracleIsOfTypeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleIsOfTypeExpr x) {
    }

    /** 访问 OracleRunStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleRunStatement x) {
        return true;
    }

    /** 离开 OracleRunStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleRunStatement x) {
    }

    /** 访问 OracleXmlColumnProperties 后允许节点继续遍历其子项。 */
    default boolean visit(OracleXmlColumnProperties x) {
        return true;
    }

    /** 离开 OracleXmlColumnProperties 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleXmlColumnProperties x) {
    }

    /** 访问 OracleXmlColumnProperties.OracleXMLTypeStorage 后允许节点继续遍历其子项。 */
    default boolean visit(OracleXmlColumnProperties.OracleXMLTypeStorage x) {
        return true;
    }

    /** 离开 OracleXmlColumnProperties.OracleXMLTypeStorage 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleXmlColumnProperties.OracleXMLTypeStorage x) {
    }

    /** 访问 OracleAlterPackageStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleAlterPackageStatement x) {
        return true;
    }

    /** 离开 OracleAlterPackageStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleAlterPackageStatement x) {
    }

    /** 访问 OracleDropPackageStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleDropPackageStatement x) {
        return true;
    }

    /** 离开 OracleDropPackageStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleDropPackageStatement x) {
    }

    /** 访问 OracleCreateTableSpaceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OracleCreateTableSpaceStatement x) {
        return true;
    }

    /** 离开 OracleCreateTableSpaceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OracleCreateTableSpaceStatement x) {
    }
}
