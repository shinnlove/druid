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
package com.alibaba.druid.sql.visitor;

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.bigquery.visitor.BigQueryVisitor;
import com.alibaba.druid.sql.dialect.hive.ast.HiveInputOutputFormat;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlKillStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.SQLAlterResourceGroupStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.SQLCreateResourceGroupStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.SQLListResourceGroupStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.dialect.starrocks.ast.StarRocksIndexDefinition;
import com.alibaba.druid.sql.dialect.starrocks.ast.statement.StarRocksCreateResourceStatement;
import com.alibaba.druid.sql.template.SQLSelectQueryTemplate;

import java.util.function.Consumer;
import java.util.function.Predicate;

/** 语法节点访问契约。visit 决定是否自动进入子树，endVisit 接收当前节点遍历结束事件。 */
public interface SQLASTVisitor {
    /** 离开 SQLAllColumnExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAllColumnExpr x) {
    }

    /** 离开 SQLBetweenExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBetweenExpr x) {
    }

    /** 离开 SQLBinaryOpExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBinaryOpExpr x) {
    }

    /** 离开 SQLCaseExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCaseExpr x) {
    }

    /** 离开 SQLCaseExpr.Item 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCaseExpr.Item x) {
    }

    /** 离开 SQLCaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCaseStatement x) {
    }

    /** 离开 SQLCaseStatement.Item 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCaseStatement.Item x) {
    }

    /** 离开 SQLCharExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCharExpr x) {
    }

    /** 离开 SQLIdentifierExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLIdentifierExpr x) {
    }

    /** 离开 SQLInListExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLInListExpr x) {
    }

    /** 离开 SQLIntegerExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLIntegerExpr x) {
    }

    /** 离开 SQLSmallIntExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSmallIntExpr x) {
    }

    /** 离开 SQLBigIntExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBigIntExpr x) {
    }

    /** 离开 SQLTinyIntExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTinyIntExpr x) {
    }

    /** 离开 SQLExistsExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExistsExpr x) {
    }

    /** 离开 SQLNCharExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLNCharExpr x) {
    }

    /** 离开 SQLNotExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLNotExpr x) {
    }

    /** 离开 SQLNullExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLNullExpr x) {
    }

    /** 离开 SQLNumberExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLNumberExpr x) {
    }

    /** 离开 SQLRealExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRealExpr x) {
    }

    /** 离开 SQLPropertyExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPropertyExpr x) {
    }

    /** 离开 SQLSelectGroupByClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSelectGroupByClause x) {
    }

    /** 离开 SQLSelectItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSelectItem x) {
    }

    /** 离开 SQLSelectStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSelectStatement x) {
    }

    default void postVisit(SQLObject x) {
    }

    default void preVisit(SQLObject x) {
    }

    /**
     * 本方法向 visit 等本类调用点返回 boolean。
     *
     * Compatibility-first default entry for table-source visit paths.
     * Specific table-source visit methods delegate here unless overridden.
     */
    default boolean visitTableSource(SQLTableSource x) {
        return true;
    }

    /**
     * Compatibility-first default exit for table-source visit paths.
     * Specific table-source endVisit methods delegate here unless overridden.
     */
    default void endVisitTableSource(SQLTableSource x) {
    }

    /** 访问 SQLAllColumnExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAllColumnExpr x) {
        return true;
    }

    /** 处理 SQLTableSourceImpl 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLTableSourceImpl x) {
        return visitTableSource(x);
    }

    default void endVisit(SQLTableSourceImpl x) {
        endVisitTableSource(x);
    }
    /** 访问 SQLBetweenExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBetweenExpr x) {
        return true;
    }

    /** 访问 SQLBinaryOpExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBinaryOpExpr x) {
        return true;
    }

    /** 访问 SQLCaseExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCaseExpr x) {
        return true;
    }

    /** 访问 SQLCaseExpr.Item 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCaseExpr.Item x) {
        return true;
    }

    /** 访问 SQLCaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCaseStatement x) {
        return true;
    }

    /** 访问 SQLCaseStatement.Item 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCaseStatement.Item x) {
        return true;
    }

    /** 访问 SQLCastExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCastExpr x) {
        return true;
    }

    /** 访问 SQLCharExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCharExpr x) {
        return true;
    }

    /** 访问 SQLExistsExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExistsExpr x) {
        return true;
    }

    /** 访问 SQLIdentifierExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLIdentifierExpr x) {
        return true;
    }

    /** 访问 SQLInListExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLInListExpr x) {
        return true;
    }

    /** 访问 SQLIntegerExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLIntegerExpr x) {
        return true;
    }

    /** 访问 SQLSmallIntExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSmallIntExpr x) {
        return true;
    }

    /** 访问 SQLBigIntExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBigIntExpr x) {
        return true;
    }

    /** 访问 SQLTinyIntExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTinyIntExpr x) {
        return true;
    }

    /** 访问 SQLNCharExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLNCharExpr x) {
        return true;
    }

    /** 访问 SQLNotExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLNotExpr x) {
        return true;
    }

    /** 访问 SQLNullExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLNullExpr x) {
        return true;
    }

    /** 访问 SQLNumberExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLNumberExpr x) {
        return true;
    }

    /** 访问 SQLRealExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRealExpr x) {
        return true;
    }

    /** 访问 SQLPropertyExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPropertyExpr x) {
        return true;
    }

    /** 访问 SQLSelectGroupByClause 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSelectGroupByClause x) {
        return true;
    }

    /** 访问 SQLSelectItem 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSelectItem x) {
        return true;
    }

    /** 访问 SQLStructExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLStructExpr x) {
        return true;
    }

    /** 离开 SQLStructExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLStructExpr x) {
    }

    /** 访问 SQLAliasedExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAliasedExpr x) {
        return true;
    }

    /** 离开 SQLAliasedExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAliasedExpr x) {
    }

    /** 离开 SQLCastExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCastExpr x) {
    }

    /** 访问 SQLSelectStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSelectStatement x) {
        return true;
    }

    /** 离开 SQLAggregateExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAggregateExpr x) {
    }

    /** 访问 SQLAggregateExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAggregateExpr x) {
        return true;
    }

    /** 访问 SQLVariantRefExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLVariantRefExpr x) {
        return true;
    }

    /** 离开 SQLVariantRefExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLVariantRefExpr x) {
    }

    /** 访问 SQLQueryExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLQueryExpr x) {
        return true;
    }

    /** 离开 SQLQueryExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLQueryExpr x) {
    }

    /** 访问 SQLUnaryExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLUnaryExpr x) {
        return true;
    }

    /** 离开 SQLUnaryExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLUnaryExpr x) {
    }

    /** 访问 SQLHexExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLHexExpr x) {
        return true;
    }

    /** 离开 SQLHexExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLHexExpr x) {
    }

    /** 访问 SQLSelect 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSelect x) {
        return true;
    }

    /** 离开 SQLSelect 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSelect select) {
    }

    /** 访问 SQLSelectQueryBlock 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSelectQueryBlock x) {
        return true;
    }

    /** 离开 SQLSelectQueryBlock 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSelectQueryBlock x) {
    }

    /** 处理 SQLExprTableSource 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLExprTableSource x) {
        return visitTableSource(x);
    }

    default void endVisit(SQLExprTableSource x) {
        endVisitTableSource(x);
    }

    /** 访问 SQLOrderBy 后允许节点继续遍历其子项。 */
    default boolean visit(SQLOrderBy x) {
        return true;
    }

    /** 离开 SQLOrderBy 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLOrderBy x) {
    }

    /** 访问 SQLZOrderBy 后允许节点继续遍历其子项。 */
    default boolean visit(SQLZOrderBy x) {
        return true;
    }

    /** 离开 SQLZOrderBy 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLZOrderBy x) {
    }

    /** 访问 SQLSelectOrderByItem 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSelectOrderByItem x) {
        return true;
    }

    /** 离开 SQLSelectOrderByItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSelectOrderByItem x) {
    }

    /** 访问 SQLDropTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropTableStatement x) {
        return true;
    }

    /** 离开 SQLDropTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropTableStatement x) {
    }

    /** 访问 SQLCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateTableStatement x) {
        return true;
    }

    /** 离开 SQLCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateTableStatement x) {
    }

    /** 访问 SQLColumnDefinition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLColumnDefinition x) {
        return true;
    }

    /** 离开 SQLColumnDefinition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLColumnDefinition x) {
    }

    /** 访问 SQLColumnDefinition.Identity 后允许节点继续遍历其子项。 */
    default boolean visit(SQLColumnDefinition.Identity x) {
        return true;
    }

    /** 离开 SQLColumnDefinition.Identity 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLColumnDefinition.Identity x) {
    }

    /** 访问 SQLDataType 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDataType x) {
        return true;
    }

    /** 离开 SQLDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDataType x) {
    }

    /** 访问 SQLCharacterDataType 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCharacterDataType x) {
        return true;
    }

    /** 离开 SQLCharacterDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCharacterDataType x) {
    }

    /** 访问 SQLDeleteStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDeleteStatement x) {
        return true;
    }

    /** 离开 SQLDeleteStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDeleteStatement x) {
    }

    /** 访问 SQLCurrentOfCursorExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCurrentOfCursorExpr x) {
        return true;
    }

    /** 离开 SQLCurrentOfCursorExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCurrentOfCursorExpr x) {
    }

    /** 访问 SQLInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLInsertStatement x) {
        return true;
    }

    /** 离开 SQLInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLInsertStatement x) {
    }

    /** 访问 SQLInsertStatement.ValuesClause 后允许节点继续遍历其子项。 */
    default boolean visit(SQLInsertStatement.ValuesClause x) {
        return true;
    }

