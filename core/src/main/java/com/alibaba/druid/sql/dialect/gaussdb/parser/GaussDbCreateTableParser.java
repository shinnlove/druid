package com.alibaba.druid.sql.dialect.gaussdb.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.gaussdb.ast.GaussDbDistributeBy;
import com.alibaba.druid.sql.dialect.gaussdb.ast.stmt.GaussDbCreateTableStatement;
import com.alibaba.druid.sql.dialect.postgresql.parser.PGCreateTableParser;
import com.alibaba.druid.sql.parser.ParserException;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.Token;
import com.alibaba.druid.util.FnvHash;

/** 从词法输入构建 gaussdb 方言的建表节点。实现继承 PGCreateTableParser，重点读方言覆盖的解析入口。 */
public class GaussDbCreateTableParser extends PGCreateTableParser {
    /** 通过父类构造入口传递 new GaussDbExprParser(sql)。 */
    public GaussDbCreateTableParser(String sql) {
        super(new GaussDbExprParser(sql));
    }

    /** 构造 SQLCreateTableStatement 时会创建 GaussDbCreateTableStatement。 */
    protected SQLCreateTableStatement newCreateStatement() {
        return new GaussDbCreateTableStatement();
    }

    /** 本方法向 partitionByRange、partitionByList 等本类调用点返回 GaussDbExprParser。 */
    @Override
    public GaussDbExprParser getExprParser() {
        return (GaussDbExprParser) exprParser;
    }

    public GaussDbCreateTableParser(SQLExprParser exprParser) {
        super(exprParser);
        dbType = DbType.gaussdb;
    }

    /** 以 PARTIAL、CLUSTER、KEY、LPAREN 等标记区分语法分支，内部用 parseSelectOrderByItem 继续解析。 */
    protected void createTableBodyItem(SQLCreateTableStatement createTable) {
        if (lexer.token() == Token.PARTIAL) {
            lexer.nextToken();
            if (lexer.nextIfIdentifier(FnvHash.Constants.CLUSTER)) {
                accept(Token.KEY);
                accept(Token.LPAREN);
                for (; ; ) {
                    SQLSelectOrderByItem item = this.exprParser.parseSelectOrderByItem();
                    createTable.addClusteredByItem(item);
                    if (lexer.token() == Token.COMMA) {
                        lexer.nextToken();
                        continue;
                    } else if (lexer.token() == Token.RPAREN) {
                        accept(Token.RPAREN);
                        break;
                    }
                }}
        } else {
            super.createTableBodyItem(createTable);
        }
    }

