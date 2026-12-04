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
package com.alibaba.druid.sql.dialect.db2.parser;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLPartitionByHash;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.DB2CreateTableStatement;
import com.alibaba.druid.sql.parser.ParserException;
import com.alibaba.druid.sql.parser.SQLCreateTableParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.Token;
import com.alibaba.druid.util.FnvHash;

/** 从词法输入构建 db2 方言的建表节点。实现继承 SQLCreateTableParser，重点读方言覆盖的解析入口。 */
public class DB2CreateTableParser extends SQLCreateTableParser {
    /** 通过父类构造入口传递 new DB2ExprParser(sql)。 */
    public DB2CreateTableParser(String sql) {
        super(new DB2ExprParser(sql));
    }

    /** 通过父类构造入口传递 exprParser。 */
    public DB2CreateTableParser(SQLExprParser exprParser) {
        super(exprParser);
    }

    /** 解析 CREATE TABLE REST 时识别 IN、DATABASE、KEY 等词法标记，本分支构造 SQLPartitionByHash。 */
    @Override
    protected void parseCreateTableRest(SQLCreateTableStatement stmt) {
        DB2CreateTableStatement createTable = (DB2CreateTableStatement) stmt;
        for (; ; ) {
            if (lexer.nextIfIdentifier(FnvHash.Constants.DATA)) {
                acceptIdentifier("CAPTURE");

                if (lexer.identifierEquals(FnvHash.Constants.NONE)) {
                    lexer.nextToken();
                    createTable.setDataCaptureNone(true);
                    continue;
                }

                throw new ParserException("TODO " + lexer.info());
            } else if (lexer.nextIf(Token.IN)) {
                if (lexer.nextIf(Token.DATABASE)) {
                    SQLName database = this.exprParser.name();
                    createTable.setDatabase(database);
                } else if (lexer.identifierEquals("tablespace")) {
                    throw new ParserException("TODO " + lexer.info());
                } else {
                    SQLName tablespace = this.exprParser.name();
                    createTable.setTablespace(tablespace);
                }

                continue;
            } else if (lexer.nextIfIdentifier(FnvHash.Constants.PARTITIONING)) {
                SQLPartitionByHash partitionBy = new SQLPartitionByHash();

                accept(Token.KEY);
                accept(Token.LPAREN);
                this.exprParser.exprList(partitionBy.getColumns(), partitionBy);
                accept(Token.RPAREN);
                accept(Token.USING);
                acceptIdentifier("HASHING");
                createTable.setPartitionBy(partitionBy);
                continue;
            } else if (lexer.nextIfIdentifier(FnvHash.Constants.VALIDPROC)) {
                SQLName validproc = this.exprParser.name();
                createTable.setValidproc(validproc);
                continue;
            } else if (lexer.nextIfIdentifier(FnvHash.Constants.COMPRESS)) {
                createTable.setCompress(true);
                lexer.nextIfIdentifier(FnvHash.Constants.YES);
                continue;
            } else if (lexer.nextIf(Token.INDEX)) {
                accept(Token.IN);
                SQLName indexIn = this.exprParser.name();
                createTable.setIndexIn(indexIn);
                continue;
            }
            break;
        }
    }

    /** 构造 DB2CreateTableStatement 时会创建 DB2CreateTableStatement。 */
    protected DB2CreateTableStatement newCreateStatement() {
        return new DB2CreateTableStatement();
    }

    /** 以 EOF、WITH 等标记区分语法分支。 */
    @Override
    public void createTableAfterQuery(SQLCreateTableStatement stmt) {
        Token token = lexer.token();
        if (token != Token.EOF) {
            if (lexer.nextIf(Token.WITH)) {
                if (lexer.nextIfIdentifier("NO")) {
                    acceptIdentifier("DATA");
                    ((DB2CreateTableStatement) stmt).setWithNoData(true);
                } else if (lexer.nextIfIdentifier("DATA")) {
                    ((DB2CreateTableStatement) stmt).setWithData(true);
                } else {
                    throw new ParserException("TODO " + lexer.info());
                }
            }
        }
    }
}
