package com.alibaba.druid.sql.dialect.clickhouse.visitor;

import com.alibaba.druid.sql.dialect.clickhouse.ast.CKAlterTableUpdateStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKCreateMaterializedViewStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKCreateTableStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKDropTableStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKSelectQueryBlock;
import com.alibaba.druid.sql.dialect.clickhouse.ast.ClickhouseColumnCodec;
import com.alibaba.druid.sql.dialect.clickhouse.ast.ClickhouseColumnTTL;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 clickhouse 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface CKASTVisitor extends SQLASTVisitor {
    /** 访问 CKCreateTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(CKCreateTableStatement x) {
        return true;
    }

    /** 离开 CKCreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(CKCreateTableStatement x) {
    }

    /** 访问 CKSelectQueryBlock 后允许节点继续遍历其子项。 */
    default boolean visit(CKSelectQueryBlock x) {
        return true;
    }

    /** 离开 CKSelectQueryBlock 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(CKSelectQueryBlock x) {
    }

    /** 访问 CKAlterTableUpdateStatement 后允许节点继续遍历其子项。 */
    default boolean visit(CKAlterTableUpdateStatement x) {
        return true;
    }

    /** 离开 CKAlterTableUpdateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(CKAlterTableUpdateStatement x) {
    }

    /** 访问 ClickhouseColumnCodec 后允许节点继续遍历其子项。 */
    default boolean visit(ClickhouseColumnCodec x) {
        return true;
    }

    /** 离开 ClickhouseColumnCodec 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ClickhouseColumnCodec x) {
    }

    /** 访问 ClickhouseColumnTTL 后允许节点继续遍历其子项。 */
    default boolean visit(ClickhouseColumnTTL x) {
        return true;
    }

    /** 离开 ClickhouseColumnTTL 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(ClickhouseColumnTTL x) {
    }

    /** 访问 CKDropTableStatement 后允许节点继续遍历其子项。 */
    default boolean visit(CKDropTableStatement x) {
        return true;
    }

    /** 离开 CKDropTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(CKDropTableStatement x) {
    }

    /** 访问 CKCreateMaterializedViewStatement 后允许节点继续遍历其子项。 */
    default boolean visit(CKCreateMaterializedViewStatement x) {
        return true;
    }

    /** 离开 CKCreateMaterializedViewStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(CKCreateMaterializedViewStatement x) {
    }
}
