package com.alibaba.druid.sql.dialect.athena.visitor;

import com.alibaba.druid.sql.dialect.athena.ast.stmt.AthenaCreateTableStatement;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;

/** 接收 athena 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface AthenaASTVisitor extends PrestoASTVisitor {
    /** 访问 AthenaCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(AthenaCreateTableStatement x) {
        return true;
    }

    /** 离开 AthenaCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(AthenaCreateTableStatement x) {
    }
}
