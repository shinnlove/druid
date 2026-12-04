package com.alibaba.druid.sql.dialect.bigquery.parser;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.ast.statement.SQLSelectOrderByItem;
import com.alibaba.druid.sql.dialect.bigquery.ast.BigQueryCreateTableStatement;
import com.alibaba.druid.sql.parser.SQLCreateTableParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectParser;
import com.alibaba.druid.sql.parser.Token;
import com.alibaba.druid.util.FnvHash;

/** 从词法输入构建 bigquery 方言的建表节点。实现继承 SQLCreateTableParser，重点读方言覆盖的解析入口。 */
public class BigQueryCreateTableParser extends SQLCreateTableParser {
    /** 通过父类构造入口传递 new BigQueryExprParser(sql)。 */
    public BigQueryCreateTableParser(String sql) {
        super(new BigQueryExprParser(sql));
    }

    /** 通过父类构造入口传递 exprParser。 */
    public BigQueryCreateTableParser(SQLExprParser exprParser) {
        super(exprParser);
    }

    /** 构造 SQLCreateTableStatement 时会创建 BigQueryCreateTableStatement。 */
    protected SQLCreateTableStatement newCreateStatement() {
        return new BigQueryCreateTableStatement();
    }

    /** 构造 SQLSelectParser 时会创建 BigQuerySelectParser。 */
    public SQLSelectParser createSQLSelectParser() {
        return new BigQuerySelectParser(this.exprParser, selectListCache);
    }

    /** 解析 CREATE TABLE REST 时识别 DEFAULT、PARTITION、BY 等词法标记。 */
    protected void parseCreateTableRest(SQLCreateTableStatement x) {
        BigQueryCreateTableStatement stmt = (BigQueryCreateTableStatement) x;
        for (;;) {
            if (lexer.nextIf(Token.DEFAULT)) {
                acceptIdentifier("COLLATE");
                SQLExpr collate = exprParser.expr();
                stmt.setCollate(collate);
            }

            if (lexer.nextIf(Token.PARTITION)) {
                accept(Token.BY);

                this.exprParser.exprList(stmt.getPartitionBy(), stmt);
                continue;
            }

            if (lexer.nextIfIdentifier("CLUSTER")) {
                accept(Token.BY);
                for (;;) {
                    SQLSelectOrderByItem item = exprParser.parseSelectOrderByItem();
                    item.setParent(stmt);
                    stmt.getClusteredBy().add(item);
                    if (lexer.nextIf(Token.COMMA)) {
                        continue;
                    }
                    break;
                }
                continue;
            }

            if (lexer.nextIfIdentifier("OPTIONS")) {
                exprParser.parseAssignItem(stmt.getTableOptions(), stmt);
                continue;
            }

            if (lexer.nextIfIdentifier("CLONE")) {
                stmt.setLike(exprParser.name());
                continue;
            }

            if (lexer.nextIf(Token.COMMENT)) {
                SQLExpr comment = this.exprParser.expr();
                stmt.setComment(comment);
                continue;
            }

            if (lexer.nextIfIdentifier(FnvHash.Constants.LIFECYCLE)) {
                lexer.nextIf(Token.EQ);
                stmt.setLifeCycle(this.exprParser.primary());

                continue;
            }

            if (lexer.nextIf(Token.AS)) {
                stmt.setSelect(
                        this.createSQLSelectParser().select()
                );
                continue;
            }

            break;
        }
    }

    /** 以 EXTERNAL、OR、REPLACE 等标记区分语法分支。 */
    protected void createTableBefore(SQLCreateTableStatement createTable) {
        if (lexer.nextIfIdentifier("TEMPORARY") || lexer.nextIfIdentifier("TEMP")) {
            createTable.setTemporary(true);
        } else if (lexer.nextIfIdentifier(FnvHash.Constants.EXTERNAL)) {
            createTable.setExternal(true);
        }

        if (lexer.nextIf(Token.OR)) {
            accept(Token.REPLACE);
            createTable.config(SQLCreateTableStatement.Feature.OrReplace);
        }

        if (lexer.nextIfIdentifier("TEMPORARY") || lexer.nextIfIdentifier("TEMP")) {
            createTable.setTemporary(true);
        }
    }

    /** 构造 SQLSelect 时会创建 BigQuerySelectParser。 */
    @Override
    protected SQLSelect createTableQueryRest() {
        return new BigQuerySelectParser(this.exprParser, selectListCache).select();
    }
}
