package com.alibaba.druid.sql.dialect.synapse.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.sqlserver.parser.SQLServerSelectParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;

/** 从词法输入构建 synapse 方言的查询节点。实现继承 SQLServerSelectParser，重点读方言覆盖的解析入口。 */
public class SynapseSelectParser extends SQLServerSelectParser {
    public SynapseSelectParser(SQLExprParser exprParser) {
        super(exprParser);
        this.dbType = DbType.synapse;
    }

    public SynapseSelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
        this.dbType = DbType.synapse;
    }

    public SynapseSelectParser(String sql) {
        super(sql);
        this.dbType = DbType.synapse;
    }

    /** 构造 SynapseExprParser 时会创建 SynapseExprParser。 */
    @Override
    protected SynapseExprParser createExprParser() {
        return new SynapseExprParser(this.lexer);
    }
}
