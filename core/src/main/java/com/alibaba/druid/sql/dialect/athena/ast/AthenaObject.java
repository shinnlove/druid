package com.alibaba.druid.sql.dialect.athena.ast;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.athena.visitor.AthenaASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** athena 方言语法树中的 AthenaObject 契约，调用方可通过 accept0、accept 操作相应节点。 */
public interface AthenaObject extends SQLObject {
    void accept0(AthenaASTVisitor visitor);

    /** 按 AthenaASTVisitor 等对象类型分派，相关处理可继续读 accept0。 */
    @Override
    default void accept(SQLASTVisitor visitor) {
        if (visitor instanceof AthenaASTVisitor) {
            accept0((AthenaASTVisitor) visitor);
        }
    }
}