    /** 离开 SQLInsertStatement.ValuesClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLInsertStatement.ValuesClause x) {
    }

    /** 访问 SQLUpdateSetItem 后允许节点继续遍历其子项。 */
    default boolean visit(SQLUpdateSetItem x) {
        return true;
    }

    /** 离开 SQLUpdateSetItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLUpdateSetItem x) {
    }

    /** 访问 SQLUpdateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLUpdateStatement x) {
        return true;
    }

    /** 离开 SQLUpdateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLUpdateStatement x) {
    }

    /** 访问 SQLGetDiagnosticsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLGetDiagnosticsStatement x) {
        return true;
    }

    /** 离开 SQLGetDiagnosticsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLGetDiagnosticsStatement x) {
    }

    /** 访问 SQLCreateViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateViewStatement x) {
        return true;
    }

    /** 离开 SQLCreateViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateViewStatement x) {
    }

    /** 访问 SQLCreateViewStatement.Column 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateViewStatement.Column x) {
        return true;
    }

    /** 离开 SQLCreateViewStatement.Column 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateViewStatement.Column x) {
    }

    /** 访问 SQLNotNullConstraint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLNotNullConstraint x) {
        return true;
    }

    /** 离开 SQLNotNullConstraint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLNotNullConstraint x) {
    }

    /** 离开 SQLMethodInvokeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLMethodInvokeExpr x) {
    }

    /** 访问 SQLMethodInvokeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLMethodInvokeExpr x) {
        return true;
    }

    /** 离开 SQLUnionQuery 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLUnionQuery x) {
    }

    /** 访问 SQLUnionQuery 后允许节点继续遍历其子项。 */
    default boolean visit(SQLUnionQuery x) {
        return true;
    }

    /** 离开 SQLSetStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSetStatement x) {
    }

    /** 访问 SQLSetStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSetStatement x) {
        return true;
    }

    /** 离开 SQLAssignItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAssignItem x) {
    }

    /** 访问 SQLAssignItem 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAssignItem x) {
        return true;
    }

    /** 离开 SQLCallStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCallStatement x) {
    }

    /** 访问 SQLCallStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCallStatement x) {
        return true;
    }

    default void endVisit(SQLJoinTableSource x) {
        endVisitTableSource(x);
    }

    /** 处理 SQLJoinTableSource 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLJoinTableSource x) {
        return visitTableSource(x);
    }

    /** 离开 SQLJoinTableSource.UDJ 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLJoinTableSource.UDJ x) {
    }

    /** 访问 SQLJoinTableSource.UDJ 后允许节点继续遍历其子项。 */
    default boolean visit(SQLJoinTableSource.UDJ x) {
        return true;
    }

    /** 离开 SQLSomeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSomeExpr x) {
    }

    /** 访问 SQLSomeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSomeExpr x) {
        return true;
    }

    /** 离开 SQLAnyExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAnyExpr x) {
    }

    /** 访问 SQLAnyExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAnyExpr x) {
        return true;
    }

    /** 离开 SQLAllExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAllExpr x) {
    }

    /** 访问 SQLAllExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAllExpr x) {
        return true;
    }

    /** 离开 SQLInSubQueryExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLInSubQueryExpr x) {
    }

    /** 访问 SQLInSubQueryExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLInSubQueryExpr x) {
        return true;
    }

    /** 离开 SQLListExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLListExpr x) {
    }

    /** 访问 SQLListExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLListExpr x) {
        return true;
    }

    default void endVisit(SQLSubqueryTableSource x) {
        endVisitTableSource(x);
    }

    /** 处理 SQLSubqueryTableSource 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLSubqueryTableSource x) {
        return visitTableSource(x);
    }

    /** 离开 SQLTruncateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTruncateStatement x) {
    }

    /** 访问 SQLTruncateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTruncateStatement x) {
        return true;
    }

    /** 离开 SQLDefaultExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDefaultExpr x) {
    }

    /** 访问 SQLDefaultExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDefaultExpr x) {
        return true;
    }

    /** 离开 SQLCommentStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCommentStatement x) {
    }

    /** 访问 SQLCommentStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCommentStatement x) {
        return true;
    }

    /** 离开 SQLBeginStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBeginStatement x) {
    }

    /** 访问 SQLBeginStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBeginStatement x) {
        return true;
    }

    /** 离开 SQLUseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLUseStatement x) {
    }

    /** 访问 SQLUseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLUseStatement x) {
        return true;
    }

    /** 访问 SQLAlterTableAddColumn 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAddColumn x) {
        return true;
    }

    /** 离开 SQLAlterTableAddColumn 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAddColumn x) {
    }

    /** 访问 SQLAlterTableDeleteByCondition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDeleteByCondition x) {
        return true;
    }

    /** 离开 SQLAlterTableDeleteByCondition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDeleteByCondition x) {
    }

    /** 访问 SQLAlterTableModifyClusteredBy 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableModifyClusteredBy x) {
        return true;
    }

    /** 离开 SQLAlterTableModifyClusteredBy 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableModifyClusteredBy x) {
    }

    /** 访问 SQLAlterTableDropColumnItem 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropColumnItem x) {
        return true;
    }

    /** 离开 SQLAlterTableDropColumnItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropColumnItem x) {
    }

    /** 访问 SQLAlterTableDropIndex 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropIndex x) {
        return true;
    }

    /** 离开 SQLAlterTableDropIndex 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropIndex x) {
    }

    /** 访问 SQLAlterTableGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableGroupStatement x) {
        return true;
    }

    /** 离开 SQLAlterTableGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableGroupStatement x) {
    }

    /** 访问 SQLAlterSystemSetConfigStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterSystemSetConfigStatement x) {
        return true;
    }

    /** 离开 SQLAlterSystemSetConfigStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterSystemSetConfigStatement x) {
    }

    /** 访问 SQLAlterSystemGetConfigStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterSystemGetConfigStatement x) {
        return true;
    }

    /** 离开 SQLAlterSystemGetConfigStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterSystemGetConfigStatement x) {
    }

    /** 访问 SQLDropIndexStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropIndexStatement x) {
        return true;
    }

    /** 离开 SQLDropIndexStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropIndexStatement x) {
    }

    /** 访问 SQLDropViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropViewStatement x) {
        return true;
    }

    /** 离开 SQLDropViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropViewStatement x) {
    }

    /** 访问 SQLSavePointStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSavePointStatement x) {
        return true;
    }

    /** 离开 SQLSavePointStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSavePointStatement x) {
    }

    /** 访问 SQLRollbackStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRollbackStatement x) {
        return true;
    }

    /** 离开 SQLRollbackStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRollbackStatement x) {
    }

    /** 访问 SQLReleaseSavePointStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLReleaseSavePointStatement x) {
        return true;
    }

    /** 离开 SQLReleaseSavePointStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLReleaseSavePointStatement x) {
    }

    /** 离开 SQLCommentHint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCommentHint x) {
    }

    /** 访问 SQLCommentHint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCommentHint x) {
        return true;
    }

    /** 离开 SQLCreateDatabaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateDatabaseStatement x) {
    }

    /** 访问 SQLCreateDatabaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateDatabaseStatement x) {
        return true;
    }

    /** 离开 SQLOver 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLOver x) {
    }

    /** 访问 SQLOver 后允许节点继续遍历其子项。 */
    default boolean visit(SQLOver x) {
        return true;
    }

    /** 离开 SQLKeep 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLKeep x) {
    }

    /** 访问 SQLKeep 后允许节点继续遍历其子项。 */
    default boolean visit(SQLKeep x) {
        return true;
    }

    /** 离开 SQLColumnPrimaryKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLColumnPrimaryKey x) {
    }

    /** 访问 SQLColumnPrimaryKey 后允许节点继续遍历其子项。 */
    default boolean visit(SQLColumnPrimaryKey x) {
        return true;
    }

    /** 访问 SQLColumnUniqueKey 后允许节点继续遍历其子项。 */
    default boolean visit(SQLColumnUniqueKey x) {
        return true;
    }

    /** 离开 SQLColumnUniqueKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLColumnUniqueKey x) {
    }

    /** 离开 SQLWithSubqueryClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLWithSubqueryClause x) {
    }

    /** 访问 SQLWithSubqueryClause 后允许节点继续遍历其子项。 */
    default boolean visit(SQLWithSubqueryClause x) {
        return true;
    }

    default void endVisit(SQLWithSubqueryClause.Entry x) {
        endVisitTableSource(x);
    }

