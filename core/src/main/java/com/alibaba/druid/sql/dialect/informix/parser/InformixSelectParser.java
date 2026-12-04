package com.alibaba.druid.sql.dialect.informix.parser;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;
import com.alibaba.druid.sql.parser.SQLSelectParser;
import com.alibaba.druid.util.FnvHash;

/** 从词法输入构建 informix 方言的查询节点。实现继承 SQLSelectParser，重点读方言覆盖的解析入口。 */
public class InformixSelectParser
        extends SQLSelectParser {
    /** 通过父类构造入口传递 exprParser, selectListCache。 */
    public InformixSelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
    }

    /** 以 SKIP、FIRST 等标记区分语法分支，内部用 identifierEquals 继续解析。 */
    protected void querySelectListBefore(SQLSelectQueryBlock queryBlock) {
        if (lexer.identifierEquals(FnvHash.Constants.SKIP)) {
            lexer.nextToken();
            SQLExpr offset = this.exprParser.primary();
            queryBlock.setOffset(offset);
        }

        if (lexer.identifierEquals(FnvHash.Constants.FIRST)) {
            lexer.nextToken();
            SQLExpr first = this.exprParser.primary();
            queryBlock.setFirst(first);
        }
    }
}
