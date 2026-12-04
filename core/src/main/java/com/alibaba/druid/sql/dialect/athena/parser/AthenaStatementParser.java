package com.alibaba.druid.sql.dialect.athena.parser;

import com.alibaba.druid.sql.dialect.presto.parser.PrestoStatementParser;
import com.alibaba.druid.sql.parser.SQLCreateTableParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 从词法输入构建 athena 方言的语句节点。实现继承 PrestoStatementParser，重点读方言覆盖的解析入口。 */
public class AthenaStatementParser extends PrestoStatementParser {
    /** 通过父类构造入口传递 new AthenaExprParser(sql, features)。 */
    public AthenaStatementParser(String sql, SQLParserFeature... features) {
        super(new AthenaExprParser(sql, features));
    }

    /** 构造 AthenaSelectParser 时会创建 AthenaSelectParser。 */
    @Override
    public AthenaSelectParser createSQLSelectParser() {
        return new AthenaSelectParser(this.exprParser, selectListCache);
    }

    /** 返回 AthenaCreateTableParser 实例，供调用方继续使用。 */
    @Override
    public SQLCreateTableParser getSQLCreateTableParser() {
        return new AthenaCreateTableParser(this.exprParser);
    }

}
