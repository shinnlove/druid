package com.alibaba.druid.sql.dialect.clickhouse.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.parser.DialectFeature;
import com.alibaba.druid.sql.parser.Keywords;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static com.alibaba.druid.sql.parser.DialectFeature.ParserFeature.*;

/** 为 clickhouse 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class CKLexer extends Lexer {
    static final Keywords CK_KEYWORDS;
    static final DialectFeature CK_FEATURE = new DialectFeature(
            Arrays.asList(
                    AsofJoin,
                    GlobalJoin,
                    JoinRightTableAlias,
                    ParseLimitBy,
                    TableAliasAsof
            ),
            null
    );
    static {
        Map<String, Token> map = new HashMap<>();

        map.putAll(Keywords.DEFAULT_KEYWORDS.getKeywords());

        map.put("IF", Token.IF);
        map.put("OF", Token.OF);
        map.put("CONCAT", Token.CONCAT);
        map.put("CONTINUE", Token.CONTINUE);
        map.put("MERGE", Token.MERGE);
        map.put("USING", Token.USING);

        map.put("ROW", Token.ROW);
        map.put("LIMIT", Token.LIMIT);
        map.put("SHOW", Token.SHOW);
        map.put("ALL", Token.ALL);
        map.put("GLOBAL", Token.GLOBAL);
        map.put("PARTITION", Token.PARTITION);
        map.put("ILIKE", Token.ILIKE);
        map.put("PREWHERE", Token.PREWHERE);
        map.put("QUALIFY", Token.QUALIFY);
        map.put("FORMAT", Token.FORMAT);
        map.put("SETTINGS", Token.SETTINGS);
        map.put("FINAL", Token.FINAL);
        map.put("TTL", Token.TTL);
        map.put("CODEC", Token.CODEC);
        map.remove("ANY");

        CK_KEYWORDS = new Keywords(map);
    }

    /** 返回固定的 CK_KEYWORDS 标识，供调用方区分当前实现。 */
    @Override
    protected Keywords loadKeywords() {
        return CK_KEYWORDS;
    }

    /** 初始化 CKLexer，保存 skipComment、keepComments。 */
    public CKLexer(String input, SQLParserFeature... features) {
        super(input, DbType.clickhouse);
        this.skipComment = true;
        this.keepComments = true;
        for (SQLParserFeature feature : features) {
            config(feature, true);
        }
    }

    @Override
    protected void initDialectFeature() {
        this.dialectFeature = CK_FEATURE;
    }
}
