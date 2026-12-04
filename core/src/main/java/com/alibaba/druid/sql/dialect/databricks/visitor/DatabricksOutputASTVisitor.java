package com.alibaba.druid.sql.dialect.databricks.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.databricks.DataBricks;
import com.alibaba.druid.sql.dialect.hive.stmt.HiveCreateTableStatement;
import com.alibaba.druid.sql.dialect.spark.visitor.SparkOutputASTVisitor;

/** 组合 databricks 方言的访问器能力。由 SparkOutputASTVisitor 提供基础实现。 */
public class DatabricksOutputASTVisitor extends SparkOutputASTVisitor implements DatabricksASTASTVisitor {
    /** 构造时将 databricks 方言传给父类作为解析或输出上下文。 */
    public DatabricksOutputASTVisitor(StringBuilder appender) {
        super(appender, DbType.databricks, DataBricks.DIALECT);
    }

    /** 按 HiveCreateTableStatement 等对象类型分派，相关处理可继续读 println、print0。 */
    @Override
    protected void printTableOptionsPrefix(SQLCreateTableStatement x) {
        println();
        if (x instanceof HiveCreateTableStatement && ((HiveCreateTableStatement) x).getUsing() != null) {
            print0(ucase ? "OPTIONS (" : "options (");
        } else {
            print0(ucase ? "TBLPROPERTIES (" : "tblproperties (");
        }
        incrementIndent();
        println();
    }
}
