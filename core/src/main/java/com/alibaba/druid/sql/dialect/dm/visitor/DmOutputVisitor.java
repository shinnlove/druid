package com.alibaba.druid.sql.dialect.dm.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.dm.Dm;
import com.alibaba.druid.sql.dialect.dm.ast.stmt.*;
import com.alibaba.druid.sql.dialect.dm.ast.stmt.DmSelectQueryBlock.FetchClause;
import com.alibaba.druid.sql.dialect.dm.ast.stmt.DmSelectQueryBlock.ForClause;
import com.alibaba.druid.sql.dialect.oracle.ast.expr.*;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.*;
import com.alibaba.druid.sql.dialect.oracle.visitor.OracleASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;

import java.util.List;

/** 将 dm 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class DmOutputVisitor extends SQLASTOutputVisitor implements DmASTVisitor, OracleASTVisitor {
    /** 构造时将 dm 方言传给父类作为解析或输出上下文。 */
    public DmOutputVisitor(StringBuilder appender) {
        super(appender, DbType.dm, Dm.DIALECT);
    }

    /** 构造时将 dm 方言传给父类作为解析或输出上下文。 */
    public DmOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.dm, Dm.DIALECT, parameterized);
    }

    /** 输出 FetchClause 的 SQL 片段，涉及选项、count，此分支使用 FETCH、FIRST 等关键字。 */
    @Override
    public boolean visit(FetchClause x) {
        print0(ucase ? "FETCH " : "fetch ");
        if (FetchClause.Option.FIRST.equals(x.getOption())) {
            print0(ucase ? "FIRST " : "first ");
        } else if (FetchClause.Option.NEXT.equals(x.getOption())) {
            print0(ucase ? "NEXT " : "next ");
        }
        x.getCount().accept(this);
        print0(ucase ? " ROWS ONLY" : " rows only");
        return false;
    }

    /** 输出 ForClause 的 SQL 片段，涉及选项、of、noWait 等，此分支使用 FOR、UPDATE 等关键字。 */
    @Override
    public boolean visit(ForClause x) {
        print0(ucase ? "FOR " : "for ");
        if (ForClause.Option.UPDATE.equals(x.getOption())) {
            print0(ucase ? "UPDATE" : "update");
        } else if (ForClause.Option.SHARE.equals(x.getOption())) {
            print0(ucase ? "SHARE" : "share");
        }

        if (x.getOf().size() > 0) {
            print0(ucase ? " OF " : " of ");
            for (int i = 0; i < x.getOf().size(); ++i) {
                if (i != 0) {
                    println(", ");
                }
                x.getOf().get(i).accept(this);
            }
        }

        if (x.isNoWait()) {
            print0(ucase ? " NOWAIT" : " nowait");
        } else if (x.getWaitTimeout() != null) {
            print0(ucase ? " WAIT " : " wait ");
            x.getWaitTimeout().accept(this);
        } else if (x.isSkipLocked()) {
            print0(ucase ? " SKIP LOCKED" : " skip locked");
        }

        return false;
    }

    /** 输出 DmSelectQueryBlock 的 SQL 片段，涉及 beforeCommentsDirect、parenthesized、distionOption 等，此分支使用 SELECT、ALL 等关键字。 */
    @Override
    public boolean visit(DmSelectQueryBlock x) {
        if ((!isParameterized()) && isPrettyFormat() && x.hasBeforeComment()) {
            printlnComments(x.getBeforeCommentsDirect());
        }

        final boolean bracket = x.isParenthesized();
        if (bracket) {
            print('(');
        }

        print0(ucase ? "SELECT " : "select ");

        if (SQLSetQuantifier.ALL == x.getDistionOption()) {
            print0(ucase ? "ALL " : "all ");
        } else if (SQLSetQuantifier.DISTINCT == x.getDistionOption()) {
            print0(ucase ? "DISTINCT " : "distinct ");
        } else if (SQLSetQuantifier.UNIQUE == x.getDistionOption()) {
            print0(ucase ? "UNIQUE " : "unique ");
        }

        SQLTop top = x.getTop();
        if (top != null) {
            top.accept(this);
            print(' ');
        }

        printSelectList(x.getSelectList());

        SQLExprTableSource into = x.getInto();
        if (into != null) {
            println();
            print0(ucase ? "INTO " : "into ");
            into.accept(this);
        }

        SQLTableSource from = x.getFrom();
        if (from != null) {
            println();
            print0(ucase ? "FROM " : "from ");
            printTableSource(from);
        }

        SQLExpr where = x.getWhere();
        if (where != null) {
            println();
            print0(ucase ? "WHERE " : "where ");
            printExpr(where, parameterized);
        }

        printHierarchical(x);

        SQLSelectGroupByClause groupBy = x.getGroupBy();
        if (groupBy != null) {
            println();
            visit(groupBy);
        }

        List<SQLWindow> windows = x.getWindows();
        if (windows != null && windows.size() > 0) {
            println();
            print0(ucase ? "WINDOW " : "window ");
            printAndAccept(windows, ", ");
        }

        SQLOrderBy orderBy = x.getOrderBy();
        if (orderBy != null) {
            println();
            orderBy.accept(this);
        }

        SQLLimit limit = x.getLimit();
        if (limit != null) {
            println();
            visit(limit);
        }

        FetchClause fetch = x.getFetch();
        if (fetch != null) {
            println();
            fetch.accept(this);
        }

        ForClause forClause = x.getForClause();
        if (forClause != null) {
            println();
            forClause.accept(this);
        }

        if (bracket) {
            print(')');
        }

        return false;
    }

    /** 输出 DmDeleteStatement 的 SQL 片段，涉及表来源、别名、WHERE 筛选条件，此分支使用 DELETE、FROM 等关键字。 */
    @Override
    public boolean visit(DmDeleteStatement x) {
        print0(ucase ? "DELETE " : "delete ");

        print0(ucase ? "FROM " : "from ");

        printTableSource(x.getTableSource());

        if (x.getAlias() != null) {
            print(' ');
            print0(x.getAlias());
        }

        SQLExpr where = x.getWhere();
        if (where != null) {
            println();
            print0(ucase ? "WHERE " : "where ");
            printExpr(where, parameterized);
        }

        return false;
    }

    /** 输出 DmInsertStatement 的 SQL 片段，涉及表来源、列清单、valuesList 列表等，此分支使用 INSERT INTO、VALUES 关键字。 */
    @Override
    public boolean visit(DmInsertStatement x) {
        print0(ucase ? "INSERT INTO " : "insert into ");

        x.getTableSource().accept(this);

        printInsertColumns(x.getColumns());

        if (!x.getValuesList().isEmpty()) {
            println();
            print0(ucase ? "VALUES" : "values");
            for (int i = 0, size = x.getValuesList().size(); i < size; ++i) {
                if (i != 0) {
                    print(',');
                }
                println();
                print('(');
                SQLInsertStatement.ValuesClause values = x.getValuesList().get(i);
                printAndAccept(values.getValues(), ", ");
                print(')');
            }
        }

        if (x.getQuery() != null) {
            println();
            x.getQuery().accept(this);
        }

        return false;
    }

    /** 输出 DmUpdateStatement 的 SQL 片段，涉及表来源、子项列表、FROM 子句中的数据来源等，此分支使用 UPDATE、SET 等关键字。 */
    @Override
    public boolean visit(DmUpdateStatement x) {
        print0(ucase ? "UPDATE " : "update ");

        printTableSource(x.getTableSource());

        println();
        print0(ucase ? "SET " : "set ");
        for (int i = 0, size = x.getItems().size(); i < size; ++i) {
            if (i != 0) {
                print0(", ");
            }
            SQLUpdateSetItem item = x.getItems().get(i);
            visit(item);
        }

        SQLTableSource from = x.getFrom();
        if (from != null) {
            println();
            print0(ucase ? "FROM " : "from ");
            printTableSource(from);
        }

        SQLExpr where = x.getWhere();
        if (where != null) {
            println();
            print0(ucase ? "WHERE " : "where ");
            printExpr(where, parameterized);
        }

        List<SQLExpr> returning = x.getReturning();
        if (returning != null && returning.size() > 0) {
            println();
            print0(ucase ? "RETURNING " : "returning ");
            printAndAccept(returning, ", ");
        }

        return false;
    }

    /** 输出 DmSelectStatement 的 SQL 片段，涉及查询节点。 */
    @Override
    public boolean visit(DmSelectStatement x) {
        return visit(x.getSelect());
    }

    /** 离开 DmSelectStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(DmSelectStatement x) {
    }

    // Oracle AST visitor default implementations for DM Oracle-compatibility
    /** 输出 OracleSelectQueryBlock 的 SQL 片段。 */
    @Override
    public boolean visit(OracleSelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

}
