package com.alibaba.druid.sql.dialect.gaussdb.visitor;

import com.alibaba.druid.sql.dialect.gaussdb.ast.GaussDbDistributeBy;
import com.alibaba.druid.sql.dialect.gaussdb.ast.stmt.GaussDbCreateTableStatement;
import com.alibaba.druid.sql.dialect.gaussdb.ast.stmt.GaussDbInsertStatement;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;

/** 接收 gaussdb 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface GaussDbASTVisitor extends PGASTVisitor {
    /** 访问 GaussDbCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(GaussDbCreateTableStatement x) {
        return true;
    }
    /** 离开 GaussDbCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(GaussDbCreateTableStatement x) {
    }
    /** 访问 GaussDbDistributeBy 后允许节点继续遍历其子项。 */
    default boolean visit(GaussDbDistributeBy x) {
        return true;
    }
    /** 离开 GaussDbDistributeBy 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(GaussDbDistributeBy x) {
    }

    /** 访问 GaussDbInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(GaussDbInsertStatement x) {
        return true;
    }

    /** 离开 GaussDbInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(GaussDbInsertStatement x) {
    }
}