    /** 处理 SQLWithSubqueryClause.Entry 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLWithSubqueryClause.Entry x) {
        return visitTableSource(x);
    }

    /** 离开 SQLAlterTableAlterColumn 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAlterColumn x) {
    }

    /** 访问 SQLAlterTableAlterColumn 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAlterColumn x) {
        return true;
    }

    /** 访问 SQLCheck 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCheck x) {
        return true;
    }

    /** 离开 SQLCheck 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCheck x) {
    }

    /** 访问 SQLDefault 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDefault x) {
        return true;
    }

    /** 离开 SQLDefault 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDefault x) {
    }

    /** 访问 SQLAlterTableDropForeignKey 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropForeignKey x) {
        return true;
    }

    /** 离开 SQLAlterTableDropForeignKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropForeignKey x) {
    }

    /** 访问 SQLAlterTableDropPrimaryKey 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropPrimaryKey x) {
        return true;
    }

    /** 离开 SQLAlterTableDropPrimaryKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropPrimaryKey x) {
    }

    /** 访问 SQLAlterTableDisableKeys 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDisableKeys x) {
        return true;
    }

    /** 离开 SQLAlterTableDisableKeys 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDisableKeys x) {
    }

    /** 访问 SQLAlterTableEnableKeys 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableEnableKeys x) {
        return true;
    }

    /** 离开 SQLAlterTableEnableKeys 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableEnableKeys x) {
    }

    /** 访问 SQLAlterTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableStatement x) {
        return true;
    }

    /** 离开 SQLAlterTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableStatement x) {
    }

    /** 访问 SQLAlterTableDisableConstraint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDisableConstraint x) {
        return true;
    }

    /** 离开 SQLAlterTableDisableConstraint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDisableConstraint x) {
    }

    /** 访问 SQLAlterTableEnableConstraint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableEnableConstraint x) {
        return true;
    }

    /** 离开 SQLAlterTableEnableConstraint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableEnableConstraint x) {
    }

    /** 访问 SQLColumnCheck 后允许节点继续遍历其子项。 */
    default boolean visit(SQLColumnCheck x) {
        return true;
    }

    /** 离开 SQLColumnCheck 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLColumnCheck x) {
    }

    /** 访问 SQLColumnDefault 后允许节点继续遍历其子项。 */
    default boolean visit(SQLColumnDefault x) {
        return true;
    }

    /** 离开 SQLColumnDefault 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLColumnDefault x) {
    }

    /** 访问 SQLExprHint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExprHint x) {
        return true;
    }

    /** 离开 SQLExprHint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExprHint x) {
    }

    /** 访问 SQLAlterTableDropConstraint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropConstraint x) {
        return true;
    }

    /** 离开 SQLAlterTableDropConstraint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropConstraint x) {
    }
    /** 访问 SQLAlterTableDropCheck 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropCheck x) {
        return true;
    }

    /** 离开 SQLAlterTableDropCheck 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropCheck x) {
    }
    /** 访问 SQLAlterTableValidateConstraint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableValidateConstraint x) {
        return true;
    }

    /** 离开 SQLAlterTableValidateConstraint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableValidateConstraint x) {
    }

    /** 访问 SQLUnique 后允许节点继续遍历其子项。 */
    default boolean visit(SQLUnique x) {
        return true;
    }

    /** 离开 SQLUnique 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLUnique x) {
    }

    /** 访问 SQLPrimaryKeyImpl 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPrimaryKeyImpl x) {
        return true;
    }

    /** 离开 SQLPrimaryKeyImpl 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPrimaryKeyImpl x) {
    }

    /** 访问 SQLCreateIndexStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateIndexStatement x) {
        return true;
    }

    /** 离开 SQLCreateIndexStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateIndexStatement x) {
    }

    /** 访问 SQLAlterTableRenameColumn 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableRenameColumn x) {
        return true;
    }

    /** 离开 SQLAlterTableRenameColumn 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableRenameColumn x) {
    }

    /** 访问 SQLAlterTableRenameConstraint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableRenameConstraint x) {
        return true;
    }

    /** 离开 SQLAlterTableRenameConstraint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableRenameConstraint x) {
    }

    /** 访问 SQLColumnReference 后允许节点继续遍历其子项。 */
    default boolean visit(SQLColumnReference x) {
        return true;
    }

    /** 离开 SQLColumnReference 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLColumnReference x) {
    }

    /** 访问 SQLForeignKeyImpl 后允许节点继续遍历其子项。 */
    default boolean visit(SQLForeignKeyImpl x) {
        return true;
    }

    /** 离开 SQLForeignKeyImpl 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLForeignKeyImpl x) {
    }

    /** 访问 SQLDropSequenceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropSequenceStatement x) {
        return true;
    }

    /** 离开 SQLDropSequenceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropSequenceStatement x) {
    }

    /** 访问 SQLDropTriggerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropTriggerStatement x) {
        return true;
    }

    /** 离开 SQLDropTriggerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropTriggerStatement x) {
    }

    /** 离开 SQLDropUserStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropUserStatement x) {
    }

    /** 访问 SQLDropUserStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropUserStatement x) {
        return true;
    }

    /** 离开 SQLExplainStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExplainStatement x) {
    }

    /** 访问 SQLExplainStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExplainStatement x) {
        return true;
    }

    /** 离开 SQLGrantStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLGrantStatement x) {
    }

    /** 访问 SQLGrantStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLGrantStatement x) {
        return true;
    }

    /** 离开 SQLDropDatabaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropDatabaseStatement x) {
    }

    /** 访问 SQLDropDatabaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropDatabaseStatement x) {
        return true;
    }

    /** 离开 SQLIndexOptions 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLIndexOptions x) {
    }

    /** 访问 SQLIndexOptions 后允许节点继续遍历其子项。 */
    default boolean visit(SQLIndexOptions x) {
        return true;
    }

    /** 离开 SQLIndexDefinition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLIndexDefinition x) {
    }

    /** 访问 SQLIndexDefinition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLIndexDefinition x) {
        return true;
    }

    /** 离开 SQLAlterTableAddIndex 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAddIndex x) {
    }

    /** 访问 SQLAlterTableAddIndex 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAddIndex x) {
        return true;
    }

    /** 离开 SQLAlterTableAlterIndex 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAlterIndex x) {
    }

    /** 访问 SQLAlterTableAlterIndex 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAlterIndex x) {
        return true;
    }

    /** 离开 SQLAlterTableAddConstraint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAddConstraint x) {
    }

    /** 访问 SQLAlterTableAddConstraint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAddConstraint x) {
        return true;
    }

    /** 离开 SQLCreateTriggerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateTriggerStatement x) {
    }

    /** 访问 SQLCreateTriggerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateTriggerStatement x) {
        return true;
    }

    /** 离开 SQLDropFunctionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropFunctionStatement x) {
    }

    /** 访问 SQLDropFunctionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropFunctionStatement x) {
        return true;
    }

    /** 离开 SQLDropTableSpaceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropTableSpaceStatement x) {
    }

    /** 访问 SQLDropTableSpaceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropTableSpaceStatement x) {
        return true;
    }

    /** 离开 SQLDropProcedureStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropProcedureStatement x) {
    }

    /** 访问 SQLDropProcedureStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropProcedureStatement x) {
        return true;
    }

    /** 离开 SQLBooleanExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBooleanExpr x) {
    }

    /** 访问 SQLBooleanExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBooleanExpr x) {
        return true;
    }

    default void endVisit(SQLUnionQueryTableSource x) {
        endVisitTableSource(x);
    }

    /** 处理 SQLUnionQueryTableSource 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLUnionQueryTableSource x) {
        return visitTableSource(x);
    }

    /** 离开 SQLTimestampExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTimestampExpr x) {
    }

    /** 访问 SQLTimestampExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTimestampExpr x) {
        return true;
    }

    /** 离开 SQLTimestampNTZExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTimestampNTZExpr x) {
    }

    /** 访问 SQLTimestampNTZExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTimestampNTZExpr x) {
        return true;
    }

    /** 离开 SQLDateTimeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDateTimeExpr x) {
    }

    /** 访问 SQLDateTimeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDateTimeExpr x) {
        return true;
    }

    /** 离开 SQLDoubleExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDoubleExpr x) {
    }

    /** 访问 SQLDoubleExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDoubleExpr x) {
        return true;
    }

    /** 离开 SQLFloatExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLFloatExpr x) {
    }

    /** 访问 SQLFloatExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLFloatExpr x) {
        return true;
    }

    /** 离开 SQLRevokeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRevokeStatement x) {
    }

    /** 访问 SQLRevokeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRevokeStatement x) {
        return true;
    }

    /** 离开 SQLBinaryExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBinaryExpr x) {
    }

    /** 访问 SQLBinaryExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBinaryExpr x) {
        return true;
    }

    /** 离开 SQLAlterTableRename 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableRename x) {
    }

    /** 访问 SQLAlterTableRename 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableRename x) {
        return true;
    }

    /** 离开 SQLAlterViewRenameStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterViewRenameStatement x) {
    }

    /** 访问 SQLAlterViewRenameStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterViewRenameStatement x) {
        return true;
    }

    /** 离开 SQLShowTablesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowTablesStatement x) {
    }

    /** 访问 SQLShowTablesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowTablesStatement x) {
        return true;
    }

    /** 离开 SQLAlterTableAddPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAddPartition x) {
    }

    /** 访问 SQLAlterTableAddPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAddPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableAddExtPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAddExtPartition x) {
    }

    /** 访问 SQLAlterTableAddExtPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAddExtPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableDropExtPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropExtPartition x) {
    }

    /** 访问 SQLAlterTableDropExtPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropExtPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableDropPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropPartition x) {
    }

    /** 访问 SQLAlterTableDropPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableRenamePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableRenamePartition x) {
    }

    /** 访问 SQLAlterTableRenamePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableRenamePartition x) {
        return true;
    }

    /** 离开 SQLAlterTableSetComment 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSetComment x) {
    }

    /** 访问 SQLAlterTableSetComment 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSetComment x) {
        return true;
    }

    /** 离开 SQLAlterTableSetTableSpace 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSetTableSpace x) {
    }

    /** 访问 SQLAlterTableSetTableSpace 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSetTableSpace x) {
        return true;
    }

    /** 离开 SQLAlterTableSetSchema 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSetSchema x) {
    }

    /** 访问 SQLAlterTableSetSchema 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSetSchema x) {
        return true;
    }

    /** 离开 SQLAlterTableSetLifecycle 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSetLifecycle x) {
    }

    /** 访问 SQLPrivilegeItem 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPrivilegeItem x) {
        return true;
    }

    /** 离开 SQLPrivilegeItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPrivilegeItem x) {
    }

    /** 访问 SQLAlterTableSetLifecycle 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSetLifecycle x) {
        return true;
    }

    /** 离开 SQLAlterTableEnableLifecycle 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableEnableLifecycle x) {
    }

    /** 访问 SQLAlterTableSetLocation 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSetLocation x) {
        return true;
    }

    /** 离开 SQLAlterTableSetLocation 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSetLocation x) {
    }

    /** 访问 SQLAlterTableEnableLifecycle 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableEnableLifecycle x) {
        return true;
    }

    /** 离开 SQLAlterTablePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTablePartition x) {
    }

    /** 访问 SQLAlterTableArchive 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableArchive x) {
        return true;
    }

    /** 离开 SQLAlterTableArchive 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableArchive x) {
    }

    /** 访问 SQLAlterTablePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTablePartition x) {
        return true;
    }

    /** 离开 SQLAlterTablePartitionSetProperties 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTablePartitionSetProperties x) {
    }

    /** 访问 SQLAlterTablePartitionSetProperties 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTablePartitionSetProperties x) {
        return true;
    }

    /** 离开 SQLAlterTableDisableLifecycle 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDisableLifecycle x) {
    }

    /** 访问 SQLAlterTableDisableLifecycle 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDisableLifecycle x) {
        return true;
    }

    /** 离开 SQLAlterTableTouch 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableTouch x) {
    }

    /** 访问 SQLAlterTableTouch 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableTouch x) {
        return true;
    }

    /** 离开 SQLArrayExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLArrayExpr x) {
    }

    /** 访问 SQLArrayExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLArrayExpr x) {
        return true;
    }

    /** 离开 SQLOpenStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLOpenStatement x) {
    }

    /** 访问 SQLOpenStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLOpenStatement x) {
        return true;
    }

    /** 离开 SQLFetchStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLFetchStatement x) {
    }

    /** 访问 SQLFetchStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLFetchStatement x) {
        return true;
    }

    /** 离开 SQLCloseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCloseStatement x) {
    }

    /** 访问 SQLCloseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCloseStatement x) {
        return true;
    }

    /** 访问 SQLGroupingSetExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLGroupingSetExpr x) {
        return true;
    }

    /** 离开 SQLGroupingSetExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLGroupingSetExpr x) {
    }

    /** 访问 SQLIfStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLIfStatement x) {
        return true;
    }

    /** 离开 SQLIfStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLIfStatement x) {
    }

    /** 访问 SQLIfStatement.ElseIf 后允许节点继续遍历其子项。 */
    default boolean visit(SQLIfStatement.ElseIf x) {
        return true;
    }

