package com.alibaba.druid.sql.dialect.starrocks.ast;

import com.alibaba.druid.sql.ast.statement.SQLTableConstraint;
import com.alibaba.druid.sql.ast.statement.SQLUnique;
import com.alibaba.druid.sql.dialect.starrocks.visitor.StarRocksASTVisitor;

/** starrocks 方言的 AGGREGATE KEY 语法节点。 */
public class StarRocksAggregateKey extends SQLUnique implements SQLTableConstraint, StarRocksObject {
    /** 沿用父类 accept0 的实现。 */
    @Override
    public void accept0(StarRocksASTVisitor v) {
        super.accept0(v);
    }
}
