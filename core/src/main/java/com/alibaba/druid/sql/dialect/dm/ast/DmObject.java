package com.alibaba.druid.sql.dialect.dm.ast;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.dm.visitor.DmASTVisitor;

/** dm 方言语法树中的 DmObject 契约，调用方可通过 accept0 操作相应节点。 */
public interface DmObject extends SQLObject {
    void accept0(DmASTVisitor visitor);
}
