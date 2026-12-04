package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 PARTITION 语法节点。 */
public abstract class SQLPartition extends SQLObjectImpl {
    /** 此实现没有提供该操作，调用 accept0 会抛出 UnsupportedOperationException。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        throw new UnsupportedOperationException();
    }

    /** 此实现没有提供该操作，调用 clone 会抛出 UnsupportedOperationException。 */
    @Override
    public SQLPartition clone() {
        throw new UnsupportedOperationException();
    }
}