    /** 离开 SQLIfStatement.ElseIf 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLIfStatement.ElseIf x) {
    }

    /** 访问 SQLIfStatement.Else 后允许节点继续遍历其子项。 */
    default boolean visit(SQLIfStatement.Else x) {
        return true;
    }

    /** 离开 SQLIfStatement.Else 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLIfStatement.Else x) {
    }

    /** 访问 SQLLoopStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLLoopStatement x) {
        return true;
    }

    /** 离开 SQLLoopStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLLoopStatement x) {
    }

    /** 访问 SQLParameter 后允许节点继续遍历其子项。 */
    default boolean visit(SQLParameter x) {
        return true;
    }

    /** 离开 SQLParameter 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLParameter x) {
    }

    /** 访问 SQLCreateProcedureStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateProcedureStatement x) {
        return true;
    }

    /** 离开 SQLCreateProcedureStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateProcedureStatement x) {
    }

    /** 访问 SQLCreateFunctionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateFunctionStatement x) {
        return true;
    }

    /** 离开 SQLCreateFunctionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateFunctionStatement x) {
    }

    /** 访问 SQLBlockStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBlockStatement x) {
        return true;
    }

    /** 离开 SQLBlockStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBlockStatement x) {
    }

    /** 访问 SQLAlterTableDropKey 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropKey x) {
        return true;
    }

    /** 离开 SQLAlterTableDropKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropKey x) {
    }

    /** 访问 SQLDeclareItem 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDeclareItem x) {
        return true;
    }

    /** 离开 SQLDeclareItem 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDeclareItem x) {
    }

    /** 访问 SQLPartitionValue 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionValue x) {
        return true;
    }

    /** 离开 SQLPartitionValue 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionValue x) {
    }

    /** 访问 SQLPartitionSingle 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionSingle x) {
        return true;
    }

    /** 离开 SQLPartitionSingle 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionSingle x) {
    }

    /** 访问 SQLPartitionBatch 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionBatch x) {
        return true;
    }

    /** 离开 SQLPartitionBatch 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionBatch x) {
    }
    /** 访问 SQLPartitionByRange 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionByRange x) {
        return true;
    }

    /** 离开 SQLPartitionByRange 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionByRange x) {
    }

    /** 访问 SQLPartitionByHash 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionByHash x) {
        return true;
    }

    /** 离开 SQLPartitionByHash 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionByHash x) {
    }

    /** 访问 SQLPartitionByList 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionByList x) {
        return true;
    }

    /** 离开 SQLPartitionByList 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionByList x) {
    }
    /** 访问 SQLPartitionOf 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionOf x) {
        return true;
    }

    /** 离开 SQLPartitionOf 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionOf x) {
    }

    /** 访问 SQLSubPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSubPartition x) {
        return true;
    }

    /** 离开 SQLSubPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSubPartition x) {
    }

    /** 访问 SQLSubPartitionByHash 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSubPartitionByHash x) {
        return true;
    }

    /** 离开 SQLSubPartitionByHash 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSubPartitionByHash x) {
    }

    /** 访问 SQLSubPartitionByRange 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSubPartitionByRange x) {
        return true;
    }

    /** 离开 SQLSubPartitionByRange 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSubPartitionByRange x) {
    }

    /** 访问 SQLSubPartitionByList 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSubPartitionByList x) {
        return true;
    }

    /** 离开 SQLSubPartitionByList 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSubPartitionByList x) {
    }

    /** 访问 SQLAlterDatabaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterDatabaseStatement x) {
        return true;
    }

    /** 离开 SQLAlterDatabaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterDatabaseStatement x) {
    }

    /** 访问 SQLAlterTableConvertCharSet 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableConvertCharSet x) {
        return true;
    }

    /** 离开 SQLAlterTableConvertCharSet 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableConvertCharSet x) {
    }

    /** 访问 SQLAlterTableReOrganizePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableReOrganizePartition x) {
        return true;
    }

    /** 离开 SQLAlterTableReOrganizePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableReOrganizePartition x) {
    }

    /** 访问 SQLAlterTableCoalescePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableCoalescePartition x) {
        return true;
    }

    /** 离开 SQLAlterTableCoalescePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableCoalescePartition x) {
    }

    /** 访问 SQLAlterTableTruncatePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableTruncatePartition x) {
        return true;
    }

    /** 离开 SQLAlterTableTruncatePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableTruncatePartition x) {
    }

    /** 访问 SQLAlterTableDiscardPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDiscardPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableDiscardPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDiscardPartition x) {
    }

    /** 访问 SQLAlterTableImportPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableImportPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableImportPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableImportPartition x) {
    }

    /** 访问 SQLAlterTableAnalyzePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAnalyzePartition x) {
        return true;
    }

    /** 离开 SQLAlterTableAnalyzePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAnalyzePartition x) {
    }

    /** 访问 SQLAlterTableCheckPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableCheckPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableCheckPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableCheckPartition x) {
    }

    /** 访问 SQLAlterTableOptimizePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableOptimizePartition x) {
        return true;
    }

    /** 离开 SQLAlterTableOptimizePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableOptimizePartition x) {
    }

    /** 访问 SQLAlterTableRebuildPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableRebuildPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableRebuildPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableRebuildPartition x) {
    }

    /** 访问 SQLAlterTableRepairPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableRepairPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableRepairPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableRepairPartition x) {
    }

    /** 访问 SQLSequenceExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSequenceExpr x) {
        return true;
    }

    /** 离开 SQLSequenceExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSequenceExpr x) {
    }

    /** 访问 SQLMergeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLMergeStatement x) {
        return true;
    }

    /** 离开 SQLMergeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLMergeStatement x) {
    }

    /** 访问 SQLMergeStatement.WhenUpdate 后允许节点继续遍历其子项。 */
    default boolean visit(SQLMergeStatement.WhenUpdate x) {
        return true;
    }

    /** 离开 SQLMergeStatement.WhenUpdate 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLMergeStatement.WhenUpdate x) {
    }

    /** 访问 SQLMergeStatement.WhenInsert 后允许节点继续遍历其子项。 */
    default boolean visit(SQLMergeStatement.WhenInsert x) {
        return true;
    }

    /** 访问 SQLMergeStatement.WhenDelete 后允许节点继续遍历其子项。 */
    default boolean visit(SQLMergeStatement.WhenDelete x) {
        return true;
    }

    /** 离开 SQLMergeStatement.WhenDelete 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLMergeStatement.WhenDelete x) {
    }

    /** 访问 SQLMergeStatement.WhenDoNothing 后允许节点继续遍历其子项。 */
    default boolean visit(SQLMergeStatement.WhenDoNothing x) {
        return true;
    }

