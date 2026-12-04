package com.alibaba.druid.sql.dialect.impala.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLInsertInto;
import com.alibaba.druid.sql.ast.statement.SQLRefreshTableStatement;
import com.alibaba.druid.sql.dialect.hive.parser.HiveSelectParser;
import com.alibaba.druid.sql.dialect.hive.parser.HiveStatementParser;
import com.alibaba.druid.sql.dialect.impala.stmt.ImpalaInsertStatement;
import com.alibaba.druid.sql.parser.SQLCreateTableParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

import java.util.List;

/** 从词法输入构建 impala 方言的语句节点。实现继承 HiveStatementParser，重点读方言覆盖的解析入口。 */
public class ImpalaStatementParser extends HiveStatementParser {
    {
        dbType = DbType.impala;
    }

    /** 通过父类构造入口传递 new ImpalaExprParser(sql, features)。 */
    public ImpalaStatementParser(String sql, SQLParserFeature... features) {
        super(new ImpalaExprParser(sql, features));
    }

    /** 构造 HiveSelectParser 时会创建 ImpalaSelectParser。 */
    public HiveSelectParser createSQLSelectParser() {
        return new ImpalaSelectParser(this.exprParser, selectListCache);
    }

    /** 返回 ImpalaCreateTableParser 实例，供调用方继续使用。 */
    public SQLCreateTableParser getSQLCreateTableParser() {
        return new ImpalaCreateTableParser(this.exprParser);
    }

    public SQLCreateTableStatement parseCreateTable() {
        SQLCreateTableParser parser = new ImpalaCreateTableParser(this.exprParser);
        return parser.parseCreateTable();
    }

    /** 本方法向 parseInsert0Hints 等本类调用点返回 ImpalaExprParser。 */
    @Override
    public ImpalaExprParser getExprParser() {
        return (ImpalaExprParser) exprParser;
    }

    /** 解析 UPSERT 时识别 UPSERT 词法标记。 */
    @Override
    public SQLStatement parseUpsert() {
        ImpalaInsertStatement insertStatement = new ImpalaInsertStatement();

        if (lexer.token() == Token.UPSERT || lexer.identifierEquals("UPSERT")) {
            lexer.nextToken();
            insertStatement.setUpsert(true);
        }

        parseInsert0(insertStatement);
        return insertStatement;
    }

    /** 本类 parseUpsert 会调用此方法，处理其中的 parseInsert0 步骤。 */
    @Override
    protected void parseInsert0(SQLInsertInto insertStatement) {
        parseInsert0Hints(insertStatement, true);
        parseInsert0(insertStatement, true);
    }

    /** 按 ImpalaInsertStatement 等对象类型分派，相关处理可继续读 getExprParser。 */
    @Override
    protected void parseInsert0Hints(SQLInsertInto insertStatement, boolean isInsert) {
        if (insertStatement instanceof ImpalaInsertStatement) {
            ImpalaInsertStatement stmt = (ImpalaInsertStatement) insertStatement;
            List<SQLHint> hints = isInsert ? stmt.getInsertHints() : stmt.getSelectHints();
            this.getExprParser().parseHints(hints);
        }
    }

    /** 解析 REFRESH 时识别 PARTITION、COMMA 词法标记，本分支构造 SQLRefreshTableStatement。 */
    public SQLStatement parseRefresh() {
        acceptIdentifier("REFRESH");
        SQLRefreshTableStatement stmt = new SQLRefreshTableStatement();
        stmt.setDbType(dbType);
        stmt.setName(this.exprParser.name());
        if (lexer.nextIf(Token.PARTITION)) {
            for (; ; ) {
                SQLAssignItem item = this.exprParser.parseAssignItem(true, stmt);
                item.setParent(stmt);
                stmt.getPartitions().add(item);
                if (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                    continue;
                }
                break;
            }
        }
        return stmt;
    }
}
