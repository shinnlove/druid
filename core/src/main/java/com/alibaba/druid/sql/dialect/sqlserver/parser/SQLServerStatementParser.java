/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.sql.dialect.sqlserver.parser;

import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLQueryExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerOutput;
import com.alibaba.druid.sql.dialect.sqlserver.ast.stmt.*;
import com.alibaba.druid.sql.dialect.sqlserver.ast.stmt.SQLServerExecStatement.SQLServerParameter;
import com.alibaba.druid.sql.parser.*;
import com.alibaba.druid.util.FnvHash;

import java.util.Collection;
import java.util.List;

import static com.alibaba.druid.sql.parser.Token.LITERAL_ALIAS;

/** 从词法输入构建 sqlserver 方言的语句节点。实现继承 SQLStatementParser，重点读方言覆盖的解析入口。 */
public class SQLServerStatementParser extends SQLStatementParser {
    /** 通过父类构造入口传递 new SQLServerExprParser(sql)。 */
    public SQLServerStatementParser(String sql) {
        super(new SQLServerExprParser(sql));
    }

    /** 通过父类构造入口传递 new SQLServerExprParser(sql, features)。 */
    public SQLServerStatementParser(String sql, SQLParserFeature... features) {
        super(new SQLServerExprParser(sql, features));
    }

    /** 构造 SQLSelectParser 时会创建 SQLServerSelectParser。 */
    public SQLSelectParser createSQLSelectParser() {
        return new SQLServerSelectParser(this.exprParser, selectListCache);
    }

    /** 通过父类构造入口传递 new SQLServerExprParser(lexer)。 */
    public SQLServerStatementParser(Lexer lexer) {
        super(new SQLServerExprParser(lexer));
    }

    /**
     * 解析 STATEMENT LIST DIALECT 时识别 WITH、LPAREN、RPAREN 等词法标记，本分支构造 SQLServerExecStatement、SQLScriptCommitStatement 等。
     */
    public boolean parseStatementListDialect(List<SQLStatement> statementList) {
        if (lexer.token() == Token.WITH) {
            SQLStatement stmt = parseSelect();
            statementList.add(stmt);
            return true;
        }

        if (lexer.identifierEquals(FnvHash.Constants.EXEC) || lexer.identifierEquals(FnvHash.Constants.EXECUTE)) {
            lexer.nextToken();

            SQLServerExecStatement execStmt = new SQLServerExecStatement();
            if (lexer.token() == Token.LPAREN) {
                lexer.nextToken();
                this.parseExecParameter(execStmt.getParameters(), execStmt);
                accept(Token.RPAREN);
            } else {
                SQLName sqlNameName = this.exprParser.name();

                if (lexer.token() == Token.EQ) {
                    lexer.nextToken();
                    execStmt.setReturnStatus(sqlNameName);
                    execStmt.setModuleName(this.exprParser.name());
                } else {
                    execStmt.setModuleName(sqlNameName);
                }

                if (lexer.token() != Token.SEMI && lexer.token() != Token.EOF && lexer.token() != Token.WITH) {
                    this.parseExecParameter(execStmt.getParameters(), execStmt);
                }
            }
            // EXEC ... WITH RECOMPILE (leave other WITH options, e.g. WITH RESULT SETS, untouched)
            if (lexer.token() == Token.WITH) {
                Lexer.SavePoint mark = lexer.mark();
                lexer.nextToken();
                if (lexer.identifierEquals("RECOMPILE")) {
                    lexer.nextToken();
                    execStmt.setRecompile(true);
                } else {
                    lexer.reset(mark);
                }
            }
            statementList.add(execStmt);
            return true;
        }

        if (lexer.token() == Token.DECLARE) {
            statementList.add(this.parseDeclare());
            return true;
        }

        if (lexer.token() == Token.IF) {
            statementList.add(this.parseIf());
            return true;
        }

        if (lexer.token() == Token.BEGIN) {
            statementList.add(this.parseBlock());
            return true;
        }

        if (lexer.token() == Token.COMMIT) {
            statementList.add(this.parseCommit());
            return true;
        }

        if (lexer.identifierEquals(FnvHash.Constants.WAITFOR)) {
            statementList.add(this.parseWaitFor());
            return true;
        }

        if (lexer.identifierEquals(FnvHash.Constants.GO)) {
            lexer.nextToken();

            SQLStatement stmt = new SQLScriptCommitStatement();
            statementList.add(stmt);
            return true;
        }

        if (lexer.identifierEquals("BREAK")) {
            lexer.nextToken();
            statementList.add(new SQLBreakStatement());
            return true;
        }

        if (lexer.identifierEquals("CONTINUE")) {
            lexer.nextToken();
            statementList.add(new SQLContinueStatement());
            return true;
        }

        if (lexer.identifierEquals("THROW")) {
            lexer.nextToken();
            SQLServerThrowStatement throwStmt = new SQLServerThrowStatement();
            if (lexer.token() != Token.SEMI && lexer.token() != Token.EOF) {
                throwStmt.setErrorNumber(this.exprParser.expr());
                accept(Token.COMMA);
                throwStmt.setMessage(this.exprParser.expr());
                accept(Token.COMMA);
                throwStmt.setState(this.exprParser.expr());
            }
            statementList.add(throwStmt);
            return true;
        }

        return false;
    }

