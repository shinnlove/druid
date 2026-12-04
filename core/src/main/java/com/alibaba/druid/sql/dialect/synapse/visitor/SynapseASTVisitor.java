package com.alibaba.druid.sql.dialect.synapse.visitor;

import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;
import com.alibaba.druid.sql.dialect.synapse.ast.stmt.SynapseCreateTableStatement;

/** 接收 synapse 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface SynapseASTVisitor extends SQLServerASTVisitor {
    /** 访问 SynapseCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SynapseCreateTableStatement x) {
        return true;
    }

    /** 离开 SynapseCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SynapseCreateTableStatement x) {
    }
}
