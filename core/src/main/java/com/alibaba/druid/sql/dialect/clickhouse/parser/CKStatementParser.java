package com.alibaba.druid.sql.dialect.clickhouse.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.ast.statement.SQLCreateViewStatement;
import com.alibaba.druid.sql.ast.statement.SQLDropTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.ast.statement.SQLUpdateSetItem;
import com.alibaba.druid.sql.ast.statement.SQLWithSubqueryClause;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKAlterTableUpdateStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKCreateMaterializedViewStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKDropTableStatement;
import com.alibaba.druid.sql.parser.*;
import com.alibaba.druid.util.FnvHash;

import static com.alibaba.druid.sql.parser.Token.ALTER;
import static com.alibaba.druid.sql.parser.Token.LITERAL_CHARS;
import static com.alibaba.druid.sql.parser.Token.ON;
import static com.alibaba.druid.sql.parser.Token.TABLE;
import static com.alibaba.druid.sql.parser.Token.TO;

/** 从词法输入构建 clickhouse 方言的语句节点。实现继承 SQLStatementParser，重点读方言覆盖的解析入口。 */
public class CKStatementParser extends SQLStatementParser {
    /** 通过父类构造入口传递 new CKExprParser(sql)。 */
    public CKStatementParser(String sql) {
        super(new CKExprParser(sql));
    }

    /** 通过父类构造入口传递 new CKExprParser(sql, features)。 */
    public CKStatementParser(String sql, SQLParserFeature... features) {
        super(new CKExprParser(sql, features));
    }

    /** 通过父类构造入口传递 new CKExprParser(lexer)。 */
    public CKStatementParser(Lexer lexer) {
        super(new CKExprParser(lexer));
    }

    /** 构造 SQLSelectParser 时会创建 CKSelectParser。 */
    public SQLSelectParser createSQLSelectParser() {
        return new CKSelectParser(this.exprParser, selectListCache);
    }

    /** 由 this.createSQLSelectParser 完成返回值计算。 */
    @Override
    public SQLWithSubqueryClause parseWithQuery() {
        return this.createSQLSelectParser().parseWith();
    }

    /** 返回 CKCreateTableParser 实例，供调用方继续使用。 */
    public SQLCreateTableParser getSQLCreateTableParser() {
        return new CKCreateTableParser(this.exprParser);
    }

    /** 以 ON、UPDATE、COMMA、IN 等标记区分语法分支，内部用 parseUpdateSetItem 继续解析。 */
    protected SQLAlterStatement alterTable() {
        Lexer.SavePoint mark = lexer.mark();
        accept(ALTER);
        accept(TABLE);

        SQLName tableName = this.exprParser.name();
        SQLName clusterName = null;
        if (lexer.token() == Token.ON) {
            lexer.nextToken();
            acceptIdentifier("CLUSTER");
            clusterName = this.exprParser.name();
        }

        if (lexer.token() == Token.UPDATE) {
            CKAlterTableUpdateStatement stmt = new CKAlterTableUpdateStatement(getDbType());
            stmt.setTableName(tableName);
            stmt.setClusterName(clusterName);
            lexer.nextToken();
            for (; ; ) {
                SQLUpdateSetItem item = this.exprParser.parseUpdateSetItem();
                stmt.getItems().add(item);
                if (lexer.token() != Token.COMMA) {
                    break;
                }
                lexer.nextToken();
            }
            SQLName partitionId = null;
            if (lexer.token() == Token.IN) {
                lexer.nextToken();
                accept(Token.PARTITION);
                partitionId = this.exprParser.name();
            }
            stmt.setPartitionId(partitionId);
            if (lexer.token() == Token.WHERE) {
                lexer.nextToken();
                stmt.setWhere(this.exprParser.expr());
            }
            return stmt;
        }

        lexer.reset(mark);
        return super.alterTable();
    }

    @Override
    protected SQLAlterStatement alterTableAfterName(SQLAlterTableStatement stmt) {
        if (lexer.token() == ON) {
            lexer.nextToken();
            acceptIdentifier("CLUSTER");
            stmt.setOn(this.exprParser.name());
        }
        return super.alterTableAfterName(stmt);
    }

    /** 解析 CREATE VIEW AFTER NAME 时识别 ON 词法标记。 */
    @Override
    public void parseCreateViewAfterName(SQLCreateViewStatement createView) {
        if (dbType == DbType.clickhouse) {
            if (lexer.token() == Token.ON) {
                lexer.nextToken();
                acceptIdentifier("CLUSTER");
                createView.setOnCluster(true);
            }

            if (lexer.token() == LITERAL_CHARS) {
                SQLName to = this.exprParser.name();
                createView.setTo(to);
            } else if (lexer.token() == TO) {
                lexer.nextToken();
                SQLName to = this.exprParser.name();
                createView.setTo(to);
            }
        }
    }
    /** 由 column.setDataType 完成当前操作。 */
    public void parseCreateViewAtDataType(SQLColumnDefinition column, SQLName expr) {
        column.setDataType(this.exprParser.parseDataType());
    }

