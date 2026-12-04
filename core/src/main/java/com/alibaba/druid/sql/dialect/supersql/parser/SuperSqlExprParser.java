package com.alibaba.druid.sql.dialect.supersql.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.presto.parser.PrestoExprParser;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 从词法输入构建 supersql 方言的表达式节点。实现继承 PrestoExprParser，重点读方言覆盖的解析入口。 */
public class SuperSqlExprParser extends PrestoExprParser {
    public SuperSqlExprParser(String sql, SQLParserFeature... features) {
        this(new SuperSqlLexer(sql, features));
        this.lexer.nextToken();
    }

    /** 构造时将 supersql 方言传给父类作为解析或输出上下文。 */
    public SuperSqlExprParser(Lexer lexer) {
        super(lexer, DbType.supersql);
    }
}
