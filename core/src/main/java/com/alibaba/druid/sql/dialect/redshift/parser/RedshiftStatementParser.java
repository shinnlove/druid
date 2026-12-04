package com.alibaba.druid.sql.dialect.redshift.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.postgresql.parser.PGSQLStatementParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

/** 从词法输入构建 redshift 方言的语句节点。实现继承 PGSQLStatementParser，重点读方言覆盖的解析入口。 */
public class RedshiftStatementParser
        extends PGSQLStatementParser {
    public RedshiftStatementParser(RedshiftExprParser parser) {
        super(parser);
        dbType = DbType.redshift;
    }

    /** 以 new RedshiftExprParser(sql, features) 委托给同类构造入口，复用其初始化逻辑。 */
    public RedshiftStatementParser(String sql, SQLParserFeature... features) {
        this(new RedshiftExprParser(sql, features));
    }

    /** 构造 RedshiftSelectParser 时会创建 RedshiftSelectParser。 */
    @Override
    public RedshiftSelectParser createSQLSelectParser() {
        return new RedshiftSelectParser(this.exprParser, selectListCache);
    }

    /** 返回 RedshiftCreateTableParser 实例，供调用方继续使用。 */
    public RedshiftCreateTableParser getSQLCreateTableParser() {
        return new RedshiftCreateTableParser(this.exprParser);
    }

    /** 处理 LOCAL 对应的词法标记。 */
    protected void createOptionSkip() {
        lexer.nextIf(Token.LOCAL);
        super.createOptionSkip();
    }
}
