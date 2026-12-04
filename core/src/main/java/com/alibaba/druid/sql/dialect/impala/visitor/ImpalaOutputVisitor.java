package com.alibaba.druid.sql.dialect.impala.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveOutputVisitor;
import com.alibaba.druid.sql.dialect.impala.Impala;
import com.alibaba.druid.sql.dialect.impala.ast.ImpalaSQLPartitionValue;
import com.alibaba.druid.sql.dialect.impala.stmt.ImpalaCreateTableStatement;
import com.alibaba.druid.sql.dialect.impala.stmt.ImpalaInsertStatement;

import java.util.List;

/** 将 impala 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class ImpalaOutputVisitor extends HiveOutputVisitor implements ImpalaASTVisitor {
    /** 构造时将 impala 方言传给父类作为解析或输出上下文。 */
    public ImpalaOutputVisitor(StringBuilder appender) {
        super(appender, DbType.impala, Impala.DIALECT);
    }

    /** 构造时将 impala 方言传给父类作为解析或输出上下文。 */
    public ImpalaOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.impala, Impala.DIALECT, parameterized);
    }

    /** 访问过程中复用 print、printHints 处理本分支的数据。 */
    @Override
    protected void printJoinHint(SQLJoinTableSource x) {
        if (!x.getHints().isEmpty()) {
            print(' ');
            printHints(x.getHints());
        }
    }

    /** 将 CACHED IN、UNCACHED 等 SQL 片段写入访问器的输出。 */
    @Override
    protected void printCached(SQLCreateTableStatement x) {
        if (x instanceof ImpalaCreateTableStatement) {
            ImpalaCreateTableStatement createTable = (ImpalaCreateTableStatement) x;
            if (createTable.isCached()) {
                println();
                print0(ucase ? "CACHED IN " : "cached in ");
                createTable.getCachedPool().accept(this);
                if (createTable.getCachedReplication() != -1) {
                    print0(" WITH REPLICATION = ");
                    print0(String.valueOf(createTable.getCachedReplication()));
                }
            }
            if (createTable.isUnCached()) {
                println();
                print0(ucase ? "UNCACHED" : "uncached");
            }
        }
    }

    /** 输出 ImpalaCreateTableStatement 的 SQL 片段。 */
    @Override
    public boolean visit(ImpalaCreateTableStatement x) {
        printCreateTable(x, true, false);
        return false;
    }

    /** 输出 SQLCreateTableStatement 的 SQL 片段。 */
    @Override
    public boolean visit(SQLCreateTableStatement x) {
        if (x instanceof ImpalaCreateTableStatement) {
            return visit((ImpalaCreateTableStatement) x);
        }
        return super.visit(x);
    }

    /** 输出 SQLInsertStatement 的 SQL 片段。 */
    @Override
    public boolean visit(SQLInsertStatement x) {
        if (x instanceof ImpalaInsertStatement) {
            return visit((ImpalaInsertStatement) x);
        }
        return super.visit(x);
    }

    /** 输出 ImpalaInsertStatement 的 SQL 片段，涉及 with、upsert、overwrite 等，此分支使用 UPSERT、INTO 等关键字。 */
    @Override
    public boolean visit(ImpalaInsertStatement x) {
        SQLWithSubqueryClause with = x.getWith();
        if (with != null) {
            visit(with);
            println();
        }

        if (x.isUpsert()) {
            print0(ucase ? "UPSERT " : "upsert ");
            printHint(x, true);
            print0(ucase ? "INTO " : "into ");
        } else {
            print0(ucase ? "INSERT " : "insert ");
            printHint(x, true);
            if (x.isOverwrite()) {
                print0(ucase ? "OVERWRITE " : "overwrite ");
            } else {
                print0(ucase ? "INTO " : "into ");
            }
        }

        x.getTableSource().accept(this);

        String columnsString = x.getColumnsString();
        if (columnsString != null) {
            print0(columnsString);
        } else {
            printInsertColumns(x.getColumns());
        }

        if (!x.getValuesList().isEmpty()) {
            println();
            print0(ucase ? "VALUES " : "values ");
            printAndAccept(x.getValuesList(), ", ");
        } else {
            if (x.getQuery() != null) {
                println();
                printHint(x, false);
                x.getQuery().accept(this);
            }
        }

        return false;
    }

    /** 访问过程中复用 printHints、print 处理本分支的数据。 */
    private void printHint(ImpalaInsertStatement x, boolean isInsert) {
        List<SQLHint> hints = isInsert ? x.getInsertHints() : x.getSelectHints();
        if (!hints.isEmpty()) {
            printHints(hints);
            print(' ');
        }
    }

    /** 按 SQLCommentHint、SQLExprHint 等对象类型分派，相关处理可继续读 print0。 */
    private void printHints(List<SQLHint> hints) {
        for (SQLHint hint : hints) {
            if (hint instanceof SQLCommentHint) {
                print0((hint).toString());
            } else if (hint instanceof SQLExprHint) {
                print0("[");
                hint.accept(this);
                print0("]");
            }
        }
    }

    /** 访问过程中复用 println、print0 处理本分支的数据。 */
    @Override
    protected void printSortedBy(List<SQLSelectOrderByItem> sortedBy) {
        if (sortedBy.size() > 0) {
            println();
            print0(ucase ? "SORT BY (" : "sort by (");
            printAndAccept(sortedBy, ", ");
            print(')');
        }
    }

    /** 将 PARTITION BY 等 SQL 片段写入访问器的输出。 */
    @Override
    protected void printPartitionBy(SQLCreateTableStatement x) {
        SQLPartitionBy partitionBy = x.getPartitioning();
        if (partitionBy == null) {
            return;
        }
        println();
        print0(ucase ? "PARTITION BY " : "partition by ");
        partitionBy.accept(this);
    }

    /** 输出 SQLPartitionSingle 的 SQL 片段，涉及值列表。 */
    @Override
    public boolean visit(SQLPartitionSingle x) {
        ImpalaSQLPartitionValue values = (ImpalaSQLPartitionValue) x.getValues();
        values.accept(this);
        return false;
    }

    protected void printEncoding(SQLColumnDefinition x) {
        if (x.getEncode() != null) {
            print0(ucase ? " ENCODING " : " encoding ");
            x.getEncode().accept(this);
        }
    }

    protected void printCompression(SQLColumnDefinition x) {
        if (x.getCompression() != null) {
            print0(ucase ? " COMPRESSION " : " compression ");
            x.getCompression().accept(this);
        }
    }

    /** 输出 SQLPartitionValue 的 SQL 片段，此分支使用 VALUE、VALUES 关键字。 */
    @Override
    public boolean visit(SQLPartitionValue x) {
        if (x instanceof ImpalaSQLPartitionValue) {
            ImpalaSQLPartitionValue partitionValue = (ImpalaSQLPartitionValue) x;
            print0(ucase ? " PARTITION " : " partition ");
            if (partitionValue.getOperator() == SQLPartitionValue.Operator.Equal) {
                print0(ucase ? "VALUE" : "value");
                print0(" = ");
                if (partitionValue.getItems().size() == 1) {
                    // for single specific value
                    printExpr(partitionValue.getItems().get(0), parameterized);
                } else {
                    print("(");
                    printAndAccept(partitionValue.getItems(), ", ", false);
                    print(')');
                }
            } else {
                if (partitionValue.getLeftBound() != null) {
                    print(partitionValue.getLeftBound());
                    printOperator(partitionValue.getLeftOperator());
                }
                print0(ucase ? "VALUES" : "values");
                if (partitionValue.getRightBound() != null) {
                    printOperator(partitionValue.getRightOperator());
                    print(partitionValue.getRightBound());
                }
            }
        }

        return false;
    }

    private void printOperator(SQLPartitionValue.Operator operator) {
        switch (operator) {
            case LessThan:
                print0(" < ");
                break;
            case LessThanEqual:
                print0(" <= ");
                break;
            case In:
                print0(" IN ");
                break;
            case List:
                print0(" LIST ");
                break;
            default:
                throw new IllegalArgumentException("operator not support");
        }
    }

    /** 将 STRAIGHT_JOIN 等 SQL 片段写入访问器的输出。 */
    @Override
    public void printSqlSetQuantifier(SQLSelectQueryBlock x) {
        final int distinctOption = x.getDistionOption();
        if (SQLSetQuantifier.STRAIGHT_JOIN == distinctOption) {
            print0(ucase ? "STRAIGHT_JOIN " : "straight_join ");
        } else {
            super.printSqlSetQuantifier(x);
        }
    }

    /** 输出 SQLRefreshTableStatement 的 SQL 片段，涉及名称节点、分区清单，此分支使用 REFRESH 关键字。 */
    @Override
    public boolean visit(SQLRefreshTableStatement x) {
        print0(ucase ? "REFRESH " : "refresh ");
        x.getName().accept(this);
        if (!x.getPartitions().isEmpty()) {
            print0(ucase ? " PARTITION " : " partition ");
            printAndAccept(x.getPartitions(), ", ");
        }
        return false;
    }
}
