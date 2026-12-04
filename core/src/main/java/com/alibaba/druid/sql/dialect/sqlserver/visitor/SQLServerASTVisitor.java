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

import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerOutput;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerSelectQueryBlock;
import com.alibaba.druid.sql.dialect.sqlserver.ast.expr.SQLServerObjectReferenceExpr;
import com.alibaba.druid.sql.dialect.sqlserver.ast.stmt.*;
import com.alibaba.druid.sql.dialect.sqlserver.ast.stmt.SQLServerExecStatement.SQLServerParameter;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 sqlserver 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface SQLServerASTVisitor extends SQLASTVisitor {
    /** 把 SQLServerSelectQueryBlock 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(SQLServerSelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

    default void endVisit(SQLServerSelectQueryBlock x) {
        endVisit((SQLSelectQueryBlock) x);
    }

    /** 访问 SQLServerObjectReferenceExpr 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerObjectReferenceExpr x) {
        return true;
    }

    /** 离开 SQLServerObjectReferenceExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerObjectReferenceExpr x) {
    }

    /** 把 SQLServerInsertStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(SQLServerInsertStatement x) {
        return visit((SQLInsertStatement) x);
    }

    default void endVisit(SQLServerInsertStatement x) {
        endVisit((SQLInsertStatement) x);
    }

    /** 访问 SQLServerUpdateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerUpdateStatement x) {
        return true;
    }

    /** 离开 SQLServerUpdateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerUpdateStatement x) {
    }

    /** 访问 SQLServerExecStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerExecStatement x) {
        return true;
    }

    /** 离开 SQLServerExecStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerExecStatement x) {
    }

    /** 访问 SQLServerSetTransactionIsolationLevelStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerSetTransactionIsolationLevelStatement x) {
        return true;
    }

    /** 离开 SQLServerSetTransactionIsolationLevelStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerSetTransactionIsolationLevelStatement x) {
    }

    /** 访问 SQLServerOutput 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerOutput x) {
        return true;
    }

    /** 离开 SQLServerOutput 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerOutput x) {
    }

    /** 访问 SQLServerRollbackStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerRollbackStatement x) {
        return true;
    }

    /** 离开 SQLServerRollbackStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerRollbackStatement x) {
    }

    /** 访问 SQLServerWaitForStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerWaitForStatement x) {
        return true;
    }

    /** 离开 SQLServerWaitForStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerWaitForStatement x) {
    }

    /** 访问 SQLServerParameter 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerParameter x) {
        return true;
    }

    /** 离开 SQLServerParameter 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerParameter x) {
    }

    /** 访问 SQLServerTryCatchStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerTryCatchStatement x) {
        return true;
    }

    /** 离开 SQLServerTryCatchStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerTryCatchStatement x) {
    }

    /** 访问 SQLServerThrowStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLServerThrowStatement x) {
        return true;
    }

    /** 离开 SQLServerThrowStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLServerThrowStatement x) {
    }

}
