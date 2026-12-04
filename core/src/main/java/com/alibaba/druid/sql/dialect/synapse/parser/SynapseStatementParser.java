package com.alibaba.druid.sql.dialect.synapse.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.sqlserver.parser.SQLServerStatementParser;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLCreateTableParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.SQLSelectParser;

/** 从词法输入构建 synapse 方言的语句节点。实现继承 SQLServerStatementParser，重点读方言覆盖的解析入口。 */
public class SynapseStatementParser extends SQLServerStatementParser {
    public SynapseStatementParser(String sql) {
        super(sql);
        this.dbType = DbType.synapse;
    }

    public SynapseStatementParser(String sql, SQLParserFeature... features) {
        super(sql, features);
        this.dbType = DbType.synapse;
    }

    public SynapseStatementParser(Lexer lexer) {
        super(lexer);
        this.dbType = DbType.synapse;
    }

    /** 构造 SQLSelectParser 时会创建 SynapseSelectParser。 */
    @Override
    public SQLSelectParser createSQLSelectParser() {
        return new SynapseSelectParser(this.exprParser, selectListCache);
    }

    /** 返回 SynapseCreateTableParser 实例，供调用方继续使用。 */
    @Override
    public SQLCreateTableParser getSQLCreateTableParser() {
        return new SynapseCreateTableParser(this.exprParser);
    }
}
