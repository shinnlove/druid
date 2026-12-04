package com.alibaba.druid.sql.dialect.dm.visitor;

import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.dialect.dm.ast.stmt.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 dm 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface DmASTVisitor extends SQLASTVisitor {
    default void endVisit(DmSelectQueryBlock x) {
        endVisit((SQLSelectQueryBlock) x);
    }

    /** 把 DmSelectQueryBlock 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(DmSelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

    /** 离开 DmSelectQueryBlock.FetchClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DmSelectQueryBlock.FetchClause x) {
    }

    /** 访问 DmSelectQueryBlock.FetchClause 后允许节点继续遍历其子项。 */
    default boolean visit(DmSelectQueryBlock.FetchClause x) {
        return true;
    }

    /** 离开 DmSelectQueryBlock.ForClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DmSelectQueryBlock.ForClause x) {
    }

    /** 访问 DmSelectQueryBlock.ForClause 后允许节点继续遍历其子项。 */
    default boolean visit(DmSelectQueryBlock.ForClause x) {
        return true;
    }

    /** 离开 DmDeleteStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DmDeleteStatement x) {
    }

    /** 访问 DmDeleteStatement 后允许节点继续遍历其子项。 */
    default boolean visit(DmDeleteStatement x) {
        return true;
    }

    /** 离开 DmInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DmInsertStatement x) {
    }

    /** 访问 DmInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(DmInsertStatement x) {
        return true;
    }

    default void endVisit(DmSelectStatement x) {
        endVisit((SQLSelectStatement) x);
    }

    /** 把 DmSelectStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    default boolean visit(DmSelectStatement x) {
        return visit((SQLSelectStatement) x);
    }

    /** 离开 DmUpdateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DmUpdateStatement x) {
    }

    /** 访问 DmUpdateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(DmUpdateStatement x) {
        return true;
    }
}
