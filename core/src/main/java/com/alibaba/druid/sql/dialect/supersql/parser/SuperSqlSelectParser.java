package com.alibaba.druid.sql.dialect.supersql.parser;

import com.alibaba.druid.sql.dialect.presto.parser.PrestoSelectParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;

/** 从词法输入构建 supersql 方言的查询节点。实现继承 PrestoSelectParser，重点读方言覆盖的解析入口。 */
public class SuperSqlSelectParser extends PrestoSelectParser {
    /** 通过父类构造入口传递 exprParser, selectListCache。 */
    public SuperSqlSelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
    }

    /** 构造 SQLExprParser 时会创建 SuperSqlExprParser。 */
    @Override
    protected SQLExprParser createExprParser() {
    return new SuperSqlExprParser(this.lexer);
    }
}
