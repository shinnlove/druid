package com.alibaba.druid.sql.dialect.supersql.parser;

import com.alibaba.druid.sql.dialect.presto.parser.PrestoStatementParser;
import com.alibaba.druid.sql.parser.SQLCreateTableParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 从词法输入构建 supersql 方言的语句节点。实现继承 PrestoStatementParser，重点读方言覆盖的解析入口。 */
public class SuperSqlStatementParser extends PrestoStatementParser {
    /** 通过父类构造入口传递 new SuperSqlExprParser(sql, features)。 */
    public SuperSqlStatementParser(String sql, SQLParserFeature... features) {
        super(new SuperSqlExprParser(sql, features));
    }

    /** 构造 SuperSqlSelectParser 时会创建 SuperSqlSelectParser。 */
    @Override
    public SuperSqlSelectParser createSQLSelectParser() {
        return new SuperSqlSelectParser(this.exprParser, selectListCache);
    }

    /** 返回 SuperSqlCreateTableParser 实例，供调用方继续使用。 */
    @Override
    public SQLCreateTableParser getSQLCreateTableParser() {
        return new SuperSqlCreateTableParser(this.exprParser);
    }

}
