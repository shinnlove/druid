package com.alibaba.druid.sql.dialect.sqlite.parser;

import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;
import com.alibaba.druid.sql.parser.SQLSelectParser;

/** 从词法输入构建 sqlite 方言的查询节点。实现继承 SQLSelectParser，重点读方言覆盖的解析入口。 */
public class SQLiteSelectParser extends SQLSelectParser {
    /** 通过父类构造入口传递 exprParser。 */
    public SQLiteSelectParser(SQLExprParser exprParser) {
        super(exprParser);
    }

    /** 通过父类构造入口传递 exprParser, selectListCache。 */
    public SQLiteSelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
    }

    /** 以 new SQLiteExprParser(sql) 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLiteSelectParser(String sql) {
        this(new SQLiteExprParser(sql));
    }

    /** 构造 SQLExprParser 时会创建 SQLiteExprParser。 */
    protected SQLExprParser createExprParser() {
        return new SQLiteExprParser(lexer);
    }
}