    /** 解析 CREATE TABLE REST 时识别 LPAREN、RPAREN、ONLY 等词法标记。 */
    protected void parseCreateTableRest(SQLCreateTableStatement stmt) {
        GaussDbCreateTableStatement gdStmt = (GaussDbCreateTableStatement) stmt;
        if (lexer.identifierEquals(FnvHash.Constants.SERVER)) {
            acceptIdentifier(FnvHash.Constants.SERVER);
            gdStmt.setServer(exprParser.expr());
            acceptIdentifier(FnvHash.Constants.OPTIONS);
            accept(Token.LPAREN);
            parseAssignItems(stmt.getTableOptions(), stmt, false);
            accept(Token.RPAREN);
            if (lexer.nextIfIdentifier("write")) {
                accept(Token.ONLY);
                gdStmt.setForeignTableMode(GaussDbCreateTableStatement.ForeignTableMode.WRITE_ONLY);
            } else if (lexer.identifierEquals("read")) {
                if (lexer.nextIf(Token.ONLY)) {
                    gdStmt.setForeignTableMode(GaussDbCreateTableStatement.ForeignTableMode.READ_ONLY);
                } else if (lexer.identifierEquals("write")) {
                    gdStmt.setForeignTableMode(GaussDbCreateTableStatement.ForeignTableMode.READ_WRITE);
                }
            }
        }
        if (lexer.token() == Token.WITH) {
            lexer.nextToken();
            accept(Token.LPAREN);
            parseAssignItems(gdStmt.getTableOptions(), gdStmt, false);
            accept(Token.RPAREN);
        }
        if (lexer.nextIf(Token.ON)) {
            if (lexer.nextIfIdentifier(FnvHash.Constants.COMMIT)) {
                if (lexer.identifierEquals("PRESERVE") || lexer.token() == Token.DELETE) {
                    gdStmt.setOnCommitExpr(exprParser.name());
                    accept(Token.ROWS);
                }
            }
        }
        if (lexer.identifierEquals("COMPRESS") || lexer.identifierEquals("NOCOMPRESS")) {
            gdStmt.setCompressType(exprParser.name());
        }
        GaussDbDistributeBy distributeByClause = parseDistributeBy();
        if (distributeByClause != null) {
            gdStmt.setDistributeBy(distributeByClause);
        }

        if (lexer.nextIf(Token.TO)) {
            if (lexer.nextIf(Token.GROUP)) {
                SQLExpr group = this.exprParser.expr();
                gdStmt.setToGroup(group);
            }
            if (lexer.nextIfIdentifier(FnvHash.Constants.NODE)) {
                SQLExpr node = this.exprParser.expr();
                gdStmt.setToNode(node);
            }
        }

        SQLPartitionBy partitionClause = parsePartitionBy();
        if (partitionClause != null) {
            gdStmt.setPartitionBy(partitionClause);
        }

        parseRowMovement(gdStmt);

        if (lexer.nextIf(Token.COMMENT)) {
            lexer.nextIf(Token.EQ);
            SQLExpr comment = this.exprParser.expr();
            gdStmt.setComment(comment);
        }
    }
    /** 解析 ROW MOVEMENT 时识别 ENABLE、DISABLE、ROW 词法标记。 */
    public void parseRowMovement(GaussDbCreateTableStatement stmt) {
        if (lexer.token() == Token.ENABLE || lexer.token() == Token.DISABLE) {
            stmt.setRowMovementType(exprParser.name());
            accept(Token.ROW);
            acceptIdentifier("MOVEMENT");
        }
    }

    /** 解析 PARTITION BY 时识别 PARTITION、BY、LPAREN 等词法标记，本分支构造 SQLPartitionByHash。 */
    public SQLPartitionBy parsePartitionBy() {
        if (lexer.nextIf(Token.PARTITION)) {
            accept(Token.BY);
            if (lexer.nextIfIdentifier(FnvHash.Constants.HASH)) {
                SQLPartitionBy hashPartition = new SQLPartitionByHash();
                if (lexer.nextIf(Token.LPAREN)) {
                    if (lexer.token() != Token.IDENTIFIER) {
                        throw new ParserException("expect identifier. " + lexer.info());
                    }
                    for (; ; ) {
                        hashPartition.addColumn(this.exprParser.name());
                        if (lexer.token() == Token.COMMA) {
                            lexer.nextToken();
                            continue;
                        }
                        break;
                    }
                    accept(Token.RPAREN);
                    return hashPartition;
                }
            } else if (lexer.nextIfIdentifier(FnvHash.Constants.RANGE)) {
                return partitionByRange();
            } else if (lexer.nextIfIdentifier(FnvHash.Constants.LIST)) {
                return partitionByList();
            }
        }
        return null;
    }

