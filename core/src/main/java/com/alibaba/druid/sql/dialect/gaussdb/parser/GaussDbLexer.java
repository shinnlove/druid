package com.alibaba.druid.sql.dialect.gaussdb.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.postgresql.parser.PGLexer;
import com.alibaba.druid.sql.parser.Keywords;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

import java.util.HashMap;
import java.util.Map;

/** 为 gaussdb 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class GaussDbLexer extends PGLexer {
    static final Keywords GAUSSDB_KEYWORDS;
    static {
        Map<String, Token> map = new HashMap<>();
        map.put("DISTRIBUTE", Token.DISTRIBUTE);
        map.put("SET", Token.SET);
        map.put("PARTITION", Token.PARTITION);
        map.put("START", Token.START);
        map.put("PARTIAL", Token.PARTIAL);
        map.put("KEY", Token.KEY);
        map.put("OVERWRITE", Token.OVERWRITE);
        map.put("LOCAL", Token.LOCAL);
        map.putAll(PGLexer.PG_KEYWORDS.getKeywords());
        map.remove("LANGUAGE"); // GaussDB does not consider it as a reserved keyword
        GAUSSDB_KEYWORDS = new Keywords(map);
    }

    /** 返回固定的 GAUSSDB_KEYWORDS 标识，供调用方区分当前实现。 */
    @Override
    protected Keywords loadKeywords() {
        return GAUSSDB_KEYWORDS;
    }

    public GaussDbLexer(String input, SQLParserFeature... features) {
        super(input);
        dbType = DbType.gaussdb;
    }
}
