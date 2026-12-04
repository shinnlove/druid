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
package com.alibaba.druid.sql.dialect.db2.visitor;

import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 db2 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface DB2ASTVisitor extends SQLASTVisitor {
    /** 把 DB2SelectQueryBlock 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(DB2SelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

    default void endVisit(DB2SelectQueryBlock x) {
        endVisit((SQLSelectQueryBlock) x);
    }

    /** 访问 DB2ValuesStatement 后允许节点继续遍历其子项。 */
    default boolean visit(DB2ValuesStatement x) {
        return true;
    }

    /** 离开 DB2ValuesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DB2ValuesStatement x) {
    }

    /** 把 DB2CreateTableStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(DB2CreateTableStatement x) {
        return visit((SQLCreateTableStatement) x);
    }

    default void endVisit(DB2CreateTableStatement x) {
        endVisit((SQLCreateTableStatement) x);
    }

    /** 访问 DB2CreateSchemaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(DB2CreateSchemaStatement x) {
        return true;
    }

    /** 离开 DB2CreateSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DB2CreateSchemaStatement x) {
    }

    /** 访问 DB2DropSchemaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(DB2DropSchemaStatement x) {
        return true;
    }

    /** 离开 DB2DropSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DB2DropSchemaStatement x) {
    }
}
