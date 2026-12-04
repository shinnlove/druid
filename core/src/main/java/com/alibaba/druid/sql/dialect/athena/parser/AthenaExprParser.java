package com.alibaba.druid.sql.dialect.athena.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.presto.parser.PrestoExprParser;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 从词法输入构建 athena 方言的表达式节点。实现继承 PrestoExprParser，重点读方言覆盖的解析入口。 */
public class AthenaExprParser extends PrestoExprParser {
    public AthenaExprParser(String sql, SQLParserFeature... features) {
        this(new AthenaLexer(sql, features));
        this.lexer.nextToken();
    }

    /** 构造时将 athena 方言传给父类作为解析或输出上下文。 */
    public AthenaExprParser(Lexer lexer) {
        super(lexer, DbType.athena);
    }
}
