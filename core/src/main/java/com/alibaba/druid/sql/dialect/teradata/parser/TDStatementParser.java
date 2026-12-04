package com.alibaba.druid.sql.dialect.teradata.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.SQLStatementParser;

/** 从词法输入构建 teradata 方言的语句节点。实现继承 SQLStatementParser，重点读方言覆盖的解析入口。 */
public class TDStatementParser extends SQLStatementParser {
    public TDStatementParser(TDExprParser parser) {
        super(parser);
        dbType = DbType.teradata;
    }
    /** 以 new TDExprParser(sql, features) 委托给同类构造入口，复用其初始化逻辑。 */
    public TDStatementParser(String sql, SQLParserFeature... features) {
    this(new TDExprParser(sql, features));
    }

    /** 构造 TDSelectParser 时会创建 TDSelectParser。 */
    @Override
    public TDSelectParser createSQLSelectParser() {
        return new TDSelectParser(this.exprParser, selectListCache);
    }

    /** 返回 TDCreateTableParser 实例，供调用方继续使用。 */
    @Override
    public TDCreateTableParser getSQLCreateTableParser() {
        return new TDCreateTableParser(this.exprParser);
    }
}
