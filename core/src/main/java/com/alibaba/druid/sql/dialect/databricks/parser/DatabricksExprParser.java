package com.alibaba.druid.sql.dialect.databricks.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.spark.parser.SparkExprParser;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 从词法输入构建 databricks 方言的表达式节点。实现继承 SparkExprParser，重点读方言覆盖的解析入口。 */
public class DatabricksExprParser extends SparkExprParser {
    public DatabricksExprParser(String sql, SQLParserFeature... features) {
        this(new DatabricksLexer(sql, features));
        this.lexer.nextToken();
    }

    /** 构造时将 databricks 方言传给父类作为解析或输出上下文。 */
    public DatabricksExprParser(Lexer lexer) {
        super(lexer, DbType.databricks);
    }
}