    /** 离开 SQLMergeStatement.WhenDoNothing 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLMergeStatement.WhenDoNothing x) {
    }

    /** 离开 SQLMergeStatement.WhenInsert 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLMergeStatement.WhenInsert x) {
    }

    /** 访问 SQLErrorLoggingClause 后允许节点继续遍历其子项。 */
    default boolean visit(SQLErrorLoggingClause x) {
        return true;
    }

    /** 离开 SQLErrorLoggingClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLErrorLoggingClause x) {
    }

    /** 访问 SQLNullConstraint 后允许节点继续遍历其子项。 */
    default boolean visit(SQLNullConstraint x) {
        return true;
    }

    /** 离开 SQLNullConstraint 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLNullConstraint x) {
    }

    /** 访问 SQLCreateSequenceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateSequenceStatement x) {
        return true;
    }

    /** 离开 SQLCreateSequenceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateSequenceStatement x) {
    }

    /** 访问 SQLDateExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDateExpr x) {
        return true;
    }

    /** 离开 SQLDateExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDateExpr x) {
    }

    /** 访问 SQLLimit 后允许节点继续遍历其子项。 */
    default boolean visit(SQLLimit x) {
        return true;
    }

    /** 离开 SQLLimit 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLLimit x) {
    }

    /** 离开 SQLStartTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLStartTransactionStatement x) {
    }

    /** 访问 SQLStartTransactionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLStartTransactionStatement x) {
        return true;
    }

    /** 离开 SQLDescribeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDescribeStatement x) {
    }

    /** 访问 SQLDescribeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDescribeStatement x) {
        return true;
    }

    /**
     * 访问 SQLWhileStatement 后允许节点继续遍历其子项。
     *
     * support procedure
     */
    default boolean visit(SQLWhileStatement x) {
        return true;
    }

    /** 离开 SQLWhileStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLWhileStatement x) {
    }

    /** 访问 SQLDeclareStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDeclareStatement x) {
        return true;
    }

    /** 离开 SQLDeclareStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDeclareStatement x) {
    }

    /** 访问 SQLReturnStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLReturnStatement x) {
        return true;
    }

    /** 离开 SQLReturnStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLReturnStatement x) {
    }

    /** 访问 SQLArgument 后允许节点继续遍历其子项。 */
    default boolean visit(SQLArgument x) {
        return true;
    }

    /** 离开 SQLArgument 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLArgument x) {
    }

    /** 访问 SQLCommitStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCommitStatement x) {
        return true;
    }

    /** 离开 SQLCommitStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCommitStatement x) {
    }

    /** 访问 SQLFlashbackExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLFlashbackExpr x) {
        return true;
    }

    /** 离开 SQLFlashbackExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLFlashbackExpr x) {
    }

    /** 访问 SQLCreateMaterializedViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateMaterializedViewStatement x) {
        return true;
    }

    /** 离开 SQLCreateMaterializedViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateMaterializedViewStatement x) {
    }

    /** 访问 SQLShowCreateMaterializedViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowCreateMaterializedViewStatement x) {
        return true;
    }

    /** 离开 SQLShowCreateMaterializedViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowCreateMaterializedViewStatement x) {
    }

    /** 访问 SQLBinaryOpExprGroup 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBinaryOpExprGroup x) {
        return true;
    }

    /** 离开 SQLBinaryOpExprGroup 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBinaryOpExprGroup x) {
    }

    /** 访问 SQLScriptCommitStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLScriptCommitStatement x) {
        return true;
    }

    /** 离开 SQLScriptCommitStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLScriptCommitStatement x) {
    }

    /** 访问 SQLReplaceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLReplaceStatement x) {
        return true;
    }

    /** 离开 SQLReplaceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLReplaceStatement x) {
    }

    /** 访问 SQLCreateUserStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateUserStatement x) {
        return true;
    }

    /** 离开 SQLCreateUserStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateUserStatement x) {
    }

    /** 访问 SQLAlterFunctionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterFunctionStatement x) {
        return true;
    }

    /** 离开 SQLAlterFunctionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterFunctionStatement x) {
    }

    /** 访问 SQLAlterTypeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTypeStatement x) {
        return true;
    }

    /** 离开 SQLAlterTypeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTypeStatement x) {
    }

    /** 访问 SQLIntervalExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLIntervalExpr x) {
        return true;
    }

    /** 离开 SQLIntervalExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLIntervalExpr x) {
    }

    /** 处理 SQLLateralViewTableSource 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLLateralViewTableSource x) {
        return visitTableSource(x);
    }

    default void endVisit(SQLLateralViewTableSource x) {
        endVisitTableSource(x);
    }

    /** 访问 SQLShowErrorsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowErrorsStatement x) {
        return true;
    }

    /** 离开 SQLShowErrorsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowErrorsStatement x) {
    }

    /** 访问 SQLShowGrantsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowGrantsStatement x) {
        return true;
    }

    /** 离开 SQLShowGrantsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowGrantsStatement x) {
    }

    /** 访问 SQLShowPackagesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowPackagesStatement x) {
        return true;
    }

    /** 离开 SQLShowPackagesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowPackagesStatement x) {
    }

    /** 访问 SQLShowRecylebinStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowRecylebinStatement x) {
        return true;
    }

    /** 离开 SQLShowRecylebinStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowRecylebinStatement x) {
    }

    /** 访问 SQLAlterCharacter 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterCharacter x) {
        return true;
    }

    /** 离开 SQLAlterCharacter 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterCharacter x) {
    }

    /** 访问 SQLExprStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExprStatement x) {
        return true;
    }

    /** 离开 SQLExprStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExprStatement x) {
    }

    /** 访问 SQLAlterProcedureStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterProcedureStatement x) {
        return true;
    }

    /** 离开 SQLAlterProcedureStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterProcedureStatement x) {
    }

    /** 访问 SQLAlterViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterViewStatement x) {
        return true;
    }

    /** 离开 SQLAlterViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterViewStatement x) {
    }

    /** 访问 SQLDropEventStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropEventStatement x) {
        return true;
    }

    /** 离开 SQLDropEventStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropEventStatement x) {
    }

    /** 访问 SQLDropLogFileGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropLogFileGroupStatement x) {
        return true;
    }

    /** 离开 SQLDropLogFileGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropLogFileGroupStatement x) {
    }

    /** 访问 SQLDropServerStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropServerStatement x) {
        return true;
    }

    /** 离开 SQLDropServerStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropServerStatement x) {
    }

    /** 访问 SQLDropSynonymStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropSynonymStatement x) {
        return true;
    }

    /** 离开 SQLDropSynonymStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropSynonymStatement x) {
    }

    /** 访问 SQLRecordDataType 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRecordDataType x) {
        return true;
    }

    /** 离开 SQLRecordDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRecordDataType x) {
    }

    /** 访问 SQLDropTypeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropTypeStatement x) {
        return true;
    }

    /** 离开 SQLDropTypeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropTypeStatement x) {
    }

    /** 访问 SQLExternalRecordFormat 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExternalRecordFormat x) {
        return true;
    }

    /** 离开 SQLExternalRecordFormat 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExternalRecordFormat x) {
    }

    /** 访问 SQLArrayDataType 后允许节点继续遍历其子项。 */
    default boolean visit(SQLArrayDataType x) {
        return true;
    }

    /** 离开 SQLArrayDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLArrayDataType x) {
    }

    /** 访问 SQLMapDataType 后允许节点继续遍历其子项。 */
    default boolean visit(SQLMapDataType x) {
        return true;
    }

    /** 离开 SQLMapDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLMapDataType x) {
    }

    /** 访问 SQLStructDataType 后允许节点继续遍历其子项。 */
    default boolean visit(SQLStructDataType x) {
        return true;
    }

    /** 离开 SQLStructDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLStructDataType x) {
    }

    /** 访问 SQLRowDataType 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRowDataType x) {
        return true;
    }

    /** 离开 SQLRowDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRowDataType x) {
    }

    /** 访问 SQLStructDataType.Field 后允许节点继续遍历其子项。 */
    default boolean visit(SQLStructDataType.Field x) {
        return true;
    }

