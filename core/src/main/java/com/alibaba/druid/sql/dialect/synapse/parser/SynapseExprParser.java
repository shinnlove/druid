package com.alibaba.druid.sql.dialect.synapse.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.sqlserver.parser.SQLServerExprParser;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/** 从词法输入构建 synapse 方言的表达式节点。实现继承 SQLServerExprParser，重点读方言覆盖的解析入口。 */
public class SynapseExprParser extends SQLServerExprParser {
    public SynapseExprParser(String sql, SQLParserFeature... features) {
        super(sql, features);
        this.dbType = DbType.synapse;
    }

    public SynapseExprParser(Lexer lexer) {
        super(lexer);
        this.dbType = DbType.synapse;
    }
}
