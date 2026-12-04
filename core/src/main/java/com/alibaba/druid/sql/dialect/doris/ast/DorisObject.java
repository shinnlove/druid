package com.alibaba.druid.sql.dialect.doris.ast;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.doris.visitor.DorisASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** doris 方言语法树中的 DorisObject 契约，调用方可通过 accept0 操作相应节点。 */
public interface DorisObject extends SQLObject {
    /** 将通用访问器分派到 DorisASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    default void accept0(SQLASTVisitor v) {
        if (v instanceof DorisASTVisitor) {
            accept0((DorisASTVisitor) v);
        }
    }
    void accept0(DorisASTVisitor visitor);
}
