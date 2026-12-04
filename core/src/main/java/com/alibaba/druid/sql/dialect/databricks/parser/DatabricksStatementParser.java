package com.alibaba.druid.sql.dialect.databricks.parser;

import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLRefreshTableStatement;
import com.alibaba.druid.sql.dialect.spark.parser.SparkStatementParser;
import com.alibaba.druid.sql.parser.SQLCreateTableParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

/** 从词法输入构建 databricks 方言的语句节点。实现继承 SparkStatementParser，重点读方言覆盖的解析入口。 */
public class DatabricksStatementParser extends SparkStatementParser {
    /** 通过父类构造入口传递 new DatabricksExprParser(sql, features)。 */
    public DatabricksStatementParser(String sql, SQLParserFeature... features) {
        super(new DatabricksExprParser(sql, features));
    }

    /** 构造 DatabricksSelectParser 时会创建 DatabricksSelectParser。 */
    @Override
    public DatabricksSelectParser createSQLSelectParser() {
        return new DatabricksSelectParser(this.exprParser, selectListCache);
    }

    /** 返回 DatabricksCreateTableParser 实例，供调用方继续使用。 */
    @Override
    public SQLCreateTableParser getSQLCreateTableParser() {
        return new DatabricksCreateTableParser(this.exprParser);
    }

    /** 解析 REFRESH 时识别 TABLE 词法标记，本分支构造 SQLRefreshTableStatement。 */
    public SQLStatement parseRefresh() {
        acceptIdentifier("REFRESH");
        accept(Token.TABLE);
        SQLRefreshTableStatement stmt = new SQLRefreshTableStatement();
        stmt.setDbType(dbType);
        stmt.setName(this.exprParser.name());
        return stmt;
    }
}
