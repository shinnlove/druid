package com.alibaba.druid.sql.dialect.redshift.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLSetQuantifier;
import com.alibaba.druid.sql.ast.SQLTop;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGOutputVisitor;
import com.alibaba.druid.sql.dialect.redshift.Redshift;
import com.alibaba.druid.sql.dialect.redshift.stmt.*;

/** 将 redshift 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class RedshiftOutputVisitor extends PGOutputVisitor implements RedshiftASTVisitor {
    /** 构造时将 redshift 方言传给父类作为解析或输出上下文。 */
    public RedshiftOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.redshift, Redshift.dialect, parameterized);
    }

    /** 构造时将 redshift 方言传给父类作为解析或输出上下文。 */
    public RedshiftOutputVisitor(StringBuilder appender) {
        super(appender, DbType.redshift, Redshift.dialect);
    }

    /** 输出 RedshiftSelectQueryBlock 的 SQL 片段，涉及 top、distionOption、投影列清单，此分支使用 SELECT、ALL 等关键字。 */
    public boolean visit(RedshiftSelectQueryBlock x) {
        print0(ucase ? "SELECT " : "select ");

        SQLTop top = x.getTop();
        if (top != null) {
            visit(top);
            print(' ');
        }

        if (SQLSetQuantifier.ALL == x.getDistionOption()) {
            print0(ucase ? "ALL " : "all ");
        } else if (SQLSetQuantifier.DISTINCT == x.getDistionOption()) {
            print0(ucase ? "DISTINCT " : "distinct ");
        }

        printSelectList(x.getSelectList());
        printInto(x);
        printFrom(x);
        printWhere(x);
        printHierarchical(x);
        printGroupBy(x);
        printQualify(x);
        printOrderBy(x);
        printFetchFirst(x);
        printAfterFetch(x);

        return false;
    }

    /** 将 INTO、TEMP、TEMPORARY 等 SQL 片段写入访问器的输出。 */
    @Override
    protected void printInto(SQLSelectQueryBlock x) {
        if (x instanceof RedshiftSelectQueryBlock) {
            RedshiftSelectQueryBlock queryBlock = (RedshiftSelectQueryBlock) x;
            SQLExprTableSource into = x.getInto();
            if (into != null) {
                println();
                print0(ucase ? "INTO " : "into ");
                if (queryBlock.isInsertTemp()) {
                    print0(ucase ? "TEMP " : "temp ");
                }
                if (queryBlock.isInsertTemporary()) {
                    print0(ucase ? "TEMPORARY " : "temporary ");
                }
                if (queryBlock.isInsertTable()) {
                    print0(ucase ? "TABLE " : "table ");
                }
                into.accept(this);
            }
        } else {
            super.printInto(x);
        }
    }

    /** 输出 RedshiftCreateTableStatement 的 SQL 片段，涉及查询节点、backup、distStyle 等，此分支使用 AS、BACKUP 等关键字。 */
    @Override
    public boolean visit(RedshiftCreateTableStatement x) {
        printCreateTable(x, false);
        println();

        if (x.getSelect() != null) {
            println();
            print0(ucase ? "AS" : "as");
            println();
            x.getSelect().accept(this);
        }

        if (x.getBackup() != null) {
            print0(ucase ? "BACKUP " : "backup ");
            x.getBackup().accept(this);
            println();
        }
        if (x.getDistStyle() != null) {
            print0(ucase ? "DISTSTYLE " : "diststyle ");
            x.getDistStyle().accept(this);
            println();
        }
        if (x.getDistKey() != null) {
            print0(ucase ? "DISTKEY(" : "distkey(");
            x.getDistKey().accept(this);
            print0(")");
            println();
        }
        if (x.getSortKey() != null) {
            if (x.getSortKey().isCompound()) {
                print0(ucase ? "COMPOUND " : "compound ");
            } else if (x.getSortKey().isInterleaved()) {
                print0(ucase ? "INTERLEAVED " : "interleaved ");
            }

            if (!x.getSortKey().getColumns().isEmpty()) {
                print0(ucase ? "SORTKEY(" : "sortkey(");
                printAndAccept(x.getSortKey().getColumns(), ", ");
                print0(")");
            } else if (x.getSortKey().isAuto()) {
                print0(ucase ? "SORTKEY AUTO" : "sortkey auto");
            }
            println();
        }
        if (x.isEncodeAuto()) {
            print0(ucase ? "ENCODE AUTO" : "encode auto");
        }
        return false;
    }

    /** 输出 RedshiftColumnEncode 的 SQL 片段，涉及表达式，此分支使用 ENCODE 关键字。 */
    @Override
    public boolean visit(RedshiftColumnEncode x) {
        print0(ucase ? "ENCODE " : "encode ");
        x.getExpr().accept(this);
        return false;
    }

    /** 输出 RedshiftColumnKey 的 SQL 片段，涉及 distKey、sortKey，此分支使用 DISTKEY、SORTKEY 关键字。 */
    @Override
    public boolean visit(RedshiftColumnKey x) {
        if (x.isDistKey()) {
            print0(ucase ? "DISTKEY" : "distkey");
        }
        if (x.isSortKey()) {
            print0(ucase ? "SORTKEY" : "sortkey");
        }
        return false;
    }

    /** 访问过程中复用 print0、printExpr 处理本分支的数据。 */
    protected void printGeneratedAlways(SQLColumnDefinition x, boolean parameterized) {
        SQLExpr generatedAlwaysAs = x.getGeneratedAlwaysAs();
        if (generatedAlwaysAs != null) {
            print0(ucase ? " GENERATED BY DEFAULT AS " : " generated by default as ");
            printExpr(generatedAlwaysAs, parameterized);
        }

        SQLColumnDefinition.Identity identity = x.getIdentity();
        if (identity != null) {
            print(' ');
            identity.accept(this);
        }
    }

    /** 输出 SQLColumnDefinition.Identity 的 SQL 片段，涉及 seed、increment，此分支使用 IDENTITY 关键字。 */
    @Override
    public boolean visit(SQLColumnDefinition.Identity x) {
        print0(ucase ? "IDENTITY" : "identity");
        Integer seed = x.getSeed();
        if (seed != null) {
            print0(" (");
            print(seed);
            print0(", ");
            print(x.getIncrement());
            print(')');
        }
        return false;
    }
}
