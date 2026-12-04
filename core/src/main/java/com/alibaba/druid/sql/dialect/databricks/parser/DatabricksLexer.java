package com.alibaba.druid.sql.dialect.databricks.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.spark.parser.SparkLexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 为 databricks 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class DatabricksLexer extends SparkLexer {
    /** 以 input, DbType.databricks, features 委托给同类构造入口，复用其初始化逻辑。 */
    public DatabricksLexer(String input, SQLParserFeature... features) {
        this(input, DbType.databricks, features);
    }

    /** 通过父类构造入口传递 input, dbType, features。 */
    public DatabricksLexer(String input, DbType dbType, SQLParserFeature... features) {
        super(input, dbType, features);
    }
}
