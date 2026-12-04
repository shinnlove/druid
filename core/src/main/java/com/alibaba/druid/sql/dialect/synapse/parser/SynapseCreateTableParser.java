package com.alibaba.druid.sql.dialect.synapse.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.dialect.synapse.ast.stmt.SynapseCreateTableStatement;
import com.alibaba.druid.sql.parser.SQLCreateTableParser;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.Token;

/** 从词法输入构建 synapse 方言的建表节点。实现继承 SQLCreateTableParser，重点读方言覆盖的解析入口。 */
public class SynapseCreateTableParser extends SQLCreateTableParser {
    public SynapseCreateTableParser(String sql) {
        super(sql);
        this.dbType = DbType.synapse;
    }

    public SynapseCreateTableParser(SQLExprParser exprParser) {
        super(exprParser);
        this.dbType = DbType.synapse;
    }

    /** 构造 SynapseCreateTableStatement 时会创建 SynapseCreateTableStatement。 */
    @Override
    protected SynapseCreateTableStatement newCreateStatement() {
        return new SynapseCreateTableStatement();
    }

    /** 解析 CREATE TABLE REST 时识别 WITH、LPAREN、RPAREN 词法标记。 */
    @Override
    protected void parseCreateTableRest(SQLCreateTableStatement stmt) {
        if (stmt instanceof SynapseCreateTableStatement) {
            SynapseCreateTableStatement synapseStmt = (SynapseCreateTableStatement) stmt;

            if (lexer.token() == Token.WITH) {
                lexer.nextToken();
                accept(Token.LPAREN);

                parseSynapseWithOptions(synapseStmt);

                accept(Token.RPAREN);
            }
        }

        super.parseCreateTableRest(stmt);
    }

    /** 解析 WITH OPTIONS 时识别 EQ、LPAREN、RPAREN 等词法标记。 */
    private void parseSynapseWithOptions(SynapseCreateTableStatement stmt) {
        for (;;) {
            if (lexer.identifierEquals("DISTRIBUTION")) {
                lexer.nextToken();
                accept(Token.EQ);

                if (lexer.identifierEquals("HASH")) {
                    lexer.nextToken();
                    accept(Token.LPAREN);
                    SQLExpr distributionColumn = this.exprParser.expr();
                    stmt.setDistribution(distributionColumn);
                    stmt.setDistributionHash(true);
                    accept(Token.RPAREN);
                } else if (lexer.identifierEquals("ROUND_ROBIN")) {
                    lexer.nextToken();
                    stmt.setDistributionHash(false);
                } else if (lexer.identifierEquals("REPLICATE")) {
                    lexer.nextToken();
                    stmt.setDistributionHash(false);
                }
            } else if (lexer.identifierEquals("CLUSTERED")) {
                lexer.nextToken();
                accept(Token.INDEX);
                accept(Token.LPAREN);

                for (;;) {
                    SQLExpr column = this.exprParser.expr();
                    stmt.getClusteredIndexColumns().add(column);

                    if (lexer.token() == Token.COMMA) {
                        lexer.nextToken();
                        continue;
                    }
                    break;
                }

                accept(Token.RPAREN);
            } else {
                break;
            }

            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            }
            break;
        }
    }
}
