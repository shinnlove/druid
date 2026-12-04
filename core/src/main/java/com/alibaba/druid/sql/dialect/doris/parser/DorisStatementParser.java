package com.alibaba.druid.sql.dialect.doris.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLInsertInto;
import com.alibaba.druid.sql.dialect.starrocks.parser.StarRocksStatementParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

/** 从词法输入构建 doris 方言的语句节点。实现继承 StarRocksStatementParser，重点读方言覆盖的解析入口。 */
public class DorisStatementParser
        extends StarRocksStatementParser {
    public DorisStatementParser(SQLExprParser parser) {
        super(parser);
        dbType = DbType.doris;
    }

    /** 以 new DorisExprParser(sql, features) 委托给同类构造入口，复用其初始化逻辑。 */
    public DorisStatementParser(String sql, SQLParserFeature... features) {
        this(new DorisExprParser(sql, features));
    }

    /** 构造 DorisSelectParser 时会创建 DorisSelectParser。 */
    @Override
    public DorisSelectParser createSQLSelectParser() {
        return new DorisSelectParser(this.exprParser, selectListCache);
    }

    /** 返回 DorisCreateTableParser 实例，供调用方继续使用。 */
    public DorisCreateTableParser getSQLCreateTableParser() {
        return new DorisCreateTableParser(this.exprParser);
    }

    /** 解析 INSERT OVERWRITE 时识别 TABLE 词法标记。 */
    @Override
    protected void parseInsertOverwrite(SQLInsertInto insertStatement) {
        insertStatement.setOverwrite(true);
        accept(Token.TABLE);
    }
}
