package com.alibaba.druid.sql.dialect.redshift.stmt;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.redshift.visitor.RedshiftASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** redshift 方言语法树中的 RedshiftObject 契约，调用方可通过 accept0 操作相应节点。 */
public interface RedshiftObject extends SQLObject {
    /** 将通用访问器分派到 RedshiftASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    default void accept0(SQLASTVisitor v) {
        if (v instanceof RedshiftASTVisitor) {
            accept0((RedshiftASTVisitor) v);
        }
    }
    void accept0(RedshiftASTVisitor visitor);
}
