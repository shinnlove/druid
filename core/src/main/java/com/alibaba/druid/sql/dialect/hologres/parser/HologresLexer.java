package com.alibaba.druid.sql.dialect.hologres.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.postgresql.parser.PGLexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 为 hologres 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class HologresLexer
        extends PGLexer {
    public HologresLexer(String input, SQLParserFeature... features) {
        super(input, features);
        dbType = DbType.hologres;
    }
}
