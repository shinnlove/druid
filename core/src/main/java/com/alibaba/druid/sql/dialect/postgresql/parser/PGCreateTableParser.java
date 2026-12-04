package com.alibaba.druid.sql.dialect.postgresql.parser;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLPartitionBy;
import com.alibaba.druid.sql.ast.SQLPartitionByHash;
import com.alibaba.druid.sql.ast.SQLPartitionByList;
import com.alibaba.druid.sql.ast.SQLPartitionByRange;
import com.alibaba.druid.sql.ast.SQLPartitionOf;
import com.alibaba.druid.sql.ast.expr.SQLBetweenExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLExprTableSource;
import com.alibaba.druid.sql.parser.*;
import com.alibaba.druid.util.FnvHash;

import java.util.ArrayList;
import java.util.List;

/** 从词法输入构建 postgresql 方言的建表节点。实现继承 SQLCreateTableParser，重点读方言覆盖的解析入口。 */
public class PGCreateTableParser extends SQLCreateTableParser {
    /** 通过父类构造入口传递 new PGExprParser(lexer)。 */
    public PGCreateTableParser(Lexer lexer) {
        super(new PGExprParser(lexer));
    }

    /** 通过父类构造入口传递 new PGExprParser(sql)。 */
    public PGCreateTableParser(String sql) {
        super(new PGExprParser(sql));
    }

    /** 通过父类构造入口传递 exprParser。 */
    public PGCreateTableParser(SQLExprParser exprParser) {
        super(exprParser);
    }

    /** 解析 CREATE TABLE REST 时识别 PARTITION、OF、BY 等词法标记。 */
    protected void parseCreateTableRest(SQLCreateTableStatement stmt) {
        // For partition of/by for PG
        for (int i = 0; i < 2; i++) {
            if (lexer.token() == Token.PARTITION) {
                Lexer.SavePoint mark = lexer.mark();
                lexer.nextToken();
                if (Token.OF.equals(lexer.token())) {
                    lexer.reset(mark);
                    SQLPartitionOf partitionOf = parsePartitionOf();
                    stmt.setPartitionOf(partitionOf);
                } else if (Token.BY.equals(lexer.token())) {
                    lexer.reset(mark);
                    SQLPartitionBy partitionClause = parsePartitionBy();
                    stmt.setPartitionBy(partitionClause);
                }
            }
        }

        if (lexer.nextIf(Token.WITH)) {
            accept(Token.LPAREN);
            parseAssignItems(stmt.getTableOptions(), stmt, false);
            accept(Token.RPAREN);
        }

        if (lexer.nextIf(Token.TABLESPACE)) {
            stmt.setTablespace(
                    this.exprParser.name()
            );
        }
    }

    /** 解析 PARTITION BY 时识别 BY、LPAREN、COMMA 等词法标记，本分支构造 SQLPartitionByList、SQLPartitionByHash。 */
    public SQLPartitionBy parsePartitionBy() {
        lexer.nextToken();
        accept(Token.BY);

        if (lexer.identifierEquals("LIST")) {
            lexer.nextToken();
            SQLPartitionByList list = new SQLPartitionByList();

            if (lexer.token() == Token.LPAREN) {
                list.setType(SQLPartitionByList.PartitionByListType.LIST_EXPRESSION);
                lexer.nextToken();
                for (; ; ) {
                    list.addColumn(this.exprParser.expr());
                    if (lexer.token() == Token.COMMA) {
                        lexer.nextToken();
                    } else {
                        break;
                    }
                }
                accept(Token.RPAREN);
            } else {
                acceptIdentifier("COLUMNS");
                list.setType(SQLPartitionByList.PartitionByListType.LIST_COLUMNS);
                accept(Token.LPAREN);
                for (; ; ) {
                    list.addColumn(this.exprParser.name());
                    if (lexer.token() == Token.COMMA) {
                        lexer.nextToken();
                        continue;
                    }
                    break;
                }
                accept(Token.RPAREN);
            }

            return list;
        } else if (lexer.identifierEquals("HASH") || lexer.identifierEquals("UNI_HASH")) {
            SQLPartitionByHash hash = new SQLPartitionByHash();

            if (lexer.identifierEquals("UNI_HASH")) {
                hash.setUnique(true);
            }

            lexer.nextToken();

            if (lexer.token() == Token.KEY) {
                lexer.nextToken();
                hash.setKey(true);
            }

            accept(Token.LPAREN);
            this.exprParser.exprList(hash.getColumns(), hash);
            accept(Token.RPAREN);
            return hash;
        } else if (lexer.token() == Token.IDENTIFIER) {
            SQLPartitionByRange clause = partitionByRange();
            return clause;
        }

        throw new ParserException("TODO " + lexer.info());
    }
    /** 以 RANGE、LPAREN、RPAREN、COMMA 等标记区分语法分支，内部用 identifierEquals 继续解析。 */
    protected SQLPartitionByRange partitionByRange() {
        SQLPartitionByRange clause = new SQLPartitionByRange();
        if (lexer.identifierEquals(FnvHash.Constants.RANGE)) {
            lexer.nextToken();

            if (lexer.token() == Token.LPAREN) {
                lexer.nextToken();
                clause.addColumn(this.exprParser.expr());
                accept(Token.RPAREN);
            } else {
                acceptIdentifier("COLUMNS");
                accept(Token.LPAREN);
                for (; ; ) {
                    clause.addColumn(this.exprParser.name());
                    if (lexer.token() == Token.COMMA) {
                        lexer.nextToken();
                        continue;
                    }
                    break;
                }
                accept(Token.RPAREN);
            }
        } else {
            SQLExpr expr = this.exprParser.expr();
            if (lexer.identifierEquals(FnvHash.Constants.STARTWITH)) {
                lexer.nextToken();
                SQLExpr start = this.exprParser.primary();
                acceptIdentifier("ENDWITH");
                SQLExpr end = this.exprParser.primary();
                expr = new SQLBetweenExpr(expr, start, end);
            }
            clause.setInterval(expr);
        }

        return clause;
    }

