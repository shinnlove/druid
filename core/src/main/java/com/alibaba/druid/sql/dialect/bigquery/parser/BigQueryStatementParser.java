package com.alibaba.druid.sql.dialect.bigquery.parser;

import com.alibaba.druid.sql.ast.SQLDeclareItem;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.bigquery.ast.BigQueryAssertStatement;
import com.alibaba.druid.sql.dialect.bigquery.ast.BigQueryCreateModelStatement;
import com.alibaba.druid.sql.dialect.bigquery.ast.BigQueryExecuteImmediateStatement;
import com.alibaba.druid.sql.dialect.bigquery.ast.BigQueryExportDataStatement;
import com.alibaba.druid.sql.parser.*;
import com.alibaba.druid.util.FnvHash;

import java.util.List;

/** 从词法输入构建 bigquery 方言的语句节点。实现继承 SQLStatementParser，重点读方言覆盖的解析入口。 */
public class BigQueryStatementParser extends SQLStatementParser {
    /** 通过父类构造入口传递 new BigQueryExprParser(sql)。 */
    public BigQueryStatementParser(String sql) {
        super(new BigQueryExprParser(sql));
    }

    /** 通过父类构造入口传递 new BigQueryExprParser(sql, features)。 */
    public BigQueryStatementParser(String sql, SQLParserFeature... features) {
        super(new BigQueryExprParser(sql, features));
    }

    /** 通过父类构造入口传递 new BigQueryExprParser(lexer)。 */
    public BigQueryStatementParser(Lexer lexer) {
        super(new BigQueryExprParser(lexer));
    }

    /** 构造 BigQuerySelectParser 时会创建 BigQuerySelectParser。 */
    public BigQuerySelectParser createSQLSelectParser() {
        return new BigQuerySelectParser(this.exprParser, selectListCache);
    }

    /** 返回 BigQueryCreateTableParser 实例，供调用方继续使用。 */
    public SQLCreateTableParser getSQLCreateTableParser() {
        return new BigQueryCreateTableParser(this.exprParser);
    }

    /** 解析 CREATE TABLE SUPPORT SCHEMA 时识别 SCHEMA、DATABASE 词法标记。 */
    @Override
    public void parseCreateTableSupportSchema() {
        if (lexer.token() == Token.SCHEMA) {
            lexer.nextToken();
        } else {
            accept(Token.DATABASE);
        }
    }

    /** 解析 CREATE DATABASE 时识别 LPAREN、COMMA、RPAREN 词法标记。 */
    @Override
    public SQLStatement parseCreateDatabase() {
        SQLStatement stmt = super.parseCreateDatabase();
        if (stmt instanceof SQLCreateDatabaseStatement) {
            SQLCreateDatabaseStatement createDb = (SQLCreateDatabaseStatement) stmt;
            if (lexer.nextIfIdentifier(FnvHash.Constants.OPTIONS)) {
                accept(Token.LPAREN);
                for (;;) {
                    SQLAssignItem item = this.exprParser.parseAssignItem(true, createDb);
                    item.setParent(createDb);
                    createDb.getOptions().put(
                            item.getTarget().toString(),
                            item.getValue()
                    );
                    if (lexer.nextIf(Token.COMMA)) {
                        continue;
                    }
                    break;
                }
                accept(Token.RPAREN);
            }
        }
        return stmt;
    }

    /** 解析 CREATE PROCEDURE 时识别 CREATE、OR、REPLACE 等词法标记，本分支构造 SQLCreateProcedureStatement。 */
    @Override
    public SQLCreateProcedureStatement parseCreateProcedure() {
        SQLCreateProcedureStatement stmt = new SQLCreateProcedureStatement();
        stmt.setDbType(dbType);

        accept(Token.CREATE);
        if (lexer.nextIf(Token.OR)) {
            accept(Token.REPLACE);
            stmt.setOrReplace(true);
        }

        accept(Token.PROCEDURE);

        stmt.setName(this.exprParser.name());

        parameters(stmt.getParameters(), stmt);

        SQLStatement block;
        if (lexer.token() == Token.BEGIN) {
            block = this.parseBlock();
        } else {
            block = this.parseStatement();
        }

        stmt.setBlock(block);

        return stmt;
    }

