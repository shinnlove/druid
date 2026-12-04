package com.alibaba.druid.sql.dialect.doris.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLPivot;
import com.alibaba.druid.sql.ast.SQLSetQuantifier;
import com.alibaba.druid.sql.ast.SQLUnpivot;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLTableSampling;
import com.alibaba.druid.sql.dialect.doris.Doris;
import com.alibaba.druid.sql.dialect.doris.ast.DorisExprTableSource;
import com.alibaba.druid.sql.dialect.starrocks.visitor.StarRocksOutputVisitor;

import java.util.List;

/** 将 doris 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class DorisOutputVisitor extends StarRocksOutputVisitor implements DorisASTVisitor {
    /** 构造时将 doris 方言传给父类作为解析或输出上下文。 */
    public DorisOutputVisitor(StringBuilder appender) {
        super(appender, DbType.doris, Doris.DIALECT);
    }

    /** 构造时将 doris 方言传给父类作为解析或输出上下文。 */
    public DorisOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.doris, Doris.DIALECT, parameterized);
    }

    /** 将 ALL、DISTINCT、UNIQUE 等 SQL 片段写入访问器的输出。 */
    public void printSqlSetQuantifier(SQLSelectQueryBlock x) {
        final int distinctOption = x.getDistionOption();
        if (SQLSetQuantifier.ALL == distinctOption) {
            print0(ucase ? "ALL " : "all ");
        } else if (SQLSetQuantifier.DISTINCT == distinctOption) {
            print0(ucase ? "DISTINCT " : "distinct ");
        } else if (SQLSetQuantifier.UNIQUE == distinctOption) {
            print0(ucase ? "UNIQUE " : "unique ");
        } else if (SQLSetQuantifier.ALL_EXCEPT == distinctOption) {
            print0(ucase ? "ALL EXCEPT " : "all except ");
        }
    }

    /** 输出 DorisExprTableSource 的 SQL 片段，涉及表达式、分区清单、tablets 等，此分支使用 REPEATABLE、AS 关键字。 */
    @Override
    public boolean visit(DorisExprTableSource x) {
        printTableSourceExpr(x.getExpr());

        if (!x.getPartitions().isEmpty()) {
            println();
            print(ucase ? "PARTITION(" : "partition(");
            printAndAccept(x.getPartitions(), ", ");
            print(")");
        }

        if (!x.getTablets().isEmpty()) {
            println();
            print(ucase ? "TABLET(" : "tablet(");
            printAndAccept(x.getTablets(), ", ");
            print(")");
        }

        final SQLTableSampling sampling = x.getSampling();
        if (sampling != null) {
            println();
            sampling.accept(this);
        }

        if (x.getRepeatable() != null) {
            println();
            print0(ucase ? "REPEATABLE " : "repeatable ");
            x.getRepeatable().accept(this);
        }

        String alias = x.getAlias();
        List<SQLName> columns = x.getColumnsDirect();
        if (alias != null) {
            print(' ');
            if (columns != null && columns.size() > 0) {
                print0(ucase ? " AS " : " as ");
            } else if (x.isNeedAsTokenForAlias()) {
                print0(ucase ? "AS " : "as ");
            }
            print0(alias);
        }

        if (columns != null && columns.size() > 0) {
            print(" (");
            printAndAccept(columns, ", ");
            print(')');
        }

        SQLPivot pivot = x.getPivot();
        if (pivot != null) {
            println();
            pivot.accept(this);
        }

        SQLUnpivot unpivot = x.getUnpivot();
        if (unpivot != null) {
            println();
            unpivot.accept(this);
        }

        if (isPrettyFormat() && x.hasAfterComment()) {
            print(' ');
            printlnComment(x.getAfterCommentsDirect());
        }

        return false;
    }

    /** 输出 SQLTableSampling 的 SQL 片段，涉及 percent、rows、byteLength，此分支使用 TABLESAMPLE 关键字。 */
    @Override
    public boolean visit(SQLTableSampling x) {
        print0(ucase ? "TABLESAMPLE" : "tablesample");
        print('(');

        final SQLExpr percent = x.getPercent();
        if (percent != null) {
            percent.accept(this);
            print0(ucase ? " PERCENT" : " percent");
        }

        final SQLExpr rows = x.getRows();
        if (rows != null) {
            rows.accept(this);
            print0(ucase ? " ROWS" : " rows");
        }

        final SQLExpr size = x.getByteLength();
        if (size != null) {
            size.accept(this);
        }

        print(')');
        return false;
    }

    /** 将 INSERT OVERWRITE TABLE 等 SQL 片段写入访问器的输出。 */
    @Override
    public void printInsertOverWrite(SQLInsertStatement x) {
        print0(ucase ? "INSERT OVERWRITE TABLE " : "insert overwrite table ");
    }
}
