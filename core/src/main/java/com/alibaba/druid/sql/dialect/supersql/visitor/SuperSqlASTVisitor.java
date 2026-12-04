package com.alibaba.druid.sql.dialect.supersql.visitor;

import com.alibaba.druid.sql.dialect.presto.visitor.PrestoASTVisitor;

/** 组合 supersql 方言的访问器能力。由调用方根据访问目的选择相应实现。 */
public interface SuperSqlASTVisitor extends PrestoASTVisitor {
}
