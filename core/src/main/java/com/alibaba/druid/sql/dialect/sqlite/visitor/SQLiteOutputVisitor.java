package com.alibaba.druid.sql.dialect.sqlite.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.sqlite.SQLite;
import com.alibaba.druid.sql.dialect.sqlite.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;

/** 将 sqlite 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class SQLiteOutputVisitor extends SQLASTOutputVisitor implements SQLiteASTVisitor {
    /** 构造时将 sqlite 方言传给父类作为解析或输出上下文。 */
    public SQLiteOutputVisitor(StringBuilder appender) {
        super(appender, DbType.sqlite, SQLite.DIALECT);
    }

    /** 通过父类构造入口传递 appender, dbType。 */
    public SQLiteOutputVisitor(StringBuilder appender, DbType dbType) {
        super(appender, dbType);
    }

    /** 构造时将 sqlite 方言传给父类作为解析或输出上下文。 */
    public SQLiteOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.sqlite, parameterized);
    }

    /** 输出 SQLCreateTableStatement 的 SQL 片段。 */
    @Override
    public boolean visit(SQLCreateTableStatement x) {
        printCreateTable(x, true);
        return false;
    }

    /** 输出 SQLitePragmaStatement 的 SQL 片段，涉及名称节点、值，此分支使用 PRAGMA 关键字。 */
    @Override
    public boolean visit(SQLitePragmaStatement x) {
        printUcase("PRAGMA ");
        x.getName().accept(this);
        if (x.getValue() != null) {
            print0(" = ");
            x.getValue().accept(this);
        }
        return false;
    }

    /** 输出 SQLiteAttachStatement 的 SQL 片段，涉及数据库名、模式名，此分支使用 ATTACH DATABASE 关键字。 */
    @Override
    public boolean visit(SQLiteAttachStatement x) {
        printUcase("ATTACH DATABASE ");
        x.getDatabase().accept(this);
        printUcase(" AS ");
        x.getSchemaName().accept(this);
        return false;
    }

    /** 输出 SQLiteDetachStatement 的 SQL 片段，涉及模式名，此分支使用 DETACH DATABASE 关键字。 */
    @Override
    public boolean visit(SQLiteDetachStatement x) {
        printUcase("DETACH DATABASE ");
        x.getSchemaName().accept(this);
        return false;
    }

    /** 输出 SQLiteVacuumStatement 的 SQL 片段，涉及模式名，此分支使用 VACUUM 关键字。 */
    @Override
    public boolean visit(SQLiteVacuumStatement x) {
        printUcase("VACUUM");
        if (x.getSchemaName() != null) {
            print(' ');
            x.getSchemaName().accept(this);
        }
        return false;
    }

    /** 输出 SQLiteReindexStatement 的 SQL 片段，涉及名称节点，此分支使用 REINDEX 关键字。 */
    @Override
    public boolean visit(SQLiteReindexStatement x) {
        printUcase("REINDEX");
        if (x.getName() != null) {
            print(' ');
            x.getName().accept(this);
        }
        return false;
    }
}
