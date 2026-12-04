package com.alibaba.druid.sql.dialect.clickhouse.parser;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLSelectGroupByClause;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.ast.statement.SQLWithSubqueryClause;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKSelectQueryBlock;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;
import com.alibaba.druid.sql.parser.SQLSelectParser;
import com.alibaba.druid.sql.parser.Token;
import com.alibaba.druid.util.FnvHash;

import java.util.List;

/** 从词法输入构建 clickhouse 方言的查询节点。实现继承 SQLSelectParser，重点读方言覆盖的解析入口。 */
public class CKSelectParser
        extends SQLSelectParser {
    /** 通过父类构造入口传递 lexer。 */
    public CKSelectParser(Lexer lexer) {
        super(lexer);
    }

    /** 通过父类构造入口传递 exprParser, selectListCache。 */
    public CKSelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
    }

    /** 解析 WITH 时识别 WITH、RECURSIVE、AS 等词法标记，本分支构造 SQLWithSubqueryClause。 */
    @Override
    public SQLWithSubqueryClause parseWith() {
        SQLWithSubqueryClause withQueryClause = new SQLWithSubqueryClause();
        if (lexer.hasComment() && lexer.isKeepComments()) {
            withQueryClause.addBeforeComment(lexer.readAndResetComments());
        }

        accept(Token.WITH);

        if (lexer.token() == Token.RECURSIVE || lexer.identifierEquals(FnvHash.Constants.RECURSIVE)) {
            lexer.nextToken();
            withQueryClause.setRecursive(true);
        }

        for (; ; ) {
            SQLWithSubqueryClause.Entry entry = new SQLWithSubqueryClause.Entry();
            entry.setParent(withQueryClause);
            SQLExpr sqlExpr = exprParser.expr();

            if (sqlExpr instanceof SQLIdentifierExpr) {
                String alias = ((SQLIdentifierExpr) sqlExpr).getName();
                accept(Token.AS);
                accept(Token.LPAREN);
                entry.setSubQuery(select());
                entry.setPrefixAlias(true);
                entry.setAlias(alias);
                accept(Token.RPAREN);
            } else {
                entry.setExpr(sqlExpr);
                accept(Token.AS);
                String alias = this.lexer.stringVal();
                lexer.nextToken();
                entry.setPrefixAlias(false);
                entry.setAlias(alias);
            }

            withQueryClause.addEntry(entry);

            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            }

            break;
        }

        return withQueryClause;
    }

    /** 构造 SQLSelectQueryBlock 时会创建 CKSelectQueryBlock。 */
    @Override
    protected SQLSelectQueryBlock createSelectQueryBlock() {
        return new CKSelectQueryBlock();
    }

    /** 解析 WHERE 时识别 PREWHERE 词法标记。 */
    @Override
    public void parseWhere(SQLSelectQueryBlock queryBlock) {
        if (lexer.nextIf(Token.PREWHERE)) {
            SQLExpr preWhere = exprParser.expr();
            ((CKSelectQueryBlock) queryBlock).setPreWhere(preWhere);
        }
        super.parseWhere(queryBlock);
    }

    /** 解析 FROM 时识别 FROM、FINAL 词法标记。 */
    @Override
    public void parseFrom(SQLSelectQueryBlock queryBlock) {
        List<String> comments = null;
        if (lexer.hasComment() && lexer.isKeepComments()) {
            comments = lexer.readAndResetComments();
        }

        if (lexer.nextIf(Token.FROM)) {
            SQLTableSource from = parseTableSource();

            if (comments != null) {
                from.addBeforeComment(comments);
            }

            queryBlock.setFrom(from);
        } else {
            if (comments != null) {
                queryBlock.addAfterComment(comments);
            }
        }

        if (lexer.nextIf(Token.FINAL)) {
            if (queryBlock instanceof CKSelectQueryBlock) {
                ((CKSelectQueryBlock) queryBlock).setFinal(true);
            }
        }
    }

    /** 以 SETTINGS、COMMA、FORMAT 等标记区分语法分支，内部用 parseAssignItem 继续解析。 */
    @Override
    protected void afterParseFetchClause(SQLSelectQueryBlock queryBlock) {
        if (queryBlock instanceof CKSelectQueryBlock) {
            CKSelectQueryBlock ckSelectQueryBlock = (CKSelectQueryBlock) queryBlock;
            if (lexer.token() == Token.SETTINGS) {
                lexer.nextToken();
                for (; ; ) {
                    SQLAssignItem item = this.exprParser.parseAssignItem();
                    ckSelectQueryBlock.getSettings().add(item);
                    if (lexer.token() == Token.COMMA) {
                        lexer.nextToken();
                        continue;
                    }
                    break;
                }
            }

            if (lexer.token() == Token.FORMAT) {
                lexer.nextToken();
                ckSelectQueryBlock.setFormat(expr());
            }
        }
    }

    /** 处理 WITH 对应的词法标记。 */
    @Override
    protected void afterParseLimitClause(SQLSelectQueryBlock queryBlock) {
        if (queryBlock instanceof CKSelectQueryBlock) {
            if (lexer.token() == Token.WITH) {
                lexer.nextToken();
                acceptIdentifier("TIES");
                ((CKSelectQueryBlock) queryBlock).setWithTies(true);
            }
        }
    }

    /** 以 CUBE、ROLLUP 等标记区分语法分支，内部用 identifierEquals 继续解析。 */
    @Override
    protected void parseOrderByWith(SQLSelectGroupByClause groupBy, SQLSelectQueryBlock queryBlock) {
        Lexer.SavePoint mark = lexer.mark();
        lexer.nextToken();

        if (lexer.identifierEquals(FnvHash.Constants.CUBE)) {
            lexer.nextToken();
            groupBy.setWithCube(true);
        } else if (lexer.identifierEquals(FnvHash.Constants.ROLLUP)) {
            lexer.nextToken();
            groupBy.setWithRollUp(true);
        } else if (lexer.identifierEquals("TOTALS")) {
            lexer.nextToken();
            ((CKSelectQueryBlock) queryBlock).setWithTotals(true);
        } else {
            lexer.reset(mark);
        }
    }

    /** 解析 AFTER ORDER BY 时识别 WITH 词法标记。 */
    @Override
    protected void parseAfterOrderBy(SQLSelectQueryBlock queryBlock) {
        if (lexer.token() == Token.WITH) {
            lexer.nextToken();
            acceptIdentifier("FILL");
            ((CKSelectQueryBlock) queryBlock).setWithFill(true);
        }
    }
}
