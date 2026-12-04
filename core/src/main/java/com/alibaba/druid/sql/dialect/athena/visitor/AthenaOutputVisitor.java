package com.alibaba.druid.sql.dialect.athena.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.athena.Athena;
import com.alibaba.druid.sql.dialect.athena.ast.stmt.AthenaCreateTableStatement;
import com.alibaba.druid.sql.dialect.presto.visitor.PrestoOutputVisitor;

/** 将 athena 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class AthenaOutputVisitor extends PrestoOutputVisitor implements AthenaASTVisitor {
    /** 构造时将 athena 方言传给父类作为解析或输出上下文。 */
    public AthenaOutputVisitor(StringBuilder appender) {
        super(appender, DbType.athena, Athena.DIALECT);
    }

    /** 构造时将 athena 方言传给父类作为解析或输出上下文。 */
    public AthenaOutputVisitor(StringBuilder appender, boolean parameterized) {
    super(appender, DbType.athena, Athena.DIALECT, parameterized);
    }

    /** 复用同名重载，实际传入 (AthenaCreateTableStatement) x, printSelect。 */
    protected void printCreateTable(SQLCreateTableStatement x, boolean printSelect) {
        printCreateTable((AthenaCreateTableStatement) x, printSelect);
    }
    /** 将 CREATE、TABLE、IF NOT EXISTS 等 SQL 片段写入访问器的输出。 */
    protected void printCreateTable(AthenaCreateTableStatement x, boolean printSelect) {
        print0(ucase ? "CREATE " : "create ");
        printCreateTableFeatures(x);
        print0(ucase ? "TABLE " : "table ");

        if (x.isIfNotExists()) {
            print0(ucase ? "IF NOT EXISTS " : "if not exists ");
        }
        printTableSourceExpr(x.getTableSource().getExpr());
        printCreateTableAfterName(x);
        printTableElements(x.getTableElementList());
        printComment(x.getComment());
        printPartitionedBy(x);
        printClusteredBy(x);
        printIntoBuckets(x.getBuckets());
        printRowFormat(x);
        printStoredAs(x);
        printSerdeProperties(x.getSerdeProperties());
        printLocation(x);
    }

    /** 访问过程中复用 println、print0 处理本分支的数据。 */
    @Override
    protected void printTableOptionsPrefix(SQLCreateTableStatement x) {
        println();
        print0(ucase ? "TBLPROPERTIES (" : "tblproperties (");
        incrementIndent();
        println();
    }
}
