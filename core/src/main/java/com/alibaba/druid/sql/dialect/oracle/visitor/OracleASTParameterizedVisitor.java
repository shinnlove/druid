package com.alibaba.druid.sql.dialect.oracle.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.visitor.SQLASTParameterizedVisitor;

import java.util.List;

/** 组合 oracle 方言的访问器能力。由 SQLASTParameterizedVisitor 提供基础实现。 */
public class OracleASTParameterizedVisitor extends SQLASTParameterizedVisitor implements OracleASTVisitor {
    /** 构造时将 oracle 方言传给父类作为解析或输出上下文。 */
    public OracleASTParameterizedVisitor() {
        super(DbType.oracle);
    }

    /** 构造时将 oracle 方言传给父类作为解析或输出上下文。 */
    public OracleASTParameterizedVisitor(List<Object> parameters) {
        super(DbType.oracle, parameters);
    }
}