    /** 解析 CREATE FUNCTION 时识别 CREATE、OR、REPLACE 等词法标记，本分支构造 SQLCreateFunctionStatement、SQLExprStatement。 */
    @Override
    public SQLCreateFunctionStatement parseCreateFunction() {
        SQLCreateFunctionStatement createFunction = new SQLCreateFunctionStatement();
        accept(Token.CREATE);
        if (lexer.nextIf(Token.OR)) {
            accept(Token.REPLACE);
            createFunction.setOrReplace(true);
        }
        if (lexer.nextIfIdentifier("TEMP")
                || lexer.nextIfIdentifier(FnvHash.Constants.TEMPORARY)) {
            createFunction.setTemporary(true);
        }
        accept(Token.FUNCTION);
        if (lexer.nextIf(Token.IF)) {
            accept(Token.NOT);
            accept(Token.EXISTS);
            createFunction.setIfNotExists(true);
        }
        createFunction.setName(
                this.exprParser.name());

        parameters(createFunction.getParameters(), createFunction);
        if (lexer.nextIfIdentifier(FnvHash.Constants.RETURNS)) {
            createFunction.setReturnDataType(
                    this.exprParser.parseDataType()
            );
        }

        for (;;) {
            if (lexer.nextIfIdentifier("LANGUAGE")) {
                createFunction.setLanguage(
                        lexer.stringVal()
                );
                accept(Token.IDENTIFIER);
                continue;
            }

            if (lexer.nextIfIdentifier(FnvHash.Constants.OPTIONS)) {
                exprParser.parseAssignItem(createFunction.getOptions(), createFunction);
                continue;
            }

            if (lexer.nextIf(Token.AS)) {
                if (lexer.nextIf(Token.LPAREN)) {
                    createFunction.setBlock(
                            new SQLExprStatement(
                                    this.exprParser.expr()));
                    accept(Token.RPAREN);
                } else {
                    lexer.nextIfIdentifier("R");
                    String script = lexer.stringVal();
                    if (script.startsWith("\"") && script.endsWith("\"")) {
                        script = script.substring(1, script.length() - 1);
                    }
                    createFunction.setWrappedSource(
                            script
                    );
                    if (lexer.token() == Token.LITERAL_TEXT_BLOCK || lexer.token() == Token.LITERAL_CHARS) {
                        lexer.nextToken();
                    } else {
                        setErrorEndPos(lexer.pos());
                        printError(lexer.token());
                    }
                }
                continue;
            }

            break;
        }

        if (lexer.nextIf(Token.SEMI)) {
            createFunction.setAfterSemi(true);
        }
        return createFunction;
    }

