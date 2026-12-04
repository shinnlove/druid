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
package com.alibaba.druid.sql.dialect.oscar.visitor;

import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.oscar.ast.stmt.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 oscar 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface OscarASTVisitor extends SQLASTVisitor {
    default void endVisit(OscarSelectQueryBlock x) {
        endVisit((SQLSelectQueryBlock) x);
    }

    /** 把 OscarSelectQueryBlock 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OscarSelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

    /** 离开 OscarSelectQueryBlock.FetchClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarSelectQueryBlock.FetchClause x) {
    }

    /** 访问 OscarSelectQueryBlock.FetchClause 后允许节点继续遍历其子项。 */
    default boolean visit(OscarSelectQueryBlock.FetchClause x) {
        return true;
    }

    /** 离开 OscarSelectQueryBlock.ForClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarSelectQueryBlock.ForClause x) {
    }

    /** 访问 OscarSelectQueryBlock.ForClause 后允许节点继续遍历其子项。 */
    default boolean visit(OscarSelectQueryBlock.ForClause x) {
        return true;
    }

    /** 离开 OscarDeleteStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarDeleteStatement x) {
    }

    /** 访问 OscarDeleteStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OscarDeleteStatement x) {
        return true;
    }

    /** 离开 OscarInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarInsertStatement x) {}

    /** 访问 OscarInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OscarInsertStatement x) {
        return true;
    }

    default void endVisit(OscarSelectStatement x) {
        endVisit((SQLSelectStatement) x);
    }

    /** 把 OscarSelectStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(OscarSelectStatement x) {
        return visit((SQLSelectStatement) x);
    }

    /** 离开 OscarUpdateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarUpdateStatement x) {
    }

    /** 访问 OscarUpdateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OscarUpdateStatement x) {
        return true;
    }

    /** 离开 OscarFunctionTableSource 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarFunctionTableSource x) {
    }

    /** 访问 OscarFunctionTableSource 后允许节点继续遍历其子项。 */
    default boolean visit(OscarFunctionTableSource x) {
        return true;
    }

    /** 离开 OscarShowStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarShowStatement x) {
    }

    /** 访问 OscarShowStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OscarShowStatement x) {
        return true;
    }

    /** 离开 OscarStartTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarStartTransactionStatement x) {
    }

    /** 访问 OscarStartTransactionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OscarStartTransactionStatement x) {
        return true;
    }

    /** 离开 OscarConnectToStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarConnectToStatement x) {
    }

    /** 访问 OscarConnectToStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OscarConnectToStatement x) {
        return true;
    }

    /** 离开 OscarCreateSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarCreateSchemaStatement x) {
    }

    /** 访问 OscarCreateSchemaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OscarCreateSchemaStatement x) {
        return true;
    }

    /** 离开 OscarDropSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarDropSchemaStatement x) {
    }

    /** 访问 OscarDropSchemaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OscarDropSchemaStatement x) {
        return true;
    }

    /** 离开 OscarAlterSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(OscarAlterSchemaStatement x) {
    }

    /** 访问 OscarAlterSchemaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(OscarAlterSchemaStatement x) {
        return true;
    }
}