    /** 解析 DROP TABLE 时识别 DROP、TABLE、IF 等词法标记，本分支构造 SQLExprTableSource。 */
    @Override
    protected SQLDropTableStatement parseDropTable(boolean acceptDrop) {
        if (acceptDrop) {
            accept(Token.DROP);
        }

        // 创建 ClickHouse 特定的 DROP TABLE 语句
        CKDropTableStatement stmt = new CKDropTableStatement(getDbType());

        if (lexer.identifierEquals(FnvHash.Constants.TEMPORARY)) {
            lexer.nextToken();
            stmt.setTemporary(true);
        }

        if (lexer.identifierEquals(FnvHash.Constants.EXTERNAL)) {
            lexer.nextToken();
            stmt.setExternal(true);
        }

        accept(Token.TABLE);

        if (lexer.token() == Token.IF) {
            lexer.nextToken();
            accept(Token.EXISTS);
            stmt.setIfExists(true);
        }

        for (; ; ) {
            SQLName name = this.exprParser.name();
            SQLExprTableSource tab = new SQLExprTableSource(name);
            stmt.addPartition(tab);

            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            }
            break;
        }

        // 调用扩展点方法
        parseDropTableAfterName(stmt);

        return stmt;
    }

    /** 解析 CREATE MATERIALIZED VIEW 时识别 CREATE、VIEW、IF 等词法标记。 */
    @Override
    public SQLStatement parseCreateMaterializedView() {
        accept(Token.CREATE);
        acceptIdentifier("MATERIALIZED");
        accept(Token.VIEW);

        CKCreateMaterializedViewStatement stmt = new CKCreateMaterializedViewStatement();

        if (lexer.token() == Token.IF) {
            lexer.nextToken();
            accept(Token.NOT);
            accept(Token.EXISTS);
            stmt.setIfNotExists(true);
        }

        stmt.setName(this.exprParser.name());

        if (lexer.token() == Token.ON) {
            lexer.nextToken();
            acceptIdentifier("CLUSTER");
            stmt.setOnCluster(this.exprParser.name().getSimpleName());
        }

        if (lexer.token() == Token.TO) {
            lexer.nextToken();
            stmt.setTo(this.exprParser.name());
        }

        if (lexer.identifierEquals("ENGINE")) {
            lexer.nextToken();
            accept(Token.EQ);
            stmt.setEngine(this.exprParser.expr());
        }

        if (lexer.token() == Token.PARTITION) {
            lexer.nextToken();
            accept(Token.BY);
            stmt.setCkPartitionBy(this.exprParser.expr());
        }

        if (lexer.token() == Token.PRIMARY) {
            lexer.nextToken();
            accept(Token.KEY);
            stmt.setPrimaryKey(this.exprParser.expr());
        }

        if (lexer.token() == Token.ORDER) {
            stmt.setOrderBy(this.exprParser.parseOrderBy());
        }

        if (lexer.identifierEquals("SETTINGS")) {
            lexer.nextToken();
            for (;;) {
                stmt.getSettings().add(this.exprParser.parseAssignItem());
                if (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                    continue;
                }
                break;
            }
        }

        if (lexer.identifierEquals("POPULATE")) {
            lexer.nextToken();
            stmt.setPopulate(true);
        }

        if (lexer.token() == Token.AS) {
            lexer.nextToken();
        }

        if (lexer.token() == Token.SELECT || lexer.token() == Token.LPAREN || lexer.token() == Token.WITH) {
            stmt.setQuery(createSQLSelectParser().select());
        }

        return stmt;
    }

    /** 解析 DROP TABLE AFTER NAME 时识别 ON、IDENTIFIER、DEFAULT 词法标记。 */
    @Override
    protected void parseDropTableAfterName(SQLDropTableStatement stmt) {
        // 支持 ON CLUSTER 语法
        if (stmt instanceof CKDropTableStatement && lexer.token() == Token.ON) {
            lexer.nextToken();
            acceptIdentifier("CLUSTER");
            // 支持 IDENTIFIER 或 DEFAULT 关键字作为 cluster 名称
            if (lexer.token() == Token.IDENTIFIER || lexer.token() == Token.DEFAULT) {
                String clusterName = lexer.stringVal();
                ((CKDropTableStatement) stmt).setOnClusterName(clusterName);
                lexer.nextToken();
            }
        }
    }
}
