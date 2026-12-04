package com.alibaba.druid.sql.dialect.databricks.parser;

import com.alibaba.druid.sql.dialect.spark.parser.SparkSelectParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;

/** 从词法输入构建 databricks 方言的查询节点。实现继承 SparkSelectParser，重点读方言覆盖的解析入口。 */
public class DatabricksSelectParser extends SparkSelectParser {
    /** 通过父类构造入口传递 exprParser, selectListCache。 */
    public DatabricksSelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
    }

    /** 构造 SQLExprParser 时会创建 DatabricksExprParser。 */
    @Override
    protected SQLExprParser createExprParser() {
    return new DatabricksExprParser(this.lexer);
    }
}
