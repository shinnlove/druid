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
package com.alibaba.druid.sql.dialect.hive.visitor;

import com.alibaba.druid.sql.dialect.hive.ast.HiveAddJarStatement;
import com.alibaba.druid.sql.dialect.hive.ast.HiveInsert;
import com.alibaba.druid.sql.dialect.hive.ast.HiveInsertStatement;
import com.alibaba.druid.sql.dialect.hive.ast.HiveMultiInsertStatement;
import com.alibaba.druid.sql.dialect.hive.stmt.HiveCreateFunctionStatement;
import com.alibaba.druid.sql.dialect.hive.stmt.HiveCreateTableStatement;
import com.alibaba.druid.sql.dialect.hive.stmt.HiveLoadDataStatement;
import com.alibaba.druid.sql.dialect.hive.stmt.HiveMsckRepairStatement;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 hive 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface HiveASTVisitor extends SQLASTVisitor {
    /** 访问 HiveInsert 后允许节点继续遍历其子项。 */
    default boolean visit(HiveInsert x) {
        return true;
    }

    /** 离开 HiveInsert 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(HiveInsert x) {
    }

    /** 访问 HiveMultiInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(HiveMultiInsertStatement x) {
        return true;
    }

    /** 离开 HiveMultiInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(HiveMultiInsertStatement x) {
    }

    /** 访问 HiveInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(HiveInsertStatement x) {
        return true;
    }

    /** 离开 HiveInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(HiveInsertStatement x) {
    }

    /** 访问 HiveCreateFunctionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(HiveCreateFunctionStatement x) {
        return true;
    }

    /** 离开 HiveCreateFunctionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(HiveCreateFunctionStatement x) {
    }

    /** 访问 HiveLoadDataStatement 后允许节点继续遍历其子项。 */
    default boolean visit(HiveLoadDataStatement x) {
        return true;
    }

    /** 离开 HiveLoadDataStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(HiveLoadDataStatement x) {
    }

    /** 访问 HiveMsckRepairStatement 后允许节点继续遍历其子项。 */
    default boolean visit(HiveMsckRepairStatement x) {
        return true;
    }

    /** 离开 HiveMsckRepairStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(HiveMsckRepairStatement x) {
    }

    /** 访问 HiveAddJarStatement 后允许节点继续遍历其子项。 */
    default boolean visit(HiveAddJarStatement x) {
        return true;
    }

    /** 离开 HiveAddJarStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(HiveAddJarStatement x) {
    }

    /** 访问 HiveCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(HiveCreateTableStatement x) {
        return true;
    }

    /** 离开 HiveCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(HiveCreateTableStatement x) {
    }
}