    /** 离开 SQLStructDataType.Field 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLStructDataType.Field x) {
    }

    /** 访问 SQLDropMaterializedViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropMaterializedViewStatement x) {
        return true;
    }

    /** 离开 SQLDropMaterializedViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropMaterializedViewStatement x) {
    }

    /** 访问 SQLShowMaterializedViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowMaterializedViewStatement x) {
        return true;
    }

    /** 离开 SQLShowMaterializedViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowMaterializedViewStatement x) {
    }

    /** 访问 SQLRefreshMaterializedViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRefreshMaterializedViewStatement x) {
        return true;
    }

    /** 离开 SQLRefreshMaterializedViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRefreshMaterializedViewStatement x) {
    }

    /** 访问 SQLAlterMaterializedViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterMaterializedViewStatement x) {
        return true;
    }

    /** 离开 SQLAlterMaterializedViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterMaterializedViewStatement x) {
    }

    /** 访问 SQLCreateTableGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateTableGroupStatement x) {
        return true;
    }

    /** 离开 SQLCreateTableGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateTableGroupStatement x) {
    }

    /** 访问 SQLDropTableGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropTableGroupStatement x) {
        return true;
    }

    /** 离开 SQLDropTableGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropTableGroupStatement x) {
    }

    /** 访问 SQLAlterTableSubpartitionAvailablePartitionNum 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSubpartitionAvailablePartitionNum x) {
        return true;
    }

    /** 离开 SQLAlterTableSubpartitionAvailablePartitionNum 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSubpartitionAvailablePartitionNum x) {
    }

    /** 离开 SQLShowDatabasesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowDatabasesStatement x) {
    }

    /** 访问 SQLShowDatabasesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowDatabasesStatement x) {
        return true;
    }

    /** 离开 SQLShowTableGroupsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowTableGroupsStatement x) {
    }

    /** 访问 SQLShowTableGroupsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowTableGroupsStatement x) {
        return true;
    }

    /** 离开 SQLShowColumnsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowColumnsStatement x) {
    }

    /** 访问 SQLShowColumnsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowColumnsStatement x) {
        return true;
    }

    /** 离开 SQLShowCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowCreateTableStatement x) {
    }

    /** 访问 SQLShowCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowCreateTableStatement x) {
        return true;
    }

    /** 离开 SQLShowProcessListStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowProcessListStatement x) {
    }

    /** 访问 SQLShowProcessListStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowProcessListStatement x) {
        return true;
    }

    /** 离开 SQLAlterTableSetOption 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSetOption x) {
    }

    /** 访问 SQLAlterTableSetOption 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSetOption x) {
        return true;
    }

    /** 离开 SQLAlterTableSetSerdeProperties 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSetSerdeProperties x) {
    }

    /** 访问 SQLAlterTableSetSerdeProperties 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSetSerdeProperties x) {
        return true;
    }

    /** 访问 SQLShowCreateViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowCreateViewStatement x) {
        return true;
    }

    /** 离开 SQLShowCreateViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowCreateViewStatement x) {
    }

    /** 访问 SQLShowViewsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowViewsStatement x) {
        return true;
    }

    /** 离开 SQLShowViewsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowViewsStatement x) {
    }

    /** 访问 SQLAlterTableRenameIndex 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableRenameIndex x) {
        return true;
    }

    /** 离开 SQLAlterTableRenameIndex 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableRenameIndex x) {
    }

    /** 访问 SQLAlterSequenceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterSequenceStatement x) {
        return true;
    }

    /** 离开 SQLAlterSequenceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterSequenceStatement x) {
    }

    /** 访问 SQLAlterTableExchangePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableExchangePartition x) {
        return true;
    }

    /** 离开 SQLAlterTableExchangePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableExchangePartition x) {
    }

    /** 访问 SQLCreateRoleStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateRoleStatement x) {
        return true;
    }

    /** 离开 SQLCreateRoleStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateRoleStatement x) {
    }

    /** 访问 SQLDropRoleStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropRoleStatement x) {
        return true;
    }

    /** 离开 SQLDropRoleStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropRoleStatement x) {
    }

    /** 访问 SQLAlterTableReplaceColumn 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableReplaceColumn x) {
        return true;
    }

    /** 离开 SQLAlterTableReplaceColumn 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableReplaceColumn x) {
    }

    /** 访问 SQLMatchAgainstExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLMatchAgainstExpr x) {
        return true;
    }

    /** 离开 SQLMatchAgainstExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLMatchAgainstExpr x) {
    }

    /** 访问 SQLTimeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTimeExpr x) {
        return true;
    }

    /** 离开 SQLTimeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTimeExpr x) {
    }

    /** 访问 SQLDropCatalogStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropCatalogStatement x) {
        return true;
    }

    /** 离开 SQLDropCatalogStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropCatalogStatement x) {
    }

    /** 离开 SQLShowPartitionsStmt 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowPartitionsStmt x) {
    }

    /** 访问 SQLShowPartitionsStmt 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowPartitionsStmt x) {
        return true;
    }

    /** 离开 SQLValuesExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLValuesExpr x) {
    }

    /** 访问 SQLValuesExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLValuesExpr x) {
        return true;
    }

    /** 离开 SQLContainsExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLContainsExpr x) {
    }

    /** 访问 SQLContainsExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLContainsExpr x) {
        return true;
    }

    /** 离开 SQLDumpStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDumpStatement x) {
    }

    /** 访问 SQLDumpStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDumpStatement x) {
        return true;
    }

    default void endVisit(SQLValuesTableSource x) {
        endVisitTableSource(x);
    }

    /** 处理 SQLValuesTableSource 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLValuesTableSource x) {
        return visitTableSource(x);
    }

    /** 离开 SQLExtractExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExtractExpr x) {
    }

    /** 访问 SQLExtractExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExtractExpr x) {
        return true;
    }

    /** 离开 SQLWindow 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLWindow x) {
    }

    /** 访问 SQLWindow 后允许节点继续遍历其子项。 */
    default boolean visit(SQLWindow x) {
        return true;
    }

    /** 离开 SQLJSONExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLJSONExpr x) {
    }

    /** 访问 SQLJSONExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLJSONExpr x) {
        return true;
    }

    /** 离开 SQLDecimalExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDecimalExpr x) {
    }

    /** 访问 SQLDecimalExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDecimalExpr x) {
        return true;
    }

    /** 离开 SQLAnnIndex 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAnnIndex x) {
    }

    /** 访问 SQLAnnIndex 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAnnIndex x) {
        return true;
    }

    /** 离开 SQLUnionDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLUnionDataType x) {
    }

    /** 访问 SQLUnionDataType 后允许节点继续遍历其子项。 */
    default boolean visit(SQLUnionDataType x) {
        return true;
    }

    /** 离开 SQLAlterTableRecoverPartitions 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableRecoverPartitions x) {
    }

    /** 访问 SQLAlterTableRecoverPartitions 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableRecoverPartitions x) {
        return true;
    }

    /** 离开 SQLAlterIndexStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterIndexStatement x) {
    }

    /** 访问 SQLAlterIndexStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterIndexStatement x) {
        return true;
    }

    /** 访问 SQLAlterIndexStatement.Rebuild 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterIndexStatement.Rebuild x) {
        return true;
    }

    /** 离开 SQLAlterIndexStatement.Rebuild 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterIndexStatement.Rebuild x) {
    }

    /** 访问 SQLShowIndexesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowIndexesStatement x) {
        return true;
    }

    /** 离开 SQLShowIndexesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowIndexesStatement x) {
    }

    /** 访问 SQLAnalyzeTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAnalyzeTableStatement x) {
        return true;
    }

    /** 离开 SQLAnalyzeTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAnalyzeTableStatement x) {
    }

    /** 访问 SQLExportTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExportTableStatement x) {
        return true;
    }

    /** 离开 SQLExportTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExportTableStatement x) {
    }

    /** 访问 SQLImportTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLImportTableStatement x) {
        return true;
    }

    /** 离开 SQLImportTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLImportTableStatement x) {
    }

    /** 访问 SQLTableSampling 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTableSampling x) {
        return true;
    }

    /** 离开 SQLTableSampling 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTableSampling x) {
    }

    /** 访问 SQLSizeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSizeExpr x) {
        return true;
    }

    /** 离开 SQLSizeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSizeExpr x) {
    }

    /** 访问 SQLAlterTableArchivePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableArchivePartition x) {
        return true;
    }

    /** 离开 SQLAlterTableArchivePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableArchivePartition x) {
    }

    /** 访问 SQLAlterTableUnarchivePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableUnarchivePartition x) {
        return true;
    }

    /** 离开 SQLAlterTableUnarchivePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableUnarchivePartition x) {
    }

    /** 访问 SQLCreateOutlineStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateOutlineStatement x) {
        return true;
    }

    /** 离开 SQLCreateOutlineStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateOutlineStatement x) {
    }

    /** 访问 SQLDropOutlineStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropOutlineStatement x) {
        return true;
    }

    /** 离开 SQLDropOutlineStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropOutlineStatement x) {
    }

    /** 访问 SQLDropOfflineModelStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropOfflineModelStatement x) {
        return true;
    }

    /** 离开 SQLDropOfflineModelStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropOfflineModelStatement x) {
    }

    /** 访问 SQLAlterOutlineStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterOutlineStatement x) {
        return true;
    }

    /** 离开 SQLAlterOutlineStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterOutlineStatement x) {
    }

    /** 访问 SQLShowOutlinesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowOutlinesStatement x) {
        return true;
    }

    /** 离开 SQLShowOutlinesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowOutlinesStatement x) {
    }

    /** 访问 SQLPurgeTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPurgeTableStatement x) {
        return true;
    }

    /** 离开 SQLPurgeTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPurgeTableStatement x) {
    }

    /** 访问 SQLPurgeTemporaryOutputStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPurgeTemporaryOutputStatement x) {
        return true;
    }

    /** 离开 SQLPurgeTemporaryOutputStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPurgeTemporaryOutputStatement x) {
    }

    /** 访问 SQLPurgeLogsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPurgeLogsStatement x) {
        return true;
    }

    /** 离开 SQLPurgeLogsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPurgeLogsStatement x) {
    }

    /** 访问 SQLPurgeRecyclebinStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPurgeRecyclebinStatement x) {
        return true;
    }

    /** 离开 SQLPurgeRecyclebinStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPurgeRecyclebinStatement x) {
    }

    /** 访问 SQLShowStatisticStmt 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowStatisticStmt x) {
        return true;
    }

    /** 离开 SQLShowStatisticStmt 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowStatisticStmt x) {
    }

    /** 访问 SQLShowStatisticListStmt 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowStatisticListStmt x) {
        return true;
    }

    /** 离开 SQLShowStatisticListStmt 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowStatisticListStmt x) {
    }

    /** 访问 SQLAlterTableAddSupplemental 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAddSupplemental x) {
        return true;
    }

    /** 离开 SQLAlterTableAddSupplemental 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAddSupplemental x) {
    }

    /** 访问 SQLShowCatalogsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowCatalogsStatement x) {
        return true;
    }

    /** 离开 SQLShowCatalogsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowCatalogsStatement x) {
    }

    /** 访问 SQLShowFunctionsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowFunctionsStatement x) {
        return true;
    }

    /** 离开 SQLShowFunctionsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowFunctionsStatement x) {
    }

    /** 访问 SQLShowSessionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowSessionStatement x) {
        return true;
    }

    /** 离开 SQLShowSessionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowSessionStatement x) {
    }

    /** 访问 SQLDbLinkExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDbLinkExpr x) {
        return true;
    }

    /** 离开 SQLDbLinkExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDbLinkExpr x) {
    }

    /** 访问 SQLCurrentTimeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCurrentTimeExpr x) {
        return true;
    }

    /** 离开 SQLCurrentTimeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCurrentTimeExpr x) {
    }

    /** 访问 SQLCurrentUserExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCurrentUserExpr x) {
        return true;
    }

    /** 离开 SQLCurrentUserExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCurrentUserExpr x) {
    }

    /** 访问 SQLShowQueryTaskStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowQueryTaskStatement x) {
        return true;
    }

    /** 离开 SQLShowQueryTaskStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowQueryTaskStatement x) {
    }

    /** 处理 SQLAdhocTableSource 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLAdhocTableSource x) {
        return visitTableSource(x);
    }

    default void endVisit(SQLAdhocTableSource x) {
        endVisitTableSource(x);
    }

    /** 访问 HiveInputOutputFormat 后允许节点继续遍历其子项。 */
    default boolean visit(HiveInputOutputFormat x) {
        return true;
    }

