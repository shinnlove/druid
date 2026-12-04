package com.alibaba.druid.sql.dialect.bigquery.visitor;

import com.alibaba.druid.sql.dialect.bigquery.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 bigquery 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface BigQueryVisitor extends SQLASTVisitor {
    /** 访问 BigQuerySelectQueryBlock 后允许节点继续遍历其子项。 */
    default boolean visit(BigQuerySelectQueryBlock x) {
        return true;
    }

    /** 离开 BigQuerySelectQueryBlock 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQuerySelectQueryBlock x) {
    }

    /** 访问 BigQuerySelectQueryBlock.DifferentialPrivacy 后允许节点继续遍历其子项。 */
    default boolean visit(BigQuerySelectQueryBlock.DifferentialPrivacy x) {
        return true;
    }

    /** 离开 BigQuerySelectQueryBlock.DifferentialPrivacy 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQuerySelectQueryBlock.DifferentialPrivacy x) {
    }

    /** 访问 BigQueryAssertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(BigQueryAssertStatement x) {
        return true;
    }

    /** 离开 BigQueryAssertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQueryAssertStatement x) {
    }

    /** 访问 BigQueryCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(BigQueryCreateTableStatement x) {
        return true;
    }

    /** 离开 BigQueryCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQueryCreateTableStatement x) {
    }

    /** 访问 BigQueryCharExpr 后允许节点继续遍历其子项。 */
    default boolean visit(BigQueryCharExpr x) {
        return true;
    }

    /** 离开 BigQueryCharExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQueryCharExpr x) {
    }

    /** 访问 BigQueryExecuteImmediateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(BigQueryExecuteImmediateStatement x) {
        return true;
    }

    /** 离开 BigQueryExecuteImmediateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQueryExecuteImmediateStatement x) {
    }

    /** 访问 BigQueryCreateModelStatement 后允许节点继续遍历其子项。 */
    default boolean visit(BigQueryCreateModelStatement x) {
        return true;
    }

    /** 离开 BigQueryCreateModelStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQueryCreateModelStatement x) {
    }

    /** 访问 BigQueryModelExpr 后允许节点继续遍历其子项。 */
    default boolean visit(BigQueryModelExpr x) {
        return true;
    }

    /** 离开 BigQueryModelExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQueryModelExpr x) {
    }

    /** 访问 BigQueryTableExpr 后允许节点继续遍历其子项。 */
    default boolean visit(BigQueryTableExpr x) {
        return true;
    }

    /** 离开 BigQueryTableExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQueryTableExpr x) {
    }

    /** 访问 BigQueryExportDataStatement 后允许节点继续遍历其子项。 */
    default boolean visit(BigQueryExportDataStatement x) {
        return true;
    }

    /** 离开 BigQueryExportDataStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(BigQueryExportDataStatement x) {
    }
}
