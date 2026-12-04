package com.alibaba.druid.sql.dialect.starrocks.visitor;

import com.alibaba.druid.sql.dialect.starrocks.ast.statement.StarRocksCreateTableStatement;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 starrocks 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface StarRocksASTVisitor extends SQLASTVisitor {
    /** 访问 StarRocksCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(StarRocksCreateTableStatement x) {
        return true;
    }

    /** 离开 StarRocksCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(StarRocksCreateTableStatement x) {
    }
}
