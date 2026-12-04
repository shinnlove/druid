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
package com.alibaba.druid.sql.dialect.presto.parser;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoCreateTableStatement;
import com.alibaba.druid.sql.parser.SQLCreateTableParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.Token;

/**
 * 从词法输入构建 presto 方言的建表节点。实现继承 SQLCreateTableParser，重点读方言覆盖的解析入口。
 *
 * presto 的create table解析器
 *
 * @author yanlong
 * @since 2023-03-13
 */
public class PrestoCreateTableParser extends SQLCreateTableParser {
    /** 通过父类构造入口传递 sql。 */
    public PrestoCreateTableParser(String sql) {
        super(sql);
    }

    /** 通过父类构造入口传递 exprParser。 */
    public PrestoCreateTableParser(SQLExprParser exprParser) {
        super(exprParser);
    }

    /** 解析 CREATE TABLE REST 时识别 COMMENT、WITH、LPAREN 等词法标记。 */
    @Override
    protected void parseCreateTableRest(SQLCreateTableStatement stmt) {
        if (lexer.token() == Token.COMMENT) {
            lexer.nextToken();
            SQLExpr comment = this.exprParser.expr();
            stmt.setComment(comment);
        }

        if (lexer.token() == Token.WITH) {
            lexer.nextToken();
            accept(Token.LPAREN);
            parseAssignItems(stmt.getTableOptions(), stmt, false);
            accept(Token.RPAREN);
        }

        if (lexer.token() == Token.AS) {
            lexer.nextToken();
            SQLSelect select = this.createSQLSelectParser().select();
            stmt.setSelect(select);
        }
        super.parseCreateTableRest(stmt);
    }

    /** 构造 PrestoCreateTableStatement 时会创建 PrestoCreateTableStatement。 */
    protected PrestoCreateTableStatement newCreateStatement() {
        return new PrestoCreateTableStatement();
    }
}
