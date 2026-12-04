/**
 * Alipay.com Inc.
 * Copyright (c) 2004-2018 All Rights Reserved.
 */
package com.alibaba.druid.sql.dialect.spark.visitor;

import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.dialect.spark.ast.SparkCreateTableStatement;
import com.alibaba.druid.sql.dialect.spark.ast.stmt.SparkCacheTableStatement;
import com.alibaba.druid.sql.dialect.spark.ast.stmt.SparkCreateScanStatement;

/**
 * 接收 spark 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。
 *
 * @author peiheng.qph
 * @version $Id: AntsparkVisitor.java, v 0.1 2018年09月14日 15:07 peiheng.qph Exp $
 */
public interface SparkASTVisitor extends HiveASTVisitor {
    /** 访问 SparkCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SparkCreateTableStatement x) {
        return true;
    }

    /** 离开 SparkCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SparkCreateTableStatement x) {}

    /** 访问 SparkCreateScanStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SparkCreateScanStatement x) {
        return true;
    }

    /** 离开 SparkCreateScanStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SparkCreateScanStatement x) {
    }

    /** 访问 SparkCacheTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SparkCacheTableStatement x) {
        return true;
    }

    /** 离开 SparkCacheTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SparkCacheTableStatement x) {
    }
}
