package com.alibaba.druid.sql.dialect.synapse.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.sqlserver.parser.SQLServerLexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 为 synapse 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class SynapseLexer extends SQLServerLexer {
    public SynapseLexer(String input, SQLParserFeature... features) {
        super(input, features);
        this.dbType = DbType.synapse;
    }
}