    /** 解析 PARTITION OF 时识别 OF、LPAREN、CONSTRAINT 等词法标记，本分支构造 SQLPartitionOf、SQLExprTableSource。 */
    public SQLPartitionOf parsePartitionOf() {
        lexer.nextToken();
        accept(Token.OF);
        SQLPartitionOf partitionOf = new SQLPartitionOf();
        SQLName tableNameTmp = this.exprParser.name();
        SQLExprTableSource sqlExprTableSource = new SQLExprTableSource(tableNameTmp);
        partitionOf.setParentTable(sqlExprTableSource);
        if (lexer.token() == Token.LPAREN) {
            lexer.nextToken();
            if (lexer.token() == Token.CONSTRAINT) {
                lexer.nextToken();
                SQLName constraintName = this.exprParser.name();
                partitionOf.setConstraintName(constraintName);
                accept(Token.CHECK);
                SQLExpr checkExpr = this.exprParser.expr();
                partitionOf.setCheckExpr(checkExpr);
            } else {
                SQLName columnName = this.exprParser.name();
                partitionOf.setColumnName(columnName);
                if (lexer.token() == Token.DEFAULT) {
                    accept(Token.DEFAULT);
                    SQLExpr defaultExpr = this.exprParser.primary();
                    partitionOf.setDefaultExpr(defaultExpr);
                }
            }
            accept(Token.RPAREN);
        }
        if (lexer.token() == Token.DEFAULT) {
            accept(Token.DEFAULT);
            partitionOf.setUseDefault(true);
            return partitionOf;
        }
        accept(Token.FOR);
        accept(Token.VALUES);
        if (lexer.token() == Token.FROM) {
            accept(Token.FROM);
            accept(Token.LPAREN);
            List<SQLExpr> sqlExprBetweens = new ArrayList<>();
            this.exprParser.exprList(sqlExprBetweens, partitionOf);
            partitionOf.setForValuesFrom(sqlExprBetweens);
            accept(Token.RPAREN);
            accept(Token.TO);
            accept(Token.LPAREN);
            List<SQLExpr> sqlExprAnds = new ArrayList<>();
            this.exprParser.exprList(sqlExprAnds, partitionOf);
            partitionOf.setForValuesTo(sqlExprAnds);
            accept(Token.RPAREN);
            return partitionOf;
        } else if (lexer.token() == Token.IN) {
            accept(Token.IN);
            accept(Token.LPAREN);
            List<SQLExpr> sqlExprBetweens = new ArrayList<>();
            this.exprParser.exprList(sqlExprBetweens, partitionOf);
            partitionOf.setForValuesIn(sqlExprBetweens);
            accept(Token.RPAREN);
            return partitionOf;
        }
        if (lexer.token() == Token.WITH) {
            accept(Token.WITH);
            accept(Token.LPAREN);
            acceptIdentifier("MODULUS");
            SQLExpr modulus = this.exprParser.primary();
            partitionOf.setForValuesModulus(modulus);
            accept(Token.COMMA);
            acceptIdentifier("REMAINDER");
            SQLExpr remainder = (SQLIntegerExpr) this.exprParser.primary();
            partitionOf.setForValuesRemainder(remainder);
            accept(Token.RPAREN);
            return partitionOf;
        } else {
            throw new ParserException("TODO " + lexer.info());
        }
    }
}
