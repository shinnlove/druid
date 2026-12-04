package com.alibaba.druid.sql.dialect.doris.visitor;

import com.alibaba.druid.sql.dialect.doris.ast.DorisExprTableSource;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 doris 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface DorisASTVisitor extends SQLASTVisitor {
    /** 访问 DorisExprTableSource 后允许节点继续遍历其子项。 */
    default boolean visit(DorisExprTableSource x) { return true; }
    /** 离开 DorisExprTableSource 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(DorisExprTableSource x) {}
}
