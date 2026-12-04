package com.alibaba.druid.sql.dialect.databricks.visitor;

import com.alibaba.druid.sql.dialect.spark.visitor.SparkASTVisitor;

/** 组合 databricks 方言的访问器能力。由调用方根据访问目的选择相应实现。 */
public interface DatabricksASTASTVisitor extends SparkASTVisitor {
}
