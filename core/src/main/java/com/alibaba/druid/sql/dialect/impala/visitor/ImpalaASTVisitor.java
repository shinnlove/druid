package com.alibaba.druid.sql.dialect.impala.visitor;

import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.dialect.impala.stmt.ImpalaCreateTableStatement;
import com.alibaba.druid.sql.dialect.impala.stmt.ImpalaInsertStatement;

/** 接收 impala 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface ImpalaASTVisitor extends HiveASTVisitor {
    /** 访问 ImpalaCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(ImpalaCreateTableStatement x) {
        return true;
    }

    /** 离开 ImpalaCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ImpalaCreateTableStatement x) {
    }

    /** 访问 ImpalaInsertStatement 后允许节点继续遍历其子项。 */
    default boolean visit(ImpalaInsertStatement x) {
        return true;
    }

    /** 离开 ImpalaInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ImpalaInsertStatement x) {
    }
}
