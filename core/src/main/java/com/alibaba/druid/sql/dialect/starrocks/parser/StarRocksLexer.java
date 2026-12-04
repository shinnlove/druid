package com.alibaba.druid.sql.dialect.starrocks.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.parser.Keywords;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

import java.util.HashMap;
import java.util.Map;

/** 为 starrocks 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class StarRocksLexer extends Lexer {
    static final Keywords STARROCKS_KEYWORDS;
    static {
        Map<String, Token> map = new HashMap<>();

        map.putAll(Keywords.DEFAULT_KEYWORDS.getKeywords());

        map.put("ADD", Token.ADD);
        map.put("BOTH", Token.BOTH);
        map.put("DUAL", Token.DUAL);
        map.put("FALSE", Token.FALSE);
        map.put("FORCE", Token.FORCE);
        map.put("IF", Token.IF);
        map.put("KILL", Token.KILL);
        map.put("BITMAP", Token.BITMAP);
        map.put("NGRAMBF", Token.NGRAMBF);

        map.put("TRUE", Token.TRUE);
        map.put("SHOW", Token.SHOW);
        map.put("ANALYZE", Token.ANALYZE);
        map.put("ROW", Token.ROW);

        map.put("PARTITION", Token.PARTITION);

        map.put("MOD", Token.MOD);
        map.put("RLIKE", Token.RLIKE);
        map.put("USING", Token.USING);
        map.put("OVERWRITE", Token.OVERWRITE);
        STARROCKS_KEYWORDS = new Keywords(map);
    }

    /** 返回固定的 STARROCKS_KEYWORDS 标识，供调用方区分当前实现。 */
    @Override
    protected Keywords loadKeywords() {
        return STARROCKS_KEYWORDS;
    }

    /** 以 input, true, true 委托给同类构造入口，复用其初始化逻辑。 */
    public StarRocksLexer(String input) {
        this(input, true, true);
    }

    public StarRocksLexer(char[] input, int inputLength, boolean skipComment) {
        super(input, inputLength, skipComment);
        dbType = DbType.starrocks;
    }

    /** 初始化 StarRocksLexer，保存 keepComments。 */
    public StarRocksLexer(String input, SQLParserFeature... features) {
        super(input, true);
        this.keepComments = true;
        dbType = DbType.starrocks;

        for (SQLParserFeature feature : features) {
            config(feature, true);
        }
    }

    /** 初始化 StarRocksLexer，保存 skipComment、keepComments。 */
    public StarRocksLexer(String input, boolean skipComment, boolean keepComments) {
        super(input, skipComment);
        this.skipComment = skipComment;
        this.keepComments = keepComments;
        dbType = DbType.starrocks;
    }
}
