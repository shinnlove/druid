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
package com.alibaba.druid.sql.dialect.postgresql.visitor;

import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.postgresql.ast.expr.*;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 postgresql 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface PGASTVisitor extends SQLASTVisitor {
    default void endVisit(PGSelectQueryBlock x) {
        endVisit((SQLSelectQueryBlock) x);
    }

    /** 把 PGSelectQueryBlock 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(PGSelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

    /** 离开 PGSelectQueryBlock.FetchClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGSelectQueryBlock.FetchClause x) {
    }

    /** 访问 PGSelectQueryBlock.FetchClause 后允许节点继续遍历其子项。 */
    default boolean visit(PGSelectQueryBlock.FetchClause x) {
        return true;
    }

    /** 离开 PGSelectQueryBlock.ForClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGSelectQueryBlock.ForClause x) {
    }

    /** 访问 PGSelectQueryBlock.ForClause 后允许节点继续遍历其子项。 */
    default boolean visit(PGSelectQueryBlock.ForClause x) {
        return true;
    }

    /** 离开 PGDeleteStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGDeleteStatement x) {
    }

    /** 访问 PGDeleteStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGDeleteStatement x) {
        return true;
    }

    /** 离开 PGInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGInsertStatement x) {
    }

    /** 访问 PGInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGInsertStatement x) {
        return true;
    }

    default void endVisit(PGSelectStatement x) {
        endVisit((SQLSelectStatement) x);
    }

    /** 把 PGSelectStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(PGSelectStatement x) {
        return visit((SQLSelectStatement) x);
    }

    /** 离开 PGUpdateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGUpdateStatement x) {
    }

    /** 访问 PGUpdateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGUpdateStatement x) {
        return true;
    }

    /** 离开 PGFunctionTableSource 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGFunctionTableSource x) {
    }

    /** 访问 PGFunctionTableSource 后允许节点继续遍历其子项。 */
    default boolean visit(PGFunctionTableSource x) {
        return true;
    }

    /** 离开 PGTypeCastExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGTypeCastExpr x) {
    }

    /** 访问 PGTypeCastExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGTypeCastExpr x) {
        return true;
    }

    /** 离开 PGExtractExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGExtractExpr x) {
    }

    /** 访问 PGExtractExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGExtractExpr x) {
        return true;
    }

    /** 离开 PGBoxExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGBoxExpr x) {
    }

    /** 访问 PGBoxExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGBoxExpr x) {
        return true;
    }

    /** 离开 PGAttrExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGAttrExpr x) {
    }

    /** 访问 PGAttrExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGAttrExpr x) {
        return true;
    }

    /** 离开 PGPointExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGPointExpr x) {
    }

    /** 访问 PGPointExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGPointExpr x) {
        return true;
    }

    /** 离开 PGMacAddrExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGMacAddrExpr x) {
    }

    /** 访问 PGMacAddrExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGMacAddrExpr x) {
        return true;
    }

    /** 离开 PGInetExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGInetExpr x) {
    }

    /** 访问 PGInetExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGInetExpr x) {
        return true;
    }

    /** 离开 PGCidrExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGCidrExpr x) {
    }

    /** 访问 PGCidrExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGCidrExpr x) {
        return true;
    }

    /** 离开 PGPolygonExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGPolygonExpr x) {
    }

    /** 访问 PGPolygonExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGPolygonExpr x) {
        return true;
    }

    /** 离开 PGCircleExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGCircleExpr x) {
    }

    /** 访问 PGCircleExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGCircleExpr x) {
        return true;
    }

    /** 离开 PGLineSegmentsExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGLineSegmentsExpr x) {
    }

    /** 访问 PGLineSegmentsExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PGLineSegmentsExpr x) {
        return true;
    }

    /** 离开 PGShowStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGShowStatement x) {
    }

    /** 访问 PGShowStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGShowStatement x) {
        return true;
    }

    /** 离开 PGStartTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGStartTransactionStatement x) {
    }

    /** 访问 PGStartTransactionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGStartTransactionStatement x) {
        return true;
    }

    /** 离开 PGDoStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGDoStatement x) {
    }

    /** 访问 PGDoStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGDoStatement x) {
        return true;
    }
    /** 离开 PGEndTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGEndTransactionStatement x) {
    }
    /** 访问 PGEndTransactionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGEndTransactionStatement x) {
        return true;
    }

    /** 离开 PGConnectToStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGConnectToStatement x) {
    }

    /** 访问 PGConnectToStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGConnectToStatement x) {
        return true;
    }

    /** 离开 PGCreateSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGCreateSchemaStatement x) {
    }

    /** 访问 PGCreateSchemaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGCreateSchemaStatement x) {
        return true;
    }

    /** 离开 PGDropSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGDropSchemaStatement x) {
    }

    /** 访问 PGDropDatabaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGDropDatabaseStatement x) {
        return true;
    }

    /** 离开 PGDropDatabaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGDropDatabaseStatement x) {
    }

    /** 访问 PGDropSchemaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGDropSchemaStatement x) {
        return true;
    }

    /** 离开 PGAlterSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGAlterSchemaStatement x) {
    }

    /** 访问 PGAlterSchemaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGAlterSchemaStatement x) {
        return true;
    }

    default void endVisit(PGCharExpr x) {
        endVisit((SQLCharExpr) x);
    }

    /** 把 PGCharExpr 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(PGCharExpr x) {
        return visit((SQLCharExpr) x);
    }

    /** 离开 PGAnalyzeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGAnalyzeStatement x) {
    }

    /** 访问 PGAnalyzeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGAnalyzeStatement x) {
        return true;
    }

    /** 离开 PGVacuumStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGVacuumStatement x) {
    }

    /** 访问 PGVacuumStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGVacuumStatement x) {
        return true;
    }

    /** 访问 PGCreateDatabaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGCreateDatabaseStatement x) {
        return true;
    }

    /** 离开 PGCreateDatabaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGCreateDatabaseStatement x) {
    }

    /** 离开 PGAlterDatabaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGAlterDatabaseStatement x) {
    }

    /** 访问 PGAlterDatabaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGAlterDatabaseStatement x) {
        return true;
    }

    /** 访问 PGCreateExtensionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGCreateExtensionStatement x) {
        return true;
    }

    /** 离开 PGCreateExtensionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGCreateExtensionStatement x) {
    }

    /** 访问 PGCopyStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PGCopyStatement x) {
        return true;
    }

    /** 离开 PGCopyStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PGCopyStatement x) {
    }

}
