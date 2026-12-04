package com.alibaba.druid.sql.dialect.teradata.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.parser.Keywords;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

import java.util.HashMap;
import java.util.Map;

/** 为 teradata 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class TDLexer extends Lexer {
    static final Keywords TERADATA_KEYWORDS;
    static {
        Map<String, Token> map = new HashMap<>();

        map.putAll(Keywords.DEFAULT_KEYWORDS.getKeywords());

        map.put("SEL", Token.SELECT);
        map.put("TOP", Token.TOP);
        map.put("QUALIFY", Token.QUALIFY);

        TERADATA_KEYWORDS = new Keywords(map);
    }

    /** 返回固定的 TERADATA_KEYWORDS 标识，供调用方区分当前实现。 */
    @Override
    protected Keywords loadKeywords() {
        return TERADATA_KEYWORDS;
    }

    /** 初始化 TDLexer，保存 keepComments。 */
    public TDLexer(String input, SQLParserFeature... features) {
        super(input);
        this.keepComments = true;
        dbType = DbType.teradata;
        for (SQLParserFeature feature : features) {
            config(feature, true);
        }
    }
}