    /** 解析 DECLARE 时识别 DECLARE、COMMA、EOF 等词法标记，本分支构造 SQLDeclareStatement、SQLDeclareItem。 */
    public SQLStatement parseDeclare() {
        accept(Token.DECLARE);
        SQLDeclareStatement declareStatement = new SQLDeclareStatement();
        for (; ; ) {
            SQLDeclareItem item = new SQLDeclareItem();
            item.setName(exprParser.name());
            declareStatement.addItem(item);
            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
            } else if (lexer.token() != Token.EOF) {
                item.setDataType(exprParser.parseDataType());
                if (lexer.nextIf(Token.DEFAULT)) {
                    item.setValue(exprParser.expr());
                }
                break;
            } else {
                throw new ParserException("TODO. " + lexer.info());
            }
        }
        return declareStatement;
    }

    /** 解析 STATEMENT LIST DIALECT 时识别 BEGIN、RAISE 词法标记。 */
    public boolean parseStatementListDialect(List<SQLStatement> statementList) {
        if (lexer.identifierEquals("ASSERT")) {
            statementList.add(parseAssert());
            return true;
        }
        if (lexer.token() == Token.BEGIN) {
            statementList.add(parseBlock());
            return true;
        }
        if (lexer.token() == Token.RAISE) {
            statementList.add(parseRaise());
            return true;
        }
        if (lexer.identifierEquals(FnvHash.Constants.EXPORT)) {
            statementList.add(parseExportData());
            return true;
        }
        return false;
    }

    /** 解析 EXPORT DATA 时识别 WITH、AS、LPAREN 等词法标记，本分支构造 SQLExprTableSource、SQLSelectStatement。 */
    protected SQLStatement parseExportData() {
        acceptIdentifier("EXPORT");
        acceptIdentifier("DATA");

        BigQueryExportDataStatement stmt = new BigQueryExportDataStatement();

        if (lexer.nextIf(Token.WITH)) {
            acceptIdentifier("CONNECTION");
            SQLExprTableSource connection = new SQLExprTableSource(this.exprParser.name());
            stmt.setConnection(connection);
        }

        if (lexer.nextIfIdentifier(FnvHash.Constants.OPTIONS)) {
            exprParser.parseAssignItem(stmt.getOptions(), stmt);
        }

        if (lexer.nextIf(Token.AS)) {
            accept(Token.LPAREN);
            SQLSelect select = createSQLSelectParser().select();
            SQLSelectStatement selectStmt = new SQLSelectStatement(select, dbType);
            stmt.setAsSelect(selectStmt);
            accept(Token.RPAREN);
        }

        return stmt;
    }

    /** 解析 EXECUTE 时识别 INTO、USING、AS 等词法标记。 */
    @Override
    public SQLStatement parseExecute() {
        acceptIdentifier(FnvHash.Constants.EXECUTE);
        acceptIdentifier("IMMEDIATE");

        BigQueryExecuteImmediateStatement stmt = new BigQueryExecuteImmediateStatement();
        stmt.setDynamicSql(
                this.exprParser.expr()
        );
        if (lexer.nextIf(Token.INTO)) {
            this.exprParser.exprList(stmt.getInto(), stmt);
        }
        if (lexer.nextIf(Token.USING)) {
            for (;;) {
                SQLExpr expr = this.exprParser.expr();
                String alias = null;
                if (lexer.nextIf(Token.AS)) {
                    alias = lexer.stringVal();
                    lexer.nextToken();
                }
                stmt.addUsing(expr, alias);
                if (lexer.nextIf(Token.COMMA)) {
                    continue;
                }
                break;
            }
        }
        return stmt;
    }

    /** 解析 RAISE 时识别 RAISE、USING、EQ 词法标记，本分支构造 SQLRaiseStatement。 */
    public SQLStatement parseRaise() {
        accept(Token.RAISE);
        SQLRaiseStatement sqlRaiseStatement = new SQLRaiseStatement();
        if (lexer.nextIf(Token.USING)) {
            acceptIdentifier("MESSAGE");
            accept(Token.EQ);
            sqlRaiseStatement.setMessage(exprParser.expr());
        }

        return sqlRaiseStatement;
    }

    /** 解析 ASSERT 时识别 AS 词法标记。 */
    protected SQLStatement parseAssert() {
        acceptIdentifier("ASSERT");
        BigQueryAssertStatement stmt = new BigQueryAssertStatement();
        stmt.setExpr(
                exprParser.expr()
        );
        if (lexer.nextIf(Token.AS)) {
            SQLExpr asExpr = exprParser.primary();
            if (asExpr instanceof SQLCharExpr) {
                stmt.setAs((SQLCharExpr) asExpr);
            } else {
                throw new ParserException("syntax error, expect string literal after AS, actual " + asExpr.getClass().getSimpleName() + ". " + lexer.info());
            }
        }
        return stmt;
    }

    /** 解析 DELETE 时识别 DELETE、FROM、WHERE 词法标记，本分支构造 SQLDeleteStatement。 */
    public SQLDeleteStatement parseDeleteStatement() {
        SQLDeleteStatement deleteStatement = new SQLDeleteStatement(getDbType());

        accept(Token.DELETE);
        lexer.nextIf(Token.FROM);

        SQLTableSource tableSource = createSQLSelectParser().parseTableSource();
        deleteStatement.setTableSource(tableSource);

        if (lexer.nextIf(Token.WHERE)) {
            SQLExpr where = this.exprParser.expr();
            deleteStatement.setWhere(where);
        }

        return deleteStatement;
    }

    /** 由 this.lexer.nextIf 完成当前操作。 */
    @Override
    protected void mergeBeforeName() {
        this.lexer.nextIf(Token.INTO);
    }

    /** 解析 BLOCK 时识别 BEGIN、IDENTIFIER、EXCEPTION 等词法标记，本分支构造 SQLStartTransactionStatement、SQLBlockStatement。 */
    public SQLStatement parseBlock() {
        accept(Token.BEGIN);
        if (lexer.identifierEquals("TRANSACTION") || lexer.identifierEquals("TRAN")) {
            lexer.nextToken();
            SQLStartTransactionStatement startTrans = new SQLStartTransactionStatement(dbType);
            if (lexer.token() == Token.IDENTIFIER) {
                SQLName name = this.exprParser.name();
                startTrans.setName(name);
            }
            return startTrans;
        }
        SQLBlockStatement block = new SQLBlockStatement();
        parseStatementList(block.getStatementList(), -1, block);
        if (lexer.token() == Token.EXCEPTION) {
            block.setException(parseException());
        }
        accept(Token.END);
        return block;
    }

    /** 处理 OPTIONS 对应的词法标记，内部用 parseAssignItem 继续解析。 */
    protected void createViewAs(SQLCreateViewStatement createView) {
        if (lexer.nextIfIdentifier(FnvHash.Constants.OPTIONS)) {
            exprParser.parseAssignItem(createView.getOptions(), createView);
        }
        super.createViewAs(createView);
    }

    /** 解析 CREATE MODEL 时识别 CREATE、IF、NOT 等词法标记。 */
    @Override
    protected SQLStatement parseCreateModel() {
        accept(Token.CREATE);
        acceptIdentifier("MODEL");

        BigQueryCreateModelStatement stmt = new BigQueryCreateModelStatement();
        if (lexer.nextIf(Token.IF)) {
           accept(Token.NOT);
           accept(Token.EXISTS);
           stmt.setIfNotExists(true);
        } else if (lexer.nextIf(Token.OR)) {
            accept(Token.REPLACE);
            stmt.setReplace(true);
        }
        stmt.setName(
                exprParser.name()
        );

        if (lexer.nextIfIdentifier("OPTIONS")) {
            exprParser.parseAssignItem(stmt.getOptions(), stmt);
        }

        if (lexer.nextIf(Token.AS)) {
            accept(Token.LPAREN);
            acceptIdentifier("TRAINING_DATA");
            accept(Token.AS);
            accept(Token.LPAREN);
            stmt.setTrainingData(
                    parseStatement0()
            );
            accept(Token.RPAREN);

            accept(Token.COMMA);
            acceptIdentifier("CUSTOM_HOLIDAY");
            accept(Token.AS);
            accept(Token.LPAREN);
            stmt.setCustomHoliday(
                    parseStatement0()
            );
            accept(Token.RPAREN);
            accept(Token.RPAREN);
        }

        return stmt;
    }
}
