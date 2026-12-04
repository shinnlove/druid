package com.alibaba.druid.sql.dialect.starrocks.parser;

import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.starrocks.ast.statement.StarRocksCreateResourceStatement;
import com.alibaba.druid.sql.parser.*;
import com.alibaba.druid.util.FnvHash;

/** 从词法输入构建 starrocks 方言的语句节点。实现继承 SQLStatementParser，重点读方言覆盖的解析入口。 */
public class StarRocksStatementParser extends SQLStatementParser {
    /** 构造 SQLSelectParser 时会创建 StarRocksSelectParser。 */
    @Override
    public SQLSelectParser createSQLSelectParser() {
        return new StarRocksSelectParser(this.exprParser, selectListCache);
    }
    /** 通过父类构造入口传递 exprParser。 */
    public StarRocksStatementParser(SQLExprParser exprParser) {
        super(exprParser);
    }
    /** 通过父类构造入口传递 new StarRocksExprParser(sql)。 */
    public StarRocksStatementParser(String sql) {
        super(new StarRocksExprParser(sql));
    }

    /** 通过父类构造入口传递 new StarRocksExprParser(sql, features)。 */
    public StarRocksStatementParser(String sql, SQLParserFeature... features) {
        super(new StarRocksExprParser(sql, features));
    }

    /** 通过父类构造入口传递 new StarRocksExprParser(sql, keepComments)。 */
    public StarRocksStatementParser(String sql, boolean keepComments) {
        super(new StarRocksExprParser(sql, keepComments));
    }

    /** 通过父类构造入口传递 new StarRocksExprParser(sql, skipComment, keepComments)。 */
    public StarRocksStatementParser(String sql, boolean skipComment, boolean keepComments) {
        super(new StarRocksExprParser(sql, skipComment, keepComments));
    }

    /** 通过父类构造入口传递 new StarRocksExprParser(lexer)。 */
    public StarRocksStatementParser(Lexer lexer) {
        super(new StarRocksExprParser(lexer));
    }

    /** 返回 StarRocksCreateTableParser 实例，供调用方继续使用。 */
    public SQLCreateTableParser getSQLCreateTableParser() {
        return new StarRocksCreateTableParser(this.exprParser);
    }

    @Override
    public SQLCreateTableStatement parseCreateTable() {
        return getSQLCreateTableParser().parseCreateTable();
    }

    /** 构造 SQLStatement 时会创建 StarRocksCreateResourceStatement。 */
    protected SQLStatement createResource() {
        StarRocksCreateResourceStatement stmt = new StarRocksCreateResourceStatement();
        accept(Token.CREATE);
        // create external source
        if (lexer.identifierEquals(FnvHash.Constants.EXTERNAL)) {
            acceptIdentifier("EXTERNAL");
            stmt.setExternal(true);
        }

        acceptIdentifier("RESOURCE");

        stmt.setName(this.exprParser.name());
        acceptIdentifier("PROPERTIES");
        accept(Token.LPAREN);

        for (; ; ) {
            if (lexer.token() == Token.RPAREN) {
                accept(Token.RPAREN);
                break;
            }

            stmt.addProperty(this.exprParser.parseAssignItem(true, stmt));
            if (lexer.token() == Token.COMMA) {
                accept(Token.COMMA);
            }
        }

        return stmt;
    }

}