    /** 离开 HiveInputOutputFormat 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(HiveInputOutputFormat x) {
    }

    /** 访问 SQLExplainAnalyzeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExplainAnalyzeStatement x) {
        return true;
    }

    /** 离开 SQLExplainAnalyzeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExplainAnalyzeStatement x) {
    }

    /** 访问 SQLPartitionRef 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionRef x) {
        return true;
    }

    /** 离开 SQLPartitionRef 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionRef x) {
    }

    /** 访问 SQLPartitionRef.Item 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionRef.Item x) {
        return true;
    }

    /** 离开 SQLPartitionRef.Item 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionRef.Item x) {
    }

    /** 访问 SQLWhoamiStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLWhoamiStatement x) {
        return true;
    }

    /** 离开 SQLWhoamiStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLWhoamiStatement x) {
    }

    /** 访问 SQLDropResourceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropResourceStatement x) {
        return true;
    }

    /** 离开 SQLDropResourceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropResourceStatement x) {
    }

    /** 访问 SQLForStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLForStatement x) {
        return true;
    }

    /** 离开 SQLForStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLForStatement x) {
    }

    /** 处理 SQLUnnestTableSource 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLUnnestTableSource x) {
        return visitTableSource(x);
    }

    default void endVisit(SQLUnnestTableSource x) {
        endVisitTableSource(x);
    }

    /** 处理 SQLGeneratedTableSource 节点时，将相应步骤交给 visitTableSource。 */
    default boolean visit(SQLGeneratedTableSource x) {
        return visitTableSource(x);
    }

    default void endVisit(SQLGeneratedTableSource x) {
        endVisitTableSource(x);
    }

    /** 访问 SQLCopyFromStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCopyFromStatement x) {
        return true;
    }

    /** 离开 SQLCopyFromStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCopyFromStatement x) {
    }

    /** 访问 SQLShowUsersStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowUsersStatement x) {
        return true;
    }

    /** 离开 SQLShowUsersStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowUsersStatement x) {
    }

    /** 访问 SQLSubmitJobStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSubmitJobStatement x) {
        return true;
    }

    /** 离开 SQLSubmitJobStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSubmitJobStatement x) {
    }

    /** 访问 SQLTableLike 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTableLike x) {
        return true;
    }

    /** 离开 SQLTableLike 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTableLike x) {
    }

    /** 访问 SQLSyncMetaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSyncMetaStatement x) {
        return true;
    }

    /** 离开 SQLSyncMetaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSyncMetaStatement x) {
    }

    /** 离开 SQLValuesQuery 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLValuesQuery x) {
    }

    /** 访问 SQLValuesQuery 后允许节点继续遍历其子项。 */
    default boolean visit(SQLValuesQuery x) {
        return true;
    }

    /** 离开 SQLDataTypeRefExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDataTypeRefExpr x) {
    }

    /** 访问 SQLDataTypeRefExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDataTypeRefExpr x) {
        return true;
    }

    /** 离开 SQLArchiveTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLArchiveTableStatement x) {
    }

    /** 访问 SQLArchiveTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLArchiveTableStatement x) {
        return true;
    }

    /** 离开 SQLBackupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBackupStatement x) {
    }

    /** 访问 SQLBackupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBackupStatement x) {
        return true;
    }

    /** 离开 SQLRestoreStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRestoreStatement x) {
    }

    /** 访问 SQLRestoreStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRestoreStatement x) {
        return true;
    }

    /** 离开 SQLBuildTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBuildTableStatement x) {
    }

    /** 访问 SQLBuildTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBuildTableStatement x) {
        return true;
    }

    /** 离开 SQLCancelJobStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCancelJobStatement x) {
    }

    /** 访问 SQLCancelJobStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCancelJobStatement x) {
        return true;
    }

    /** 离开 SQLExportDatabaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExportDatabaseStatement x) {
    }

    /** 访问 SQLExportDatabaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExportDatabaseStatement x) {
        return true;
    }

    /** 离开 SQLImportDatabaseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLImportDatabaseStatement x) {
    }

    /** 访问 SQLImportDatabaseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLImportDatabaseStatement x) {
        return true;
    }

    /** 离开 SQLRenameUserStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRenameUserStatement x) {
    }

    /** 访问 SQLRenameUserStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRenameUserStatement x) {
        return true;
    }

    /** 离开 SQLPartitionByValue 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionByValue x) {
    }

    /** 访问 SQLPartitionByValue 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionByValue x) {
        return true;
    }

    /** 离开 SQLAlterTablePartitionCount 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTablePartitionCount x) {
    }

    /** 访问 SQLAlterTablePartitionCount 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTablePartitionCount x) {
        return true;
    }

    /** 离开 SQLAlterTableBlockSize 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableBlockSize x) {
    }

    /** 访问 SQLAlterTableBlockSize 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableBlockSize x) {
        return true;
    }

    /** 离开 SQLAlterTableCompression 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableCompression x) {
    }

    /** 访问 SQLAlterTableCompression 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableCompression x) {
        return true;
    }

    /** 离开 SQLAlterTablePartitionLifecycle 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTablePartitionLifecycle x) {
    }

    /** 访问 SQLAlterTablePartitionLifecycle 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTablePartitionLifecycle x) {
        return true;
    }

    /** 离开 SQLAlterTableSubpartitionLifecycle 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSubpartitionLifecycle x) {
    }

    /** 访问 SQLAlterTableSubpartitionLifecycle 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSubpartitionLifecycle x) {
        return true;
    }

    /** 离开 SQLAlterTableDropSubpartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropSubpartition x) {
    }

    /** 访问 SQLAlterTableDropSubpartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropSubpartition x) {
        return true;
    }

    /** 离开 SQLAlterTableDropClusteringKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDropClusteringKey x) {
    }

    /** 访问 SQLAlterTableDropClusteringKey 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDropClusteringKey x) {
        return true;
    }

    /** 离开 SQLAlterTableAddClusteringKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAddClusteringKey x) {
    }

    /** 访问 SQLAlterTableAddClusteringKey 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAddClusteringKey x) {
        return true;
    }

    /** 离开 MySqlKillStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(MySqlKillStatement x) {
    }

    /** 访问 MySqlKillStatement 后允许节点继续遍历其子项。 */
    default boolean visit(MySqlKillStatement x) {
        return true;
    }

    /** 访问 SQLCreateResourceGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCreateResourceGroupStatement x) {
        return true;
    }

    /** 离开 SQLCreateResourceGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCreateResourceGroupStatement x) {
    }

    /** 访问 SQLAlterResourceGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterResourceGroupStatement x) {
        return true;
    }

    /** 离开 SQLAlterResourceGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterResourceGroupStatement x) {
    }

    /** 离开 SQLDropResourceGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLDropResourceGroupStatement x) {
    }

    /** 访问 SQLDropResourceGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLDropResourceGroupStatement x) {
        return true;
    }

    /** 离开 SQLListResourceGroupStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLListResourceGroupStatement x) {
    }

    /** 访问 SQLListResourceGroupStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLListResourceGroupStatement x) {
        return true;
    }

    /** 离开 SQLAlterTableMergePartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableMergePartition x) {
    }

    /** 访问 SQLAlterTableMergePartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableMergePartition x) {
        return true;
    }

    /** 离开 SQLPartitionSpec 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionSpec x) {
    }

    /** 访问 SQLPartitionSpec 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionSpec x) {
        return true;
    }

    /** 离开 SQLPartitionSpec.Item 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPartitionSpec.Item x) {
    }

    /** 访问 SQLPartitionSpec.Item 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPartitionSpec.Item x) {
        return true;
    }

    /** 离开 SQLAlterTableChangeOwner 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableChangeOwner x) {
    }

    /** 访问 SQLAlterTableChangeOwner 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableChangeOwner x) {
        return true;
    }

    /** 离开 SQLTableDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTableDataType x) {
    }

    /** 访问 SQLTableDataType 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTableDataType x) {
        return true;
    }

    /** 离开 SQLCloneTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCloneTableStatement x) {
    }

    /** 访问 SQLCloneTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCloneTableStatement x) {
        return true;
    }

    /** 离开 SQLShowHistoryStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowHistoryStatement x) {
    }

    /** 访问 SQLShowHistoryStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowHistoryStatement x) {
        return true;
    }

    /** 离开 SQLShowRoleStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowRoleStatement x) {
    }

    /** 访问 SQLShowRoleStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowRoleStatement x) {
        return true;
    }

    /** 离开 SQLShowRolesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowRolesStatement x) {
    }

    /** 访问 SQLShowRolesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowRolesStatement x) {
        return true;
    }

    /** 访问 SQLShowVariantsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowVariantsStatement x) {
        return true;
    }

    /** 离开 SQLShowVariantsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowVariantsStatement x) {
    }

    /** 访问 SQLShowACLStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLShowACLStatement x) {
        return true;
    }

    /** 离开 SQLShowACLStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLShowACLStatement x) {
    }

    /** 访问 SQLOptimizeStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLOptimizeStatement x) {
        return true;
    }

    /** 离开 SQLOptimizeStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLOptimizeStatement x) {
    }
    /** 访问 SQLAlterTableAttachPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableAttachPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableAttachPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableAttachPartition x) {
    }
    /** 访问 SQLAlterTableDetachPartition 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableDetachPartition x) {
        return true;
    }

    /** 离开 SQLAlterTableDetachPartition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableDetachPartition x) {
    }

    /** 访问 SQLPivot 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPivot x) {
        return true;
    }

    /** 离开 SQLPivot 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPivot x) {
    }

    /** 访问 SQLUnpivot 后允许节点继续遍历其子项。 */
    default boolean visit(SQLUnpivot x) {
        return true;
    }