    /** 以 LPAREN、COMMA、RPAREN 等标记区分语法分支，内部用 parsePartition 继续解析。 */
    protected SQLPartitionByRange partitionByRange() {
        SQLPartitionByRange rangePartition = new SQLPartitionByRange();
        accept(Token.LPAREN);
        for (; ; ) {
            rangePartition.addColumn(this.exprParser.name());
            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            }
            break;
        }
        accept(Token.RPAREN);
        accept(Token.LPAREN);
        for (; ; ) {
            rangePartition.addPartition(this.getExprParser().parsePartition());
            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            }
            break;
        }
        accept(Token.RPAREN);
        return rangePartition;
    }

    /** 以 LPAREN、COMMA、RPAREN、PARTITION 等标记区分语法分支，内部用 parsePartition 继续解析。 */
    private SQLPartitionByList partitionByList() {
        SQLPartitionByList listPartition = new SQLPartitionByList();
        accept(Token.LPAREN);
        for (; ; ) {
            listPartition.addColumn(this.exprParser.name());
            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            }
            break;
        }
        accept(Token.RPAREN);
        accept(Token.LPAREN);
        for (; ; ) {
            if (lexer.token() == Token.PARTITION) {
                listPartition.addPartition(this.getExprParser().parsePartition());
                if (lexer.token() == Token.COMMA) {
                    lexer.nextToken();
                    continue;
                }
            }
            break;
        }
        accept(Token.RPAREN);
        return listPartition;
    }

    protected void createTableBefore(SQLCreateTableStatement createTable) {
        parseTableType(createTable);
        parseTableType(createTable);
    }

    /** 解析 TABLE TYPE 时识别 LOCAL、FOREIGN 词法标记。 */
    private void parseTableType(SQLCreateTableStatement createTable) {
        if (lexer.nextIfIdentifier("UNLOGGED")) {
            createTable.config(SQLCreateTableStatement.Feature.Unlogged);
        } else if (lexer.nextIfIdentifier(FnvHash.Constants.GLOBAL)) {
            createTable.config(SQLCreateTableStatement.Feature.Global);
        } else if (lexer.nextIfIdentifier(FnvHash.Constants.TEMPORARY) || lexer.nextIfIdentifier("TEMP")) {
            createTable.config(SQLCreateTableStatement.Feature.Temporary);
        } else if (lexer.nextIf(Token.LOCAL)) {
            createTable.config(SQLCreateTableStatement.Feature.Local);
        } else if (lexer.nextIf(Token.FOREIGN)) {
            createTable.config(SQLCreateTableStatement.Feature.External);
        }
    }

    /** 解析 DISTRIBUTE BY 时识别 DISTRIBUTE、BY、LPAREN 等词法标记。 */
    public GaussDbDistributeBy parseDistributeBy() {
        if (lexer.token() == Token.DISTRIBUTE) {
            lexer.nextToken();
            accept(Token.BY);
            GaussDbDistributeBy distributeBy = new GaussDbDistributeBy();
            if (lexer.identifierEquals(FnvHash.Constants.HASH)) {
                distributeBy.setType(this.exprParser.name());
                if (lexer.nextIf(Token.LPAREN)) {
                    for (; ; ) {
                        distributeBy.addColumn(this.exprParser.name());
                        if (lexer.token() == Token.COMMA) {
                            lexer.nextToken();
                            continue;
                        }
                        break;
                    }
                    accept(Token.RPAREN);
                    return distributeBy;
                }
            } else if (lexer.identifierEquals(FnvHash.Constants.ROUNDROBIN)) {
                distributeBy.setType(this.exprParser.name());
                return distributeBy;
            } else if (lexer.identifierEquals(FnvHash.Constants.REPLICATION)) {
                distributeBy.setType(this.exprParser.name());
                return distributeBy;
            }
        }
        return null;
    }

    /** 以 LPAREN、COMMA、RPAREN 等标记区分语法分支，内部用 parseDistribution 继续解析。 */
    public GaussDbDistributeBy distributionByContent(GaussDbDistributeBy distributeBy) {
        accept(Token.LPAREN);
        for (; ; ) {
            distributeBy.addColumn(this.exprParser.name());
            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            }
            break;
        }
        accept(Token.RPAREN);
        accept(Token.LPAREN);
        for (; ; ) {
            distributeBy.addDistribution(this.getExprParser().parseDistribution());
            if (lexer.token() == Token.COMMA) {
                lexer.nextToken();
                continue;
            }
            break;
        }
        accept(Token.RPAREN);
        return distributeBy;
    }
}
