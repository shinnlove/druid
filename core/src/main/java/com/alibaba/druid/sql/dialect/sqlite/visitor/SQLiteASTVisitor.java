package com.alibaba.druid.sql.dialect.sqlite.visitor;

import com.alibaba.druid.sql.dialect.sqlite.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 sqlite 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface SQLiteASTVisitor extends SQLASTVisitor {
    /** 访问 SQLitePragmaStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLitePragmaStatement x) {
        return true;
    }

    /** 离开 SQLitePragmaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLitePragmaStatement x) {
    }

    /** 访问 SQLiteAttachStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLiteAttachStatement x) {
        return true;
    }

    /** 离开 SQLiteAttachStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLiteAttachStatement x) {
    }

    /** 访问 SQLiteDetachStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLiteDetachStatement x) {
        return true;
    }

    /** 离开 SQLiteDetachStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLiteDetachStatement x) {
    }

    /** 访问 SQLiteVacuumStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLiteVacuumStatement x) {
        return true;
    }

    /** 离开 SQLiteVacuumStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLiteVacuumStatement x) {
    }

    /** 访问 SQLiteReindexStatement 后允许节点继续遍历其子项。 */
    default boolean visit(SQLiteReindexStatement x) {
        return true;
    }

    /** 离开 SQLiteReindexStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(SQLiteReindexStatement x) {
    }
}
