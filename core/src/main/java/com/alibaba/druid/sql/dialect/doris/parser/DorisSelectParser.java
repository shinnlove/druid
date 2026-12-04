package com.alibaba.druid.sql.dialect.doris.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLSetQuantifier;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLTableSampling;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.dialect.doris.ast.DorisExprTableSource;
import com.alibaba.druid.sql.dialect.starrocks.parser.StarRocksSelectParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;
import com.alibaba.druid.sql.parser.Token;

/** 从词法输入构建 doris 方言的查询节点。实现继承 StarRocksSelectParser，重点读方言覆盖的解析入口。 */
public class DorisSelectParser
        extends StarRocksSelectParser {
    public DorisSelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
        dbType = DbType.doris;
    }

    /** 构造 DorisExprParser 时会创建 DorisExprParser。 */
    protected DorisExprParser createExprParser() {
        return new DorisExprParser(lexer);
    }

    /** 解析 BEFORE SELECT LIST 时识别 DISTINCT、DISTINCTROW、ALL 等词法标记。 */
    @Override
    protected void parseBeforeSelectList(SQLSelectQueryBlock queryBlock) {
        if (lexer.token() == Token.DISTINCT) {
            queryBlock.setDistionOption(SQLSetQuantifier.DISTINCT);
            lexer.nextToken();
        } else if (lexer.token() == Token.DISTINCTROW) {
            queryBlock.setDistionOption(SQLSetQuantifier.DISTINCTROW);
            lexer.nextToken();
        } else if (lexer.token() == Token.ALL) {
            lexer.nextToken();
            if (lexer.nextIf(Token.EXCEPT)) {
                queryBlock.setDistionOption(SQLSetQuantifier.ALL_EXCEPT);
            } else {
                queryBlock.setDistionOption(SQLSetQuantifier.ALL);
            }
        }
    }

    /** 解析 AFTER TABLE SOURCE REST 时识别 PARTITION、LPAREN、COMMA 等词法标记，本分支构造 SQLTableSampling。 */
    @Override
    public void parseAfterTableSourceRest(SQLTableSource tableSource) {
        if (tableSource instanceof DorisExprTableSource) {
            DorisExprTableSource dorisExprTableSource = (DorisExprTableSource) tableSource;
            if (lexer.nextIf(Token.PARTITION)) {
                accept(Token.LPAREN);
                do {
                    dorisExprTableSource.addPartition(this.exprParser.name());
                }
                while (lexer.nextIf(Token.COMMA));
                accept(Token.RPAREN);
            }
            if (lexer.nextIf(Token.TABLET)) {
                accept(Token.LPAREN);
                dorisExprTableSource.addTablet(expr());
                accept(Token.RPAREN);
            }

            if (lexer.nextIf(Token.TABLESAMPLE)) {
                accept(Token.LPAREN);
                SQLTableSampling sqlTableSampling = new SQLTableSampling();
                SQLExpr expr = expr();
                if (lexer.nextIf(Token.ROWS)) {
                    sqlTableSampling.setRows(expr);
                } else if (lexer.nextIf(Token.PERCENT)) {
                    sqlTableSampling.setPercent(expr);
                } else {
                    sqlTableSampling.setByteLength(expr);
                }
                dorisExprTableSource.setSampling(sqlTableSampling);
                accept(Token.RPAREN);
            }

            if (lexer.nextIf(Token.REPEATABLE)) {
                dorisExprTableSource.setRepeatable(expr());
            }

        }
    }
    /** 返回 DorisExprTableSource 实例，供调用方继续使用。 */
    @Override
    protected SQLExprTableSource getTableSource() {
        return new DorisExprTableSource();
    }
}
