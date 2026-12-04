package com.alibaba.druid.sql.dialect.supersql.ast;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.supersql.visitor.SuperSqlASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** supersql 方言语法树中的 SuperSqlObject 契约，调用方可通过 accept0、accept 操作相应节点。 */
public interface SuperSqlObject extends SQLObject {
    void accept0(SuperSqlASTVisitor visitor);

    /** 按 SuperSqlASTVisitor 等对象类型分派，相关处理可继续读 accept0。 */
    @Override
    default void accept(SQLASTVisitor visitor) {
        if (visitor instanceof SuperSqlASTVisitor) {
            accept0((SuperSqlASTVisitor) visitor);
        }
    }
}
