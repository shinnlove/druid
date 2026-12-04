package com.alibaba.druid.sql.dialect.supersql.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoOutputVisitor;
import com.alibaba.druid.sql.dialect.supersql.SuperSql;

/** 将 supersql 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class SuperSqlOutputVisitor extends PrestoOutputVisitor implements SuperSqlASTVisitor {
    /** 构造时将 supersql 方言传给父类作为解析或输出上下文。 */
    public SuperSqlOutputVisitor(StringBuilder appender) {
        super(appender, DbType.supersql, SuperSql.DIALECT);
    }

    /** 构造时将 supersql 方言传给父类作为解析或输出上下文。 */
    public SuperSqlOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.supersql, SuperSql.DIALECT, parameterized);
    }

    /** 将 INSERT OVERWRITE TABLE 等 SQL 片段写入访问器的输出。 */
    @Override
    public void printInsertOverWrite(SQLInsertStatement x) {
        print0(ucase ? "INSERT OVERWRITE TABLE " : "insert overwrite table ");
    }
}
