package com.alibaba.druid.sql.dialect.spark.parser;

import com.alibaba.druid.sql.dialect.hive.parser.HiveSelectParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;

/** 从词法输入构建 spark 方言的查询节点。实现继承 HiveSelectParser，重点读方言覆盖的解析入口。 */
public class SparkSelectParser extends HiveSelectParser {
    /** 通过父类构造入口传递 exprParser。 */
    public SparkSelectParser(SQLExprParser exprParser) {
        super(exprParser);
    }

    /** 通过父类构造入口传递 exprParser, selectListCache。 */
    public SparkSelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
    }
}
