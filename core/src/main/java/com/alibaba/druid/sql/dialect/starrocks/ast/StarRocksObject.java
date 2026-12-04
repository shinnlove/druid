package com.alibaba.druid.sql.dialect.starrocks.ast;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.starrocks.visitor.StarRocksASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** starrocks 方言语法树中的 StarRocksObject 契约，调用方可通过 accept0、accept 操作相应节点。 */
public interface StarRocksObject extends SQLObject {
    void accept0(StarRocksASTVisitor v);

    /** 按 StarRocksASTVisitor 等对象类型分派，相关处理可继续读 accept0。 */
    @Override
    default void accept(SQLASTVisitor visitor) {
        if (visitor instanceof StarRocksASTVisitor) {
            accept0((StarRocksASTVisitor) visitor);
        }
    }
}
