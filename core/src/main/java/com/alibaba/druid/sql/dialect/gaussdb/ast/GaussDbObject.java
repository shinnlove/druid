package com.alibaba.druid.sql.dialect.gaussdb.ast;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.gaussdb.visitor.GaussDbASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** gaussdb 方言语法树中的 GaussDbObject 契约，调用方可通过 accept0 操作相应节点。 */
public interface GaussDbObject extends SQLObject {
    /** 将通用访问器分派到 GaussDbASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    default void accept0(SQLASTVisitor v) {
        if (v instanceof GaussDbASTVisitor) {
            accept0((GaussDbASTVisitor) v);
        }
    }
    void accept0(GaussDbASTVisitor visitor);
}
