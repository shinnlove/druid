package com.alibaba.druid.sql.dialect.sqlite.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.parser.Keywords;
import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

import java.util.HashMap;
import java.util.Map;

import static com.alibaba.druid.sql.parser.Token.IDENTIFIER;

/** 为 sqlite 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。 */
public class SQLiteLexer extends Lexer {
    static final Keywords SQLITE_KEYWORDS;

    static {
        Map<String, Token> map = new HashMap<>();
        map.putAll(Keywords.DEFAULT_KEYWORDS.getKeywords());

        map.put("LIMIT", Token.LIMIT);
        map.put("IF", Token.IF);
        map.put("OF", Token.OF);
        map.put("REPLACE", Token.REPLACE);
        map.put("MERGE", Token.MERGE);
        map.put("USING", Token.USING);
        map.put("ROW", Token.ROW);
        map.put("CONCAT", Token.CONCAT);

        SQLITE_KEYWORDS = new Keywords(map);
    }

    /** 返回固定的 SQLITE_KEYWORDS 标识，供调用方区分当前实现。 */
    @Override
    protected Keywords loadKeywords() {
        return SQLITE_KEYWORDS;
    }

    /** 构造时将 sqlite 方言传给父类作为解析或输出上下文。 */
    public SQLiteLexer(String input) {
        super(input, null, DbType.sqlite);
    }

    public SQLiteLexer(String input, SQLParserFeature... features) {
        super(input, null, DbType.sqlite);
        for (SQLParserFeature feature : features) {
            config(feature, true);
        }
    }

    /** 从 scanLBracket 继续追踪语法处理时，可在 isEOF、lexError 观察输入如何被消费。 */
    @Override
    protected void scanLBracket() {
        mark = pos;

        if (buf == null) {
            buf = new char[32];
        }

        for (; ; ) {
            if (isEOF()) {
                lexError("unclosed.str.lit");
                return;
            }

            ch = charAt(++pos);

            if (ch == ']') {
                scanChar();
                token = IDENTIFIER;
                break;
            }

            if (bufPos == buf.length) {
                putChar(ch);
            } else {
                buf[bufPos++] = ch;
            }
        }

        stringVal = subString(mark, bufPos + 2);
    }
}
