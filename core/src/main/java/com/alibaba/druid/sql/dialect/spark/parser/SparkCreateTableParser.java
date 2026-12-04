/**
 * Alipay.com Inc.
 * Copyright (c) 2004-2018 All Rights Reserved.
 */
package com.alibaba.druid.sql.dialect.spark.parser;

import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.hive.parser.HiveCreateTableParser;
import com.alibaba.druid.sql.dialect.spark.ast.SparkCreateTableStatement;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectParser;
import com.alibaba.druid.util.FnvHash;

/**
 * 从词法输入构建 spark 方言的建表节点。实现继承 HiveCreateTableParser，重点读方言覆盖的解析入口。
 *
 * @author peiheng.qph
 * @version $Id: AntsparkCreateTableParser.java, v 0.1 2018年09月14日 15:03 peiheng.qph Exp $
 */
public class SparkCreateTableParser extends HiveCreateTableParser {
    /** 通过父类构造入口传递 new SparkExprParser(sql)。 */
    public SparkCreateTableParser(String sql) {
        super(new SparkExprParser(sql));
    }

    /** 通过父类构造入口传递 exprParser。 */
    public SparkCreateTableParser(SQLExprParser exprParser) {
        super(exprParser);
    }

    /** 以 EXTERNAL、TEMPORARY 等标记区分语法分支，内部用 identifierEquals 继续解析。 */
    protected void createTableBefore(SQLCreateTableStatement stmt) {
        if (lexer.identifierEquals(FnvHash.Constants.EXTERNAL)) {
            lexer.nextToken();
            stmt.setExternal(true);
        }

        if (lexer.identifierEquals(FnvHash.Constants.TEMPORARY)) {
            lexer.nextToken();
            stmt.setTemporary(true);
        }
    }

    private void parseRowFormat(SparkCreateTableStatement stmt) {
    }

    private void parseSortedBy(SparkCreateTableStatement stmt) {
    }

    /** 构造 SQLSelectParser 时会创建 SparkSelectParser。 */
    public SQLSelectParser createSQLSelectParser() {
        return new SparkSelectParser(this.exprParser, selectListCache);
    }
}
