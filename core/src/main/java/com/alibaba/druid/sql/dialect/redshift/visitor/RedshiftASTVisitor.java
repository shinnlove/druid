package com.alibaba.druid.sql.dialect.redshift.visitor;

import com.alibaba.druid.sql.dialect.redshift.stmt.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 redshift 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface RedshiftASTVisitor extends SQLASTVisitor {
    /** 访问 RedshiftSelectQueryBlock 后允许节点继续遍历其子项。 */
    default boolean visit(RedshiftSelectQueryBlock x) {
        return true;
    }
    /** 离开 RedshiftSelectQueryBlock 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(RedshiftSelectQueryBlock x) {}
    /** 访问 RedshiftSortKey 后允许节点继续遍历其子项。 */
    default boolean visit(RedshiftSortKey x) {
        return true;
    }
    /** 离开 RedshiftSortKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(RedshiftSortKey x) {}
    /** 访问 RedshiftCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(RedshiftCreateTableStatement x) {
        return true;
    }
    /** 离开 RedshiftCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(RedshiftCreateTableStatement x) {}
    /** 访问 RedshiftColumnEncode 后允许节点继续遍历其子项。 */
    default boolean visit(RedshiftColumnEncode x) { return true; }
    /** 离开 RedshiftColumnEncode 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(RedshiftColumnEncode x) {}

    /** 访问 RedshiftColumnKey 后允许节点继续遍历其子项。 */
    default boolean visit(RedshiftColumnKey x) {
        return true;
    }

    /** 离开 RedshiftColumnKey 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(RedshiftColumnKey x) {
    }
}