    /** 离开 SQLUnpivot 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLUnpivot x) {
    }

    default void preVisit(StarRocksCreateResourceStatement x) {
    }

    /** 访问 StarRocksCreateResourceStatement 后允许节点继续遍历其子项。 */
    default boolean visit(StarRocksCreateResourceStatement x) {
        return true;
    }

    /** 离开 StarRocksCreateResourceStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(StarRocksCreateResourceStatement x) {
    }

    /** 访问 SQLCostStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCostStatement x) {
        return true;
    }

    /** 离开 SQLCostStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCostStatement x) {
    }
    /** 访问 StarRocksIndexDefinition 后允许节点继续遍历其子项。 */
    default boolean visit(StarRocksIndexDefinition x) {
        return true;
    }

    /** 离开 StarRocksIndexDefinition 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(StarRocksIndexDefinition x) {
    }

    /** 访问 SQLSelectQueryTemplate 后允许节点继续遍历其子项。 */
    default boolean visit(SQLSelectQueryTemplate x) {
        return true;
    }

    /** 离开 SQLSelectQueryTemplate 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLSelectQueryTemplate x) {
    }

    /** 访问 SQLAlterTableSetSerde 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSetSerde x) {
        return true;
    }

    /** 离开 SQLAlterTableSetSerde 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSetSerde x) {
    }

    /** 访问 SQLAlterTableSetFileFormat 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAlterTableSetFileFormat x) {
        return true;
    }

    /** 离开 SQLAlterTableSetFileFormat 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAlterTableSetFileFormat x) {
    }

    /** 访问 SQLTop 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTop x) { return true; }

    /** 离开 SQLTop 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTop x) {
    }

    /** 访问 SQLPatternExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLPatternExpr x) { return true; }

    /** 离开 SQLPatternExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLPatternExpr x) {
    }

    /** 访问 SQLCommitTransactionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLCommitTransactionStatement x) {
        return true;
    }

    /** 离开 SQLCommitTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLCommitTransactionStatement x) {
    }

    /** 访问 SQLRaiseStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRaiseStatement x) {
        return true;
    }

    /** 离开 SQLRaiseStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRaiseStatement x) {
    }

    /** 访问 SQLAtTimeZoneExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLAtTimeZoneExpr x) {
        return true;
    }

    /** 离开 SQLAtTimeZoneExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLAtTimeZoneExpr x) {
    }

    /** 访问 SQLRollbackTransactionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRollbackTransactionStatement x) {
        return true;
    }

    /** 离开 SQLRollbackTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRollbackTransactionStatement x) {}

    /** 访问 SQLExceptionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExceptionStatement x) {
        return true;
    }

    /** 离开 SQLExceptionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExceptionStatement x) {}

    /** 访问 SQLExceptionStatement.Item 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExceptionStatement.Item x) {
        return true;
    }

    /** 离开 SQLExceptionStatement.Item 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExceptionStatement.Item x) {}

    /** 访问 SQLContinueStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLContinueStatement x) {
        return true;
    }

    /** 离开 SQLContinueStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLContinueStatement x) {}

    /** 访问 SQLBreakStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLBreakStatement x) {
        return true;
    }

    /** 离开 SQLBreakStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLBreakStatement x) {}

    /** 访问 SQLLeaveStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLLeaveStatement x) {
        return true;
    }

    /** 离开 SQLLeaveStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLLeaveStatement x) {}

    /** 访问 SQLExecuteImmediateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLExecuteImmediateStatement x) {
        return true;
    }

    /** 离开 SQLExecuteImmediateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLExecuteImmediateStatement x) {}
    /** 访问 SQLRefreshTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLRefreshTableStatement x) {
        return true;
    }

    /** 离开 SQLRefreshTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLRefreshTableStatement x) {
    }

    /** 访问 SQLTypeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLTypeExpr x) {
        return true;
    }

    /** 离开 SQLTypeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLTypeExpr x) {
    }

    /** 访问 SQLComputeIncrementalStatsStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLComputeIncrementalStatsStatement x) {
        return true;
    }

    /** 离开 SQLComputeIncrementalStatsStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLComputeIncrementalStatsStatement x) {
    }

    /** 访问 SQLResetStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLResetStatement x) {
        return true;
    }

    /** 离开 SQLResetStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLResetStatement x) {
    }
    /** 复用同名重载，实际传入 null, p。 */
    static SQLASTVisitor ofMethodInvoke(Consumer<SQLMethodInvokeExpr> p) {
        return ofMethodInvoke(null, p);
    }

    /** 返回 MethodInvokeVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofMethodInvoke(Predicate<String> filter, Consumer<SQLMethodInvokeExpr> p) {
        /** 接收通用 SQL 语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
        class MethodInvokeVisitor implements SQLASTVisitor, BigQueryVisitor, OdpsASTVisitor, OracleASTVisitor, MySqlASTVisitor, PGASTVisitor {
            final Predicate<String> filter;
            final Consumer<SQLMethodInvokeExpr> p;
            /** 初始化 MethodInvokeVisitor，保存 filter、p。 */
            public MethodInvokeVisitor(Predicate<String> filter, Consumer<SQLMethodInvokeExpr> p) {
                this.filter = filter;
                this.p = p;
            }

            /** 访问 SQLMethodInvokeExpr 时读取函数或方法名，由此处理该语法分支。 */
            public boolean visit(SQLMethodInvokeExpr x) {
                if (filter == null || filter.test(x.getMethodName())) {
                    p.accept(x);
                }
                return true;
            }

            /** 访问 SQLAggregateExpr 时读取函数或方法名，由此处理该语法分支。 */
            public boolean visit(SQLAggregateExpr x) {
                if (filter == null || filter.test(x.getMethodName())) {
                    p.accept(x);
                }
                return true;
            }
        }
        return new MethodInvokeVisitor(filter, p);
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofAggregate(Consumer<SQLAggregateExpr> p) {
        return new SQLASTVisitor() {
            public boolean visit(SQLAggregateExpr x) {
                p.accept(x);
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofAggregate(Predicate<String> filter, Consumer<SQLAggregateExpr> p) {
        return new SQLASTVisitor() {
            /** 访问 SQLAggregateExpr 时读取函数或方法名，由此处理该语法分支。 */
            public boolean visit(SQLAggregateExpr x) {
                if (filter == null || filter.test(x.getMethodName())) {
                    p.accept(x);
                }
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofCast(Consumer<SQLCastExpr> h) {
        return new SQLASTVisitor() {
            public boolean visit(SQLCastExpr x) {
                h.accept(x);
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofUnnest(Consumer<SQLUnnestTableSource> h) {
        return new SQLASTVisitor() {
            public boolean visit(SQLUnnestTableSource x) {
                h.accept(x);
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofExprTableSource(Consumer<SQLExprTableSource> h) {
        return new SQLASTVisitor() {
            public boolean visit(SQLExprTableSource x) {
                h.accept(x);
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofDelete(Consumer<SQLDeleteStatement> h) {
        return new SQLASTVisitor() {
            public boolean visit(SQLDeleteStatement x) {
                h.accept(x);
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofMerge(Consumer<SQLMergeStatement> h) {
        return new SQLASTVisitor() {
            public boolean visit(SQLMergeStatement x) {
                h.accept(x);
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofDeclare(Consumer<SQLDeclareStatement> h) {
        return new SQLASTVisitor() {
            public boolean visit(SQLDeclareStatement x) {
                h.accept(x);
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofIf(Consumer<SQLIfStatement> h) {
        return new SQLASTVisitor() {
            public boolean visit(SQLIfStatement x) {
                h.accept(x);
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofPropertyExpr(Consumer<SQLPropertyExpr> h) {
        return new SQLASTVisitor() {
            public boolean visit(SQLPropertyExpr x) {
                h.accept(x);
                return true;
            }
        };
    }

    /** 返回 SQLASTVisitor 实例，供调用方继续使用。 */
    static SQLASTVisitor ofIdentifier(Consumer<SQLIdentifierExpr> h) {
        return new SQLASTVisitor() {
            public boolean visit(SQLIdentifierExpr x) {
                h.accept(x);
                return true;
            }
        };
    }
}
