package com.alibaba.druid.sql.dialect.athena.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.presto.parser.PrestoLexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 为 athena 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class AthenaLexer extends PrestoLexer {
    /** 构造时将 athena 方言传给父类作为解析或输出上下文。 */
    public AthenaLexer(String input, SQLParserFeature... features) {
        super(input, DbType.athena, features);
    }
}
