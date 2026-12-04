package com.alibaba.druid.sql.dialect.presto.visitor;

import com.alibaba.druid.sql.dialect.presto.ast.PrestoColumnWith;
import com.alibaba.druid.sql.dialect.presto.ast.PrestoDateTimeExpr;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoAlterFunctionStatement;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoAlterSchemaStatement;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoCreateTableStatement;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoDeallocatePrepareStatement;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoExecuteStatement;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoPrepareStatement;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 presto 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface PrestoASTVisitor extends SQLASTVisitor {
    /** 访问 PrestoCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PrestoCreateTableStatement x) {
        return true;
    }

    /** 离开 PrestoCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PrestoCreateTableStatement x) {
    }

    /** 访问 PrestoAlterFunctionStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PrestoAlterFunctionStatement x) {
        return true;
    }

    /** 离开 PrestoAlterFunctionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PrestoAlterFunctionStatement x) {
    }

    /** 访问 PrestoAlterSchemaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PrestoAlterSchemaStatement x) {
        return true;
    }

    /** 离开 PrestoAlterSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PrestoAlterSchemaStatement x) {
    }

    /** 访问 PrestoPrepareStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PrestoPrepareStatement x) {
        return true;
    }

    /** 离开 PrestoPrepareStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PrestoPrepareStatement x) {
    }

    /** 访问 PrestoExecuteStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PrestoExecuteStatement x) {
        return true;
    }

    /** 离开 PrestoExecuteStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PrestoExecuteStatement x) {
    }

    /** 访问 PrestoDeallocatePrepareStatement 后允许节点继续遍历其子项。 */
    default boolean visit(PrestoDeallocatePrepareStatement x) {
        return true;
    }

    /** 离开 PrestoDeallocatePrepareStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PrestoDeallocatePrepareStatement x) {
    }

    /** 访问 PrestoColumnWith 后允许节点继续遍历其子项。 */
    default boolean visit(PrestoColumnWith x) { return true; }

    /** 离开 PrestoColumnWith 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PrestoColumnWith x) {
    }

    /** 访问 PrestoDateTimeExpr 后允许节点继续遍历其子项。 */
    default boolean visit(PrestoDateTimeExpr x) {
        return true;
    }

    /** 离开 PrestoDateTimeExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(PrestoDateTimeExpr x) {
    }

}
