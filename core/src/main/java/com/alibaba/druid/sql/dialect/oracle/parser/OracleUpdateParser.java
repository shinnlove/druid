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
package com.alibaba.druid.sql.dialect.oracle.parser;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.dialect.oracle.ast.stmt.OracleUpdateStatement;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.ParserException;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.alibaba.druid.sql.parser.Token;

/** 从词法输入构建 oracle 方言的更新节点。实现继承 SQLStatementParser，重点读方言覆盖的解析入口。 */
public class OracleUpdateParser extends SQLStatementParser {
    /** 通过父类构造入口传递 new OracleExprParser(sql)。 */
    public OracleUpdateParser(String sql) {
        super(new OracleExprParser(sql));
    }

    /** 通过父类构造入口传递 new OracleExprParser(lexer)。 */
    public OracleUpdateParser(Lexer lexer) {
        super(new OracleExprParser(lexer));
    }

    /** 解析 UPDATE 时识别 UPDATE 词法标记，本分支构造 OracleUpdateStatement。 */
    public OracleUpdateStatement parseUpdateStatement() {
        OracleUpdateStatement update = new OracleUpdateStatement();

        if (lexer.token() == Token.UPDATE) {
            lexer.nextToken();

            parseHints(update);

            if (lexer.identifierEquals("ONLY")) {
                update.setOnly(true);
            }

            SQLTableSource tableSource = this.exprParser.createSelectParser().parseTableSource();
            update.setTableSource(tableSource);

            if ((update.getAlias() == null) || (update.getAlias().length() == 0)) {
                update.setAlias(tableAlias());
            }
        }

        parseUpdateSet(update);

        parseWhere(update);

        parseReturn(update);

        parseErrorLoging(update);

        return update;
    }

    private void parseErrorLoging(OracleUpdateStatement update) {
        if (lexer.identifierEquals("LOG")) {
            throw new ParserException("TODO. " + lexer.info());
        }
    }

    /** 解析 RETURN 时识别 RETURN、RETURNING、COMMA 等词法标记。 */
    private void parseReturn(OracleUpdateStatement update) {
        if (lexer.token() == Token.RETURN || lexer.token() == Token.RETURNING) {
            lexer.nextToken();

            for (; ; ) {
                SQLExpr item = this.exprParser.expr();
                update.getReturning().add(item);

                if (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                    continue;
                }

                break;
            }

            accept(Token.INTO);

            for (; ; ) {
                SQLExpr item = this.exprParser.expr();
                update.addReturningInto(item);

                if (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                    continue;
                }

                break;
            }
        }
    }

    /** 复用同名重载，实际传入 update.getHints()。 */
    private void parseHints(OracleUpdateStatement update) {
        this.exprParser.parseHints(update.getHints());
    }

    /** 解析 WHERE 时识别 WHERE 词法标记。 */
    private void parseWhere(OracleUpdateStatement update) {
        if (lexer.token() == (Token.WHERE)) {
            lexer.nextToken();
            update.setWhere(this.exprParser.expr());
        }
    }

}
