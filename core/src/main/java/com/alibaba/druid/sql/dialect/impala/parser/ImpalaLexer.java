package com.alibaba.druid.sql.dialect.impala.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.hive.parser.HiveLexer;
import com.alibaba.druid.sql.parser.Keywords;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

import java.util.HashMap;
import java.util.Map;

/** 为 impala 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class ImpalaLexer extends HiveLexer {
    static final Keywords IMPALA_KEYWORDS;
    static {
        Map<String, Token> map = new HashMap<>(HiveLexer.HIVE_KEYWORDS.getKeywords());
        map.put("UPSERT", Token.UPSERT);
        IMPALA_KEYWORDS = new Keywords(map);
    }

    /** 返回固定的 IMPALA_KEYWORDS 标识，供调用方区分当前实现。 */
    @Override
    protected Keywords loadKeywords() {
        return IMPALA_KEYWORDS;
    }

    public ImpalaLexer(String input) {
        super(input);
        dbType = DbType.impala;
    }

    public ImpalaLexer(String input, SQLParserFeature... features) {
        super(input, features);
        dbType = DbType.impala;
    }
}