    /**
     * 解析 EXEC PARAMETER 时识别 RPAREN、RBRACKET、EOF 等词法标记，本分支构造 SQLServerParameter。
     *
     * SQLServer parse Parameter statement support out type
     *
     * @author zz [455910092@qq.com]
     */
    public void parseExecParameter(Collection<SQLServerParameter> exprCol, SQLObject parent) {
        if (lexer.token() == Token.RPAREN || lexer.token() == Token.RBRACKET) {
            return;
        }

        if (lexer.token() == Token.EOF) {
            return;
        }
        SQLServerParameter param = new SQLServerParameter();
        SQLExpr expr = this.exprParser.expr();
        expr.setParent(parent);
        param.setExpr(expr);
        if (lexer.token() == Token.OUT) {
            param.setType(true);
            accept(Token.OUT);
        }
        exprCol.add(param);
        while (lexer.token() == Token.COMMA) {
            lexer.nextToken();
            param = new SQLServerParameter();
            expr = this.exprParser.expr();
            expr.setParent(parent);
            param.setExpr(expr);
            if (lexer.token() == Token.OUT) {
                param.setType(true);
                accept(Token.OUT);
            }
            exprCol.add(param);
        }
    }

    /** 解析 DECLARE 时识别 DECLARE、AS、TABLE 等词法标记，本分支构造 SQLDeclareStatement、SQLDeclareItem。 */
    public SQLStatement parseDeclare() {
        this.accept(Token.DECLARE);

        SQLDeclareStatement declareStatement = new SQLDeclareStatement();

        for (; ; ) {
            SQLDeclareItem item = new SQLDeclareItem();
            declareStatement.addItem(item);

            item.setName(this.exprParser.name());

            if (lexer.token() == Token.AS) {
                lexer.nextToken();
            }

            if (lexer.token() == Token.TABLE) {
                lexer.nextToken();
                item.setType(SQLDeclareItem.Type.TABLE);

                if (lexer.token() == Token.LPAREN) {
                    lexer.nextToken();

                    for (; ; ) {
                        if (lexer.token() == Token.IDENTIFIER //
                                || lexer.token() == Token.LITERAL_ALIAS) {
                            SQLColumnDefinition column = this.exprParser.parseColumn();
                            item.getTableElementList().add(column);
                        } else if (lexer.token() == Token.PRIMARY //
                                || lexer.token() == Token.UNIQUE //
                                || lexer.token() == Token.CHECK //
                                || lexer.token() == Token.CONSTRAINT) {
                            SQLConstraint constraint = this.exprParser.parseConstraint();
                            constraint.setParent(item);
                            item.getTableElementList().add((SQLTableElement) constraint);
                        } else if (lexer.token() == Token.TABLESPACE) {
                            throw new ParserException("TODO " + lexer.info());
                        } else {
                            SQLColumnDefinition column = this.exprParser.parseColumn();
                            item.getTableElementList().add(column);
                        }

                        if (lexer.token() == Token.COMMA) {
                            lexer.nextToken();

                            if (lexer.token() == Token.RPAREN) {
                                break;
                            }
                            continue;
                        }

                        break;
                    }
                    accept(Token.RPAREN);
                }
                break;
            } else if (lexer.token() == Token.CURSOR) {
                item.setType(SQLDeclareItem.Type.CURSOR);
                lexer.nextToken();
            } else {
                item.setType(SQLDeclareItem.Type.LOCAL);
                item.setDataType(this.exprParser.parseDataType());
                if (lexer.token() == Token.EQ) {
                    lexer.nextToken();
                    item.setValue(this.exprParser.expr());
                }
            }

            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            } else {
                break;
            }
        }
        return declareStatement;
    }

    /** 解析 INSERT 时识别 INSERT 词法标记，本分支构造 SQLServerInsertStatement。 */
    public SQLStatement parseInsert() {
        SQLServerInsertStatement insertStatement = new SQLServerInsertStatement();

        if (lexer.token() == Token.INSERT) {
            accept(Token.INSERT);
        }

        parseInsert0(insertStatement);
        return insertStatement;
    }

    /** 解析 INSERT 0 时识别 INTO、LITERAL_ALIAS、IDENTIFIER 等词法标记。 */
    protected void parseInsert0(SQLInsertInto insert, boolean acceptSubQuery) {
        SQLServerInsertStatement insertStatement = (SQLServerInsertStatement) insert;

        SQLTop top = this.getExprParser().parseTop();
        if (top != null) {
            insertStatement.setTop(top);
        }

        if (lexer.token() == Token.INTO) {
            lexer.nextToken();
        }

        SQLName tableName = this.exprParser.name();
        insertStatement.setTableName(tableName);

        if (lexer.token() == Token.LITERAL_ALIAS) {
            insertStatement.setAlias(tableAlias());
        }

        parseInsert0Hints(insertStatement, false);

        if (lexer.token() == Token.IDENTIFIER && !lexer.stringVal().equalsIgnoreCase("OUTPUT")) {
            insertStatement.setAlias(lexer.stringVal());
            lexer.nextToken();
        }

        if (lexer.token() == (Token.LPAREN)) {
            lexer.nextToken();
            this.exprParser.exprList(insertStatement.getColumns(), insertStatement);
            accept(Token.RPAREN);
        }

        SQLServerOutput output = this.getExprParser().parserOutput();
        if (output != null) {
            insertStatement.setOutput(output);
        }

        if (lexer.token() == Token.VALUES) {
            lexer.nextToken();

            for (; ; ) {
                accept(Token.LPAREN);
                SQLInsertStatement.ValuesClause values = new SQLInsertStatement.ValuesClause();
                this.exprParser.exprList(values.getValues(), values);
                insertStatement.addValueCause(values);
                accept(Token.RPAREN);

                if (!parseCompleteValues && insertStatement.getValuesList().size() >= parseValuesSize) {
                    lexer.skipToEOF();
                    break;
                }

                if (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                    continue;
                } else {
                    break;
                }
            }
        } else if (acceptSubQuery && (lexer.token() == Token.SELECT || lexer.token() == Token.LPAREN)) {
            SQLQueryExpr queryExpr = (SQLQueryExpr) this.exprParser.expr();
            insertStatement.setQuery(queryExpr.getSubQuery());
        } else if (lexer.token() == Token.DEFAULT) {
            lexer.nextToken();
            accept(Token.VALUES);
            insertStatement.setDefaultValues(true);
        }
    }

    /** 构造 SQLServerUpdateStatement 时会创建 SQLServerUpdateStatement。 */
    protected SQLServerUpdateStatement createUpdateStatement() {
        return new SQLServerUpdateStatement();
    }

    /** 解析 UPDATE 时识别 UPDATE、FROM、WHERE 词法标记。 */
    public SQLUpdateStatement parseUpdateStatement() {
        SQLServerUpdateStatement updateStatement = createUpdateStatement();

        accept(Token.UPDATE);

        SQLTop top = this.getExprParser().parseTop();
        if (top != null) {
            updateStatement.setTop(top);
        }

        SQLTableSource tableSource = this.exprParser.createSelectParser().parseTableSource();
        updateStatement.setTableSource(tableSource);

        parseUpdateSet(updateStatement);

        SQLServerOutput output = this.getExprParser().parserOutput();
        if (output != null) {
            updateStatement.setOutput(output);
        }

        if (lexer.token() == Token.FROM) {
            lexer.nextToken();
            SQLTableSource from = this.exprParser.createSelectParser().parseTableSource();
            updateStatement.setFrom(from);
        }

        if (lexer.token() == (Token.WHERE)) {
            lexer.nextToken();
            updateStatement.setWhere(this.exprParser.expr());
        }

        return updateStatement;
    }

    /** 本方法向 parseInsert0、parseUpdateStatement 等本类调用点返回 SQLServerExprParser。 */
    @Override
    public SQLServerExprParser getExprParser() {
        return (SQLServerExprParser) exprParser;
    }

    /** 解析 SET 时识别 SET、ON、VARIANT 词法标记，本分支构造 SQLServerSetTransactionIsolationLevelStatement、SQLSetStatement 等。 */
    public SQLStatement parseSet() {
        accept(Token.SET);

        if (lexer.identifierEquals(FnvHash.Constants.TRANSACTION)) {
            lexer.nextToken();
            acceptIdentifier("ISOLATION");
            acceptIdentifier("LEVEL");

            SQLServerSetTransactionIsolationLevelStatement stmt = new SQLServerSetTransactionIsolationLevelStatement();

            if (lexer.identifierEquals("READ")) {
                lexer.nextToken();

                if (lexer.identifierEquals("UNCOMMITTED")) {
                    stmt.setLevel("READ UNCOMMITTED");
                    lexer.nextToken();
                } else if (lexer.identifierEquals("COMMITTED")) {
                    stmt.setLevel("READ COMMITTED");
                    lexer.nextToken();
                } else {
                    throw new ParserException("UNKOWN TRANSACTION LEVEL : " + lexer.stringVal() + ", " + lexer.info());
                }
            } else if (lexer.identifierEquals("SERIALIZABLE")) {
                stmt.setLevel("SERIALIZABLE");
                lexer.nextToken();
            } else if (lexer.identifierEquals("SNAPSHOT")) {
                stmt.setLevel("SNAPSHOT");
                lexer.nextToken();
            } else if (lexer.identifierEquals("REPEATABLE")) {
                lexer.nextToken();
                if (lexer.identifierEquals("READ")) {
                    stmt.setLevel("REPEATABLE READ");
                    lexer.nextToken();
                } else {
                    throw new ParserException("UNKOWN TRANSACTION LEVEL : " + lexer.stringVal() + ", " + lexer.info());
                }
            } else {
                throw new ParserException("UNKOWN TRANSACTION LEVEL : " + lexer.stringVal() + ", " + lexer.info());
            }

            return stmt;
        }

        if (lexer.identifierEquals(FnvHash.Constants.STATISTICS)) {
            lexer.nextToken();

            SQLSetStatement stmt = new SQLSetStatement();

            if (lexer.identifierEquals("IO") || lexer.identifierEquals("XML") || lexer.identifierEquals("PROFILE")
                    || lexer.identifierEquals("TIME")) {
                SQLExpr target = new SQLIdentifierExpr("STATISTICS " + lexer.stringVal().toUpperCase());

                lexer.nextToken();
                if (lexer.token() == Token.ON) {
                    stmt.set(target, new SQLIdentifierExpr("ON"));
                    lexer.nextToken();
                } else if (lexer.identifierEquals(FnvHash.Constants.OFF)) {
                    stmt.set(target, new SQLIdentifierExpr("OFF"));
                    lexer.nextToken();
                }
            }
            return stmt;
        }

        if (lexer.identifierEquals(FnvHash.Constants.IDENTITY_INSERT)) {
            SQLSetStatement stmt = new SQLSetStatement();
            stmt.setOption(SQLSetStatement.Option.IDENTITY_INSERT);

            lexer.nextToken();
            SQLName table = this.exprParser.name();

            if (lexer.token() == Token.ON) {
                SQLExpr value = new SQLIdentifierExpr("ON");
                stmt.set(table, value);
                lexer.nextToken();
            } else if (lexer.identifierEquals(FnvHash.Constants.OFF)) {
                SQLExpr value = new SQLIdentifierExpr("OFF");
                stmt.set(table, value);
                lexer.nextToken();
            }
            return stmt;
        }

        if (lexer.token() == Token.VARIANT) {
            SQLSetStatement stmt = new SQLSetStatement(getDbType());
            parseAssignItems(stmt.getItems(), stmt);
            return stmt;
        } else {
            SQLSetStatement stmt = new SQLSetStatement();
            SQLExpr target = this.exprParser.expr();

            if (lexer.token() == Token.ON) {
                stmt.set(target, new SQLIdentifierExpr("ON"));
                lexer.nextToken();
            } else if (lexer.identifierEquals("OFF")) {
                stmt.set(target, new SQLIdentifierExpr("OFF"));
                lexer.nextToken();
            } else {
                stmt.set(target, this.exprParser.expr());
            }
            return stmt;
        }
    }

    /** 解析 IF 时识别 IF、SEMI、ELSE 词法标记，本分支构造 SQLIfStatement。 */
    public SQLIfStatement parseIf() {
        accept(Token.IF);

        SQLIfStatement stmt = new SQLIfStatement();

        stmt.setCondition(this.exprParser.expr());

        this.parseStatementList(stmt.getStatements(), 1, stmt);

        if (lexer.token() == Token.SEMI) {
            lexer.nextToken();
        }

        if (lexer.token() == Token.ELSE) {
            lexer.nextToken();

            SQLIfStatement.Else elseItem = new SQLIfStatement.Else();
            this.parseStatementList(elseItem.getStatements(), 1, elseItem);
            stmt.setElseItem(elseItem);
        }

        return stmt;
    }

    /** 解析 WHILE 时识别 WHILE、BEGIN、END 词法标记，本分支构造 SQLWhileStatement。 */
    @Override
    public SQLWhileStatement parseWhile() {
        accept(Token.WHILE);
        SQLWhileStatement stmt = new SQLWhileStatement();
        stmt.setCondition(this.exprParser.expr());
        accept(Token.BEGIN);
        this.parseStatementList(stmt.getStatements(), -1, stmt);
        accept(Token.END);
        return stmt;
    }

    /** 解析 RETURN 时识别 RETURN、SEMI、EOF 等词法标记，本分支构造 SQLReturnStatement。 */
    @Override
    public SQLStatement parseReturn() {
        if (lexer.token() == Token.RETURN
                || lexer.identifierEquals("RETURN")) {
            lexer.nextToken();
        }

        SQLReturnStatement stmt = new SQLReturnStatement();
        if (lexer.token() != Token.SEMI
                && lexer.token() != Token.EOF
                && lexer.token() != Token.END) {
            SQLExpr expr = this.exprParser.expr();
            stmt.setExpr(expr);
        }

        if (lexer.token() == Token.SEMI) {
            accept(Token.SEMI);
            stmt.setAfterSemi(true);
        }

        return stmt;
    }

    /** 解析 BLOCK 时识别 BEGIN、IDENTIFIER、END 词法标记，本分支构造 SQLStartTransactionStatement、SQLBlockStatement。 */
    public SQLStatement parseBlock() {
        accept(Token.BEGIN);

        if (lexer.identifierEquals("TRY")) {
            return parseTryCatch();
        }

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
        parseStatementList(block.getStatementList());

        accept(Token.END);

        return block;
    }

    /** 解析 COMMIT 时识别 IDENTIFIER、VARIANT、WITH 等词法标记，本分支构造 SQLCommitStatement。 */
    public SQLStatement parseCommit() {
        acceptIdentifier("COMMIT");

        SQLCommitStatement stmt = new SQLCommitStatement();

        if (lexer.identifierEquals("WORK")) {
            lexer.nextToken();
            stmt.setWork(true);
        }

        if (lexer.identifierEquals("TRAN") || lexer.identifierEquals("TRANSACTION")) {
            lexer.nextToken();
            if (lexer.token() == Token.IDENTIFIER || lexer.token() == Token.VARIANT) {
                stmt.setTransactionName(this.exprParser.expr());
            }

            if (lexer.token() == Token.WITH) {
                lexer.nextToken();
                accept(Token.LPAREN);
                acceptIdentifier("DELAYED_DURABILITY");
                accept(Token.EQ);
                stmt.setDelayedDurability(this.exprParser.expr());
                accept(Token.RPAREN);
            }

        }

        return stmt;
    }

    /** 解析 ROLLBACK 时识别 IDENTIFIER、VARIANT 词法标记，本分支构造 SQLServerRollbackStatement。 */
    public SQLServerRollbackStatement parseRollback() {
        acceptIdentifier("ROLLBACK");

        SQLServerRollbackStatement stmt = new SQLServerRollbackStatement();

        if (lexer.identifierEquals("WORK")) {
            lexer.nextToken();
            stmt.setWork(true);
        }

        if (lexer.identifierEquals("TRAN") || lexer.identifierEquals("TRANSACTION")) {
            lexer.nextToken();
            if (lexer.token() == Token.IDENTIFIER || lexer.token() == Token.VARIANT) {
                stmt.setName(this.exprParser.expr());
            }

        }

        return stmt;
    }

    /** 解析 WAIT FOR 时识别 COMMA 词法标记，本分支构造 SQLServerWaitForStatement。 */
    public SQLServerWaitForStatement parseWaitFor() {
        acceptIdentifier("WAITFOR");

        SQLServerWaitForStatement stmt = new SQLServerWaitForStatement();

        if (lexer.identifierEquals("DELAY")) {
            lexer.nextToken();
            stmt.setDelay(this.exprParser.expr());
        }

        if (lexer.identifierEquals("TIME")) {
            lexer.nextToken();
            stmt.setTime(this.exprParser.expr());
        }

        if (lexer.token() == Token.COMMA) {
            lexer.nextToken();
            if (lexer.identifierEquals("TIMEOUT")) {
                lexer.nextToken();
                stmt.setTimeout(this.exprParser.expr());
            }
        }

        return stmt;
    }

    /** 解析 TRY CATCH 时识别 END、BEGIN 词法标记，本分支构造 SQLServerTryCatchStatement。 */
    protected SQLStatement parseTryCatch() {
        acceptIdentifier("TRY");

        SQLServerTryCatchStatement stmt = new SQLServerTryCatchStatement();

        parseStatementList(stmt.getTryStatements(), -1, stmt);

        accept(Token.END);
        acceptIdentifier("TRY");

        accept(Token.BEGIN);
        acceptIdentifier("CATCH");

        parseStatementList(stmt.getCatchStatements(), -1, stmt);

        accept(Token.END);
        acceptIdentifier("CATCH");

        return stmt;
    }

    /** 解析 CREATE PROCEDURE 时识别 CREATE、OR、REPLACE 等词法标记，本分支构造 SQLCreateProcedureStatement。 */
    @Override
    public SQLCreateProcedureStatement parseCreateProcedure() {
        SQLCreateProcedureStatement stmt = new SQLCreateProcedureStatement();
        stmt.setDbType(dbType);

        if (lexer.token() == Token.CREATE) {
            lexer.nextToken();
            if (lexer.token() == Token.OR) {
                lexer.nextToken();
                accept(Token.REPLACE);
                stmt.setOrReplace(true);
            }
        } else {
            stmt.setCreate(false);
        }

        if (lexer.token() == Token.PROCEDURE || lexer.identifierEquals("PROC")) {
            lexer.nextToken();
        }

        stmt.setName(this.exprParser.name());

        // SQL Server parameters: @param type, @param2 type ...  (no parentheses)
        if (lexer.token() == Token.VARIANT || lexer.token() == Token.LPAREN) {
            boolean useParen = lexer.token() == Token.LPAREN;
            if (useParen) {
                lexer.nextToken();
            }
            parseSQLServerProcedureParameters(stmt);
            if (useParen) {
                accept(Token.RPAREN);
            }
        }

        // WITH EXECUTE AS { CALLER | SELF | OWNER | 'user_name' }
        // or WITH RECOMPILE, ENCRYPTION, etc.
        if (lexer.token() == Token.WITH) {
            lexer.nextToken();
            if (lexer.identifierEquals(FnvHash.Constants.EXECUTE)) {
                lexer.nextToken();
                accept(Token.AS);
                SQLName executeAs = this.exprParser.name();
                stmt.setAuthid(executeAs);
            } else {
                // skip other WITH options like RECOMPILE, ENCRYPTION
                this.exprParser.name();
                while (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                    this.exprParser.name();
                }
            }
        }

        if (lexer.token() == Token.AS) {
            lexer.nextToken();
        }

        SQLStatement block = this.parseBlock();
        stmt.setBlock(block);

        return stmt;
    }

    /** 处理 ALTER 对应的词法标记，内部用 parseCreateProcedure 继续解析。 */
    @Override
    protected SQLStatement alterProcedure() {
        accept(Token.ALTER);
        return parseCreateProcedure();
    }

    /** 以 OR、ALTER 等标记区分语法分支。 */
    @Override
    protected void createOptionSkip() {
        // Handle SQL Server's CREATE OR ALTER syntax before delegating to parent
        if (lexer.token() == Token.OR) {
            Lexer.SavePoint mark = lexer.markOut();
            lexer.nextToken();
            if (lexer.token() == Token.ALTER) {
                lexer.nextToken();
                // continue to parent for remaining options
            } else {
                lexer.reset(mark);
            }
        }
        super.createOptionSkip();
    }

    /** 处理 TRIGGER 对应的词法标记，内部用 parseAlterTrigger 继续解析。 */
    @Override
    protected SQLStatement alterRest(Lexer.SavePoint mark) {
        if (lexer.token() == Token.TRIGGER) {
            lexer.reset(mark);
            return parseAlterTrigger();
        }
        return super.alterRest(mark);
    }

    /** 解析 ALTER TRIGGER 时识别 ALTER 词法标记。 */
    protected SQLStatement parseAlterTrigger() {
        accept(Token.ALTER);
        return parseCreateTriggerBody(false);
    }

    /** 解析 ALTER FUNCTION 时识别 ALTER 词法标记。 */
    @Override
    protected SQLStatement parseAlterFunction() {
        accept(Token.ALTER);
        return parseCreateFunctionBody(false);
    }

    /** 解析 CREATE TRIGGER 时识别 CREATE、OR、ALTER 等词法标记。 */
    @Override
    public SQLCreateStatement parseCreateTrigger() {
        accept(Token.CREATE);

        boolean orAlter = false;
        if (lexer.token() == Token.OR) {
            lexer.nextToken();
            if (lexer.token() == Token.ALTER) {
                lexer.nextToken();
                orAlter = true;
            } else {
                accept(Token.REPLACE);
            }
        }

        SQLCreateTriggerStatement stmt = parseCreateTriggerBody(true);
        if (orAlter) {
            stmt.setOrReplace(true);
        }
        return stmt;
    }

    /** 解析 CREATE TRIGGER BODY 时识别 TRIGGER、ON、FOR 等词法标记，本分支构造 SQLCreateTriggerStatement。 */
    private SQLCreateTriggerStatement parseCreateTriggerBody(boolean isCreate) {
        accept(Token.TRIGGER);

        SQLCreateTriggerStatement stmt = new SQLCreateTriggerStatement(dbType);
        stmt.setName(this.exprParser.name());

        accept(Token.ON);
        stmt.setOn(this.exprParser.name());

        // parse trigger type: AFTER | INSTEAD OF | FOR
        if (lexer.identifierEquals(FnvHash.Constants.AFTER)) {
            stmt.setTriggerType(SQLCreateTriggerStatement.TriggerType.AFTER);
            lexer.nextToken();
        } else if (lexer.identifierEquals("INSTEAD")) {
            lexer.nextToken();
            acceptIdentifier("OF");
            stmt.setTriggerType(SQLCreateTriggerStatement.TriggerType.INSTEAD_OF);
        } else if (lexer.token() == Token.FOR) {
            stmt.setTriggerType(SQLCreateTriggerStatement.TriggerType.AFTER);
            lexer.nextToken();
        }

        // parse trigger events: INSERT, UPDATE, DELETE
        for (;;) {
            if (lexer.token() == Token.INSERT) {
                lexer.nextToken();
                stmt.setInsert(true);
            } else if (lexer.token() == Token.UPDATE) {
                lexer.nextToken();
                stmt.setUpdate(true);
            } else if (lexer.token() == Token.DELETE) {
                lexer.nextToken();
                stmt.setDelete(true);
            }

            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            }
            break;
        }

        // optional WITH clause - skip (not stored on SQLCreateTriggerStatement)
        parseWithOptions();

        if (lexer.token() == Token.AS) {
            lexer.nextToken();
        }

        SQLStatement block = this.parseBlock();
        stmt.setBody(block);

        return stmt;
    }

    /** 解析 CREATE FUNCTION 时识别 CREATE、OR、ALTER 等词法标记。 */
    @Override
    public SQLCreateFunctionStatement parseCreateFunction() {
        accept(Token.CREATE);

        boolean orAlter = false;
        if (lexer.token() == Token.OR) {
            lexer.nextToken();
            if (lexer.token() == Token.ALTER) {
                lexer.nextToken();
                orAlter = true;
            } else {
                accept(Token.REPLACE);
            }
        }

        SQLCreateFunctionStatement stmt = parseCreateFunctionBody(true);
        if (orAlter) {
            stmt.setOrReplace(true);
        }
        return stmt;
    }

    /** 解析 CREATE FUNCTION BODY 时识别 FUNCTION、LPAREN、RPAREN 等词法标记，本分支构造 SQLCreateFunctionStatement、SQLParameter 等。 */
    private SQLCreateFunctionStatement parseCreateFunctionBody(boolean isCreate) {
        accept(Token.FUNCTION);

        SQLCreateFunctionStatement stmt = new SQLCreateFunctionStatement();
        stmt.setDbType(dbType);
        stmt.setCreate(isCreate);
        stmt.setName(this.exprParser.name());

        // parse parameters
        accept(Token.LPAREN);
        if (lexer.token() != Token.RPAREN) {
            for (;;) {
                SQLParameter parameter = new SQLParameter();
                parameter.setParamType(SQLParameter.ParameterType.DEFAULT);
                parameter.setName(this.exprParser.name());
                parameter.setDataType(this.exprParser.parseDataType());

                if (lexer.token() == Token.EQ) {
                    lexer.nextToken();
                    parameter.setDefaultValue(this.exprParser.expr());
                }

                stmt.getParameters().add(parameter);

                if (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                } else {
                    break;
                }
            }
        }
        accept(Token.RPAREN);

        // RETURNS return_type | RETURNS TABLE
        acceptIdentifier("RETURNS");
        if (lexer.token() == Token.TABLE) {
            lexer.nextToken();
            stmt.setReturnDataType(new SQLDataTypeImpl("TABLE"));
        } else {
            stmt.setReturnDataType(this.exprParser.parseDataType());
        }

        // optional WITH clause (e.g., WITH SCHEMABINDING, RETURNS NULL ON NULL INPUT)
        if (lexer.token() == Token.WITH) {
            lexer.nextToken();
            for (;;) {
                SQLExpr optionExpr = this.exprParser.name();
                SQLAssignItem item = new SQLAssignItem(optionExpr, null);
                stmt.getOptions().add(item);
                if (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                } else {
                    break;
                }
            }
        }

        if (lexer.token() == Token.AS) {
            lexer.nextToken();
        }

        // inline table-valued function: RETURN (subquery)
        if (lexer.token() == Token.RETURN || lexer.identifierEquals("RETURN")) {
            lexer.nextToken();
            if (lexer.token() == Token.LPAREN) {
                SQLSelect select = this.createSQLSelectParser().select();
                SQLReturnStatement returnStmt = new SQLReturnStatement();
                returnStmt.setExpr(new SQLQueryExpr(select));
                stmt.setBlock(returnStmt);
            } else {
                SQLReturnStatement returnStmt = new SQLReturnStatement();
                returnStmt.setExpr(this.exprParser.expr());
                stmt.setBlock(returnStmt);
            }
        } else {
            // scalar function: BEGIN...END block
            SQLStatement block = this.parseBlock();
            stmt.setBlock(block);
        }

        return stmt;
    }

    /** 解析 WITH OPTIONS 时识别 WITH、AS、COMMA 词法标记。 */
    private void parseWithOptions() {
        if (lexer.token() == Token.WITH) {
            lexer.nextToken();
            if (lexer.identifierEquals(FnvHash.Constants.EXECUTE)) {
                lexer.nextToken();
                accept(Token.AS);
                this.exprParser.name();
            } else {
                this.exprParser.name();
                while (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                    this.exprParser.name();
                }
            }
        }
    }

    /** 解析 SERVER PROCEDURE PARAMETERS 时识别 RPAREN、AS、WITH 等词法标记，本分支构造 SQLParameter。 */
    private void parseSQLServerProcedureParameters(SQLCreateProcedureStatement stmt) {
        for (; ; ) {
            if (lexer.token() == Token.RPAREN || lexer.token() == Token.AS
                    || lexer.token() == Token.WITH || lexer.token() == Token.EOF) {
                break;
            }

            SQLParameter parameter = new SQLParameter();
            parameter.setParamType(SQLParameter.ParameterType.DEFAULT);
            parameter.setName(this.exprParser.name());
            parameter.setDataType(this.exprParser.parseDataType());

            if (lexer.token() == Token.EQ) {
                lexer.nextToken();
                parameter.setDefaultValue(this.exprParser.expr());
            }

            if (lexer.token() == Token.OUT || lexer.identifierEquals("OUTPUT")) {
                parameter.setParamType(SQLParameter.ParameterType.OUT);
                lexer.nextToken();
            }

            stmt.getParameters().add(parameter);

            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
            } else {
                break;
            }
        }
    }

    /** 解析 ALTER DROP 时识别 CONSTRAINT、COLUMN、IF 等词法标记，本分支构造 SQLAlterTableDropConstraint、SQLAlterTableDropColumnItem 等。 */
    public void parseAlterDrop(SQLAlterTableStatement stmt) {
        lexer.nextToken();
        if (lexer.token() == Token.CONSTRAINT) {
            lexer.nextToken();
            SQLAlterTableDropConstraint item = new SQLAlterTableDropConstraint();
            item.setConstraintName(this.exprParser.name());
            stmt.addItem(item);
        } else if (lexer.token() == Token.COLUMN) {
            lexer.nextToken();
            SQLAlterTableDropColumnItem item = new SQLAlterTableDropColumnItem();
            if (lexer.token() == Token.IF) {
                lexer.nextToken();
                accept(Token.EXISTS);
                item.setIfExists(true);
            }
            SQLName name = exprParser.name();
            name.setParent(item);
            item.addColumn(name);
            while (lexer.token() == Token.COMMA) {
                lexer.nextToken();

                if (lexer.token() == Token.COLUMN) {
                    lexer.nextToken();
                }
                name = exprParser.name();
                name.setParent(item);
                item.addColumn(name);
            }

            stmt.addItem(item);
        } else if (lexer.token() == Token.INDEX) {
            lexer.nextToken();
            SQLName indexName = this.exprParser.name();
            SQLAlterTableDropIndex item = new SQLAlterTableDropIndex();
            item.setIndexName(indexName);
            stmt.addItem(item);
        } else if (lexer.token() == Token.PRIMARY) {
            lexer.nextToken();
            accept(Token.KEY);
            SQLAlterTableDropPrimaryKey item = new SQLAlterTableDropPrimaryKey();
            stmt.addItem(item);
        } else {
            throw new ParserException("TODO : " + lexer.info());
        }
    }

    protected void alterTableAddRestSpecific(SQLAlterTableStatement stmt) {
        if (lexer.token() == LITERAL_ALIAS) {
            SQLAlterTableAddColumn item = parseAlterTableAddColumn();
            stmt.addItem(item);
            return;
        }
        throw new ParserException("TODO " + lexer.info());
    }
}
