package com.alibaba.druid.sql.dialect.bigquery.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.bigquery.ast.BigQuerySelectQueryBlock;
import com.alibaba.druid.sql.parser.*;

/** 从词法输入构建 bigquery 方言的查询节点。实现继承 SQLSelectParser，重点读方言覆盖的解析入口。 */
public class BigQuerySelectParser extends SQLSelectParser {
    public BigQuerySelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
        dbType = DbType.bigquery;
    }

    /** 构造 SQLExprParser 时会创建 BigQueryExprParser。 */
    protected SQLExprParser createExprParser() {
        return new BigQueryExprParser(lexer);
    }

    /** 构造 BigQuerySelectQueryBlock 时会创建 BigQuerySelectQueryBlock。 */
    @Override
    protected BigQuerySelectQueryBlock createSelectQueryBlock() {
        return new BigQuerySelectQueryBlock();
    }

    /** 以 DISTINCT、AS、WITH 等标记区分语法分支，内部用 parseAssignItem 继续解析。 */
    protected void querySelectListBefore(SQLSelectQueryBlock x) {
        if (lexer.nextIf(Token.DISTINCT)) {
            x.setDistinct();
        }
        if (lexer.nextIf(Token.AS)) {
            acceptIdentifier("STRUCT");
            ((BigQuerySelectQueryBlock) x).setAsStruct(true);
        }
        if (lexer.nextIf(Token.WITH)) {
            acceptIdentifier("DIFFERENTIAL_PRIVACY");
            acceptIdentifier("OPTIONS");
            BigQuerySelectQueryBlock.DifferentialPrivacy clause = new BigQuerySelectQueryBlock.DifferentialPrivacy();
            exprParser.parseAssignItem(clause.getOptions(), clause);
            ((BigQuerySelectQueryBlock) x).setDifferentialPrivacy(clause);
        }
    }

    protected boolean parseSelectListFromError() {
        return false;
    }

    /** 以 TABLE、UPDATE 等标记区分语法分支。 */
    protected String tableAlias(boolean must) {
        Token tok = lexer.token();
        if (tok == Token.TABLE || tok == Token.UPDATE) {
            String alias = lexer.stringVal();
            lexer.nextToken();
            return alias;
        }
        return super.tableAlias(must);
    }

    /** 处理 WITH 对应的词法标记，内部用 parseWith 继续解析。 */
    protected void queryBefore(SQLSelectQueryBlock x) {
        if (lexer.token() == Token.WITH) {
            BigQuerySelectQueryBlock queryBlock = (BigQuerySelectQueryBlock) x;
            queryBlock.setWith(
                    this.parseWith()
            );
        }
    }
}
