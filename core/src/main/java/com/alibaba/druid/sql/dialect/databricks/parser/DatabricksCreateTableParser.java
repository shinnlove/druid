package com.alibaba.druid.sql.dialect.databricks.parser;

import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.spark.parser.SparkCreateTableParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectParser;
import com.alibaba.druid.sql.parser.Token;
import com.alibaba.druid.util.FnvHash;

/** 从词法输入构建 databricks 方言的建表节点。实现继承 SparkCreateTableParser，重点读方言覆盖的解析入口。 */
public class DatabricksCreateTableParser extends SparkCreateTableParser {
    /** 通过父类构造入口传递 exprParser。 */
    public DatabricksCreateTableParser(SQLExprParser exprParser) {
        super(exprParser);
    }
    /** 构造 SQLSelectParser 时会创建 DatabricksSelectParser。 */
    public SQLSelectParser createSQLSelectParser() {
        return new DatabricksSelectParser(this.exprParser, selectListCache);
    }

    /** 以 OR、REPLACE、TEMPORARY 等标记区分语法分支，内部用 identifierEquals 继续解析。 */
    protected void createTableBefore(SQLCreateTableStatement createTable) {
        if (lexer.nextIf(Token.OR)) {
            accept(Token.REPLACE);
            createTable.config(SQLCreateTableStatement.Feature.OrReplace);
        }

        if (lexer.identifierEquals(FnvHash.Constants.TEMPORARY) || lexer.identifierEquals("temp")) {
            lexer.nextToken();
            createTable.setTemporary(true);
        }
    }

    /** 以 WITH、AS、SELECT 等标记区分语法分支。 */
    protected void createTableQuery(SQLCreateTableStatement stmt) {
        if (lexer.token() == Token.WITH || lexer.token() == Token.AS || lexer.token() == Token.SELECT) {
            if (lexer.token() == Token.AS) {
                lexer.nextToken();
            }
            SQLSelect select = this.createSQLSelectParser().select();
            stmt.setSelect(select);
        }
    }
}
