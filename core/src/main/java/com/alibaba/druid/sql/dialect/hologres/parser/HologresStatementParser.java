package com.alibaba.druid.sql.dialect.hologres.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.postgresql.parser.PGSQLStatementParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 从词法输入构建 hologres 方言的语句节点。实现继承 PGSQLStatementParser，重点读方言覆盖的解析入口。 */
public class HologresStatementParser
        extends PGSQLStatementParser {
    public HologresStatementParser(HologresExprParser parser) {
        super(parser);
        dbType = DbType.hologres;
    }

    /** 以 new HologresExprParser(sql, features) 委托给同类构造入口，复用其初始化逻辑。 */
    public HologresStatementParser(String sql, SQLParserFeature... features) {
        this(new HologresExprParser(sql, features));
    }

    /** 构造 HologresSelectParser 时会创建 HologresSelectParser。 */
    @Override
    public HologresSelectParser createSQLSelectParser() {
        return new HologresSelectParser(this.exprParser, selectListCache);
    }

    /** 返回 HologresCreateTableParser 实例，供调用方继续使用。 */
    public HologresCreateTableParser getSQLCreateTableParser() {
        return new HologresCreateTableParser(this.exprParser);
    }
}
