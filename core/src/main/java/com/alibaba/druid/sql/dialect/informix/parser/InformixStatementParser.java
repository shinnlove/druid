package com.alibaba.druid.sql.dialect.informix.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.parser.*;

/** 从词法输入构建 informix 方言的语句节点。实现继承 SQLStatementParser，重点读方言覆盖的解析入口。 */
public class InformixStatementParser
        extends SQLStatementParser {
    /** 构造时将 informix 方言传给父类作为解析或输出上下文。 */
    public InformixStatementParser(String sql, SQLParserFeature... features) {
        super(sql, DbType.informix, features);
    }

    /** 构造 InformixSelectParser 时会创建 InformixSelectParser。 */
    public InformixSelectParser createSQLSelectParser() {
        return new InformixSelectParser(this.exprParser, selectListCache);
    }
}
