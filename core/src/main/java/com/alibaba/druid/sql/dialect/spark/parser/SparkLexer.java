/**
 * Alipay.com Inc.
 * Copyright (c) 2004-2018 All Rights Reserved.
 */
package com.alibaba.druid.sql.dialect.spark.parser;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.hive.parser.HiveLexer;
import com.alibaba.druid.sql.parser.DialectFeature;
import com.alibaba.druid.sql.parser.Keywords;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.Token;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static com.alibaba.druid.sql.parser.DialectFeature.LexerFeature.NextTokenColon;
import static com.alibaba.druid.sql.parser.DialectFeature.LexerFeature.ScanAliasU;
import static com.alibaba.druid.sql.parser.DialectFeature.LexerFeature.ScanSQLTypeWithFrom;
import static com.alibaba.druid.sql.parser.DialectFeature.ParserFeature.*;
/**
 * 为 spark 方言识别词法标记。语句解析器依赖当前 token 及扫描位置决定下一项语法构造。
 *
 * @author peiheng.qph
 * @version $Id: AntsparkLexer.java, v 0.1 2018年09月14日 15:04 peiheng.qph Exp $
 */
public class SparkLexer extends HiveLexer {
    static final Keywords SPARK_KEYWORDS;
    static final DialectFeature SPARK_FEATURE = new DialectFeature(
            Arrays.asList(
                    QueryTable,
                    ParseSelectItemPrefixX,
                    JoinRightTableFrom,
                    ScanSQLTypeWithFrom,
                    NextTokenColon,
                    ScanAliasU,
                    JoinRightTableFrom,
                    GroupByAll,
                    SQLDateExpr,
                    ParseAssignItemRparenCommaSetReturn,
                    TableAliasLock,
                    TableAliasPartition,
                    AsSkip,
                    AsSequence,
                    AsDatabase,
                    AsDefault
            ),
            Collections.singletonList(
                    PrimaryBangBangSupport
            )
    );
    static {
        Map<String, Token> map = new HashMap<>();

        map.putAll(Keywords.DEFAULT_KEYWORDS.getKeywords());

        map.put("OF", Token.OF);
        map.put("CONCAT", Token.CONCAT);
        map.put("CONTINUE", Token.CONTINUE);
        map.put("MERGE", Token.MERGE);
        map.put("MATCHED", Token.MATCHED);
        map.put("USING", Token.USING);

        map.put("ROW", Token.ROW);
        map.put("LIMIT", Token.LIMIT);
        map.put("PARTITIONED", Token.PARTITIONED);
        map.put("PARTITION", Token.PARTITION);
        map.put("OVERWRITE", Token.OVERWRITE);
        //        map.put("SORT", Token.SORT);
        map.put("IF", Token.IF);
        map.put("TRUE", Token.TRUE);
        map.put("FALSE", Token.FALSE);
        map.put("RLIKE", Token.RLIKE);
        map.put("CONSTRAINT", Token.CONSTRAINT);
        map.put("CACHE", Token.CACHE);
        map.put("QUALIFY", Token.QUALIFY);
        map.put("OR", Token.OR);

        SPARK_KEYWORDS = new Keywords(map);
    }

    /** 返回固定的 SPARK_KEYWORDS 标识，供调用方区分当前实现。 */
    @Override
    protected Keywords loadKeywords() {
        return SPARK_KEYWORDS;
    }

    /** 以 input, DbType.spark 委托给同类构造入口，复用其初始化逻辑。 */
    public SparkLexer(String input) {
        this(input, DbType.spark);
    }

    /** 通过父类构造入口传递 input, dbType。 */
    public SparkLexer(String input, DbType dbType) {
        super(input, dbType);
    }

    /** 构造时将 spark 方言传给父类作为解析或输出上下文。 */
    public SparkLexer(String input, SQLParserFeature... features) {
        super(input, DbType.spark, features);
    }
    /** 通过父类构造入口传递 input, dbType, features。 */
    public SparkLexer(String input, DbType dbType, SQLParserFeature... features) {
        super(input, dbType, features);
    }
    @Override
    protected void initDialectFeature() {
        this.dialectFeature = SPARK_FEATURE;
    }
}
