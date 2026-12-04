package com.alibaba.druid.sql.dialect.hologres.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.postgresql.parser.PGSelectParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;

/** 从词法输入构建 hologres 方言的查询节点。实现继承 PGSelectParser，重点读方言覆盖的解析入口。 */
public class HologresSelectParser
        extends PGSelectParser {
    public HologresSelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
        dbType = DbType.hologres;
    }
}
