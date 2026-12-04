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
package com.alibaba.druid.sql.dialect.odps.visitor;

import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLGrantStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.dialect.odps.ast.*;

/** 接收 odps 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface OdpsASTVisitor extends HiveASTVisitor {
    default void endVisit(OdpsCreateTableStatement x) {
        endVisit((SQLCreateTableStatement) x);
    }

    /** 把 OdpsCreateTableStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OdpsCreateTableStatement x) {
        return visit((SQLCreateTableStatement) x);
    }

    /** 离开 OdpsUDTFSQLSelectItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsUDTFSQLSelectItem x) {
    }

    /** 访问 OdpsUDTFSQLSelectItem 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsUDTFSQLSelectItem x) {
        return true;
    }

    /** 离开 OdpsSetLabelStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsSetLabelStatement x) {
    }

    /** 访问 OdpsSetLabelStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsSetLabelStatement x) {
        return true;
    }

    default void endVisit(OdpsSelectQueryBlock x) {
        endVisit((SQLSelectQueryBlock) x);
    }

    /** 把 OdpsSelectQueryBlock 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OdpsSelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

    /** 离开 OdpsAddStatisticStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsAddStatisticStatement x) {
    }

    /** 访问 OdpsAddStatisticStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsAddStatisticStatement x) {
        return true;
    }

    /** 离开 OdpsRemoveStatisticStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsRemoveStatisticStatement x) {
    }

    /** 访问 OdpsRemoveStatisticStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsRemoveStatisticStatement x) {
        return true;
    }

    /** 离开 OdpsStatisticClause.TableCount 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsStatisticClause.TableCount x) {
    }

    /** 访问 OdpsStatisticClause.TableCount 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsStatisticClause.TableCount x) {
        return true;
    }

    /** 离开 OdpsStatisticClause.ExpressionCondition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsStatisticClause.ExpressionCondition x) {
    }

    /** 访问 OdpsStatisticClause.ExpressionCondition 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsStatisticClause.ExpressionCondition x) {
        return true;
    }

    /** 离开 OdpsStatisticClause.NullValue 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsStatisticClause.NullValue x) {
    }

    /** 访问 OdpsStatisticClause.NullValue 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsStatisticClause.NullValue x) {
        return true;
    }

    /** 离开 OdpsStatisticClause.DistinctValue 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsStatisticClause.DistinctValue x) {
    }

    /** 访问 OdpsStatisticClause.DistinctValue 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsStatisticClause.DistinctValue x) {
        return true;
    }

    /** 离开 OdpsStatisticClause.ColumnSum 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsStatisticClause.ColumnSum x) {
    }

    /** 访问 OdpsStatisticClause.ColumnSum 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsStatisticClause.ColumnSum x) {
        return true;
    }

    /** 离开 OdpsStatisticClause.ColumnMax 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsStatisticClause.ColumnMax x) {
    }

    /** 访问 OdpsStatisticClause.ColumnMax 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsStatisticClause.ColumnMax x) {
        return true;
    }

    /** 离开 OdpsStatisticClause.ColumnMin 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsStatisticClause.ColumnMin x) {
    }

    /** 访问 OdpsStatisticClause.ColumnMin 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsStatisticClause.ColumnMin x) {
        return true;
    }

    /** 离开 OdpsReadStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsReadStatement x) {
    }

    /** 访问 OdpsReadStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsReadStatement x) {
        return true;
    }

    /** 离开 OdpsShowGrantsStmt 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsShowGrantsStmt x) {
    }

    /** 访问 OdpsShowGrantsStmt 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsShowGrantsStmt x) {
        return true;
    }

    /** 离开 OdpsShowChangelogsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsShowChangelogsStatement x) {
    }

    /** 访问 OdpsShowChangelogsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsShowChangelogsStatement x) {
        return true;
    }

    /** 离开 OdpsListStmt 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsListStmt x) {
    }

    /** 访问 OdpsListStmt 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsListStmt x) {
        return true;
    }

    default void endVisit(OdpsGrantStmt x) {
        endVisit((SQLGrantStatement) x);
    }

    /** 把 OdpsGrantStmt 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OdpsGrantStmt x) {
        return visit((SQLGrantStatement) x);
    }

    /** 访问 OdpsAddTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsAddTableStatement x) {
        return true;
    }

    /** 离开 OdpsAddTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsAddTableStatement x) {
    }

    /** 访问 OdpsAddFileStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsAddFileStatement x) {
        return true;
    }

    /** 离开 OdpsAddFileStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsAddFileStatement x) {
    }

    /** 访问 OdpsAddUserStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsAddUserStatement x) {
        return true;
    }

    /** 离开 OdpsAddUserStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsAddUserStatement x) {
    }

    /** 访问 OdpsRemoveUserStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsRemoveUserStatement x) {
        return true;
    }

    /** 离开 OdpsRemoveUserStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsRemoveUserStatement x) {
    }

    /** 访问 OdpsAlterTableSetChangeLogs 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsAlterTableSetChangeLogs x) {
        return true;
    }

    /** 离开 OdpsAlterTableSetChangeLogs 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsAlterTableSetChangeLogs x) {
    }

    /** 访问 OdpsAlterTableChangeOwner 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsAlterTableChangeOwner x) {
        return true;
    }

    /** 离开 OdpsAlterTableChangeOwner 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsAlterTableChangeOwner x) {
    }

    /** 访问 OdpsCountStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsCountStatement x) {
        return true;
    }

    /** 离开 OdpsCountStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsCountStatement x) {
    }

    /** 访问 OdpsQueryAliasStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsQueryAliasStatement x) {
        return true;
    }

    /** 离开 OdpsQueryAliasStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsQueryAliasStatement x) {
    }

    /** 访问 OdpsTransformExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsTransformExpr x) {
        return true;
    }

    /** 离开 OdpsTransformExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsTransformExpr x) {
    }

    /** 访问 OdpsExstoreStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsExstoreStatement x) {
        return true;
    }

    /** 离开 OdpsExstoreStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsExstoreStatement x) {
    }

    /** 访问 OdpsNewExpr 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsNewExpr x) {
        return true;
    }

    /** 离开 OdpsNewExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsNewExpr x) {
    }

    /** 访问 OdpsInstallPackageStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsInstallPackageStatement x) {
        return true;
    }

    /** 离开 OdpsInstallPackageStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsInstallPackageStatement x) {
    }

    /** 访问 OdpsDeclareVariableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsDeclareVariableStatement x) {
        return true;
    }

    /** 离开 OdpsDeclareVariableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsDeclareVariableStatement x) {
    }

    /** 访问 OdpsAddAccountProviderStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsAddAccountProviderStatement x) {
        return true;
    }

    /** 离开 OdpsAddAccountProviderStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsAddAccountProviderStatement x) {
    }

    /** 访问 OdpsUnloadStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsUnloadStatement x) {
        return true;
    }

    /** 离开 OdpsUnloadStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsUnloadStatement x) {
    }

    /** 访问 OdpsAlterTableSetFileFormat 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsAlterTableSetFileFormat x) {
        return true;
    }

    /** 离开 OdpsAlterTableSetFileFormat 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsAlterTableSetFileFormat x) {
    }

    /** 访问 OdpsRestoreStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsRestoreStatement x) {
        return true;
    }

    /** 离开 OdpsRestoreStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsRestoreStatement x) {
    }

    /** 访问 OdpsUndoTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsUndoTableStatement x) {
        return true;
    }

    /** 离开 OdpsUndoTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsUndoTableStatement x) {
    }

    /** 访问 OdpsPAIStmt 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsPAIStmt x) {
        return true;
    }

    /** 离开 OdpsPAIStmt 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsPAIStmt x) {
    }

    /** 访问 OdpsCopyStmt 后允许节点继续遍历其子项。 */
    default boolean visit(OdpsCopyStmt x) {
        return true;
    }

    /** 离开 OdpsCopyStmt 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OdpsCopyStmt x) {
    }

}
